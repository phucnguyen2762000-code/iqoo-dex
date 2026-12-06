package com.iqoo.desktopmode

import android.app.ActivityOptions
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DesktopLauncherActivity : AppCompatActivity() {

    private var targetDisplayId: Int = 0
    private lateinit var startMenuContainer: LinearLayout
    private lateinit var appGridView: GridView
    private lateinit var tvClock: TextView
    private val clockHandler = Handler(Looper.getMainLooper())

    private val clockRunnable = object : Runnable {
        override fun run() {
            tvClock.text = SimpleDateFormat("HH:mm\ndd/MM/yyyy", Locale.getDefault()).format(Date())
            clockHandler.postDelayed(this, 10000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_desktop_launcher)

        targetDisplayId = intent.getIntExtra("TARGET_DISPLAY_ID", display?.displayId ?: 0)
        startMenuContainer = findViewById(R.id.startMenuContainer)
        appGridView = findViewById(R.id.appGridView)
        tvClock = findViewById(R.id.tvClock)
        val btnStart: Button = findViewById(R.id.btnStart)

        clockHandler.post(clockRunnable)

        btnStart.setOnClickListener {
            startMenuContainer.visibility =
                if (startMenuContainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        findViewById<View>(R.id.desktopRoot).setOnClickListener {
            if (startMenuContainer.visibility == View.VISIBLE) {
                startMenuContainer.visibility = View.GONE
            }
        }

        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(mainIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(pm).toString() }

        val adapter = AppGridAdapter(this, apps) { resolveInfo ->
            startMenuContainer.visibility = View.GONE
            launchAppInFreeformWindow(resolveInfo.activityInfo.packageName)
        }
        appGridView.adapter = adapter
    }

    private fun launchAppInFreeformWindow(targetPackage: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(targetPackage) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)

        val options = ActivityOptions.makeBasic()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            options.launchDisplayId = targetDisplayId
        }

        try {
            val method = ActivityOptions::class.java.getMethod(
                "setLaunchWindowingMode",
                Int::class.javaPrimitiveType
            )
            method.invoke(options, 5) // Freeform mode
        } catch (e: Exception) {
            e.printStackTrace()
        }

        options.launchBounds = Rect(180, 90, 1180, 790)
        startActivity(launchIntent, options.toBundle())
    }

    override fun onDestroy() {
        super.onDestroy()
        clockHandler.removeCallbacks(clockRunnable)
    }
}
