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
        javaCompileOptions {
            annotationProcessorOptions { arguments["room.schemaLocation"] = "$projectDir/schemas" }
        }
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
    implementation(libs.tensorflow.lite)
    implementation(libs.retrofit)
    implementation(libs.okhttp)
    testImplementation(libs.mockwebserver)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    testImplementation(libs.junit)
    testImplementation(libs.json)
}
