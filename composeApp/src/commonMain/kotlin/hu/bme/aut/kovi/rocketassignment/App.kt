package hu.bme.aut.kovi.rocketassignment

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.LoginViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.screen.LoginScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.MainContainer
import hu.bme.aut.kovi.rocketassignment.ui.theme.RocketAssignmentTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(
    sessionManager: SessionManager = koinInject(),
    onExitClick: () -> Unit = { }
) {
    RocketAssignmentTheme {

        val globalUserId by sessionManager.loggedInUserId.collectAsState()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (globalUserId == null) {
                LoginScreen()
            } else {
                val storeOwner = remember(globalUserId) {
                    object : ViewModelStoreOwner {
                        override val viewModelStore = ViewModelStore()
                    }
                }
                DisposableEffect(storeOwner) {
                    onDispose { storeOwner.viewModelStore.clear() }
                }
                CompositionLocalProvider(LocalViewModelStoreOwner provides storeOwner) {
                    MainContainer(onExitClick = onExitClick)
                }
            }
        }
    }
}