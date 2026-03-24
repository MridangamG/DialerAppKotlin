package com.example.dialerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.dialerapp.ui.navigation.DialerNavHost
import com.example.dialerapp.ui.theme.DialerAppTheme
import com.example.dialerapp.viewmodel.CallViewModel

class MainActivity : ComponentActivity() {

    private val callViewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DialerAppTheme {
                DialerNavHost(viewModel = callViewModel)
            }
        }
    }
}
