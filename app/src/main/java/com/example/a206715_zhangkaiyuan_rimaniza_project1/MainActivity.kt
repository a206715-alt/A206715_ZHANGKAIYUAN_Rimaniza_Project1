package com.example.a206715_zhangkaiyuan_rimaniza_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import com.example.a206715_zhangkaiyuan_rimaniza_project1.navigation.HydraCareApp
import com.example.a206715_zhangkaiyuan_rimaniza_project1.ui.theme.AppTheme

/**
 * Single activity application. All UI is written in Jetpack Compose and all
 * navigation is handled by Navigation Compose (see navigation package).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                HydraCareApp()
            }
        }
    }
}
