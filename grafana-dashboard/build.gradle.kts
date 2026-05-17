plugins {
    application
    kotlin("jvm")
}

val javaVersion = JavaVersion.VERSION_21

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion.majorVersion)
    }
}

application {
    mainClass = "com.springernature.http4k.template.MainKt"
}

layout.buildDirectory = File("target")

dependencies {
    implementation(libs.grafanarama)
}

tasks {
    withType<Jar> {
        manifest {
            attributes["Main-Class"] = application.mainClass
        }
    }
}
