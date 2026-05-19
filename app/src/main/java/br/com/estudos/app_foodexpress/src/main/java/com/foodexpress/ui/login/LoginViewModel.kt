package com.foodexpress.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodexpress.data.model.Cliente
import com.foodexpress.data.model.Result
import com.foodexpress.data.repository.FoodExpressRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = FoodExpressRepository()

    private val _loginState = MutableLiveData<Result<Cliente>>()
    val loginState: LiveData<Result<Cliente>> = _loginState

    fun login(email: String) {
        if (email.isBlank()) {
            _loginState.value = Result.Error("Digite seu email")
            return
        }

        _loginState.value = Result.Loading
        viewModelScope.launch {
            _loginState.value = repository.loginByEmail(email.trim())
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}
