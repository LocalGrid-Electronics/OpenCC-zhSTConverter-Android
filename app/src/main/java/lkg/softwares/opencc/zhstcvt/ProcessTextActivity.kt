package lkg.softwares.opencc.zhstcvt

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import lkg.softwares.opencc.zhstcvt.OpenCCConverter.ConversionScheme

class ProcessTextActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 獲取選中的文字，並清理可能帶來的首尾空白或換行符 (解決多字問題)
        val rawText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()?.trim()
        if (rawText.isNullOrBlank()) {
            finish()
            return
        }

        // 1. 精準識別簡繁：嘗試將其「繁轉簡」
        // 如果轉換後的結果和原文一樣，說明它是簡體（或無差異）；如果不一樣，說明它含有繁體。
        val convertedToSimple = OpenCCConverter.convert(rawText, ConversionScheme.T2S)
        val isTraditional = convertedToSimple != rawText

        // 2. 決定使用哪個方案
        val scheme = if (isTraditional) {
            // 如果原文是繁體，執行繁轉簡
            ConversionScheme.T2S
        } else {
            // 如果原文是簡體，讀取全局設定執行簡轉繁
            PreferenceHelper.loadScheme(this)
        }

        // 3. 執行最終轉換
        val convertedText = OpenCCConverter.convert(rawText, scheme)

        // 4. 處理替換與複製
        // Android 的標準做法：返回 Intent 讓系統/原應用自動替換選中的文字
        val resultIntent = Intent().apply {
            putExtra(Intent.EXTRA_PROCESS_TEXT, convertedText)
        }
        setResult(RESULT_OK, resultIntent)

        // 5. 為防止某些應用（如 Chrome 某些版本）不支持自動替換，我們同時寫入剪貼板
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Converted Text", convertedText))

        // (可選) 如果不想每次都彈出 Toast 提示，可以註釋掉下面這行
        showToast(this, getString(R.string.toast_copied))

        finish()
    }
}