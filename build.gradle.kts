// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
val buildToolsVersion by extra("36.0.0")
val includeInApk by extra(true)
val includeInBundle by extra(includeInApk)
