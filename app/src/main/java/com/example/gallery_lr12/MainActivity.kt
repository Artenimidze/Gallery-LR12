package com.example.gallery_lr12

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.gallery_lr12.data.DogRepository
import com.example.gallery_lr12.ui.screens.BreedDetailScreen
import com.example.gallery_lr12.ui.screens.BreedListScreen
import com.example.gallery_lr12.ui.screens.FavoriteScreen
import com.example.gallery_lr12.ui.DetailRoute
import com.example.gallery_lr12.ui.FavoriteRoute
import com.example.gallery_lr12.ui.ListRoute
import com.example.gallery_lr12.ui.theme.GalleryLR12Theme
import com.example.gallery_lr12.ui.viewModel.BreedDetailViewModel
import com.example.gallery_lr12.ui.viewModel.BreedListViewModel
import com.example.gallery_lr12.ui.viewModel.FavoriteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GalleryLR12Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

class Navigator(
    private val backStack: NavBackStack<NavKey>
) {
    /** Перейти на новый экран, добавив ключ в конец стека. */
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    /** Вернуться на предыдущий экран. */
    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
}

@Composable
fun DogApp(repository: DogRepository) {
    val backStack = rememberNavBackStack(ListRoute)
    val navigator = remember { Navigator(backStack) }

    NavDisplay(
        backStack = backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            rememberViewModelStoreNavEntryDecorator() // Обязательно для ViewModel в Nav3
        ),
        entryProvider = { key ->
            when (key) {
                is ListRoute -> NavEntry(key) {
                    val vm: BreedListViewModel = viewModel(
                        factory = BreedListViewModel.factory(repository)
                    )
                    BreedListScreen(
                        viewModel = vm,
                        onBreedClick = { id -> navigator.navigate(DetailRoute(id)) },
                        onFavClick = { navigator.navigate(FavoriteRoute) }
                    )
                }
                is DetailRoute -> NavEntry(key) {
                    val vm: BreedDetailViewModel = viewModel(
                        factory = BreedDetailViewModel.factory(repository, key.breedId)
                    )
                    BreedDetailScreen(viewModel = vm, onBack = { navigator.goBack() })
                }
                is FavoriteRoute -> NavEntry(key) {
                    val vm: FavoriteViewModel = viewModel(
                        factory = FavoriteViewModel.factory(repository)
                    )
                    FavoriteScreen(viewModel = vm, onBreedClick = { id -> navigator.navigate(
                        DetailRoute(id)
                    ) })
                }
                else -> error("Unknown route: $key")
            }
        }
    )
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
    GalleryLR12Theme {
        Greeting("Android")
    }
}