plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android {
    namespace = "com.zbinmy.tvcad"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zbinmy.tvcad"
        minSdk = 24
        targetSdk = 35
        versionCode = 100
        versionName = "1.0.0"
    }
    signingConfigs {
        create("release") {
            val ks = System.getenv("TVCAD_KEYSTORE_PATH")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("TVCAD_STORE_PASSWORD")
                keyAlias = System.getenv("TVCAD_KEY_ALIAS")
                keyPassword = System.getenv("TVCAD_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
}
