package com.foodexpress.ui.historico

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodexpress.data.model.Pedido
import com.foodexpress.data.model.Result
import com.foodexpress.data.repository.FoodExpressRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HistoricoViewModel : ViewModel() {

    private val repository = FoodExpressRepository()

    private val _pedidos = MutableLiveData<Result<List<Pedido>>>()
    val pedidos: LiveData<Result<List<Pedido>>> = _pedidos

    fun carregarPedidos(clienteId: String) {
        _pedidos.value = Result.Loading
        viewModelScope.launch {
            _pedidos.value = repository.getPedidos(clienteId)
        }
    }

    fun refresh(clienteId: String) {
        viewModelScope.launch {
            _pedidos.value = repository.getPedidos(clienteId)
        }
    }
}
