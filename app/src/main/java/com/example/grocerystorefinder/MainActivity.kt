package com.example.grocerystorefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.grocerystorefinder.presentation.search.GrocerySearchScreen
import com.example.grocerystorefinder.presentation.search.SearchViewModel
import com.example.grocerystorefinder.ui.theme.GroceryStoreFinderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GroceryStoreFinderTheme {
                    val viewModel: SearchViewModel = hiltViewModel()
                    val state by viewModel.uiState.collectAsState()
                GrocerySearchScreen(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onStateSelected = viewModel::onStateSelected,
                    onErrorShown = viewModel::onErrorShown,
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