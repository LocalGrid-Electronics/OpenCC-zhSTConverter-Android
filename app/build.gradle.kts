plugins {
    alias(libs.plugins.android.application)
    // 应用 Compose 编译器插件
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "lkg.softwares.opencc.zhstcvt"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "lkg.softwares.opencc.zhstcvt"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // ✅ 修正 1：compose = true 必須放在 buildFeatures 裡，不能放在 buildTypes 裡
    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Sokkuri 的 OpenCC Kotlin 实现
    implementation("com.generalk1ng.sokkuri:sokkuri-runtime:0.2.1")

    // Material 3 (Compose 自带，确保版本)
    implementation(platform("androidx.compose:compose-bom:2025.06.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Activity 的 Compose 集成（setContent 函数需要）
    implementation("androidx.activity:activity-compose:1.10.1")

    // ✅ 修正 2：補上漏掉的右括號 )
    debugImplementation("androidx.compose.ui:ui-tooling")
}