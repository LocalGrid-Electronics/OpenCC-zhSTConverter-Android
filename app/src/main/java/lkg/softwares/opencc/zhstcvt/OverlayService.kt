package lkg.softwares.opencc.zhstcvt

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var floatingView: ComposeView? = null
    private var panelView: ComposeView? = null
    private var toastView: ComposeView? = null
    private val lifecycleOwner = ServiceLifecycleOwner()
    private val handler = Handler(Looper.getMainLooper())
    private val hideToastRunnable = Runnable { hideToast() }

    private var isEdgeState by mutableStateOf(false)

    companion object {
        const val ACTION_SHOW_TOAST = "ACTION_SHOW_TOAST"
        const val EXTRA_TEXT = "EXTRA_TEXT"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SHOW_TOAST) {
            val text = intent.getStringExtra(EXTRA_TEXT) ?: ""
            showToast(text)
        }
        return START_STICKY
    }

    private fun showToast(text: String) {
        handler.removeCallbacks(hideToastRunnable)
        if (toastView == null) {
            toastView = ComposeView(this).apply {
                setViewTreeLifecycleOwner(lifecycleOwner)
                setViewTreeViewModelStoreOwner(lifecycleOwner)
                setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )
            windowManager.addView(toastView, params)
        }

        toastView?.setContent {
            CustomToastUI(text)
        }

        handler.postDelayed(hideToastRunnable, 2000)
    }

    private fun hideToast() {
        toastView?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        toastView = null
    }

    override fun onCreate() {
        super.onCreate()
        PreferenceHelper.setOverlayRunning(this, true)
        startForeground(1, createNotification())

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        lifecycleOwner.onCreate()
        showFloatingBall()
    }

    private fun showFloatingBall() {
        floatingView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)

            setContent {
                FloatingBallUI(
                    isEdge = isEdgeState,
                    onDrag = { dx, dy ->
                        val params = floatingView?.layoutParams as? WindowManager.LayoutParams
                        params?.let {
                            it.x += dx.toInt()
                            it.y += dy.toInt()
                            windowManager.updateViewLayout(floatingView, it)
                        }
                    },
                    onDragStart = {
                        // ✅ 拖拽開始時，立即恢復常規透明度
                        isEdgeState = false
                    },
                    onDragEnd = {
                        // ✅ 第 4 點：貼左切 40%，貼右切 40%
                        val params = floatingView?.layoutParams as? WindowManager.LayoutParams
                        params?.let {
                            val screenWidthPx = resources.displayMetrics.widthPixels
                            val ballSizePx = (56 * resources.displayMetrics.density).toInt()
                            val hideAmount = (ballSizePx * 0.6).toInt() // 隐藏 60% 的宽度
                            val threshold = ballSizePx / 2f

                            if (it.x < threshold) {
                                // 左侧贴边：X 轴向左偏移 40%
                                it.x = -hideAmount
                                isEdgeState = true
                            } else if (it.x > screenWidthPx - ballSizePx - threshold) {
                                // 右侧贴边：X 轴向右偏移，只留 60% 在屏幕内
                                it.x = screenWidthPx - ballSizePx + hideAmount
                                isEdgeState = true
                            } else {
                                // 防止拖出上下左右边界 (非贴边状态下)
                                if (it.x < 0) it.x = 0
                                if (it.x > screenWidthPx - ballSizePx) it.x = screenWidthPx - ballSizePx
                                isEdgeState = false
                            }
                            windowManager.updateViewLayout(floatingView, it)
                        }
                    },
                    onClick = {
                        if (panelView == null) showPanel() else hidePanel()
                    },
                    onLongPress = {
                        stopSelf()
                    }
                )
            }
        }

        // ✅ 關鍵：加入 FLAG_LAYOUT_NO_LIMITS 允許超出螢幕邊界
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 200; y = 500
        }
        windowManager.addView(floatingView, params)
    }

    private fun showPanel() {
        panelView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)

            setContent {
                OverlayPanelUI(onClose = { hidePanel() })
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            alpha = PreferenceHelper.getPanelAlpha(this@OverlayService)
        }
        windowManager.addView(panelView, params)
    }

    private fun hidePanel() {
        panelView?.let { windowManager.removeView(it) }
        panelView = null
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(hideToastRunnable)
        PreferenceHelper.setOverlayRunning(this, false)
        floatingView?.let { windowManager.removeView(it) }
        hidePanel()
        hideToast()
        lifecycleOwner.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        val channelId = "overlay_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, getString(R.string.overlay_notification_title), NotificationManager.IMPORTANCE_MIN)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        return Notification.Builder(this, channelId)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .build()
    }
}

class ServiceLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    fun onCreate() {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}