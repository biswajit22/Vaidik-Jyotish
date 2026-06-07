package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.screens.AstrologyAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AstrologyViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AstrologyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AstrologyAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
