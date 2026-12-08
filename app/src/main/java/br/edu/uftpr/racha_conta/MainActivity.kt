package br.edu.uftpr.racha_conta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.uftpr.racha_conta.ui.theme.RachaContaTheme
import br.edu.uftpr.racha_conta.view.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RachaContaTheme {
                AppNavHost()
            }
        }
    }
}