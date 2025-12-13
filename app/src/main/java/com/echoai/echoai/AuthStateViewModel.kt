package com.echoai.echoai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echoai.echoai.data.SupabaseClientProvider
import io.github.jan.supabase.gotrue.user.UserSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthStatus {
    data object Loading : AuthStatus
    data object Authenticated : AuthStatus
    data object Unauthenticated : AuthStatus
}

class AuthStateViewModel : ViewModel() {
    private val supabase = SupabaseClientProvider.client
    private val _authStatus = MutableStateFlow<AuthStatus>(AuthStatus.Loading)
    val authStatus: StateFlow<AuthStatus> = _authStatus.asStateFlow()

    private var authListenerJob: Job? = null

    init {
        viewModelScope.launch {
            val session = runCatching { supabase.auth.currentSessionOrNull() }.getOrNull()
            _authStatus.value = if (session != null) AuthStatus.Authenticated else AuthStatus.Unauthenticated
        }

        authListenerJob = supabase.auth.onAuthStateChange { _, session ->
            _authStatus.value = if (session != null) AuthStatus.Authenticated else AuthStatus.Unauthenticated
        }
    }

    override fun onCleared() {
        super.onCleared()
        authListenerJob?.cancel()
    }
}
