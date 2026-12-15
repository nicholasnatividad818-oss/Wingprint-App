package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.theme.WingprintTheme
import com.example.wingprint.ui.WingprintApp
import com.example.wingprint.ui.WingprintViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: WingprintViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            WingprintTheme {
                WingprintApp(viewModel = viewModel)
            }
        }
    }
}
