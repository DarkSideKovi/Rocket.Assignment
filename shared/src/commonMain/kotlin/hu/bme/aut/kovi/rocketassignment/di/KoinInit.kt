package hu.bme.aut.kovi.rocketassignment.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module

fun initKoin(additionalModules: List<Module> = emptyList()) {
    startKoin {
        modules(additionalModules + appModule)
    }
}