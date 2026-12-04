package com.example.vonic.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vonic.data.remote.dto.LoginData
import com.example.vonic.data.repository.AuthRepository
import com.example.vonic.utils.Resource
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<Resource<LoginData>>()
    val loginState: LiveData<Resource<LoginData>> = _loginState

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Resource.Error("Email dan password tidak boleh kosong")
            return
        }
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = repository.login(email.trim(), password)
        }
    }
}
