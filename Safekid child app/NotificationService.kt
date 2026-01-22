package com.example.safekidchildapp

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.google.firebase.database.FirebaseDatabase

class NotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val text = sbn.notification.extras.getCharSequence("android.text")?.toString() ?: ""
        val sender = sbn.notification.extras.getString("android.title") ?: "Unknown"
        val keywords = listOf("sexy", "blackmail", "secret", "meet me", "alone")

        if (keywords.any { text.contains(it, ignoreCase = true) }) {
            cancelNotification(sbn.key) // Message hide ho jayega
            val db = FirebaseDatabase.getInstance().getReference("alerts")
            val data = mapOf("appName" to sbn.packageName, "sender" to "🚨 Hidden Notification: $sender", "message" to text, "imageBuffer" to "", "timestamp" to System.currentTimeMillis())
            db.push().setValue(data)
        }
    }
}