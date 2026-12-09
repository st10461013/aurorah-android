package za.org.aurorah.hub.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*
import za.org.aurorah.hub.AppViewModel

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Default.Home),
    Tab("volunteer", "Volunteer", Icons.Default.Favorite),
    Tab("help", "Get help", Icons.Default.Info),
    Tab("donate", "Donate", Icons.Default.ShoppingCart),
    Tab("settings", "Settings", Icons.Default.Settings)
)

/** Top-level navigation: auth graph when signed out, bottom-tab app when signed in. */
@Composable
fun RootNav(vm: AppViewModel) {
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) { vm.message?.let { snack.showSnackbar(it); vm.message = null } }

    Scaffold(snackbarHost = { SnackbarHost(snack) }) { pad ->
        if (!vm.signedIn) {
            val nav = rememberNavController()
            NavHost(nav, startDestination = "login", modifier = Modifier.padding(pad)) {
                composable("login") { LoginScreen(vm) { nav.navigate("register") } }
                composable("register") { RegisterScreen(vm) { nav.popBackStack() } }
            }
        } else {
            val nav = rememberNavController()
            val current = nav.currentBackStackEntryAsState().value?.destination?.route
            Scaffold(
                modifier = Modifier.padding(pad),
                bottomBar = {
                    NavigationBar {
                        tabs.forEach { t ->
                            NavigationBarItem(
                                selected = current == t.route, label = { Text(t.label) },
                                icon = { Icon(t.icon, contentDescription = t.label) },
                                onClick = { nav.navigate(t.route) { launchSingleTop = true; popUpTo("home") } }
                            )
                        }
                    }
                }
            ) { inner ->
                NavHost(nav, startDestination = "home", modifier = Modifier.padding(inner)) {
                    composable("home") { HomeScreen(vm) }
                    composable("volunteer") { VolunteerScreen(vm) }
                    composable("help") { HelpScreen(vm) }
                    composable("donate") { DonateScreen(vm) }
                    composable("settings") { SettingsScreen(vm) { nav.navigate("support") } }
                    composable("support") { SupportScreen() }
                }
            }
        }
    }
}
