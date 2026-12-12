package com.xxyangyoulin.jbforum

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.xxyangyoulin.jbforum.adapter.DiscuzAdapter
import com.xxyangyoulin.jbforum.adapter.SiteProfile

/** 退到后台超过该时长后，回到前台时重新锁定 */
private const val BACKGROUND_LOCK_DELAY_MS = 3 * 60 * 1000L

class JbForumApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLockManager.init(this)
        CookiePersistence.init(this)
        LoginPersistence.init(this)
        MessageStatusPersistence.init(this)
        MessageStatusStore.init()
        ForumDomainConfig.init(this)
        SiteProfile.init(this)
        val site = SiteProfile.active()
        ForumDomainConfig.setDomain(site.domain)
        ForumHtmlParser.init(DiscuzAdapter(site.rulesProvider()))
        ThemeModePersistence.init(this)
        MetaTubeConfig.init(this)
        MetaTubeImageCache.init(this)
        LocalImageFavorites.init(this)
        LocalLinkFavorites.init(this)
        LocalCodeMetadataStore.init(this)
        ThreadBrowseHistory.init(this)
        ThreadImageCache.init(this)
        AppCacheManager.init(this)

        // 应用退到后台超过 3 分钟后，回到前台时重新上锁；3 分钟内切回不锁
        registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            private var startedCount = 0
            private var backgroundAt = 0L

            override fun onActivityStarted(activity: Activity) {
                startedCount++
                // 从后台回到前台
                if (startedCount == 1 && backgroundAt > 0L) {
                    if (System.currentTimeMillis() - backgroundAt >= BACKGROUND_LOCK_DELAY_MS) {
                        AppLockManager.lock()
                    }
                    backgroundAt = 0L
                }
            }

            override fun onActivityStopped(activity: Activity) {
                startedCount--
                if (startedCount <= 0) {
                    startedCount = 0
                    backgroundAt = System.currentTimeMillis()
                }
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
