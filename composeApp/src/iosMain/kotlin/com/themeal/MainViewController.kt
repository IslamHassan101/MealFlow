package com.themeal

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * Entry point called from SwiftUI (iosApp/ContentView.swift).
 */
fun MainViewController(): UIViewController = ComposeUIViewController {
    App()
}
