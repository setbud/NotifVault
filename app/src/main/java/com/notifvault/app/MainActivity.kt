package com.notifvault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.notifvault.app.ui.NotifVaultRoot
import com.notifvault.app.ui.NotifVaultViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: NotifVaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotifVaultRoot(viewModel = viewModel)
        }
    }
}
