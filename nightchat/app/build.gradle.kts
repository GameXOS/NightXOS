plugins {
 id("com.android.application") version "8.7.3"
 id("org.jetbrains.kotlin.android") version "2.0.21"
 id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}
android {
 namespace = "org.gamexos.nightchat"
 compileSdk = 35
 defaultConfig { applicationId = "org.gamexos.nightchat"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.1"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation("androidx.test:runner:1.6.2")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 implementation("androidx.activity:activity-compose:1.9.3")
 implementation("androidx.compose.material3:material3:1.3.1")
}
