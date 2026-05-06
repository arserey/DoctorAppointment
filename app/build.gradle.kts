plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.doctorappointment"
    compileSdk = 36  // Было 34, меняем на 36

    defaultConfig {
        applicationId = "com.example.doctorappointment"
        minSdk = 24
        targetSdk = 36  // Рекомендуется обновить targetSdk тоже
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation(libs.bundles.androidx)
    implementation(libs.bundles.materialBundle)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}