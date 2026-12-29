// settings.gradle.kts

pluginManagement {
    repositories {
        gradlePluginPortal {
            content {
                // includeGroupByRegex("com.gradle.*")
                // excludeGroupByRegex("org.apache.*")
            }
        }
        mavenCentral {
            content {
                // includeGroupByRegex("org.apache.*")
                // excludeGroupByRegex("com.gradle.*")
            }
        }
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    versionCatalogs {
        create("buildSrc") {
            from(files("gradle/libs.versions.toml"))
        }
    }
    repositories {
        google()
        mavenCentral()
        mavenLocal()
    }
}

// This only works when publishing locally.
rootProject.name = "agconnect-publishing-gradle-plugin"
