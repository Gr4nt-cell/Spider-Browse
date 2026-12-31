package com.spider.browser.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import com.spider.browser.R

/** Keeps a call or a recording going, and visible, while the browser is not in front. */
class MicrophoneService : Service() {
    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Microphone in use", NotificationManager.IMPORTANCE_LOW))
        val back = packageManager.getLaunchIntentForPackage(packageName)
        val card = Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_stat_spider).setOngoing(true)
            .setContentTitle("A page is using the microphone").setContentText("Tap to go back to it")
            .setContentIntent(back?.let { PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE) }).build()
        runCatching {
            if (Build.VERSION.SDK_INT >= 30) startForeground(CARD, card, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE) else startForeground(CARD, card)
        }.onFailure { stopSelf() }
        live = this
        if (listeners.isEmpty()) stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        live = null
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "page_microphone"
        private const val CARD = 7341
        private val listeners = HashSet<Any>()
        @Volatile private var live: MicrophoneService? = null

        @Synchronized internal fun update(context: Context, who: Any, on: Boolean) {
            val before = listeners.isNotEmpty()
            if (on) listeners.add(who) else listeners.remove(who)
            if (before == listeners.isNotEmpty()) return
            val service = Intent(context, MicrophoneService::class.java)
            // One that is still starting has to show its card first and then stops by itself.
            // Refused while the app is in the background; the microphone then works until the app is put away.
            runCatching { if (on) context.startForegroundService(service) else live?.stopSelf() }
        }
    }
}
