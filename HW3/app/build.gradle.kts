plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ru.student.pledge"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ru.student.pledge.team"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.9.7")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

// Проверки экранов запускаются отдельно, чтобы обычная сборка не загружала Robolectric.
if (providers.gradleProperty("uiTests").isPresent) {
    android.testOptions.unitTests.isIncludeAndroidResources = true
    android.sourceSets.getByName("test").kotlin.srcDir("src/uiTest/java")
    dependencies {
        testImplementation("org.robolectric:robolectric:4.18.1")
        testImplementation("androidx.compose.ui:ui-test-junit4:1.11.0")
    }
    tasks.withType<Test>().configureEach {
        maxHeapSize = "1700m"
        systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    }
}
