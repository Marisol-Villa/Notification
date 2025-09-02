package com.example.online

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("FCM", "Mensaje recibido de: ${remoteMessage.from}")

        remoteMessage.notification?.let {
            val builder = NotificationCompat.Builder(this, "canal_notif")
                .setSmallIcon(R.drawable.baseline_circle_notifications_24)
                .setContentTitle(it.title ?: "Notificación FCM")
                .setContentText(it.body ?: "")
                .setPriority(NotificationCompat.PRIORITY_HIGH)

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                with(NotificationManagerCompat.from(this)) {
                    notify(200, builder.build())
                }
            } else {
                Log.w("FCM", "Permiso POST_NOTIFICATIONS no concedido, no se puede mostrar la notificación.")
            }
        }
    }

    override fun onNewToken(token: String) {
        Log.d("FCM", "Nuevo token FCM: $token")
        // Aquí podrías enviarlo a tu servidor si quieres mandar notificaciones dirigidas
    }
}

