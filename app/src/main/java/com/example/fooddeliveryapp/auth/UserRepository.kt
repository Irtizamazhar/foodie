package com.example.fooddeliveryapp.auth

import com.parse.ParseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class UserRepository @Inject constructor() {

    suspend fun login(email: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (ParseManager.isReady()) {
            return@withContext loginWithParse(email, password)
        }
        LocalAuthStore.login(email, password)
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        phone: String?,
        password: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (ParseManager.isReady()) {
            return@withContext signUpWithParse(fullName, email, phone, password)
        }
        LocalAuthStore.register(
            email = email,
            password = password,
            fullName = fullName,
            phone = phone.orEmpty()
        )
    }

    fun logout() {
        LocalAuthStore.logout()
        if (ParseManager.isReady()) {
            try {
                ParseUser.logOut()
            } catch (_: Exception) {
            }
        }
    }

    fun currentUser(): ParseUser? {
        if (!ParseManager.isReady()) return null
        return try {
            ParseUser.getCurrentUser()
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun loginWithParse(email: String, password: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            ParseUser.logInInBackground(email.trim(), password) { _, e ->
                if (cont.isCancelled) return@logInInBackground
                if (e != null) cont.resume(Result.failure(e))
                else cont.resume(Result.success(Unit))
            }
        }

    private suspend fun signUpWithParse(
        fullName: String,
        email: String,
        phone: String?,
        password: String
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        val user = ParseUser()
        user.username = email.trim()
        user.email = email.trim()
        user.setPassword(password)
        user.put("fullName", fullName.trim())
        if (!phone.isNullOrBlank()) {
            user.put("phone", phone.trim())
        }
        user.signUpInBackground { e ->
            if (cont.isCancelled) return@signUpInBackground
            if (e != null) cont.resume(Result.failure(e))
            else cont.resume(Result.success(Unit))
        }
    }
}
