package com.example.praticazero

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.praticazero.ui.theme.PraticaZeroTheme
import com.example.praticazero.ui.nav.BottomNavBar
import com.example.praticazero.ui.nav.BottomNavItem
import com.example.praticazero.ui.nav.MainNavHost
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.praticazero.ui.CityDialog
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.praticazero.api.WeatherService
import com.example.praticazero.db.fb.FBDatabase
import com.example.praticazero.monitor.ForecastMonitor
import com.example.praticazero.ui.CityDialogViewModel
import com.example.praticazero.ui.CityDialogViewModelFactory
import com.example.praticazero.ui.model.City
import com.example.praticazero.ui.nav.Route
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.praticazero.db.local.LocalDatabase
import com.example.praticazero.repo.Repository

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val fbDB = remember { FBDatabase() }
            val uid = Firebase.auth.currentUser?.uid
            val localDB = remember { LocalDatabase(this, "cities_$uid.db") }
            val repository = remember { Repository(fbDB, localDB) }
            val weatherService = remember { WeatherService(this) }
            val forecastMonitor = remember { ForecastMonitor(this) }
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.MainViewModelFactory(repository, weatherService, forecastMonitor))
            val cityDialogViewModel: CityDialogViewModel = viewModel(
                factory = CityDialogViewModelFactory(weatherService))
            val user = viewModel.user.collectAsStateWithLifecycle(null).value
            DisposableEffect(Unit) {
                val listener = Consumer<Intent> { intent ->
                    viewModel.city = intent.getStringExtra("city")
                    viewModel.page = Route.Home
                }
                addOnNewIntentListener(listener)
                onDispose { removeOnNewIntentListener(listener) }
            }

            var showDialog by remember { mutableStateOf(false) }
            val navController = rememberNavController()
            LaunchedEffect(viewModel.page) {
                val atual = navController.currentDestination
                if (atual?.hasRoute(viewModel.page::class) != true) {
                    navController.navigate(viewModel.page) {
                        navController.graph.startDestinationRoute?.let {
                            popUpTo(it) { saveState = true }
                            restoreState = true
                        }
                        launchSingleTop = true
                    }
                }
            }
            val currentRoute = navController.currentBackStackEntryAsState()
            val showButton = currentRoute.value?.destination?.hasRoute(Route.List::class) == true
            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()) {}
            LaunchedEffect(Unit) {
                launcher.launch(arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.POST_NOTIFICATIONS))
            }
            PraticaZeroTheme {
                if (showDialog) CityDialog(
                    onDismiss = { showDialog = false },
                    onConfirm = { city ->
                        if (city.name.isNotBlank()) {
                            if (city.location != null) viewModel.addCity(city)
                            else viewModel.addCity(city.name)
                        }
                        showDialog = false }, viewModel = cityDialogViewModel)
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                val userName = user?.name ?: "Usuário"
                                Text("Bem-vindo/a $userName")
                            },
                            actions = {
                                IconButton( onClick = { Firebase.auth.signOut() } ) {
                                    Icon(
                                        imageVector =
                                            Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = "Sair"
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        val items = listOf(
                            BottomNavItem.HomeButton,
                            BottomNavItem.ListButton,
                            BottomNavItem.MapButton,
                        )
                        BottomNavBar(viewModel = viewModel, items = items)
                    },
                    floatingActionButton = {
                        if (showButton) {
                            FloatingActionButton(onClick = { showDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Adicionar")
                            }
                        }
                    }

                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        launcher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION))
                        MainNavHost(navController = navController, viewModel = viewModel)
                    }
                }
            }

        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PraticaZeroTheme {
        Greeting("Android")
    }
}

private fun Context.finish() {
    TODO("Not yet implemented")
}
