package com.nano.sailfish.di

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModelProvider

val LocalNanoViewModelFactory = staticCompositionLocalOf<ViewModelProvider.Factory> {
    error("NanoViewModelFactory not provided")
}