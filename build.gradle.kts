plugins {
    kotlin("jvm")
    id("com.android.application") version "7.3.1" apply false
    id("com.android.library") version "7.3.1" apply false
    id("org.jetbrains.kotlin.android") version "1.8.0" apply false
    id("com.google.protobuf") version "0.8.18" apply false
}

buildscript {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

ext["compose_ui_version"] = "1.4.0"
ext["grpcVersion"] = "1.51.0" // need to wait for grpc kotlin to move past this
ext["grpcKotlinVersion"] = "1.3.0" // CURRENT_GRPC_KOTLIN_VERSION
ext["protobufVersion"] = "3.19.2"
ext["coroutinesVersion"] = "1.5.2"
