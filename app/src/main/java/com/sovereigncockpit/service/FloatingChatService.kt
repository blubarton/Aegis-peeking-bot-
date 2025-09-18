// File: app/src/main/java/com/sovereigncockpit/service/FloatingChatService.kt
package com.sovereigncockpit.service

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.sovereigncockpit.R
import com.sovereigncockpit.ui.theme.SovereignCockpitTheme
import com.sovereigncockpit.util.EventBus
import com.sovereigncockpit.util.Constants
import com.sovereigncockpit.viewmodel.CockpitViewModel
import com.sovereigncockpit.ui.floating.FloatingChatBubble
import com.sovereigncockpit.ui.floating.FloatingChatWindow
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FloatingChatService : LifecycleService() {

    @Inject
    lateinit var cockpitViewModel: CockpitViewModel

    @Inject
    lateinit var eventBus: EventBus

    private var windowManager: WindowManager? = null
    private var floatingBubbleView: View? = null
    private var floatingChatWindowView: View? = null

    private var bubbleParams: WindowManager.LayoutParams? = null
    private var windowParams: WindowManager.LayoutParams? = null

    private var isChatWindowVisible = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        setupFloatingBubble()
        observeEvents()
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            eventBus.events.collectLatest { event ->
                when (event.tag) {
                    Constants.EVENT_BUS_TAG_AI_RESPONSE -> {
                        // AI responded, if chat window is not open, flash bubble or update
                        if (!isChatWindowVisible) {
                            // Potentially animate bubble or change its color
                            // For now, just log or trigger a minor visual cue (TBD)
                            println("FloatingChatService: AI responded, chat window not visible. Consider flashing bubble.")
                        }
                    }
                }
            }
        }
    }

    @SuppressLint("InflateParams", "ClickableViewAccessibility")
    private fun setupFloatingBubble() {
        floatingBubbleView = LayoutInflater.from(this).inflate(R.layout.floating_chat_bubble_layout, null)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        (floatingBubbleView as ComposeView).setContent {
            SovereignCockpitTheme {
                FloatingChatBubble(
                    onClick = { toggleChatWindowVisibility() }
                )
            }
        }

        windowManager?.addView(floatingBubbleView, bubbleParams)

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        floatingBubbleView?.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = bubbleParams?.x ?: 0
                    initialY = bubbleParams?.y ?: 0
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    return@setOnTouchListener true
                }
                MotionEvent.ACTION_UP -> {
                    val finalX = event.rawX
                    val finalY = event.rawY
                    // Check if it's a click or a drag
                    if (kotlin.math.abs(finalX - initialTouchX) < 10 && kotlin.math.abs(finalY - initialTouchY) < 10) {
                        view.performClick()
                    }
                    return@setOnTouchListener true
                }
                MotionEvent.ACTION_MOVE -> {
                    bubbleParams?.x = initialX + (event.rawX - initialTouchX).toInt()
                    bubbleParams?.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager?.updateViewLayout(view, bubbleParams)
                    return@setOnTouchListener true
                }
                else -> return@setOnTouchListener false
            }
        }
    }

    @SuppressLint("InflateParams")
    private fun setupFloatingChatWindow() {
        if (floatingChatWindowView == null) {
            floatingChatWindowView = LayoutInflater.from(this).inflate(R.layout.floating_chat_window_layout, null)
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }

            windowParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT, // Can adjust to MATCH_PARENT if full screen chat is desired
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                x = 0
                y = 0 // Position at the top
                height = (resources.displayMetrics.heightPixels * 0.7f).toInt() // Takes 70% of screen height
            }

            (floatingChatWindowView as ComposeView).setContent {
                SovereignCockpitTheme {
                    val chatHistory = cockpitViewModel.chatHistory.collectAsState(initial = emptyList())
                    val currentInput = cockpitViewModel.currentInput.collectAsState()
                    val aiResponding = cockpitViewModel.aiResponding.collectAsState()

                    FloatingChatWindow(
                        chatHistory = chatHistory.value,
                        currentInput = currentInput.value,
                        aiResponding = aiResponding.value,
                        onInputChanged = { cockpitViewModel.updateCurrentInput(it) },
                        onSendMessage = {
                            cockpitViewModel.processUserTextInput(it)
                            cockpitViewModel.updateCurrentInput("") // Clear after sending
                        },
                        onClose = { toggleChatWindowVisibility() },
                        onExpandToMainApp = {
                            // TODO: Implement logic to open MainActivity and navigate to CockpitScreen
                            // For now, just close the floating window
                            toggleChatWindowVisibility()
                            startActivity(
                                Intent(this@FloatingChatService, com.sovereigncockpit.MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    private fun toggleChatWindowVisibility() {
        if (isChatWindowVisible) {
            windowManager?.removeView(floatingChatWindowView)
            isChatWindowVisible = false
            floatingBubbleView?.visibility = View.VISIBLE // Show bubble again
        } else {
            setupFloatingChatWindow() // Ensure window is set up
            windowManager?.addView(floatingChatWindowView, windowParams)
            isChatWindowVisible = true
            floatingBubbleView?.visibility = View.GONE // Hide bubble when window is open
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null // Not a bound service
    }

    override fun onDestroy() {
        super.onDestroy()
        if (floatingBubbleView != null) {
            windowManager?.removeView(floatingBubbleView)
        }
        if (floatingChatWindowView != null && isChatWindowVisible) {
            windowManager?.removeView(floatingChatWindowView)
        }
    }
}
