pluginManagement {
    repositories {
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "ntm-reels-next"

include("platforms:neoforge-26.2")
include("platforms:neoforge-26.3")
include("platforms:fabric-26.2")
include("platforms:fabric-26.3")
