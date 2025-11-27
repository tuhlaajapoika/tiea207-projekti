// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Use aliases defined in libs.versions.toml, build file inherits versions.
    // Plugins don't need to be applied here as this is root project.
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.androidx.room) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.secrets.gradle.plugin) apply false
}