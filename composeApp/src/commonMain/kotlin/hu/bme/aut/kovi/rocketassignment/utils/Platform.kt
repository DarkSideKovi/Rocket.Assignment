package hu.bme.aut.kovi.rocketassignment.utils

enum class PlatformType {
    ANDROID, IOS, DESKTOP
}

expect fun currentPlatform(): PlatformType