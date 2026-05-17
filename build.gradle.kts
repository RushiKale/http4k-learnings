import java.time.LocalDateTime

plugins {
    idea
    application
    id("project-report")
    java
    alias(libs.plugins.gradle.kotlin.jvm)
    alias(libs.plugins.http4kSn)
}

val javaVersion = JavaVersion.VERSION_21

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion.majorVersion)
    }
}

java {
    consistentResolution {
        useCompileClasspathVersions()
    }
}

project.group = "com.springernature"
project.version = System.getenv("BUILD_VERSION") ?: (System.getenv("GIT_REVISION") ?: "SNAPSHOT")

layout.buildDirectory = File("target")

sourceSets {
    main {
        resources {
            srcDir("src/main/frontend/generated")
            srcDir("src/main/frontend/handlebars")
                .exclude(
                    // Excludes template tests
                    "**/__tests__/**",
                    // Excludes test fixtures
                    "**/__contexts__/**"
                )
        }
    }
}

tasks {
    test {
        exclude("**/*IntegrationTest*")
    }

    register<Test>("integrationTest") {
        inputs.property("integration.date", LocalDateTime.now())
        include("**/*IntegrationTest*")
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    withType<Test> {
        testLogging {
            events(org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED)
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }

        useJUnitPlatform()
        maxParallelForks = 2
        // Forked processes like GradleWorkerMain for tests won"t steal focus!
        jvmArgs = listOf("-Djava.awt.headless=true")
    }

    val runningInCi = System.getenv("RUNNING_IN_CI") == "true"
    val useLocalNode = System.getenv("HOT_RELOAD_ROOT_DIRECTORY") != null
    val frontendBuildScript = if (runningInCi || useLocalNode) "build" else "build-with-docker"

    val frontendPath = "src/main/frontend"
    val targetPath = "$frontendPath/generated"

    val buildFrontendResources by registering(Exec::class) {
        inputs.dir(frontendPath)
        outputs.dir(targetPath)

        executable = "bash"
        setArgs(listOf("-c", "${project.projectDir}/$frontendPath/$frontendBuildScript"))
    }

    val testFrontendResources by registering(Exec::class) {
        dependsOn(buildFrontendResources)

        executable = "bash"
        setArgs(listOf("-c", "${project.projectDir}/$frontendPath/$frontendBuildScript test"))
    }

    // Example how to not run the frontend tasks when running CDCs
    //    gradle.taskGraph.whenReady {
    //        if (this.hasTask(":cdcTest")) {
    //            buildFrontendResources.configure { enabled = false }
    //            testFrontendResources.configure { enabled = false }
    //        }
    //    }

    processResources {
        dependsOn(buildFrontendResources)
    }

    test {
        dependsOn(testFrontendResources)
    }

    withType<Tar> { enabled = false }

    withType<AbstractArchiveTask> {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }

    withType<Jar> {
        manifest {
            attributes["Implementation-Title"] = project.name
            attributes["Implementation-Version"] = project.version
            attributes["Implementation-Vendor"] = "Springer Nature"
            attributes["Implementation-Vendor-Id"] = project.group
            attributes["Git-Repository"] = "https://github.com/springernature/http4k-sn-template"
            attributes["Main-Class"] = application.mainClass
            attributes["Git-Revision"] =
                if (System.getenv("GIT_REVISION") != null && System.getenv("GIT_REVISION").trim().isNotEmpty()) {
                    System.getenv("GIT_REVISION")
                } else {
                    "SNAPSHOT"
                }
        }
    }

    withType<Zip> {
        archiveFileName = "${project.name}.zip"
    }
}

idea {
    project {
        jdkName = javaVersion.majorVersion
        languageLevel = org.gradle.plugins.ide.idea.model.IdeaLanguageLevel(javaVersion)
    }
}

application {
    mainClass = "com.springernature.http4k.template.MainKt"
}

dependencies {
    implementation(libs.http4kSn)
    implementation(libs.http4kTemplateHandlebars)
    implementation(libs.snElementsClient)

    testImplementation(libs.bundles.test)
}
