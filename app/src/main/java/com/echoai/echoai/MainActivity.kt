package com.echoai.echoai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.echoai.echoai.feature.auth.EchoAuthScreen
import com.echoai.echoai.feature.home.EchoHomeScreen
import com.echoai.echoai.ui.theme.EchoAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EchoAITheme {
                val authViewModel: AuthStateViewModel = viewModel()
                when (val status = authViewModel.authStatus.collectAsState().value) {
                    AuthStatus.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    AuthStatus.Authenticated -> {
                        EchoHomeScreen(
                            onCreateEcho = { /* TODO hook to create flow */ },
                            onOpenSettings = { /* TODO open settings */ }
                        )
                    }

                    AuthStatus.Unauthenticated -> {
                        EchoAuthScreen()
                    }
                }
            }
        }
    }
}