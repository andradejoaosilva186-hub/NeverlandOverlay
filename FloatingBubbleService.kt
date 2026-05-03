package com.neverland.overlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import com.neverland.overlay.ui.theme.NeverlandOverlayTheme

class FloatingBubbleService : Service(), ViewModelStoreOwner, SavedStateRegistryOwner {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingBubbleView: View
    private lateinit var floatingPanelView: View
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private var initialX: Int = 0
    private var initialY: Int = 0
    private var initialTouchX: Float = 0f
    private var initialTouchY: Float = 0f

    private var isPanelShowing = false

    private val _viewModelStore = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val viewModelStore: ViewModelStore
        get() = _viewModelStore

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()

        savedStateRegistryController.performRestore(null)

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        floatingBubbleView = LayoutInflater.from(this).inflate(R.layout.layout_floating_bubble, null)
        floatingPanelView = LayoutInflater.from(this).inflate(R.layout.layout_floating_panel, null)

        val repository = OverlayRepository(applicationContext)
        val viewModelFactory = OverlayViewModel.Factory(application, repository)
        val overlayViewModel = ViewModelProvider(this, viewModelFactory).get(OverlayViewModel::class.java)

        // Set up ComposeView for the panel
        floatingPanelView.findViewById<ComposeView>(R.id.compose_panel_view).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                NeverlandOverlayTheme {
                    FloatingPanelCompose(overlayViewModel)
                }
            }
        }

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
        }

        windowManager.addView(floatingBubbleView, bubbleParams)

        floatingBubbleView.findViewById<ImageView>(R.id.bubble_icon).setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = bubbleParams!!.x
                        initialY = bubbleParams!!.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val deltaX = event.rawX - initialTouchX
                        val deltaY = event.rawY - initialTouchY
                        if (kotlin.math.abs(deltaX) < 10 && kotlin.math.abs(deltaY) < 10) {
                            // Click detected, toggle panel visibility
                            if (isPanelShowing) {
                                windowManager.removeView(floatingPanelView)
                                isPanelShowing = false
                            } else {
                                windowManager.addView(floatingPanelView, panelParams)
                                isPanelShowing = true
                            }
                        }
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        bubbleParams!!.x = initialX + (event.rawX - initialTouchX).toInt()
                        bubbleParams!!.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(floatingBubbleView, bubbleParams)
                        return true
                    }
                }
                return false
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatingBubbleView.isInitialized) {
            windowManager.removeView(floatingBubbleView)
        }
        if (::floatingPanelView.isInitialized && isPanelShowing) {
            windowManager.removeView(floatingPanelView)
        }
        _viewModelStore.clear()
        savedStateRegistryController.performSave(Bundle())
    }
}
