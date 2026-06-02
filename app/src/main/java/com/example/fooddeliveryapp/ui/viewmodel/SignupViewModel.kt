package com.example.fooddeliveryapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fooddeliveryapp.auth.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PasswordStrength { NONE, WEAK, MEDIUM, STRONG }

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _fieldError = MutableLiveData<Map<String, String>>(emptyMap())
    val fieldError: LiveData<Map<String, String>> = _fieldError

    private val _passwordStrength = MutableLiveData(PasswordStrength.NONE)
    val passwordStrength: LiveData<PasswordStrength> = _passwordStrength

    private val _signupSuccess = MutableLiveData<Boolean>()
    val signupSuccess: LiveData<Boolean> = _signupSuccess

    fun evaluatePassword(password: String) {
        _passwordStrength.value = when {
            password.isEmpty() -> PasswordStrength.NONE
            password.length < 8 || !password.any { it.isDigit() } -> PasswordStrength.WEAK
            password.length < 12 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.STRONG
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean
    ) {
        val errors = mutableMapOf<String, String>()
        if (fullName.trim().length < 2) errors["fullName"] = "Name must be at least 2 characters"
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errors["email"] = "Enter a valid email"
        }
        if (phone.isNotBlank() && !phone.all { it.isDigit() || it == '+' || it == ' ' }) {
            errors["phone"] = "Phone must be numeric"
        }
        if (password.length < 8 || !password.any { it.isDigit() }) {
            errors["password"] = "Min 8 chars with 1 number"
        }
        if (password != confirmPassword) errors["confirm"] = "Passwords do not match"
        if (!termsAccepted) errors["terms"] = "Accept Terms & Conditions"

        _fieldError.value = errors
        if (errors.isNotEmpty()) return

        _error.value = null
        _loading.value = true
        viewModelScope.launch {
            val result = userRepository.signUp(fullName, email, phone, password)
            _loading.value = false
            result.fold(
                onSuccess = { _signupSuccess.value = true },
                onFailure = { _error.value = it.message ?: "Sign up failed" }
            )
        }
    }
}
