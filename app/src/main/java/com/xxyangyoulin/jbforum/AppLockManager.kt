package com.xxyangyoulin.jbforum

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.security.MessageDigest

/**
 * 应用锁管理：密码持久化、遮罩页面开关、运行时锁定状态
 */
object AppLockManager {
    private const val KEY_PASSWORD_HASH = "app_lock_password_hash"
    private const val KEY_MASK_ENABLED = "app_lock_mask_enabled"
    private const val KEY_PROMPT_SHOWN = "app_lock_prompt_shown"
    private const val HASH_SALT = "jbforum-app-lock-v1"

    @Volatile
    private var appContext: Context? = null

    /** 是否启用了应用锁（设置了密码即启用） */
    var enabled by mutableStateOf(false)
        private set

    /** 锁屏是否展示伪装遮罩页面（百度搜索样式） */
    var maskEnabled by mutableStateOf(true)
        private set

    /** 首次进入的设置提示是否已经展示过 */
    var promptShown by mutableStateOf(false)
        private set

    /** 当前是否处于锁定状态 */
    var locked by mutableStateOf(false)
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
        val prefs = appContext!!.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
        maskEnabled = prefs.getBoolean(KEY_MASK_ENABLED, true)
        promptShown = prefs.getBoolean(KEY_PROMPT_SHOWN, false)
        enabled = !prefs.getString(KEY_PASSWORD_HASH, null).isNullOrBlank()
        // 冷启动时若启用了应用锁，则默认锁定
        locked = enabled
    }

    fun verify(password: String): Boolean {
        if (password.isBlank() || !enabled) return false
        val stored = appContext
            ?.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            ?.getString(KEY_PASSWORD_HASH, null)
        return !stored.isNullOrBlank() && hash(password) == stored
    }

    /** 设置密码并启用应用锁（当前会话不立即锁定） */
    fun setPassword(password: String) {
        val context = appContext ?: return
        context.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PASSWORD_HASH, hash(password))
            .apply()
        enabled = true
    }

    /** 关闭应用锁并清除密码 */
    fun disable() {
        val context = appContext ?: return
        context.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PASSWORD_HASH)
            .apply()
        enabled = false
        locked = false
    }

    fun updateMaskEnabled(value: Boolean) {
        maskEnabled = value
        val context = appContext ?: return
        context.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_MASK_ENABLED, value)
            .apply()
    }

    fun markPromptShown() {
        promptShown = true
        val context = appContext ?: return
        context.getSharedPreferences(AppConstants.PREFS_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PROMPT_SHOWN, true)
            .apply()
    }

    fun unlock() {
        locked = false
    }

    /** 应用回到后台时调用，若启用了应用锁则重新锁定 */
    fun lock() {
        if (enabled) {
            locked = true
        }
    }

    private fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((HASH_SALT + password).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
