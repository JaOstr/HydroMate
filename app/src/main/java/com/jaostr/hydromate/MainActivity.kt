package com.jaostr.hydromate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jaostr.hydromate.navigation.HydroMateNavigation
import com.jaostr.hydromate.presentation.theme.HydroMateTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HydroMateTheme {
                HydroMateNavigation()
            }
        }
    }
}
