package com.foodexpress.data.repository

import com.foodexpress.data.model.Cliente
import com.foodexpress.data.model.ItemPedido
import com.foodexpress.data.model.Pedido
import com.foodexpress.data.model.PushToken
import retrofit2.Response
import retrofit2.http.*

// ── Retrofit interface para Supabase REST API ────────────────────────────────

interface SupabaseApiService {

    // ── Clientes ─────────────────────────────────────────────────────────────

    @GET("clientes")
    suspend fun getClienteByEmail(
        @Query("email") emailFilter: String,          // eq.email@exemplo.com
        @Query("select") select: String = "id,nome,email,telefone,endereco"
    ): Response<List<Cliente>>

    // ── Pedidos ───────────────────────────────────────────────────────────────

    @GET("pedidos")
    suspend fun getPedidosByCliente(
        @Query("cliente_id") clienteIdFilter: String, // eq.uuid
        @Query("order") order: String = "criado_em.desc",
        @Query("select") select: String = "*"
    ): Response<List<Pedido>>

    @GET("pedidos")
    suspend fun getPedidoById(
        @Query("id") idFilter: String,                // eq.uuid
        @Query("select") select: String = "*"
    ): Response<List<Pedido>>

    // ── Itens do Pedido ───────────────────────────────────────────────────────

    @GET("itens_pedido")
    suspend fun getItensByPedido(
        @Query("pedido_id") pedidoIdFilter: String,   // eq.uuid
        @Query("select") select: String = "*,produtos(nome)"
    ): Response<List<ItemPedido>>

    // ── Push Tokens ───────────────────────────────────────────────────────────

    @POST("push_tokens")
    @Headers("Prefer: resolution=merge-duplicates")
    suspend fun upsertPushToken(
        @Body token: PushToken
    ): Response<Unit>
}
