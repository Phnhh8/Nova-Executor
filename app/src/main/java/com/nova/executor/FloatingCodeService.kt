
package com.nova.executor

import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingCodeService : Service() {

    private lateinit var windowManager: WindowManager
    private var floatingView: LinearLayout? = null

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showEditor()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        if (floatingView == null) showEditor()
        return START_NOT_STICKY
    }

    private fun showEditor() {
        if (floatingView != null) return

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
            background = rounded(Color.rgb(18, 20, 32), 16)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "NOVA  •  CODE EDITOR"
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val close = Button(this).apply {
            text = "X"
            textSize = 12f
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(90, 45, 65), 8)
            setOnClickListener {
                stopSelf()
            }
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )
        header.addView(
            close,
            LinearLayout.LayoutParams(dp(44), dp(38))
        )

        val editor = EditText(this).apply {
            hint = "-- Enter Lua script here"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.rgb(205, 210, 255))
            textSize = 13f
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(10), dp(10), dp(10), dp(10))
            minLines = 8
            maxLines = 14
            isSingleLine = false
            background = rounded(Color.rgb(8, 10, 18), 10)
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val copy = Button(this).apply {
            text = "COPY"
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(105, 75, 210), 9)
            setOnClickListener {
                val clipboard =
                    getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

                clipboard.setPrimaryClip(
                    ClipData.newPlainText(
                        "NOVA Lua Script",
                        editor.text.toString()
                    )
                )

                Toast.makeText(
                    this@FloatingCodeService,
                    "Script copied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val clear = Button(this).apply {
            text = "CLEAR"
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(55, 58, 75), 9)
            setOnClickListener {
                editor.text.clear()
            }
        }

        buttons.addView(
            copy,
            LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginEnd = dp(6)
            }
        )

        buttons.addView(
            clear,
            LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginStart = dp(6)
            }
        )

        panel.addView(header)
        panel.addView(
            editor,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(230)
            ).apply {
                topMargin = dp(8)
                bottomMargin = dp(10)
            }
        )
        panel.addView(buttons)

        val params = LayoutParams(
            dp(340),
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                LayoutParams.TYPE_PHONE,
            LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(90)
            softInputMode =
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        try {
            windowManager.addView(panel, params)
            floatingView = panel
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not display NOVA editor",
                Toast.LENGTH_LONG
            ).show()
            stopSelf()
        }
    }

    override fun onDestroy() {
        floatingView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        floatingView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
