pluginManagement {
    repositories {
        
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://mirrors.cloud.tencent.com/google/")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-central/")

    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://mirrors.tencent.com/nexus/repository/maven-public/")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://mirrors.aliyun.com/repository/central")
        maven("https://androidx.dev/snapshots/latest/artifacts/repository")
    }
}

rootProject.name = "cander"
include(":app")