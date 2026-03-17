plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.aryproject.yabp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.aryproject.yabp"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // RecyclerView (pour afficher liste de recherche / suggestions si besoin)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // NewPipeExtractor - dernière stable connue en mars 2026 → v0.26.0
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.26.0")

    // Media3 / ExoPlayer pour la lecture audio en background
    val media3Version = "1.9.2"  // stable février 2026 ; 1.10.0-rc01 existe mais reste sur stable
    implementation("androidx.media3:media3-exoplayer:$media3Version")
    implementation("androidx.media3:media3-session:$media3Version")     // MediaSession + notification controls
    implementation("androidx.media3:media3-common:$media3Version")      // utile pour compat
    // Optionnel mais très utile si tu veux une mini-player UI plus tard
    // implementation("androidx.media3:media3-ui:$media3Version")

    // Glide pour charger les miniatures (thumbnails) des vidéos YouTube
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Room (base de données locale) → pour historique + favoris plus tard
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    annotationProcessor("androidx.room:room-compiler:$roomVersion")
    // Si tu veux Room en Kotlin coroutines plus tard → ajoute aussi :
    // implementation("androidx.room:room-ktx:$roomVersion")

    // OkHttp pour les requêtes HTTP dans le Downloader
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.media3:media3-datasource-okhttp:${media3Version}")
}