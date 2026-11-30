import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Signing secrets live outside the repo, in ~/.config/loyalty-demo
val signing = Properties().apply {
    val file = File(System.getProperty("user.home"), ".config/loyalty-demo/signing.properties")
    if (file.exists()) file.inputStream().use(::load)
}

android {
    namespace = "com.ahmedhegazy.loyaltydemo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ahmedhegazy.loyaltydemo"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1-demo"
    }

    signingConfigs {
        create("release") {
            if (signing.isNotEmpty()) {
                storeFile = file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // R8: shrink, obfuscate and optimize the code; drop unused resources
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.zxing.core)
    implementation(libs.mlkit.barcode)

    testImplementation(libs.junit)
}
