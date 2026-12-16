import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.astraj.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.astraj.launcher"
        minSdk = 26
        targetSdk = 33 // Android 13 on FOR-X XA-467
        versionCode = 10
        versionName = "1.1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystoreProps = Properties()
            val propsFile = rootProject.file("keystore.properties")
            if (propsFile.exists()) {
                propsFile.inputStream().use { keystoreProps.load(it) }
            }

            val keystorePath = System.getenv("KEYSTORE_PATH")
                ?: keystoreProps.getProperty("storeFile")
            val keystorePassword = System.getenv("KEYSTORE_PASSWORD")
                ?: keystoreProps.getProperty("storePassword")
            val alias = System.getenv("KEY_ALIAS")
                ?: keystoreProps.getProperty("keyAlias")
            val aliasPassword = System.getenv("KEY_PASSWORD")
                ?: keystoreProps.getProperty("keyPassword")

            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
            }
            storePassword = keystorePassword
            keyAlias = alias
            keyPassword = aliasPassword
        }
    }

    buildTypes {
        val releaseConfig = signingConfigs.getByName("release")
        val hasReleaseKeystore = releaseConfig.storeFile?.exists() == true &&
            !releaseConfig.storePassword.isNullOrBlank() &&
            !releaseConfig.keyAlias.isNullOrBlank() &&
            !releaseConfig.keyPassword.isNullOrBlank()

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = if (hasReleaseKeystore) {
                releaseConfig
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
            if (hasReleaseKeystore) {
                signingConfig = releaseConfig
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.compose.material.icons.extended)
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")

    debugImplementation(libs.androidx.ui.tooling)
    testImplementation("junit:junit:4.13.2")
}
