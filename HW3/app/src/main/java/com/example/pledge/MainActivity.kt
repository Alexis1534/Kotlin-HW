package com.example.pledge

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pledge.ui.PledgeApp
import com.example.pledge.ui.PledgeTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PledgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            PledgeTheme {
                PledgeApp(
                    catalog = state,
                    onRetry = viewModel::retry,
                    onToggleFavorite = viewModel::toggleFavorite,
                )
            }
        }
    }
}
