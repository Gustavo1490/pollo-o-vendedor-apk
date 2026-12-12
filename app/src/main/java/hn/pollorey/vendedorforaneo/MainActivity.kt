package hn.pollorey.vendedorforaneo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import hn.pollorey.vendedorforaneo.core.theme.PolloReyTheme
import hn.pollorey.vendedorforaneo.ui.navigation.PolloReyRootApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as PolloReyApp).container
        setContent {
            PolloReyTheme {
                PolloReyRootApp(container = container)
            }
        }
    }
}
