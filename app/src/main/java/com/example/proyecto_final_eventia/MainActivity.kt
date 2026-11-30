package com.example.proyecto_final_eventia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import com.example.proyecto_final_eventia.domain.repository.AuthRepository
import com.example.proyecto_final_eventia.navigation.EventiaNavHost
import com.example.proyecto_final_eventia.ui.theme.Proyecto_Final_EventiaTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proyecto_Final_EventiaTheme {
                // El contrato de dominio expone la sesión sin acoplar la pantalla al almacenamiento.
                val token by authRepository.token.collectAsState(initial = null)
                EventiaNavHost(token = token)
            }
        }
    }
}
