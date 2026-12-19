pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    maven("https://jitpack.io")
  }
}

rootProject.name = "Dialer Vault"

include(":app")
include(":Bcore", ":black-reflection", ":compiler")

project(":Bcore").projectDir = file("third_party/nyxia/Bcore")
project(":black-reflection").projectDir = file("third_party/nyxia/black-reflection")
project(":compiler").projectDir = file("third_party/nyxia/compiler")
