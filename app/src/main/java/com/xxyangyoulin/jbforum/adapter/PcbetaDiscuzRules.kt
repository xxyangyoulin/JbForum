package com.xxyangyoulin.jbforum.adapter

object PcbetaDiscuzRules {
    val rules: DiscuzRules = DiscuzRules(
        // parseBoards — pcbeta 用 td.fl_ei(单列) 和 td.fl_g(多列) 作为板块容器
        boardRowSelector = "td.fl_ei, td.fl_g",
        boardTitleSelector = "h2 a, dl dt a",
        boardDescriptionSelector = "p.xg2, dl dd",
        boardLatestThreadSelector = "td.fl_by a.xi2, dl dd a.xi2",

        // parseThreadSummaries — 标准 Discuz 默认主题
        threadRowSelector = "tbody[id^=normalthread_]",
        threadRowIdPrefix = "normalthread_",
        threadTitleLinkSelector = "th a.xst",
        threadAuthorLinkSelector = "td.by cite a",
        threadDateSelector = "td.by em span, td.by em",
        threadViewsSelector = "td.num em",
        threadRepliesSelector = "td.num a.xi2",
        threadLastReplyAuthorSelector = "td.by cite a",
        threadLastReplyTimeSelector = "td.by em a, td.by em span",
        threadNewbieContainerSelector = "",
        threadNewbieKeyword = "",
        threadNewReplySelector = "th a.xi1",
        threadPagesSelector = "th span.tps a",
        threadAuthorAvatarSelector = "",
        threadPreviewImageSelector = "",
        threadTitleIconSelector = "",

        // waterfall layout (pcbeta image boards)
        waterfallThreadRowSelector = "ul#waterfall > li",
        waterfallThreadTitleSelector = "h3 a",
        waterfallThreadImageSelector = "div.c a img",
        waterfallThreadAuthorSelector = "div.auth > a",
        waterfallThreadRepliesSelector = "div.auth cite",

        // mobile fallback — 标准 Discuz 不需要
        mobileThreadRowSelector = "",
        mobileThreadTitleSelector = "",

        // parseThreadDetail — 标准 Discuz
        detailTitleSelector = "#thread_subject",
        detailHeaderSelector = ".pls .pi, .authi",
        detailThreadAuthorSelector = "a.xw1, .authi a",
        detailAuthorAvatarSelector = ".pls .avatar .avtm img, .pls .avatar img, .avt img",
        detailPostBoxSelector = "div[id^=post_]",
        detailPostIdPrefix = "post_",
        detailPostContentSelector = "td.t_f[id^=postmessage_], td.t_f",
        detailPostTimeSelector = ".authi em[id], .authi span.xg1, .pi .authi em, .pi .authi span.xg1",
        detailPostFloorSelector = ".pi strong a, .pi strong",
        detailPublishedAtSelector = "",
        detailRepliesSelector = "",
        detailRepliesPrefix = "",
        detailViewsSelector = "",
        detailViewsPrefix = "",
        detailReplyFormSelector = "#fastpostform",
        detailPaginationNextSelector = ".pgs .pg a.nxt, .pgt .pg a.nxt, .pg a.nxt, .pgt a.nxt",
        detailPaginationCurrentSelector = ".pg strong, .pgt strong",
        detailPaginationLinksSelector = ".pg a, .pgt a",
        detailFavoriteCountSelector = "#favoritenumber",
        detailFavoriteActionSelector = "#k_favorite",
        detailAuthorFallbackContainerSelector = ".nthread_postbox, .nthread_firstpost, .nthread_other",

        // parseCurrentSession
        sessionNameLinkSelector = "#um .usernav a[href*=home.php], .member-name a, #um a[href*=home.php?mod=space]",
        sessionGuestName = "登录",

        // parseMessageStatus
        messageAvatarSelector = "#um .avt img, #hd .avt img, .header-avatar img, a[href*=home.php?mod=space][href*=uid=] img",
        messageNoticeUrlSelector = "#nte_menu, #myprompt_menu a[href*=do=notice]",
        messageUrlSelector = "#msg_menu, #pm_ntc",
        messageUnreadCountSelector = "#nte_menu i",
        messageUnreadSpanSelector = "#myprompt_menu span.rq",
        messageNewIndicatorSelector = "#pm_ntc.new, #myprompt.new",

        // parseOnlineMembersText
        onlineTitleSelector = "#online h3 > strong, .bm_h h3 > strong, #online h2 > strong",
        onlineStatsSelector = "#online h3 > span, .bm_h h3 > span, #online h2 > span",
        onlineCountPattern = """[總总]計?\s*(\d+)\s*人在[線线]""",
        onlineTitleNormalizationMap = mapOf("在线会员" to "在线会员", "在線會員" to "在线会员"),

        // parseNoticeItems
        noticeRowSelector = ".nts dl[notice]",
        noticeBodySelector = ".ntc_body",
        noticeTimeSelector = "dt .xg1",
        noticeAvatarSelector = ".avt img",

        // parseUserProfile
        profileUsernameSelector = "#uhd .mt, .u_profile .mbn",
        profileUsernameFallbackSelector = "#uhd .mt",
        profileUidSelector = ".xw0",
        profileAvatarSelector = "#uhd .avt img, .u_profile .avatar img",
        profileUserGroupSelector = "li:has(em:matchesOwn((用戶組|用户组))) span.xi2 a, li:has(em:matchesOwn((用戶組|用户组))) span.xi2",
        profileStatsSelector = "ul.cl.bbda.pb m li, ul.cl.bbda.pbm.mbm li, ul.cl.bbda li a",
        profileBasicsSelector = "ul.pf_l.cl li",
        profileActivitySelector = "#pbbs li",
        profileCreditsSelector = "#psts li",

        // parseUserThreadListPage
        userThreadRowSelector = ".tl table tr",
        userThreadTitleSelector = "th a[href*=goto=findpost][href*=ptid=], th a[href*=forum.php?mod=viewthread][href*=tid=]:not(.xi2)",
        userThreadBoardSelector = "td a[href*=forumdisplay]",
        userThreadTimeSelector = "td.by em span[title], td.by em",

        // parseUserFavoriteListPage
        favoriteRowSelector = "#favorite_ul li[id^=fav_]",
        favoriteTitleLinkSelector = "a[href*=forum.php?mod=viewthread][href*=tid=]",
        favoriteTimeSelector = ".xg1 span[title], .xg1",

        // forms
        loginFormSelector = "form[id^=loginform_]",
        composeFormSelector = "#postform",
        composeTypeOptionSelector = "#typeid option",

        // extractMessage
        errorMessageSelector = "#returnmessage, [id^=returnmessage_], #messagetext p",

        // post content helpers
        postAuthorSelector = ".pls .avatar-name a,.pls .authi a.xw1,.pls .pi .authi a.xw1,.authi a.xw1,a.au",
        postAvatarSelector = ".avatar img,.avatar a img,.post_avatar img,.psta img,.postauthor img,.authi img,.post_infolist_other img[src*='avatar'],img[src*='uc_server/avatar.php'],img[src*='avatar.php']",
        postRemarkSelector = "div[id^=comment_].cm .pstl",
        postRemarkContentSelector = ".psti",
        postRemarkAuthorSelector = ".psta a",
        postRemarkTimeSelector = ".xg1",
        detailAuthorAvatarFallbackSelector = "td.pls .avatar .avtm img, td.pls .avatar img, .pls.favatar .avatar .avtm img",

        // pagination
        paginationNextSelector = ".pg a.nxt, .pgs .pg a.nxt"
    )
}
