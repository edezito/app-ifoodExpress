package com.foodexpress.ui.acompanhamento

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodexpress.data.model.ItemPedido
import com.foodexpress.data.model.Pedido
import com.foodexpress.data.model.Result
import com.foodexpress.data.repository.FoodExpressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AcompanhamentoViewModel : ViewModel() {

    private val repository = FoodExpressRepository()

    private val _pedido = MutableLiveData<Result<Pedido>>()
    val pedido: LiveData<Result<Pedido>> = _pedido

    private val _itens = MutableLiveData<List<ItemPedido>>()
    val itens: LiveData<List<ItemPedido>> = _itens

    private var pollingJob: Job? = null
    private var pedidoId: String = ""

    fun iniciar(id: String) {
        pedidoId = id
        carregarPedido()
        iniciarPolling()
    }

    private fun carregarPedido() {
        viewModelScope.launch {
            _pedido.value = Result.Loading
            val result = repository.getPedidoById(pedidoId)
            _pedido.value = result

            if (result is Result.Success) {
                // Busca itens junto
                val itensResult = repository.getItensPedido(pedidoId)
                if (itensResult is Result.Success) {
                    _itens.value = itensResult.data
                }
            }
        }
    }

    private fun iniciarPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(15_000) // 15 segundos como no React Native
                val result = repository.getPedidoById(pedidoId)
                if (result is Result.Success) {
                    _pedido.value = result
                }
            }
        }
    }

    fun pararPolling() {
        pollingJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        pararPolling()
    }
}
