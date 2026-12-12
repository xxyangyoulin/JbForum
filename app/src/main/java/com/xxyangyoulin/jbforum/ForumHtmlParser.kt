package com.xxyangyoulin.jbforum

import com.xxyangyoulin.jbforum.adapter.DiscuzAdapter
import com.xxyangyoulin.jbforum.adapter.ForumAdapter
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

object ForumHtmlParser {
    private lateinit var adapter: ForumAdapter

    fun init(adapter: ForumAdapter) {
        this.adapter = adapter
    }

    fun parseCurrentSession(document: Document): UserSession? = adapter.parseCurrentSession(document)
    fun parseMessageStatus(document: Document): ForumMessageStatus? = adapter.parseMessageStatus(document)
    fun parseOnlineMembersText(document: Document): String = adapter.parseOnlineMembersText(document)
    fun parseNoticeItems(document: Document): List<ForumNoticeItem> = adapter.parseNoticeItems(document)
    fun parseBoards(document: Document): List<Board> = adapter.parseBoards(document)
    fun parseThreadSummaries(document: Document): List<ThreadSummary> = adapter.parseThreadSummaries(document)
    fun parseThreadDetail(threadUrl: String, document: Document): ThreadDetail = adapter.parseThreadDetail(threadUrl, document)
    fun parseUserThreadListPage(document: Document): UserThreadListPage = adapter.parseUserThreadListPage(document)
    fun parseUserFavoriteListPage(document: Document): UserThreadListPage = adapter.parseUserFavoriteListPage(document)
    fun parseUserProfile(uid: String, document: Document): UserProfile = adapter.parseUserProfile(uid, document)
    fun findLoginForm(document: Document): Element? = adapter.findLoginForm(document)
    fun parseComposeForm(document: Document, url: String): ComposeForm = adapter.parseComposeForm(document, url)
    fun parseRemarkForm(document: Document, pid: String, targetLabel: String): RemarkForm = adapter.parseRemarkForm(document, pid, targetLabel)
    fun extractMessage(document: Document): String = adapter.extractMessage(document)

    fun extractUid(href: String): String = DiscuzAdapter.extractUid(href)
    fun absoluteUrl(pathOrUrl: String, document: Document? = null): String = DiscuzAdapter.absoluteUrl(pathOrUrl, document)
    fun extractFields(form: Element): Map<String, String> = DiscuzAdapter.extractFields(form)
}
