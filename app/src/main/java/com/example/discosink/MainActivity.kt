package com.example.discosink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.discosink.ui.screens.DiscoSinkScreen
import com.example.discosink.ui.theme.DiscoSinkTheme
import com.example.discosink.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiscoSinkTheme() {
                DiscoSinkScreen(viewModel)
            }
        }
    }
}