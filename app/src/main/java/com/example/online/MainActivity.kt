package com.example.online

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private val CHANNEL_ID = "canal_notif"
    private val REQUEST_CODE_NOTIF = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        createNotificationChannel()

        // ====== OBTENER TOKEN FCM Y MOSTRARLO EN LOGCAT ======
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM_TOKEN", "Token generado: $token") // Aquí lo ves en Logcat
            } else {
                Log.e("FCM_TOKEN", "Error obteniendo token", task.exception)
            }
        }

        val btnManzana = findViewById<Button>(R.id.btnManzana)
        val btnPlatano = findViewById<Button>(R.id.btnPlatano)
        val btnNaranja = findViewById<Button>(R.id.btnNaranja)

        // Configurar clic para cada botón
        btnManzana.setOnClickListener { solicitarNotificacion("Manzana") }
        btnPlatano.setOnClickListener { solicitarNotificacion("Plátano") }
        btnNaranja.setOnClickListener { solicitarNotificacion("Naranja") }
    }

    private fun solicitarNotificacion(producto: String) {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mostrarNotificacionCompra(producto)
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_CODE_NOTIF
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun mostrarNotificacionCompra(producto: String) {
        val intentAceptar = Intent(this, SecondActivity::class.java).apply {
            putExtra("producto", producto)
        }
        val pendingIntentAceptar = PendingIntent.getActivity(
            this,
            0,
            intentAceptar,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val intentCancelar = Intent(this, MainActivity::class.java)
        val pendingIntentCancelar = PendingIntent.getActivity(
            this,
            1,
            intentCancelar,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.baseline_circle_notifications_24)
            .setContentTitle("Confirmación de compra")
            .setContentText("¿Deseas comprar $producto?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(R.drawable.baseline_circle_notifications_24, "Sí", pendingIntentAceptar)
            .addAction(R.drawable.baseline_circle_notifications_24, "No", pendingIntentCancelar)

        with(NotificationManagerCompat.from(this)) {
            notify(1, builder.build())
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Canal de Notificaciones"
            val descriptionText = "Canal para compras de frutería"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_NOTIF) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // El usuario concedió permiso, puedes mostrar la notificación
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            // FCM SDK (and your app) can post notifications.
        } else {
            // Informar al usuario que no se mostrarán notificaciones.
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Ya tiene permiso
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // Mostrar explicación al usuario
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
