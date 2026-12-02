package com.freelancebell.pro

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class BellNotificationService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val pkg = sbn?.packageName ?: return
        val prefs = getSharedPreferences("freelance_bell_prefs", MODE_PRIVATE)
        val monitored = prefs.getStringSet("monitored_apps", emptySet()) ?: emptySet()

        if (monitored.contains(pkg)) {
            Log.d("FreelanceBellService", "Monitored app notification received from: $pkg")
        }
    }
}
