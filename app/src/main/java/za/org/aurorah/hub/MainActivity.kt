package za.org.aurorah.hub

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import za.org.aurorah.hub.ui.AurorahTheme
import za.org.aurorah.hub.ui.RootNav

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate, signedIn=${vm.signedIn}")
        if (vm.signedIn) vm.refresh()
        setContent {
            val dark by vm.darkMode.collectAsState()
            AurorahTheme(dark) { RootNav(vm) }
        }
    }
}
