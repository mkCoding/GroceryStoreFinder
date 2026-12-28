package com.example.grocerystorefinder

import android.Manifest
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.grocerystorefinder.presentation.search.GrocerySearchScreen
import com.example.grocerystorefinder.presentation.search.SearchViewModel
import com.example.grocerystorefinder.ui.theme.GroceryStoreFinderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // only when the app is opened, not when scren rotes
        if(savedInstanceState == null){
            val splashEnd = SystemClock.uptimeMillis() + 1000
            splashScreen.setKeepOnScreenCondition { SystemClock.uptimeMillis()< splashEnd }
        }

        enableEdgeToEdge()
        setContent {
            GroceryStoreFinderTheme {
                    val viewModel: SearchViewModel = hiltViewModel()
                    val state by viewModel.uiState.collectAsState()

                    // With no remembered state, ask for location to select the user's own state
                    val locationPermission = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted -> if (granted) viewModel.onLocationAllowed() }
                    var hasAsked by rememberSaveable { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        if (!hasAsked && viewModel.needsCurrentState) {
                            hasAsked = true
                            locationPermission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    }

                GrocerySearchScreen(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onCountrySelected = viewModel::onCountrySelected,
                    onStateSelected = viewModel::onStateSelected,
                    onErrorShown = viewModel::onErrorShown,
                    onLoadMore = viewModel::onLoadMore,
                    onRetry = viewModel::onRetry,
                )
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
    GroceryStoreFinderTheme {
        Greeting("Android")
    }
}