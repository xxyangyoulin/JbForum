package com.xxyangyoulin.jbforum.adapter

import com.xxyangyoulin.jbforum.*
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

interface ForumAdapter {
    fun parseCurrentSession(document: Document): UserSession?
    fun parseMessageStatus(document: Document): ForumMessageStatus?
    fun parseOnlineMembersText(document: Document): String
    fun parseNoticeItems(document: Document): List<ForumNoticeItem>
    fun parseBoards(document: Document): List<Board>
    fun parseThreadSummaries(document: Document): List<ThreadSummary>
    fun parseThreadDetail(threadUrl: String, document: Document): ThreadDetail
    fun parseUserThreadListPage(document: Document): UserThreadListPage
    fun parseUserFavoriteListPage(document: Document): UserThreadListPage
    fun parseUserProfile(uid: String, document: Document): UserProfile
    fun findLoginForm(document: Document): Element?
    fun parseComposeForm(document: Document, url: String): ComposeForm
    fun parseRemarkForm(document: Document, pid: String, targetLabel: String): RemarkForm
    fun extractMessage(document: Document): String
}
