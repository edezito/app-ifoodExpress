package com.foodexpress.utils

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.Toast
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ── Formatação monetária ──────────────────────────────────────────────────────

fun Double.toBRL(): String {
    return try {
        val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        fmt.format(this)
    } catch (e: Exception) {
        "R$ %.2f".format(this)
    }
}

// ── Formatação de data ────────────────────────────────────────────────────────

fun String.toDisplayDate(): String {
    return try {
        val inputFmt  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val outputFmt = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
        val date = inputFmt.parse(this.take(19)) ?: return this
        outputFmt.format(date)
    } catch (e: Exception) { this }
}

fun String.toDisplayDateTime(): String {
    return try {
        val inputFmt  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val outputFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
        val date = inputFmt.parse(this.take(19)) ?: return this
        outputFmt.format(date)
    } catch (e: Exception) { this }
}

// ── Formatação de ID curto ────────────────────────────────────────────────────

fun String.toShortId(): String =
    "#${this.take(8).uppercase()}"

// ── Formatação PIN ────────────────────────────────────────────────────────────

fun String.formatPin(): String =
    this.toCharArray().joinToString("  ")

// ── Cor hex → Int ────────────────────────────────────────────────────────────

fun String.toColorInt(): Int = Color.parseColor(this)

// ── Views ─────────────────────────────────────────────────────────────────────

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

// ── Toast ─────────────────────────────────────────────────────────────────────

fun Context.toast(msg: String) =
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
