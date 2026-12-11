package dev.judocards.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.judocards.app.ui.AppRoot
import dev.judocards.app.ui.theme.JudoTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrap(base, LocaleHelper.savedTag(base)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val store = (application as JudoApp).store
            val state by store.state.collectAsState()
            JudoTheme(mode = state.themeMode) {
                AppRoot(store)
            }
        }
    }
}