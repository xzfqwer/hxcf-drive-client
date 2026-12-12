plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.hxcf.drive"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.hxcf.drive"
        minSdk = 24
        targetSdk = 34
        versionCode = 42
        versionName = "4.5.3"
    }

    signingConfigs {
        create("release") {
            val ks = rootProject.file("release.keystore")
            val sp = System.getenv("HXCF_STORE_PASSWORD")
            val ka = System.getenv("HXCF_KEY_ALIAS")
            val kp = System.getenv("HXCF_KEY_PASSWORD")
            // 只有 keystore 和三项凭据都提供时才启用签名，否则走 unsigned
            if (ks.exists() && !sp.isNullOrBlank() && !ka.isNullOrBlank() && !kp.isNullOrBlank()) {
                storeFile = ks
                storePassword = sp
                keyAlias = ka
                keyPassword = kp
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // 凭据齐全才签名，否则产出 unsigned APK
            signingConfig = if (signingConfigs.getByName("release").storeFile != null)
                signingConfigs.getByName("release") else null
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui:1.9.0")
    implementation("androidx.compose.foundation:foundation:1.9.0")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
}



























