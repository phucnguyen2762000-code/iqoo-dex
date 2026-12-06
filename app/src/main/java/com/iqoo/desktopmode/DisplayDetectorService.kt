package com.iqoo.desktopmode

import android.app.ActivityOptions
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.IBinder
import android.view.Display
import androidx.core.app.NotificationCompat

class DisplayDetectorService : Service() {

    private lateinit var displayManager: DisplayManager

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            if (displayId != Display.DEFAULT_DISPLAY) {
                launchDesktopOnExternalDisplay(displayId)
            }
        }
        override fun onDisplayRemoved(displayId: Int) {}
        override fun onDisplayChanged(displayId: Int) {}
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundServiceNotification()
        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        displayManager.registerDisplayListener(displayListener, null)
        checkExistingDisplays()
    }

    private fun checkExistingDisplays() {
        for (display in displayManager.displays) {
            if (display.displayId != Display.DEFAULT_DISPLAY) {
                launchDesktopOnExternalDisplay(display.displayId)
                break
            }
        }
    }

    private fun launchDesktopOnExternalDisplay(displayId: Int) {
        val intent = Intent(this, DesktopLauncherActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            putExtra("TARGET_DISPLAY_ID", displayId)
        }

        val options = ActivityOptions.makeBasic()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            options.launchDisplayId = displayId
        }
        startActivity(intent, options.toBundle())
    }

    private fun startForegroundServiceNotification() {
        val channelId = "iqoo_desktop_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "iQOO Desktop Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("iQOO Desktop Mode đang chạy")
            .setContentText("Sẵn sàng xuất giao diện Desktop khi kết nối PC")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()

        startForeground(101, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        displayManager.unregisterDisplayListener(displayListener)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
