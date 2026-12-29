plugins {
    id("com.android.application")
}

android {
    namespace = "com.gambitcoach.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gambitcoach.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    packaging {
        resources.excludes += setOf("META-INF/spring.schemas", "META-INF/spring.handlers", "META-INF/spring.tooling")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}


dependencies {
    implementation(project(":core-chess"))
    implementation(project(":core-engine"))
    implementation(project(":core-db"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.01.01"))
    implementation("androidx.compose.material3:material3")
}
