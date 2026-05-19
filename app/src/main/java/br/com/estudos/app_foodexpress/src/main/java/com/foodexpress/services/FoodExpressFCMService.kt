package com.foodexpress.services

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.foodexpress.R
import com.foodexpress.ui.MainActivity
import com.foodexpress.utils.SessionManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FoodExpressFCMService : FirebaseMessagingService() {

    // ── Novo token gerado ─────────────────────────────────────────────────────

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val session = SessionManager(applicationContext)
        session.saveFcmToken(token)

        // Re-registra no Supabase se usuário logado
        val cliente = session.getCliente() ?: return
        CoroutineScope(Dispatchers.IO).launch {
            com.foodexpress.data.repository.FoodExpressRepository()
                .salvarPushToken(cliente.id, token)
        }
    }

    // ── Mensagem recebida ──────────────────────────────────────────────────────

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title
            ?: message.data["titulo"]
            ?: "FoodExpress"
        val body = message.notification?.body
            ?: message.data["mensagem"]
            ?: "Atualização no seu pedido"
        val pedidoId = message.data["pedido_id"]

        showNotification(title, body, pedidoId)
    }

    // ── Exibir notificação ────────────────────────────────────────────────────

    private fun showNotification(title: String, body: String, pedidoId: String?) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            pedidoId?.let { putExtra("pedidoId", it) }
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        else PendingIntent.FLAG_UPDATE_CURRENT

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, flags
        )

        val notification = NotificationCompat.Builder(this, "foodexpress_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
