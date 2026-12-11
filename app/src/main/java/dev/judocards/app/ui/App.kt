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
import androidx.compose.ui.res.stringResource
import dev.judocards.app.data.Store
import dev.judocards.app.ui.screens.CardsScreen
import dev.judocards.app.ui.screens.HomeScreen
import dev.judocards.app.ui.screens.ReferenceScreen
import dev.judocards.app.ui.screens.TestScreen

private enum class Tab(val labelRes: Int) {
    HOME(dev.judocards.app.R.string.nav_home),
    CARDS(dev.judocards.app.R.string.nav_cards),
    REFERENCE(dev.judocards.app.R.string.nav_reference),
    TEST(dev.judocards.app.R.string.nav_test),
}

@Composable
fun AppRoot(store: Store) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = Tab.entries

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, t ->
                    val label = stringResource(t.labelRes)
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = {
                            when (t) {
                                Tab.HOME -> Icon(Icons.Rounded.Home, contentDescription = label)
                                Tab.CARDS -> Icon(Icons.Rounded.Check, contentDescription = label)
                                Tab.REFERENCE -> Icon(Icons.AutoMirrored.Rounded.List, contentDescription = label)
                                Tab.TEST -> Icon(Icons.Rounded.Star, contentDescription = label)
                            }
                        },
                        label = { Text(label) },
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