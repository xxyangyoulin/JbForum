package com.xxyangyoulin.jbforum.adapter

import android.content.Context
import android.content.SharedPreferences

enum class SiteProfile(
    val label: String,
    val domain: String,
    val basePath: String,
    val rulesProvider: () -> DiscuzRules
) {
    JAVBUS("JbForum", "www.javbus.com", "/forum/", { JavBusDiscuzRules.rules }),
    PCBETA("远景论坛", "bbs.pcbeta.com", "/", { PcbetaDiscuzRules.rules });

    companion object {
        private const val PREFS_NAME = "forum_site_prefs"
        private const val KEY_SITE = "active_site"

        private lateinit var prefs: SharedPreferences

        fun init(context: Context) {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        fun active(): SiteProfile {
            val name = prefs.getString(KEY_SITE, SiteProfile.JAVBUS.name) ?: SiteProfile.JAVBUS.name
            return runCatching { valueOf(name) }.getOrDefault(SiteProfile.JAVBUS)
        }

        fun switch(profile: SiteProfile) {
            prefs.edit().putString(KEY_SITE, profile.name).apply()
        }
    }
}
