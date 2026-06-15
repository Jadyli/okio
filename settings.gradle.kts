pluginManagement {
  includeBuild("build-support")
  repositories {
    maven {
      name = "aliyun"
      setUrl("https://packages.aliyun.com/66b7f208953179b1ec5f5db8/maven/2486646-snapshot-3qr5na")
      credentials {
        username = "66b7e3a18043c5959c0c01e2"
        password = "no2udBiPX]2("
      }
    }
    maven { setUrl("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
    maven { setUrl("https://maven.aliyun.com/repository/public") }
    gradlePluginPortal()
    mavenCentral()
    google()
  }
}

dependencyResolutionManagement {
  repositories {
    maven {
      name = "aliyun"
      setUrl("https://packages.aliyun.com/66b7f208953179b1ec5f5db8/maven/2486646-snapshot-3qr5na")
      credentials {
        username = "66b7e3a18043c5959c0c01e2"
        password = "no2udBiPX]2("
      }
    }
    maven { setUrl("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
    maven { setUrl("https://maven.aliyun.com/repository/public") }
    mavenCentral()
    google()
  }
}

rootProject.name = "okio-parent"

includeBuild("build-support")

include(":okio")
include(":okio-bom")
include(":okio-fakefilesystem")
include(":okio-testing-support")

// Android test app is not part of the Kuikly internal artifact build.

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
