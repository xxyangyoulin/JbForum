package com.xxyangyoulin.jbforum.adapter

data class DiscuzRules(
    // parseBoards
    val boardRowSelector: String = "table.fl_tb tr",
    val boardTitleSelector: String = "td h2 a",
    val boardDescriptionSelector: String = "td p.xg2",
    val boardLatestThreadSelector: String = "td.fl_by .forumlist a",

    // parseThreadSummaries (desktop)
    val threadRowSelector: String = "tbody[id^=normalthread_]",
    val threadRowIdPrefix: String = "normalthread_",
    val threadTitleLinkSelector: String = "div.post_infolist_tit a.s[href*=viewthread], div.post_infolist_tit a[href*=viewthread]",
    val threadAuthorLinkSelector: String = "div.post_infolist_other a.xi2, div.post_infolist_other a[href*=space]",
    val threadDateSelector: String = "div.post_infolist_other .dateline span[title], div.post_infolist_other .dateline span, div.post_infolist_other .dateline",
    val threadViewsSelector: String = "div.post_infolist_other .nums .views",
    val threadRepliesSelector: String = "div.post_infolist_other .nums .reply",
    val threadLastReplyAuthorSelector: String = "div.post_infolist_other span.time.y a[href*=space]",
    val threadLastReplyTimeSelector: String = "div.post_infolist_other span.time.y span[title], div.post_infolist_other span.time.y > span:last-child span, div.post_infolist_other span.time.y > span:last-child",
    val threadNewbieContainerSelector: String = "div.post_infolist_tit img[alt]",
    val threadNewbieKeyword: String = "新人帖",
    val threadNewReplySelector: String = "div.post_infolist_tit a.xi1",
    val threadPagesSelector: String = "div.post_infolist_tit .tps a",
    val threadAuthorAvatarSelector: String = ".post_avatar img",
    val threadPreviewImageSelector: String = "div.post_infolist_tit a[href*=viewthread] img[src]",
    val threadTitleIconSelector: String = "div.post_infolist_tit img[src]",

    // parseThreadSummaries (waterfall fallback)
    val waterfallThreadRowSelector: String = "",
    val waterfallThreadTitleSelector: String = "h3 a",
    val waterfallThreadImageSelector: String = "div.c a img",
    val waterfallThreadAuthorSelector: String = "div.auth > a",
    val waterfallThreadRepliesSelector: String = "div.auth cite",

    // parseThreadSummaries (mobile fallback)
    val mobileThreadRowSelector: String = "li.pbw",
    val mobileThreadTitleSelector: String = "h3 a[href*=viewthread][href*=tid=]",

    // parseThreadDetail
    val detailTitleSelector: String = "#thread_subject",
    val detailHeaderSelector: String = ".nthread_other .authi",
    val detailThreadAuthorSelector: String = "a.au",
    val detailAuthorAvatarSelector: String = ".viewthread_authorinfo .avatar .avtm img, .viewthread_authorinfo .avatar img",
    val detailPostBoxSelector: String = "div[id^=post_]",
    val detailPostIdPrefix: String = "post_",
    val detailPostContentSelector: String = "td.t_f[id^=postmessage_], td.t_f",
    val detailPostTimeSelector: String = ".authi em[id], .authi span.xg1, .pi .authi em, .pi .authi span.xg1",
    val detailPostFloorSelector: String = ".pi strong a, .pi strong",
    val detailPublishedAtSelector: String = "span.mr10",
    val detailRepliesSelector: String = "span.y",
    val detailRepliesPrefix: String = "回復:",
    val detailViewsSelector: String = "span.mr10.y",
    val detailViewsPrefix: String = "瀏覽:",
    val detailReplyFormSelector: String = "#fastpostform",
    val detailPaginationNextSelector: String = ".pgs .pg a.nxt, .pgt .pg a.nxt, .pg a.nxt, .pgt a.nxt",
    val detailPaginationCurrentSelector: String = ".pg strong, .pgt strong",
    val detailPaginationLinksSelector: String = ".pg a, .pgt a",
    val detailFavoriteCountSelector: String = "#favoritenumber",
    val detailFavoriteActionSelector: String = "#k_favorite",
    val detailAuthorFallbackContainerSelector: String = ".nthread_postbox, .nthread_firstpost, .nthread_other",

    // parseCurrentSession
    val sessionNameLinkSelector: String = ".member-name a",
    val sessionGuestName: String = "帳號",

    // parseMessageStatus
    val messageAvatarSelector: String = "#um .avt img, #hd .avt img, .header-avatar img, a[href*=home.php?mod=space][href*=uid=] img",
    val messageNoticeUrlSelector: String = "#nte_menu, #myprompt_menu a[href*=do=notice]",
    val messageUrlSelector: String = "#msg_menu, #pm_ntc",
    val messageUnreadCountSelector: String = "#nte_menu i",
    val messageUnreadSpanSelector: String = "#myprompt_menu span.rq",
    val messageNewIndicatorSelector: String = "#pm_ntc.new, #myprompt.new",

    // parseOnlineMembersText
    val onlineTitleSelector: String = "#online h3 > strong",
    val onlineStatsSelector: String = "#online h3 > span",
    val onlineCountPattern: String = """[總总]計\s*(\d+)\s*人在[線线]""",
    val onlineTitleNormalizationMap: Map<String, String> = mapOf("在线会员" to "在線會員"),

    // parseNoticeItems
    val noticeRowSelector: String = ".nts dl[notice]",
    val noticeBodySelector: String = ".ntc_body",
    val noticeTimeSelector: String = "dt .xg1",
    val noticeAvatarSelector: String = ".avt img",

    // parseUserProfile
    val profileUsernameSelector: String = "#uhd .mt, .u_profile .mbn",
    val profileUsernameFallbackSelector: String = "#uhd .mt",
    val profileUidSelector: String = ".xw0",
    val profileAvatarSelector: String = "#uhd .avt img, .u_profile .avatar img",
    val profileUserGroupSelector: String = "li:has(em:matchesOwn((用戶組|用户组))) span.xi2 a, li:has(em:matchesOwn((用戶組|用户组))) span.xi2",
    val profileStatsSelector: String = "ul.cl.bbda.pb m li, ul.cl.bbda.pbm.mbm li, ul.cl.bbda li a",
    val profileBasicsSelector: String = "ul.pf_l.cl li",
    val profileActivitySelector: String = "#pbbs li",
    val profileCreditsSelector: String = "#psts li",

    // parseUserThreadListPage
    val userThreadRowSelector: String = ".tl table tr",
    val userThreadTitleSelector: String = "th a[href*=goto=findpost][href*=ptid=], th a[href*=forum.php?mod=viewthread][href*=tid=]:not(.xi2)",
    val userThreadBoardSelector: String = "td a[href*=forumdisplay]",
    val userThreadTimeSelector: String = "td.by em span[title], td.by em",

    // parseUserFavoriteListPage
    val favoriteRowSelector: String = "#favorite_ul li[id^=fav_]",
    val favoriteTitleLinkSelector: String = "a[href*=forum.php?mod=viewthread][href*=tid=]",
    val favoriteTimeSelector: String = ".xg1 span[title], .xg1",

    // findLoginForm
    val loginFormSelector: String = "form[id^=loginform_]",

    // parseComposeForm
    val composeFormSelector: String = "#postform",
    val composeTypeOptionSelector: String = "#typeid option",

    // extractMessage
    val errorMessageSelector: String = "#returnmessage, [id^=returnmessage_], #messagetext p",

    // post content helpers
    val postAuthorSelector: String = ".pls .avatar-name a,.pls .authi a.xw1,.pls .pi .authi a.xw1,.authi a.xw1,a.au",
    val postAvatarSelector: String = ".avatar img,.avatar a img,.post_avatar img,.psta img,.postauthor img,.authi img,.post_infolist_other img[src*='avatar'],img[src*='uc_server/avatar.php'],img[src*='avatar.php']",
    val postRemarkSelector: String = "div[id^=comment_].cm .pstl",
    val postRemarkContentSelector: String = ".psti",
    val postRemarkAuthorSelector: String = ".psta a",
    val postRemarkTimeSelector: String = ".xg1",
    val detailAuthorAvatarFallbackSelector: String = "td.pls .avatar .avtm img, td.pls .avatar img, .pls.favatar .avatar .avtm img",

    // pagination (generic)
    val paginationNextSelector: String = ".pg a.nxt, .pgs .pg a.nxt"
)
