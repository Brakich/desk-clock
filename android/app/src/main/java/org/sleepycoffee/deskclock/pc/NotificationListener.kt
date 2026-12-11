package org.sleepycoffee.deskclock.pc

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        if (sbn.isOngoing &&
            sbn.notification.flags and Notification.FLAG_FOREGROUND_SERVICE != 0
        ) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: "Уведомление"
        val text = (extras.getCharSequence("android.bigText")
            ?: extras.getCharSequence("android.text"))?.toString() ?: ""

        val label = runCatching {
            val pm = packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrNull() ?: sbn.packageName

        PcPrefs.put(
            this,
            PcNotification(
                key = sbn.key,
                app = label,
                title = title,
                text = text,
                at = System.currentTimeMillis()
            )
        )
        runCatching { cancelNotification(sbn.key) }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        PcPrefs.remove(this, sbn.key)
    }
}