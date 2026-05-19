package com.foodexpress

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.foodexpress.utils.SessionManager

class FoodExpressApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "foodexpress_channel",
                "FoodExpress Pedidos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Atualizações em tempo real dos seus pedidos"
                enableVibration(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        lateinit var instance: FoodExpressApp
            private set
    }
}
