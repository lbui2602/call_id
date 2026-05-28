import java.time.LocalDate
import java.time.format.DateTimeFormatter.ofPattern

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.android.hilt)
    alias(libs.plugins.google.service)
    alias(libs.plugins.firebase.crashlytics)
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
    alias(libs.plugins.kotlin.parcelize)

}
android {

    namespace = "com.callerid.call.blocker.security"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.callerid.call.blocker.security"
        minSdk = 24
        targetSdk = 36
        versionCode = 101
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val formattedDate = LocalDate.now().format(ofPattern("MM.dd.yyyy"))
        setProperty(
            "archivesBaseName",
            "App446y_CallerID_${versionCode}_${formattedDate}"
        )

    }
    buildTypes {
        release {
//            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    flavorDimensions.add("default")
    productFlavors {
        create("develop") {
            buildConfigField("Long", "MINIMUM_FETCH", "5L")
        }

        create("production") {
            buildConfigField("Long", "MINIMUM_FETCH", "3600L")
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(project(":commons"))
    implementation(libs.firebase.database.ktx)
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.glide)
    implementation(libs.balloon)

    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    kapt(libs.kotlinx.metadata.jvm)
    // define a BOM and its version
    implementation(platform(libs.okhttp.bom))

    // define any required OkHttp artifacts without version
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)

    // Retrofit for networking
    implementation(libs.retrofit)
    implementation(libs.retrofit2.kotlin.coroutines.adapter)
    implementation(libs.converter.gson)
    implementation(libs.converter.moshi)

    //Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.firebase.messaging.ktx)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.firebase.crashlytics.ktx)
    implementation(libs.firebase.config)
    implementation(libs.firebase.analytics)


    // Add the dependency for the Firebase Authentication library
    implementation(libs.firebase.auth.ktx)

    // Add the dependency for Google Sign-In
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    implementation(libs.indicator.fast.scroll)
//    implementation(libs.libphonenumber.android) // Sẽ bỏ
    implementation(libs.libphonenumber)
//    implementation("com.github.google.libphonenumber:common-build:v8.13.53")
    implementation(libs.eventbus)
    implementation(libs.ssp.android)
    implementation(libs.sdp.android)
    implementation(libs.indicator)
    implementation(libs.image.circle.view)

    //Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    implementation(libs.recyclerView.fastScroller)
    implementation(libs.android.smsmms)
    implementation(libs.ez.vcard)
    implementation(libs.lottie)
    implementation(libs.play.services.auth)
    implementation("com.daimajia.androidanimations:library:2.4@aar")
    implementation("com.daimajia.easing:library:2.3@aar")
    implementation("com.timehop.stickyheadersrecyclerview:library:0.4.3")
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.ccp)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.review)
    implementation(libs.review.ktx)
    implementation(libs.app.update)

    //ads
    implementation(libs.ads)
    implementation(libs.shimmer)

    // Fb skd
    implementation(libs.facebook)
    implementation(libs.facebook.android.sdk)

    implementation(libs.play.services.ads)
    implementation("com.github.razaghimahdi:Android-Loading-Dots:1.3.2")
    implementation(libs.installreferrer)

    implementation("com.github.yshrsmz:KeyboardVisibilityEvent:v3.0.0-RC2")

    implementation("com.github.Dimezis:BlurView:version-3.2.0")
}