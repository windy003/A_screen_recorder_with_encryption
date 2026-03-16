package com.example.screenrecorder

import android.content.Context
import android.provider.Settings
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object LicenseManager {

    private const val PREF_NAME = "license_prefs"
    private const val KEY_ACTIVATED = "activated"
    private const val KEY_SAVED_CODE = "saved_code"

    // 密钥分两段存储，稍微增加逆向难度。部署前请修改为你自己的密钥。
    private val SECRET_KEY: ByteArray
        get() {
            val p1 = "MyApp$3cr3tK3y!A"   // ← 修改这里
            val p2 = "B2024ScreenRec@Z"   // ← 修改这里
            return (p1 + p2).toByteArray(Charsets.UTF_8)
        }

    /** 获取设备 Android ID */
    fun getAndroidId(context: Context): String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "unknown"

    /**
     * 根据 androidId 生成激活码（格式：XXXX-XXXX-XXXX-XXXX，16 位大写十六进制）
     * 开发者用此方法 + Python 脚本生成激活码发给用户
     */
    fun generateCode(androidId: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET_KEY, "HmacSHA256"))
        val hash = mac.doFinal(androidId.toByteArray(Charsets.UTF_8))
        val hex = hash.take(8).joinToString("") { "%02X".format(it) }
        return "${hex.substring(0, 4)}-${hex.substring(4, 8)}" +
               "-${hex.substring(8, 12)}-${hex.substring(12, 16)}"
    }

    /** 验证用户输入的激活码是否与本机 Android ID 匹配 */
    fun verify(context: Context, inputCode: String): Boolean {
        val androidId = getAndroidId(context)
        val expected = generateCode(androidId).replace("-", "")
        val input = inputCode.trim().uppercase().replace("-", "")
        return input == expected
    }

    /** 检查是否已激活（读取本地记录并重新验证） */
    fun isActivated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ACTIVATED, false)) return false
        val savedCode = prefs.getString(KEY_SAVED_CODE, "") ?: ""
        return verify(context, savedCode)
    }

    /** 保存激活记录 */
    fun saveActivation(context: Context, code: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ACTIVATED, true)
            .putString(KEY_SAVED_CODE, code.trim().uppercase())
            .apply()
    }
}
