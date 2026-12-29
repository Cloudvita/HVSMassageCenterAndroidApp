package com.hanumanvyayamshala.satyamassage

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hanumanvyayamshala.satyamassage.ui.navigation.AppNavHost
import com.hanumanvyayamshala.satyamassage.ui.theme.SatyaMassageTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app always uses its light, sandalwood theme, so force dark system-bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            SatyaMassageTheme {
                AppNavHost()
            }
        }
    }
}
