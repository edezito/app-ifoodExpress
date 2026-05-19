package com.foodexpress.data.model

import com.google.gson.annotations.SerializedName

// ── Cliente ──────────────────────────────────────────────────────────────────

data class Cliente(
    @SerializedName("id")          val id: String,
    @SerializedName("nome")        val nome: String,
    @SerializedName("email")       val email: String,
    @SerializedName("telefone")    val telefone: String? = null,
    @SerializedName("endereco")    val endereco: String? = null
)

// ── Pedido ───────────────────────────────────────────────────────────────────

data class Pedido(
    @SerializedName("id")              val id: String,
    @SerializedName("cliente_id")      val clienteId: String,
    @SerializedName("status")          val status: String,
    @SerializedName("total")           val total: Double,
    @SerializedName("criado_em")       val criadoEm: String,
    @SerializedName("forma_pagamento") val formaPagamento: String? = null,
    @SerializedName("tipo_entrega")    val tipoEntrega: String? = null,
    @SerializedName("endereco")        val endereco: String? = null,
    @SerializedName("cliente_nome")    val clienteNome: String? = null,
    @SerializedName("pin_entrega")     val pinEntrega: String? = null
)

// ── Item de Pedido ───────────────────────────────────────────────────────────

data class ItemPedido(
    @SerializedName("id")              val id: String,
    @SerializedName("pedido_id")       val pedidoId: String,
    @SerializedName("quantidade")      val quantidade: Int,
    @SerializedName("preco_unitario")  val precoUnitario: Double,
    @SerializedName("produtos")        val produto: Produto? = null
)

data class Produto(
    @SerializedName("nome") val nome: String
)

// ── Push Token ───────────────────────────────────────────────────────────────

data class PushToken(
    @SerializedName("usuario_id")  val usuarioId: String,
    @SerializedName("token")       val token: String,
    @SerializedName("plataforma")  val plataforma: String = "android",
    @SerializedName("updated_at")  val updatedAt: String
)

// ── Status ───────────────────────────────────────────────────────────────────

enum class StatusPedido(
    val label: String,
    val displayLabel: String,
    val eta: String,
    val passo: Int,
    val emoji: String,
    val colorHex: String,
    val bgHex: String
) {
    AGUARDANDO(
        "Aguardando", "Aguardando Confirmação", "Em breve",
        0, "⏳", "#3B82F6", "#EFF6FF"
    ),
    CONFIRMADO(
        "Confirmado", "Pedido Confirmado", "Preparando",
        1, "✅", "#6366F1", "#EEF2FF"
    ),
    EM_PREPARACAO(
        "Em Preparação", "Em Preparação", "~15-25 min",
        2, "👨‍🍳", "#F59E0B", "#FFFBEB"
    ),
    EM_TRANSITO(
        "Em Trânsito", "Saiu para Entrega", "~5-15 min",
        3, "🛵", "#8B5CF6", "#F5F3FF"
    ),
    ENTREGUE(
        "Entregue", "Pedido Entregue", "Finalizado",
        4, "✅", "#10B981", "#ECFDF5"
    ),
    CANCELADO(
        "Cancelado", "Pedido Cancelado", "—",
        -1, "❌", "#EF4444", "#FEF2F2"
    );

    companion object {
        fun fromString(value: String): StatusPedido =
            values().firstOrNull { it.label == value } ?: AGUARDANDO
    }
}

val STATUS_PASSOS = listOf(
    Triple("Aguardando",    "Pedido Recebido",     "Aguardando confirmação do restaurante"),
    Triple("Confirmado",    "Confirmado",           "Restaurante confirmou seu pedido"),
    Triple("Em Preparação", "Preparando",           "Seu pedido está sendo preparado"),
    Triple("Em Trânsito",   "Saiu para Entrega",    "Entregador a caminho"),
    Triple("Entregue",      "Entregue",             "Pedido entregue com sucesso")
)

// ── Result wrapper ───────────────────────────────────────────────────────────

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
