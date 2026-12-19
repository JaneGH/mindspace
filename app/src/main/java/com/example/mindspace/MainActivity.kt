package com.example.mindspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindspace.data.FakeAiRepository
import com.example.mindspace.data.GeminiAiRepository
import com.example.mindspace.presentation.ChatScreen
import com.example.mindspace.presentation.ChatViewModel
import com.itclimb.mindspace.ui.theme.MindSpaceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindSpaceTheme {
                val viewModel = viewModel { ChatViewModel(GeminiAiRepository()) }
                val uiState by viewModel.uiState.collectAsState()
                ChatScreen(
                    uiState = uiState,
                    onInputChange = viewModel::onInputChange,
                    onSend = viewModel::sendMessage,
                    onTemperatureChange = viewModel::onTemperatureChange,
                    onTopKChange = viewModel::onTopKChange,
                    onTopPChange = viewModel::onTopPChange,
                    onMaxOutputTokensChange = viewModel::onMaxOutputTokensChange,
                    onResetGenerationConfig = viewModel::resetGenerationConfig,
                )
            }
        }
    }
}
