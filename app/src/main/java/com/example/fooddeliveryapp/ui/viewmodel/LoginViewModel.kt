package com.example.fooddeliveryapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryapp.auth.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> = _loginSuccess

    fun login(email: String, password: String) {
        when {
            email.isBlank() -> _error.value = "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                _error.value = "Enter a valid email"
            password.isBlank() -> _error.value = "Password is required"
            else -> {
                _error.value = null
                _loading.value = true
                viewModelScope.launch {
                    val result = userRepository.login(email, password)
                    _loading.value = false
                    result.fold(
                        onSuccess = { _loginSuccess.value = true },
                        onFailure = { _error.value = it.message ?: "Login failed" }
                    )
                }
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
