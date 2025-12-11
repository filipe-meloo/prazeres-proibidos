package com.example.cmu_tp_8210187.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.cmu_tp_8210187.R
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth

    // State to track authentication status
    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState

    // State to handle errors
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Check if user is already logged in
    fun checkLoggedInUser() {
        _authState.value = if (auth.currentUser != null) {
            AuthState.Authenticated
        } else {
            AuthState.Unauthenticated
        }
    }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    // Sign in with email/password
    fun signIn(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            _authState.value = AuthState.Authenticated
                            _errorMessage.value = null
                        } else {
                            _errorMessage.value = task.exception?.message ?: getString(R.string.sign_in_error)
                            _authState.value = AuthState.Unauthenticated
                        }
                    }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            if (user != null) {
                                // Atualizar o nome do utilizador no perfil do Firebase Authentication
                                val profileUpdates = userProfileChangeRequest {
                                    displayName = name
                                }
                                user.updateProfile(profileUpdates)
                                    .addOnCompleteListener { profileTask ->
                                        if (profileTask.isSuccessful) {
                                            _authState.value = AuthState.Authenticated
                                            _errorMessage.value = null
                                        } else {
                                            _errorMessage.value = profileTask.exception?.message
                                            _authState.value = AuthState.Unauthenticated
                                        }
                                    }
                            }
                        } else {
                            _errorMessage.value = task.exception?.message
                                ?: getString(R.string.sign_up_error)
                            _authState.value = AuthState.Unauthenticated
                        }
                    }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    // Sign out
    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    private fun getString(@StringRes resId: Int): String {
        return Application().getString(resId)
    }
}

sealed class AuthState {
    object Initial : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
}
