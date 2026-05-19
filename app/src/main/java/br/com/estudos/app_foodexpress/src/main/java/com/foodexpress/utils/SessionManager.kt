package com.foodexpress.utils

import android.content.Context
import android.content.SharedPreferences
import com.foodexpress.data.model.Cliente
import com.google.gson.Gson

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("foodexpress_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_CLIENTE = "logged_cliente"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }

    fun saveCliente(cliente: Cliente) {
        prefs.edit()
            .putString(KEY_CLIENTE, gson.toJson(cliente))
            .apply()
    }

    fun getCliente(): Cliente? {
        val json = prefs.getString(KEY_CLIENTE, null) ?: return null
        return try { gson.fromJson(json, Cliente::class.java) } catch (e: Exception) { null }
    }

    fun clearCliente() {
        prefs.edit().remove(KEY_CLIENTE).apply()
    }

    fun isLoggedIn() = getCliente() != null

    fun saveFcmToken(token: String) {
        prefs.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun getFcmToken(): String? = prefs.getString(KEY_FCM_TOKEN, null)
}
