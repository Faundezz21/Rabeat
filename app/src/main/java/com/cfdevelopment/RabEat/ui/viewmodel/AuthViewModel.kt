package com.cfdevelopment.RabEat.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.awaitLogIn
import com.revenuecat.purchases.awaitLogOut
import com.cfdevelopment.RabEat.data.UserData
import com.cfdevelopment.RabEat.data.GoogleAuthUiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Estado de la autenticación
sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val user: FirebaseUser) : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
    data class ResetEmailSent(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val analytics: FirebaseAnalytics = FirebaseAnalytics.getInstance(application)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState = _authState.asStateFlow()

    private val _googleUserData = MutableSharedFlow<UserData>()
    val googleUserData = _googleUserData.asSharedFlow()

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(context = application.applicationContext)
    }

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(1500)
            val currentUser = auth.currentUser
            if (currentUser != null) {
                _authState.value = AuthState.Authenticated(currentUser)
                try { Purchases.sharedInstance.awaitLogIn(currentUser.uid) } catch (e: Exception) { }
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    fun logout() {
        auth.signOut()
        viewModelScope.launch {
            try { Purchases.sharedInstance.awaitLogOut() } catch (e: Exception) { }
        }
        _authState.value = AuthState.Unauthenticated
    }

    fun fullSignOut() {
        viewModelScope.launch {
            googleAuthUiClient.signOut()
            try { Purchases.sharedInstance.awaitLogOut() } catch (e: Exception) { }
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            val result = googleAuthUiClient.signIn(context)
            if (result.data != null) {
                _googleUserData.emit(result.data)
                auth.currentUser?.let { user ->
                    _authState.value = AuthState.Authenticated(user)
                    val bundle = Bundle()
                    bundle.putString(FirebaseAnalytics.Param.METHOD, "google")
                    analytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
                    try { Purchases.sharedInstance.awaitLogIn(user.uid) } catch (e: Exception) { }
                }
            } else {
                _authState.value = AuthState.Error(result.errorMessage ?: "Error al iniciar sesión con Google")
            }
        }
    }

    fun signUp(email: String, pass: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email, pass).await()
                auth.currentUser?.let { user ->
                    _authState.value = AuthState.Authenticated(user)
                    val bundle = Bundle()
                    bundle.putString(FirebaseAnalytics.Param.METHOD, "email")
                    analytics.logEvent(FirebaseAnalytics.Event.SIGN_UP, bundle)
                    try { Purchases.sharedInstance.awaitLogIn(user.uid) } catch (e: Exception) { }
                } ?: run {
                    _authState.value = AuthState.Error("Error desconocido al registrarse")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error al registrarse")
            }
        }
    }

    fun resetAuthState() {
        if (_authState.value is AuthState.Error || _authState.value is AuthState.ResetEmailSent) {
            _authState.value = AuthState.Unauthenticated
        }
    }
}
