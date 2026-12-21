package com.example.discosink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import com.example.discosink.ui.navigation.NavigationRoot
import com.example.discosink.ui.theme.DiscoSinkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiscoSinkTheme() {
                NavigationRoot(
                    modifier = Modifier
                )
            }
        }
    }
}