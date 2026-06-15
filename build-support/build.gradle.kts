plugins {
  `kotlin-dsl`
  `java-gradle-plugin`
}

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

dependencies {
  add("compileOnly", kotlin("gradle-plugin"))
  add("compileOnly", kotlin("gradle-plugin-api"))
}

gradlePlugin {
  plugins {
    create("build-support") {
      id = "build-support"
      implementationClass = "BuildSupport"
    }
  }
}

dependencies {
  implementation(libs.kotlin.gradle.plugin)
}
