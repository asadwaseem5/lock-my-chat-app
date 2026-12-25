plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.lockmychat.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.lockmychat.app"
        minSdk = 26; targetSdk = 36
        versionCode = 2; versionName = "1.1.0"
    }
    val ks = System.getenv("KEYSTORE_FILE")
    if (ks != null) signingConfigs.create("release") {
        storeFile = file(ks); storeType = "pkcs12"; keyAlias = "upload"
        storePassword = System.getenv("KEY_PASSWORD"); keyPassword = System.getenv("KEY_PASSWORD")
    }
    buildTypes { getByName("release") { signingConfig = signingConfigs.findByName("release") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.biometric:biometric:1.1.0")
}
