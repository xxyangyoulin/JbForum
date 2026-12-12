package com.xxyangyoulin.jbforum.adapter

import com.xxyangyoulin.jbforum.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.select.Elements
import org.jsoup.nodes.TextNode

class DiscuzAdapter(private val rules: DiscuzRules) : ForumAdapter {

    private fun Element.safeSelectFirst(css: String): Element? =
        if (css.isBlank()) null else selectFirst(css)

    private fun Element.safeSelect(css: String): Elements =
        if (css.isBlank()) Elements() else select(css)

    override fun parseCurrentSession(document: Document): UserSession? {
        val name = document.safeSelectFirst(rules.sessionNameLinkSelector)?.text()?.trim().orEmpty()
        if (name.isBlank() || name == rules.sessionGuestName) return null
        return UserSession(
            username = name,
            uid = extractUid(document.safeSelectFirst(rules.sessionNameLinkSelector)?.attr("href").orEmpty())
        )
    }

    override fun parseMessageStatus(document: Document): ForumMessageStatus? {
        val uid = Regex("""discuz_uid\s*=\s*'(\d+)'""")
            .find(document.html())
            ?.groupValues
            ?.getOrNull(1)
            .orEmpty()
        val loggedIn = uid.isNotBlank() && uid != "0"
        if (!loggedIn) {
            return ForumMessageStatus()
        }
        val avatarUrl = document.safeSelectFirst(rules.messageAvatarSelector)?.let(::imageUrl)
        val noticeUrl = document.safeSelectFirst(rules.messageNoticeUrlSelector)
            ?.attr("href")
            ?.let { absoluteUrl(it, document) }
            .orEmpty()
        val messageUrl = document.safeSelectFirst(rules.messageUrlSelector)
            ?.attr("href")
            ?.let { absoluteUrl(it, document) }
            .orEmpty()
        val unreadCount = document.safeSelectFirst(rules.messageUnreadCountSelector)
            ?.text()
            ?.trim()
            ?.toIntOrNull()
            ?: document.safeSelect(rules.messageUnreadSpanSelector)
                .sumOf { it.text().trim().toIntOrNull() ?: 0 }
        val hasUnread = unreadCount > 0 || document.safeSelectFirst(rules.messageNewIndicatorSelector) != null
        return ForumMessageStatus(
            loggedIn = true,
            unreadCount = unreadCount,
            hasUnread = hasUnread,
            avatarUrl = avatarUrl,
            noticeUrl = noticeUrl,
            messageUrl = messageUrl
        )
    }

    override fun parseOnlineMembersText(document: Document): String {
        val title = document.safeSelectFirst(rules.onlineTitleSelector)?.text()?.trim().orEmpty()
        val stats = document.safeSelectFirst(rules.onlineStatsSelector)?.text()?.replace(' ', ' ')?.trim().orEmpty()
        if (title.isBlank() || stats.isBlank()) return ""
        val onlineCount = Regex(rules.onlineCountPattern)
            .find(stats)
            ?.groupValues
            ?.getOrNull(1)
            .orEmpty()
        if (onlineCount.isBlank()) return ""
        val normalizedTitle = rules.onlineTitleNormalizationMap[title] ?: title
        return "$normalizedTitle - 總計 $onlineCount 人在線"
    }

    override fun parseNoticeItems(document: Document): List<ForumNoticeItem> {
        return document.safeSelect(rules.noticeRowSelector).mapNotNull { item ->
            val body = item.safeSelectFirst(rules.noticeBodySelector) ?: return@mapNotNull null
            val authorLink = body.selectFirst("a[href*=home.php?mod=space][href*=uid=]")
            val titleLink = body.select("a[href]").firstOrNull { link ->
                val href = link.attr("href")
                href.isNotBlank() &&
                    !href.contains("home.php?mod=space") &&
                    link.text().trim().isNotBlank() &&
                    link.text().trim() != "查看"
            } ?: return@mapNotNull null
            val targetLink = body.select("a[href]").lastOrNull { link ->
                val href = link.attr("href")
                href.isNotBlank() &&
                    !href.contains("home.php?mod=space") &&
                    link.text().trim().isNotBlank()
            } ?: return@mapNotNull null
            ForumNoticeItem(
                id = item.attr("notice").trim(),
                author = authorLink?.text()?.trim().orEmpty(),
                authorUid = extractUid(authorLink?.attr("href").orEmpty()),
                authorAvatarUrl = item.safeSelectFirst(rules.noticeAvatarSelector)?.let(::imageUrl),
                time = item.safeSelectFirst(rules.noticeTimeSelector)?.text()?.replace(' ', ' ')?.trim().orEmpty(),
                content = body.text().replace("查看", "").trim(),
                threadTitle = titleLink.text().trim(),
                targetUrl = absoluteUrl(targetLink.attr("href"), document)
            )
        }
    }

    override fun parseBoards(document: Document): List<Board> {
        return document.safeSelect(rules.boardRowSelector).mapNotNull { row ->
            val link = row.safeSelectFirst(rules.boardTitleSelector) ?: return@mapNotNull null
            Board(
                title = link.text().trim(),
                description = row.safeSelectFirst(rules.boardDescriptionSelector)?.text()?.trim().orEmpty(),
                url = absoluteUrl(link.attr("href"), document),
                latestThreadTitle = row.safeSelectFirst(rules.boardLatestThreadSelector)?.text()?.trim().orEmpty(),
                latestThreadUrl = absoluteUrl(
                    row.safeSelectFirst(rules.boardLatestThreadSelector)?.attr("href").orEmpty(),
                    document
                )
            )
        }
    }

    override fun parseThreadSummaries(document: Document): List<ThreadSummary> {
        try {
        val rows = document.safeSelect(rules.threadRowSelector)
        val forumThreads = rows.mapNotNull { row ->
            try {
            val titleLink = row.safeSelectFirst(rules.threadTitleLinkSelector) ?: return@mapNotNull null
            val authorLink = row.safeSelectFirst(rules.threadAuthorLinkSelector)
            val author = authorLink?.text()?.trim().orEmpty()
            val authorAvatarUrl = threadAuthorAvatarUrl(row)
            val publishedAt = row.safeSelectFirst(rules.threadDateSelector)
                ?.text()
                ?.trim()
                .orEmpty()
            val titleIconUrls = threadTitleIconUrls(row)
            val totalPages = row.safeSelect(rules.threadPagesSelector).lastOrNull()?.text()?.trim()?.toIntOrNull()
            val thumbnailUrls = threadPreviewImages(row)
            val viewsText = row.safeSelectFirst(rules.threadViewsSelector)?.text()?.trim().orEmpty()
            val repliesText = row.safeSelectFirst(rules.threadRepliesSelector)?.text()?.trim().orEmpty()
            val lastReplyAuthor = row.safeSelectFirst(rules.threadLastReplyAuthorSelector)?.text()?.trim().orEmpty()
            val lastReplyTime = row.safeSelectFirst(rules.threadLastReplyTimeSelector)
                ?.text()
                ?.trim()
                .orEmpty()
            val isNewbiePost = row.safeSelect(rules.threadNewbieContainerSelector)
                    .any { it.attr("alt").trim().contains(rules.threadNewbieKeyword) }
            val hasNewReply = row.safeSelect(rules.threadNewReplySelector)
                    .any { it.text().trim().equals("new", ignoreCase = true) }
            ThreadSummary(
                id = row.id().removePrefix(rules.threadRowIdPrefix),
                title = titleLink.text().trim(),
                author = author,
                authorUid = extractUid(authorLink?.attr("href").orEmpty()),
                authorAvatarUrl = authorAvatarUrl,
                publishedAt = publishedAt,
                titleIconUrls = titleIconUrls,
                totalPages = totalPages,
                url = absoluteUrl(titleLink.attr("href")),
                thumbnailUrls = thumbnailUrls,
                viewsText = viewsText,
                repliesText = repliesText,
                lastReplyAuthor = lastReplyAuthor,
                lastReplyTime = lastReplyTime,
                isNewbiePost = isNewbiePost,
                hasNewReply = hasNewReply,
                metaText = ""
            )
            } catch (_: Exception) {
                null
            }
        }
        if (forumThreads.isNotEmpty()) return forumThreads

        // waterfall layout fallback (e.g. pcbeta image boards)
        if (rules.waterfallThreadRowSelector.isNotBlank()) {
            val waterfallThreads = document.safeSelect(rules.waterfallThreadRowSelector).mapNotNull { item ->
                val titleLink = item.safeSelectFirst(rules.waterfallThreadTitleSelector) ?: return@mapNotNull null
                val authorLink = item.safeSelectFirst(rules.waterfallThreadAuthorSelector)
                val repliesText = item.safeSelectFirst(rules.waterfallThreadRepliesSelector)?.text()?.trim().orEmpty()
                val imgUrl = item.safeSelectFirst(rules.waterfallThreadImageSelector)?.let { imageUrl(it) }.orEmpty()
                ThreadSummary(
                    id = titleLink.attr("href").substringAfterLast("-").substringBefore("."),
                    title = titleLink.text().trim(),
                    author = authorLink?.text()?.trim().orEmpty(),
                    authorUid = extractUid(authorLink?.attr("href").orEmpty()),
                    url = absoluteUrl(titleLink.attr("href")),
                    thumbnailUrls = if (imgUrl.isNotBlank()) listOf(imgUrl) else emptyList(),
                    repliesText = repliesText,
                    metaText = ""
                )
            }
            if (waterfallThreads.isNotEmpty()) return waterfallThreads
        }

        return document.safeSelect(rules.mobileThreadRowSelector).mapNotNull { item ->
            val titleLink = item.safeSelectFirst(rules.mobileThreadTitleSelector) ?: return@mapNotNull null
            val authorLink = item.selectFirst("a[href*=home.php?mod=space][href*=uid=]")
            val boardLink = item.selectFirst("a[href*=forumdisplay]")
            val metaLine = item.select("p").getOrNull(2)
            ThreadSummary(
                id = item.id().ifBlank { titleLink.attr("href").substringAfter("tid=").substringBefore('&') },
                title = titleLink.text().trim(),
                author = authorLink?.text()?.trim().orEmpty(),
                authorUid = extractUid(authorLink?.attr("href").orEmpty()),
                url = absoluteUrl(titleLink.attr("href")),
                repliesText = item.selectFirst("p.xg1")?.text()?.trim().orEmpty(),
                metaText = listOf(
                    metaLine?.selectFirst("span")?.text()?.trim(),
                    boardLink?.text()?.trim()
                ).filter { !it.isNullOrBlank() }.joinToString(" · ")
            )
        }
        } catch (_: Exception) {
            return emptyList()
        }
    }

    override fun parseThreadDetail(threadUrl: String, document: Document): ThreadDetail {
        val title = document.safeSelectFirst(rules.detailTitleSelector)?.text()?.trim().orEmpty()
        val header = document.safeSelectFirst(rules.detailHeaderSelector)
        val threadAuthorLink = header?.safeSelectFirst(rules.detailThreadAuthorSelector)
        val threadAuthor = threadAuthorLink?.text()?.trim().orEmpty()
        val threadAuthorUid = extractUid(threadAuthorLink?.attr("href").orEmpty())
        val threadAuthorAvatarUrl = document.safeSelectFirst(rules.detailAuthorAvatarSelector)
            ?.let(::imageUrl)
            ?: document.safeSelectFirst(rules.detailPostBoxSelector)?.let(::threadDetailAuthorAvatarUrl)
            ?: avatarUrl(document.safeSelectFirst(rules.detailAuthorFallbackContainerSelector) ?: document)

        val posts = document.safeSelect(rules.detailPostBoxSelector).mapIndexedNotNull { index, postBox ->
            val contentNode = postBox.safeSelectFirst(rules.detailPostContentSelector) ?: return@mapIndexedNotNull null
            val author = authorForPost(postBox).ifBlank {
                if (index == 0) threadAuthor else ""
            }
            val authorUid = authorUidForPost(postBox).ifBlank {
                if (index == 0) threadAuthorUid else ""
            }
            val contentBlocks = contentBlocks(contentNode)
            PostItem(
                pid = postBox.id().removePrefix(rules.detailPostIdPrefix),
                author = author,
                authorUid = authorUid,
                authorAvatarUrl = if (index == 0) {
                    threadAuthorAvatarUrl?.takeIf { it.isNotBlank() }
                } else {
                    avatarUrl(postBox)
                }
                    ?.takeIf { it.isNotBlank() }
                    ?: if (index == 0) threadAuthorAvatarUrl?.takeIf { it.isNotBlank() } else null,
                time = postBox.safeSelectFirst(rules.detailPostTimeSelector)?.text()?.trim().orEmpty(),
                floor = postBox.safeSelectFirst(rules.detailPostFloorSelector)?.text()?.trim().orEmpty(),
                content = contentText(contentNode),
                contentBlocks = contentBlocks,
                imageUrls = contentBlocks.mapNotNull { it.imageUrl },
                remarks = postRemarks(postBox)
            )
        }

        val replyForm = document.safeSelectFirst(rules.detailReplyFormSelector)
        val nextPageUrl = document.safeSelect(rules.detailPaginationNextSelector)
            .firstOrNull { link ->
                val href = link.attr("href")
                href.isNotBlank() && !href.startsWith("javascript:", ignoreCase = true)
            }
            ?.attr("href")
            ?.takeIf { it.isNotBlank() }
            ?.let { absoluteUrl(it, document) }
            ?.takeIf { it.isNotBlank() }
        val currentPage = document.safeSelectFirst(rules.detailPaginationCurrentSelector)?.text()?.trim()?.toIntOrNull()
            ?: threadUrl.substringAfter("page=", "1").substringBefore('&').toIntOrNull()
            ?: 1
        val totalPages = document.safeSelect(rules.detailPaginationLinksSelector)
            .mapNotNull { link ->
                link.attr("href")
                    .substringAfter("page=", "")
                    .substringBefore('&')
                    .toIntOrNull()
            }
            .maxOrNull()
            ?: Regex("共\\s*(\\d+)\\s*頁")
                .find(document.text())
                ?.groupValues
                ?.get(1)
                ?.toIntOrNull()
            ?: currentPage

        return ThreadDetail(
            title = title,
            author = threadAuthor,
            authorUid = threadAuthorUid,
            publishedAt = header?.safeSelect(rules.detailPublishedAtSelector)?.firstOrNull()?.text()?.trim().orEmpty(),
            repliesText = header?.safeSelectFirst(rules.detailRepliesSelector)?.text()?.substringAfter(rules.detailRepliesPrefix)?.trim().orEmpty(),
            viewsText = header?.safeSelect(rules.detailViewsSelector)?.firstOrNull()?.text()?.substringAfter(rules.detailViewsPrefix)?.trim().orEmpty(),
            posts = posts,
            url = threadUrl,
            nextPageUrl = nextPageUrl,
            currentPage = currentPage,
            totalPages = totalPages,
            favoriteCount = document.safeSelectFirst(rules.detailFavoriteCountSelector)?.text()?.trim().orEmpty(),
            favoriteActionUrl = document.safeSelectFirst(rules.detailFavoriteActionSelector)?.attr("href")?.takeIf { it.isNotBlank() }?.let { absoluteUrl(it, document) },
            replyAction = replyForm?.attr("action")?.let { absoluteUrl(it, document) },
            replyFields = replyForm?.let(::extractFields).orEmpty()
        )
    }

    override fun parseUserThreadListPage(document: Document): UserThreadListPage {
        val items = document.safeSelect(rules.userThreadRowSelector)
            .mapNotNull { row ->
                val titleLink = row.safeSelectFirst(rules.userThreadTitleSelector) ?: return@mapNotNull null
                val title = titleLink.text().trim()
                if (title.isBlank()) return@mapNotNull null
                val summary = buildList {
                    var nextRow = row.nextElementSibling()
                    while (nextRow != null && nextRow.selectFirst("th a[href]") == null) {
                        nextRow.select("td[colspan] a").mapTo(this) { it.text().trim() }
                        nextRow = nextRow.nextElementSibling()
                    }
                }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString("\n")
                UserThreadItem(
                    title = title,
                    url = absoluteUrl(titleLink.attr("href")),
                    board = row.safeSelectFirst(rules.userThreadBoardSelector)?.text()?.trim().orEmpty(),
                    time = row.safeSelectFirst(rules.userThreadTimeSelector)?.text()?.trim().orEmpty(),
                    summary = summary
                )
            }
            .distinctBy { it.url }
        val nextPageUrl = document.safeSelectFirst(rules.paginationNextSelector)
            ?.attr("href")
            ?.takeIf { it.isNotBlank() }
            ?.let { absoluteUrl(it, document) }
        return UserThreadListPage(
            items = items,
            nextPageUrl = nextPageUrl
        )
    }

    override fun parseUserFavoriteListPage(document: Document): UserThreadListPage {
        val items = document.safeSelect(rules.favoriteRowSelector).mapNotNull { item ->
            val titleLink = item.safeSelectFirst(rules.favoriteTitleLinkSelector) ?: return@mapNotNull null
            val deleteActionUrl = extractFavoriteDeleteActionUrl(item, document)
            UserThreadItem(
                title = titleLink.text().trim(),
                url = absoluteUrl(titleLink.attr("href")),
                time = item.safeSelectFirst(rules.favoriteTimeSelector)?.text()?.trim().orEmpty(),
                deleteActionUrl = deleteActionUrl
            )
        }
        val nextPageUrl = document.safeSelectFirst(rules.paginationNextSelector)
            ?.attr("href")
            ?.takeIf { it.isNotBlank() }
            ?.let { absoluteUrl(it, document) }
        return UserThreadListPage(
            items = items,
            nextPageUrl = nextPageUrl
        )
    }

    override fun parseUserProfile(uid: String, document: Document): UserProfile {
        val username = document.safeSelectFirst(rules.profileUsernameSelector)?.ownText()?.trim()
            ?.ifBlank { null }
            ?: document.safeSelectFirst(rules.profileUsernameFallbackSelector)?.text()?.trim().orEmpty()
        val userGroup = document.safeSelectFirst(rules.profileUserGroupSelector)?.text()?.trim().orEmpty()
        return UserProfile(
            username = username,
            uid = document.safeSelectFirst(rules.profileUidSelector)?.text()?.substringAfter("UID:")?.substringBefore(')')?.trim().orEmpty().ifBlank { uid },
            avatarUrl = document.safeSelectFirst(rules.profileAvatarSelector)?.absUrl("src")?.ifBlank { null },
            userGroup = userGroup,
            stats = document.safeSelect(rules.profileStatsSelector).mapNotNull { element ->
                val text = element.text().trim()
                text.takeIf { it.isNotBlank() }?.let { "统计" to it }
            },
            basics = document.safeSelect(rules.profileBasicsSelector).mapNotNull { element ->
                val key = element.selectFirst("em")?.text()?.trim().orEmpty()
                val value = element.ownText().trim().ifBlank { element.text().replace(key, "").trim() }
                if (key.isBlank() || value.isBlank()) null else key to value
            },
            activity = document.safeSelect(rules.profileActivitySelector).mapNotNull { element ->
                val key = element.selectFirst("em")?.text()?.trim().orEmpty()
                val value = element.ownText().trim().ifBlank { element.text().replace(key, "").trim() }
                if (key.isBlank() || value.isBlank()) null else key to value
            },
            credits = document.safeSelect(rules.profileCreditsSelector).mapNotNull { element ->
                val key = element.selectFirst("em")?.text()?.trim().orEmpty()
                val value = element.ownText().trim().ifBlank { element.text().replace(key, "").trim() }
                if (key.isBlank() || value.isBlank()) null else key to value
            }
        )
    }

    override fun findLoginForm(document: Document): Element? {
        return document.safeSelectFirst(rules.loginFormSelector)
            ?: document.selectFirst("form:has(input[name=username]):has(input[name=password])")
            ?: document.select("form").firstOrNull { form ->
                form.selectFirst("input[name=username]") != null &&
                    form.selectFirst("input[name=password]") != null
            }
    }

    override fun parseComposeForm(document: Document, url: String): ComposeForm {
        val form = document.safeSelectFirst(rules.composeFormSelector) ?: error("找不到发帖表单")
        val fields = extractFields(form).filterKeys { it !in setOf("subject", "message", "typeid") }
        val typeOptions = form.safeSelect(rules.composeTypeOptionSelector).map {
            it.attr("value") to it.text().trim()
        }.filter { it.first.isNotBlank() && it.first != "0" }
        return ComposeForm(
            actionUrl = absoluteUrl(form.attr("action").replace("&amp;", "&"), document),
            hiddenFields = fields,
            typeOptions = typeOptions
        )
    }

    override fun parseRemarkForm(document: Document, pid: String, targetLabel: String): RemarkForm {
        document.safeSelectFirst(rules.errorMessageSelector)
            ?.text()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { error(it) }
        val form = document.selectFirst("form[action*='action=comment']")
            ?: document.selectFirst("form:has(textarea[name=message])")
            ?: error("找不到点评表单")
        val action = absoluteUrl(form.attr("action").replace("&amp;", "&"), document)
        val fields = extractFields(form).filterKeys { it != "message" }
        return RemarkForm(
            pid = pid,
            targetLabel = targetLabel,
            actionUrl = action,
            hiddenFields = fields
        )
    }

    override fun extractMessage(document: Document): String {
        return document.safeSelectFirst(rules.errorMessageSelector)?.text()?.trim().orEmpty()
    }

    // ========== private helpers ==========

    private fun authorForPost(postBox: Element): String {
        return postBox.safeSelectFirst(rules.postAuthorSelector)?.text()?.trim().orEmpty()
    }

    private fun authorUidForPost(postBox: Element): String {
        return extractUid(postBox.safeSelectFirst(rules.postAuthorSelector)?.attr("href").orEmpty())
    }

    private fun avatarUrl(node: Element): String? {
        return node.safeSelectFirst(rules.postAvatarSelector)?.let { image ->
            image.absUrl("src")
                .ifBlank { image.absUrl("data-original") }
                .ifBlank { image.absUrl("data-src") }
                .ifBlank { image.absUrl("file") }
                .ifBlank { image.absUrl("zoomfile") }
                .ifBlank { image.attr("src") }
                .ifBlank { image.attr("data-original") }
                .ifBlank { image.attr("data-src") }
                .ifBlank { image.attr("file") }
                .ifBlank { image.attr("zoomfile") }
                .takeIf { it.isNotBlank() }
        }
    }

    private fun threadAuthorAvatarUrl(row: Element): String? {
        return row.safeSelectFirst(rules.threadAuthorAvatarSelector)?.let { imageUrl(it) }
    }

    private fun threadDetailAuthorAvatarUrl(postBox: Element): String? {
        return postBox.safeSelectFirst(rules.detailAuthorAvatarFallbackSelector)?.let(::imageUrl)
    }

    private fun imageUrl(image: Element): String? {
        val src = image.absUrl("src")
        val isPlaceholder = src.contains("none.gif") || src.contains("common/none")
        if (!isPlaceholder && src.isNotBlank()) return src
        return image.absUrl("file")
            .ifBlank { image.absUrl("zoomfile") }
            .ifBlank { image.absUrl("data-original") }
            .ifBlank { image.absUrl("data-src") }
            .ifBlank { image.attr("file") }
            .ifBlank { image.attr("zoomfile") }
            .ifBlank { image.attr("data-original") }
            .ifBlank { image.attr("data-src") }
            .ifBlank { if (!isPlaceholder) src else "" }
            .ifBlank { image.attr("src") }
            .takeIf { it.isNotBlank() }
    }

    private fun contentBlocks(node: Element): List<PostContentBlock> {
        val blocks = mutableListOf<PostContentBlock>()
        val textBuffer = StringBuilder()
        val inlineSegments = mutableListOf<PostInlineSegment>()
        var imageIndex = 0

        fun flushTextSegment() {
            val text = textBuffer.toString().replace(' ', ' ')
            if (text.isNotEmpty()) {
                inlineSegments += PostInlineSegment(text = text)
            }
            textBuffer.clear()
        }

        fun flushTextBlock() {
            flushTextSegment()
            if (inlineSegments.isEmpty()) return
            val normalized = inlineSegments.mapIndexedNotNull { index, segment ->
                var segmentText = segment.text
                    .replace(Regex("[ \\t]+"), " ")
                    .replace(Regex("\\n{3,}"), "\n\n")
                if (index == 0) segmentText = segmentText.trimStart()
                if (index == inlineSegments.lastIndex) segmentText = segmentText.trimEnd()
                if (segmentText.isBlank()) null else segment.copy(text = segmentText)
            }
            inlineSegments.clear()
            if (normalized.isEmpty()) return
            val text = normalized.joinToString(separator = "") { it.text }.trim()
            if (text.isNotBlank()) {
                blocks += PostContentBlock(
                    text = text,
                    linkUrl = normalized.singleOrNull()?.linkUrl,
                    inlineSegments = normalized
                )
            }
        }

        fun walk(current: Node) {
            when (current) {
                is TextNode -> textBuffer.append(current.text())
                is Element -> {
                    when (current.tagName()) {
                        "br" -> textBuffer.append('\n')
                        "img" -> {
                            val src = imageUrl(current).orEmpty()
                            if (!src.isBlank() && !isInlineEmotionImage(current, src)) {
                                flushTextBlock()
                                blocks += PostContentBlock(imageUrl = src, imageIndex = imageIndex++)
                            }
                        }
                        "a" -> {
                            val href = absoluteUrl(current.attr("href"), current.ownerDocument())
                            if (href.isNotBlank() && current.selectFirst("img") == null) {
                                flushTextSegment()
                                val linkText = current.text()
                                    .replace(' ', ' ')
                                    .replace(Regex("[ \\t]+"), " ")
                                if (linkText.isNotBlank()) {
                                    inlineSegments += PostInlineSegment(text = linkText, linkUrl = href)
                                }
                            } else {
                                current.childNodes().forEach(::walk)
                            }
                        }
                        "div" -> {
                            if (current.hasClass("quote")) {
                                val blockquote = current.selectFirst("blockquote")
                                val quoteText = blockquote
                                    ?.text()
                                    ?.replace(' ', ' ')
                                    ?.replace(Regex("[ \\t]+"), " ")
                                    ?.replace(Regex("\\n{3,}"), "\n\n")
                                    ?.trim()
                                    .orEmpty()
                                if (quoteText.isNotBlank()) {
                                    flushTextBlock()
                                    val headerLink = blockquote?.selectFirst("a[href]")
                                    val headerText = headerLink?.text()?.trim().orEmpty()
                                    val bodyText = blockquote
                                        ?.clone()
                                        ?.apply { selectFirst("a[href]")?.remove() }
                                        ?.text()
                                        ?.replace(' ', ' ')
                                        ?.replace(Regex("[ \\t]+"), " ")
                                        ?.replace(Regex("\\n{3,}"), "\n\n")
                                        ?.trim()
                                        .orEmpty()
                                    blocks += PostContentBlock(
                                        quoteHeader = headerText.ifBlank { null },
                                        quoteText = bodyText.ifBlank { quoteText },
                                        quoteLinkUrl = headerLink?.attr("href")?.let { absoluteUrl(it, current.ownerDocument()) }
                                    )
                                }
                            } else {
                                current.childNodes().forEach(::walk)
                                textBuffer.append('\n')
                            }
                        }
                        "style", "script" -> Unit
                        else -> {
                            current.childNodes().forEach(::walk)
                            if (current.tagName() in setOf("p", "table", "tr")) {
                                textBuffer.append('\n')
                            }
                        }
                    }
                }
            }
        }

        node.childNodes().forEach(::walk)
        flushTextBlock()
        return blocks
    }

    private fun contentText(node: Element): String {
        val clone = node.clone().apply {
            select("img, script, style").remove()
            select("br").append("\\n")
        }
        return clone.text()
            .replace("\\n", "\n")
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun postRemarks(postBox: Element): List<PostRemark> {
        return postBox.safeSelect(rules.postRemarkSelector).mapNotNull { item ->
            val contentNode = item.safeSelectFirst(rules.postRemarkContentSelector) ?: return@mapNotNull null
            val content = contentNode.clone().apply {
                select(rules.postRemarkTimeSelector).remove()
            }.text()
                .replace(' ', ' ')
                .trim()
            PostRemark(
                author = item.safeSelect(rules.postRemarkAuthorSelector)
                    .firstOrNull { it.text().trim().isNotBlank() }
                    ?.text()
                    ?.trim()
                    .orEmpty(),
                authorUid = extractUid(
                    item.safeSelect(rules.postRemarkAuthorSelector)
                        .firstOrNull { it.text().trim().isNotBlank() }
                        ?.attr("href")
                        .orEmpty()
                ),
                authorAvatarUrl = avatarUrl(item.selectFirst(".psta") ?: item),
                time = contentNode.safeSelectFirst(rules.postRemarkTimeSelector)?.text()?.replace("發表於", "")?.trim().orEmpty(),
                content = content
            )
        }
    }

    private fun isInlineEmotionImage(image: Element, src: String): Boolean {
        val normalized = src.lowercase()
        if (
            image.hasClass("smilie") ||
            normalized.contains("smiley") ||
            normalized.contains("smilies") ||
            normalized.contains("/smiley/") ||
            normalized.contains("/smilies/") ||
            normalized.contains("emotion") ||
            normalized.contains("emot")
        ) {
            return true
        }
        val width = image.attr("width").toIntOrNull() ?: 0
        val height = image.attr("height").toIntOrNull() ?: 0
        return width in 1..AppConstants.PARSER_EMOTION_IMAGE_MAX_SIZE || height in 1..AppConstants.PARSER_EMOTION_IMAGE_MAX_SIZE
    }

    private fun threadPreviewImages(row: Element): List<String> {
        return row.safeSelect(rules.threadPreviewImageSelector)
            .mapNotNull { image ->
                val src = image.absUrl("src").ifBlank { image.attr("src") }
                if (src.isBlank()) return@mapNotNull null
                if (isStatusIcon(image, src)) return@mapNotNull null
                src
            }
            .distinct()
            .take(AppConstants.PARSER_THREAD_PREVIEW_MAX_IMAGES)
    }

    private fun threadTitleIconUrls(row: Element): List<String> {
        return row.safeSelect(rules.threadTitleIconSelector)
            .mapNotNull { image ->
                val src = image.absUrl("src").ifBlank { image.attr("src") }
                if (src.isBlank()) return@mapNotNull null
                val normalized = src.lowercase()
                if (!normalized.endsWith("/recommend.png") &&
                    !normalized.endsWith("/hot.jpg")
                ) {
                    return@mapNotNull null
                }
                src
            }
            .distinct()
    }

    private fun isStatusIcon(image: Element, src: String): Boolean {
        val normalized = src.lowercase()
        if (
            normalized.contains("/common/") ||
            normalized.contains("icon") ||
            normalized.contains("hot") ||
            normalized.contains("digest") ||
            normalized.contains("rank_") ||
            normalized.contains("folder")
        ) {
            return true
        }
        val width = image.attr("width").toIntOrNull() ?: 0
        val height = image.attr("height").toIntOrNull() ?: 0
        return width in 1..AppConstants.PARSER_STATUS_ICON_MAX_SIZE || height in 1..AppConstants.PARSER_STATUS_ICON_MAX_SIZE
    }

    private fun extractFavoriteDeleteActionUrl(item: Element, document: Document): String? {
        item.selectFirst("a[href*=op=delete]")?.attr("href")
            ?.takeIf { it.isNotBlank() }
            ?.let { return absoluteUrl(it.replace("&amp;", "&"), document) }
        val onclick = item.select("a[onclick]").mapNotNull { it.attr("onclick").takeIf { text -> text.contains("op=delete") } }.firstOrNull()
            ?: return null
        val quotedUrl = Regex("""['"]([^'"]*op=delete[^'"]*)['"]""")
            .find(onclick)
            ?.groupValues
            ?.getOrNull(1)
            ?.replace("&amp;", "&")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return null
        return absoluteUrl(quotedUrl, document)
    }

    companion object {
        fun extractUid(href: String): String {
            return href.substringAfter("uid=", "").substringBefore('&').trim()
        }

        fun absoluteUrl(pathOrUrl: String, document: Document? = null): String {
            if (pathOrUrl.isBlank()) return ""
            return if (pathOrUrl.startsWith("http")) {
                pathOrUrl
            } else {
                ForumDomainConfig.requireBaseUrl().toHttpUrlOrNull()?.resolve(pathOrUrl)?.toString().orEmpty()
            }
        }

        fun extractFields(form: Element): Map<String, String> {
            val fields = linkedMapOf<String, String>()
            form.select("input[name]").forEach { input ->
                val name = input.attr("name")
                if (name.isBlank()) return@forEach
                if (input.attr("type") == "checkbox" && !input.hasAttr("checked")) return@forEach
                fields[name] = input.attr("value")
            }
            form.select("select[name]").forEach { select ->
                val selected = select.selectFirst("option[selected]") ?: select.selectFirst("option")
                fields[select.attr("name")] = selected?.attr("value").orEmpty()
            }
            form.select("textarea[name]").forEach { textarea ->
                fields.putIfAbsent(textarea.attr("name"), textarea.text())
            }
            return fields
        }
    }
}
