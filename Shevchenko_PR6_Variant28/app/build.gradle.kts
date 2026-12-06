plugins {
    alias(libs.plugins.android.application)
}
android {
    namespace = "com.example.pr_shevchenko"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.example.pr_shevchenko"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity)
}
