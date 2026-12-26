pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        // Repositório oficial da API legada do Xposed (usada pelo Vector).
        maven { url = uri("https://api.xposed.info/") }
    }
}

rootProject.name = "WattpadLiquidGlassVector"
include(":app")
