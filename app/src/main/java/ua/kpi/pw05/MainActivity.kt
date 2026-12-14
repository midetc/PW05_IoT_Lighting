package ua.kpi.pw05

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ua.kpi.pw05.ui.theme.PW05Theme
import ua.kpi.pw05.ui.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PW05Theme {
                AppNavHost()
            }
        }
    }
}
