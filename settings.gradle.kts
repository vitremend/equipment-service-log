pluginManagement {
    repositories {
        maven { url = uri("https://aliyun.com") }
        maven { url = uri("https://aliyun.com") }
        maven { url = uri("https://aliyun.com") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://aliyun.com") }
        maven { url = uri("https://aliyun.com") }
        google()
        mavenCentral()
    }
}

rootProject.name = "EquipmentServiceLog"
include(":app")
