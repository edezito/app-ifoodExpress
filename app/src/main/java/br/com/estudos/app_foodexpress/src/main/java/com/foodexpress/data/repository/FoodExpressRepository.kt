package com.foodexpress.data.repository

import com.foodexpress.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class FoodExpressRepository {

    private val api = SupabaseClient.api

    // ── Login por email ───────────────────────────────────────────────────────

    suspend fun loginByEmail(email: String): Result<Cliente> = withContext(Dispatchers.IO) {
        try {
            val response = api.getClienteByEmail(emailFilter = "eq.$email")
            if (response.isSuccessful) {
                val clientes = response.body()
                if (clientes.isNullOrEmpty()) {
                    Result.Error("Email não encontrado")
                } else {
                    // Se houver duplicatas, prioriza o que tem pedidos
                    var cliente = clientes[0]
                    if (clientes.size > 1) {
                        for (c in clientes) {
                            val pedidosResp = api.getPedidosByCliente(
                                clienteIdFilter = "eq.${c.id}"
                            )
                            if (pedidosResp.isSuccessful &&
                                !pedidosResp.body().isNullOrEmpty()
                            ) {
                                cliente = c
                                break
                            }
                        }
                    }
                    Result.Success(cliente)
                }
            } else {
                Result.Error("Erro ao buscar usuário: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Erro desconhecido")
        }
    }

    // ── Listar pedidos do cliente ─────────────────────────────────────────────

    suspend fun getPedidos(clienteId: String): Result<List<Pedido>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getPedidosByCliente(clienteIdFilter = "eq.$clienteId")
                if (response.isSuccessful) {
                    Result.Success(response.body() ?: emptyList())
                } else {
                    Result.Error("Erro ao buscar pedidos: ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Erro desconhecido")
            }
        }

    // ── Buscar pedido por ID ──────────────────────────────────────────────────

    suspend fun getPedidoById(pedidoId: String): Result<Pedido> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getPedidoById(idFilter = "eq.$pedidoId")
                if (response.isSuccessful) {
                    val list = response.body()
                    if (!list.isNullOrEmpty()) {
                        Result.Success(list[0])
                    } else {
                        Result.Error("Pedido não encontrado")
                    }
                } else {
                    Result.Error("Erro ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Erro desconhecido")
            }
        }

    // ── Buscar itens do pedido ────────────────────────────────────────────────

    suspend fun getItensPedido(pedidoId: String): Result<List<ItemPedido>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getItensByPedido(pedidoIdFilter = "eq.$pedidoId")
                if (response.isSuccessful) {
                    Result.Success(response.body() ?: emptyList())
                } else {
                    Result.Error("Erro ao buscar itens: ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Erro desconhecido")
            }
        }

    // ── Salvar token FCM no Supabase ──────────────────────────────────────────

    suspend fun salvarPushToken(usuarioId: String, token: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val pushToken = PushToken(
                    usuarioId = usuarioId,
                    token = token,
                    plataforma = "android",
                    updatedAt = SimpleDateFormat(
                        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US
                    ).apply { timeZone = TimeZone.getTimeZone("UTC") }
                        .format(Date())
                )
                val response = api.upsertPushToken(pushToken)
                if (response.isSuccessful || response.code() == 201) {
                    Result.Success(Unit)
                } else {
                    Result.Error("Erro ao salvar token: ${response.code()}")
                }
            } catch (e: Exception) {
                Result.Error(e.message ?: "Erro desconhecido")
            }
        }
}
