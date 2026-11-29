plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "br.com.agendacar"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.com.agendacar"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"http://127.0.0.1:8080/agendacar-backend/api/\"")
    }
    buildFeatures { buildConfig = true }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

// O app de debug acessa a API local por 127.0.0.1. Antes de cada build,
// encaminha automaticamente a porta do emulador para o Tomcat do computador.
val reverseApiPort by tasks.registering(Exec::class) {
    group = "agendacar"
    description = "Encaminha a porta 8080 do emulador para a API local"
    val adb = androidComponents.sdkComponents.adb
    doFirst {
        commandLine(
            adb.get().asFile.absolutePath,
            "reverse",
            "tcp:8080",
            "tcp:8080"
        )
    }
}

tasks.configureEach {
    if (name == "preDebugBuild") {
        dependsOn(reverseApiPort)
    }
}
