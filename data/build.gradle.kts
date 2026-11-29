plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.pocketpcworkshop.data"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
    sourceSets {
        getByName("test").resources.directories.add("src/main/assets")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":domain"))
    testImplementation(libs.junit)
    testImplementation(libs.json)
}
