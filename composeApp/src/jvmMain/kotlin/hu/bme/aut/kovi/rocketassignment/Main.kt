package hu.bme.aut.kovi.rocketassignment

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import hu.bme.aut.kovi.rocketassignment.di.initKoin
import org.koin.core.context.GlobalContext

fun main() = application {

    if (GlobalContext.getOrNull() == null) {
        initKoin()
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "RocketAssignment - Projekt Menedzser",
        state = rememberWindowState()
    ) {
        App(onExitClick = ::exitApplication)
    }
}