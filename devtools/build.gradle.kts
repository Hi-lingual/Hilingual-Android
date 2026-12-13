import com.hilingual.buildlogic.setNamespace

plugins {
    alias(libs.plugins.hilingual.android.presentation)
}

android {
    setNamespace("devtools")
}

dependencies {
    implementation(projects.core.network)
    implementation(projects.core.notification)
    implementation(projects.data.auth)
    implementation(projects.data.notification)
    implementation(projects.data.onboarding)
}
