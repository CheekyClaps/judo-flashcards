package dev.judocards.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.judocards.app.data.Store
import dev.judocards.app.ui.screens.CardsScreen
import dev.judocards.app.ui.screens.HomeScreen
import dev.judocards.app.ui.screens.ReferenceScreen
import dev.judocards.app.ui.screens.TestScreen

private enum class Tab(val label: String) {
    HOME("HOME"),
    CARDS("CARDS"),
    REFERENCE("REFERENCE"),
    TEST("TEST"),
}

@Composable
fun AppRoot(store: Store) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = Tab.entries

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, t ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = {
                            when (t) {
                                Tab.HOME -> Icon(Icons.Rounded.Home, contentDescription = t.label)
                                Tab.CARDS -> Icon(Icons.Rounded.Check, contentDescription = t.label)
                                Tab.REFERENCE -> Icon(Icons.AutoMirrored.Rounded.List, contentDescription = t.label)
                                Tab.TEST -> Icon(Icons.Rounded.Star, contentDescription = t.label)
                            }
                        },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (tabs[tab]) {
            Tab.HOME -> HomeScreen(store, contentModifier, onQuickStart = { tab = it })
            Tab.CARDS -> CardsScreen(store, contentModifier)
            Tab.REFERENCE -> ReferenceScreen(store, contentModifier)
            Tab.TEST -> TestScreen(store, contentModifier, onQuickStart = { tab = it })
        }
    }
}