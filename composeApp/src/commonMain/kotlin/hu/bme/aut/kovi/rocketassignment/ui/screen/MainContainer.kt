package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.LoginViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.WideScreenNavigationRail
import hu.bme.aut.kovi.rocketassignment.ui.components.SmallScreenNavigationBar
import hu.bme.aut.kovi.rocketassignment.ui.navigation.NavigationAgent
import hu.bme.aut.kovi.rocketassignment.ui.navigation.mainNavigationItems
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(
    userViewModel: UserViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject(),
    onExitClick: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val userState by userViewModel.uiState.collectAsState()
    val loggedInUserId = sessionManager.loggedInUserId.collectAsState()

    LaunchedEffect(loggedInUserId.value) {
        userViewModel.loadCurrentUserProfile()
    }

    if(userState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.primary
            )
        }
    } else if(userState.user != null) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val isWideScreen = maxWidth > 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    WideScreenNavigationRail(
                        currentRoute = currentRoute,
                        navController = navController,
                        isConsultant = userState.user is Consultant,
                        onExitClick = onExitClick
                    )
                }

                Scaffold(
                    modifier = Modifier
                        .weight(1f)
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = mainNavigationItems.find { it.route == currentRoute }?.label ?: "RocketProject",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                                titleContentColor = MaterialTheme.colorScheme.onBackground,
                                actionIconContentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            scrollBehavior = scrollBehavior
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            SmallScreenNavigationBar(
                                currentRoute = currentRoute,
                                navController = navController,
                                isConsultant = userState.user is Consultant
                            )
                        }
                    }
                ) { paddingValues ->
                    NavigationAgent(
                        navController = navController,
                        paddingValues = paddingValues
                    )
                }
            }
        }
    } else if(userState.error != null) {
        Text(
            text = "Hiba történt a bejelentkezéskor: ${userState.error}"
        )
    }
}