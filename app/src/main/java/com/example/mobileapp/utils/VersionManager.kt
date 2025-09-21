package com.example.mobileapp.utils

object VersionManager {
    const val VERSION = "1.1.2"
    const val BUILD_NUMBER = 14
    const val VERSION_NAME = "v$VERSION (Build $BUILD_NUMBER)"
    
    fun getVersionInfo(): String {
        return "Личные финансы $VERSION_NAME"
    }
    
    fun getBuildInfo(): String {
        return "Build: $BUILD_NUMBER | Version: $VERSION"
    }
}
