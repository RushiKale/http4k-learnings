//if (System.getenv("ARTIFACTORY_USERNAME") == null || System.getenv("ARTIFACTORY_USERNAME").trim().isEmpty()
//    || System.getenv("ARTIFACTORY_PASSWORD") == null || System.getenv("ARTIFACTORY_PASSWORD").trim().isEmpty()
//) {
//    throw GradleException("Environment variables ${System.getenv("ARTIFACTORY_USERNAME") } and ${System.getenv("ARTIFACTORY_PASSWORD") } must be set for dependency resolution to work. See https://github.com/springernature/oscar/wiki/development for details.")
//}

rootProject.name = "http4k-sn-webapp-template"

// include(":grafana-dashboard")

val useRemoteBuildCache = System.getenv("RUNNING_IN_CI") == "true"

buildCache {
    local {
        isEnabled = !useRemoteBuildCache
    }
    remote<HttpBuildCache> {
        isEnabled = useRemoteBuildCache
        url = uri("https://gradle-cache.halfpipe.io/cache/")
        isPush = true
    }
}

pluginManagement {
    repositories {
        maven {
            url = uri("https://springernature.jfrog.io/artifactory/libs-release/")
            credentials {
                username = System.getenv("ARTIFACTORY_USERNAME")
                password = System.getenv("ARTIFACTORY_PASSWORD")
            }

            mavenContent { releasesOnly() }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        maven {
            url = uri("https://springernature.jfrog.io/artifactory/libs-release/")
            credentials {
                username = System.getenv("ARTIFACTORY_USERNAME")
                password = System.getenv("ARTIFACTORY_PASSWORD")
            }

            mavenContent { releasesOnly() }
        }
        mavenCentral() {
            mavenContent {
                releasesOnly()
            }
        }
    }
}
