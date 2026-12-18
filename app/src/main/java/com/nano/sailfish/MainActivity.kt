package com.nano.sailfish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.nano.sailfish.di.LocalNanoViewModelFactory
import com.nano.sailfish.di.NanoViewModelFactory
import com.nano.sailfish.ui.navigation.NanoNavHost
import com.nano.sailfish.ui.theme.NanoSailfishTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NanoSailfishApp).container
        val factory = NanoViewModelFactory(container)

        enableEdgeToEdge()
        setContent {
            NanoSailfishTheme {
                CompositionLocalProvider(LocalNanoViewModelFactory provides factory) {
                    NanoNavHost(
                        settingsRepository = container.settingsRepository,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}