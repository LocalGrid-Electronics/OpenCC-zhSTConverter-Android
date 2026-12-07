package lkg.softwares.opencc.zhstcvt

import android.content.Context
import com.generalk1ng.sokkuri.Sokkuri
import com.generalk1ng.sokkuri.SokkuriConfig

object OpenCCConverter {

    enum class ConversionScheme(val config: SokkuriConfig, val labelResId: Int) {
        S2T(SokkuriConfig.S2T, R.string.scheme_s2t),
        S2TW(SokkuriConfig.S2TW, R.string.scheme_s2tw),
        S2Hk(SokkuriConfig.S2HK, R.string.scheme_s2hk),
        T2S(SokkuriConfig.T2S, R.string.scheme_t2s)
    }

    fun convert(text: String, scheme: ConversionScheme): String {
        val converter = Sokkuri.create(scheme.config)
        return converter.convert(text)
    }

    /**
     * 自動檢測並轉換（供全局和主界面使用）
     * @param forceScheme 如果傳入，則強制使用該方案；否則自動判斷簡繁
     */
    fun autoDetectAndConvert(
        text: String,
        context: Context,
        forceScheme: ConversionScheme? = null
    ): Pair<String, ConversionScheme> {
        if (text.isBlank()) return Pair("", ConversionScheme.S2T)

        // 嘗試繁轉簡，如果不一樣，說明是繁體
        val convertedToSimple = convert(text, ConversionScheme.T2S)
        val isTraditional = convertedToSimple != text

        val scheme = forceScheme ?: if (isTraditional) {
            ConversionScheme.T2S
        } else {
            PreferenceHelper.loadScheme(context) // 讀取全局設定
        }

        return Pair(convert(text, scheme), scheme)
    }
}

// ... 保留原本的 OpenCCConverter 對象 ...

object PreferenceHelper {
    private const val PREFS_NAME = "opencc_prefs"
    private const val KEY_SCHEME = "selected_scheme"
    private const val KEY_BALL_NORMAL_ALPHA = "ball_normal_alpha"
    private const val KEY_BALL_EDGE_ALPHA = "ball_edge_alpha"
    private const val KEY_PANEL_ALPHA = "panel_alpha"
    private const val KEY_SHOW_TOAST = "show_toast"
    private const val KEY_CUSTOM_TOAST = "use_custom_toast"
    private const val KEY_LANGUAGE = "app_language"
    private const val KEY_OVERLAY_RUNNING = "overlay_running" // ✅ 新增，用於同步 QSTile

    private fun getPrefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveScheme(context: Context, scheme: OpenCCConverter.ConversionScheme) {
        getPrefs(context).edit().putString(KEY_SCHEME, scheme.name).apply()
    }

    fun loadScheme(context: Context): OpenCCConverter.ConversionScheme {
        val schemeName = getPrefs(context).getString(KEY_SCHEME, OpenCCConverter.ConversionScheme.S2T.name)
        return try {
            OpenCCConverter.ConversionScheme.valueOf(schemeName!!)
        } catch (e: Exception) {
            OpenCCConverter.ConversionScheme.S2T
        }
    }

    fun getBallNormalAlpha(context: Context) = getPrefs(context).getFloat(KEY_BALL_NORMAL_ALPHA, 1.0f)
    fun setBallNormalAlpha(context: Context, alpha: Float) = getPrefs(context).edit().putFloat(KEY_BALL_NORMAL_ALPHA, alpha).apply()

    fun getBallEdgeAlpha(context: Context) = getPrefs(context).getFloat(KEY_BALL_EDGE_ALPHA, 0.5f)
    fun setBallEdgeAlpha(context: Context, alpha: Float) = getPrefs(context).edit().putFloat(KEY_BALL_EDGE_ALPHA, alpha).apply()

    fun getPanelAlpha(context: Context) = getPrefs(context).getFloat(KEY_PANEL_ALPHA, 1.0f)
    fun setPanelAlpha(context: Context, alpha: Float) = getPrefs(context).edit().putFloat(KEY_PANEL_ALPHA, alpha).apply()

    fun isShowToast(context: Context) = getPrefs(context).getBoolean(KEY_SHOW_TOAST, true)
    fun setShowToast(context: Context, enabled: Boolean) = getPrefs(context).edit().putBoolean(KEY_SHOW_TOAST, enabled).apply()

    fun isUseCustomToast(context: Context) = getPrefs(context).getBoolean(KEY_CUSTOM_TOAST, false)
    fun setUseCustomToast(context: Context, enabled: Boolean) = getPrefs(context).edit().putBoolean(KEY_CUSTOM_TOAST, enabled).apply()

    fun getLanguage(context: Context) = getPrefs(context).getString(KEY_LANGUAGE, "auto") ?: "auto"
    fun setLanguage(context: Context, lang: String) = getPrefs(context).edit().putString(KEY_LANGUAGE, lang).apply()

    // ✅ QSTile 狀態同步
    fun setOverlayRunning(context: Context, running: Boolean) = getPrefs(context).edit().putBoolean(KEY_OVERLAY_RUNNING, running).apply()
    fun isOverlayRunning(context: Context) = getPrefs(context).getBoolean(KEY_OVERLAY_RUNNING, false)
}