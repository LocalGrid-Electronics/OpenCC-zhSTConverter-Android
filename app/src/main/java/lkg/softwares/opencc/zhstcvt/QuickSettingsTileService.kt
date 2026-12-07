package lkg.softwares.opencc.zhstcvt

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class QuickSettingsTileService : TileService() {

    // ✅ 每次打開下拉通知欄時，讀取真實狀態
    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        val isRunning = PreferenceHelper.isOverlayRunning(this)

        tile.state = if (isRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        val tile = qsTile ?: return
        val serviceIntent = Intent(this, OverlayService::class.java)

        if (!PreferenceHelper.isOverlayRunning(this)) {
            if (!android.provider.Settings.canDrawOverlays(this)) {
                val appIntent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivityAndCollapse(appIntent)
                return
            }

            // 開啟
            tile.state = Tile.STATE_ACTIVE
            tile.updateTile()
            PreferenceHelper.setOverlayRunning(this, true) // 樂觀更新，防止閃爍

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } else {
            // 關閉
            tile.state = Tile.STATE_INACTIVE
            tile.updateTile()
            stopService(serviceIntent)
        }
    }
}