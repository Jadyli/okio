/*
 * Copyright (C) 2023 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.kotlin.dsl.get
import org.jetbrains.kotlin.gradle.dsl.JsModuleKind.MODULE_UMD
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

fun KotlinMultiplatformExtension.configureOrCreateOkioPlatforms() {
  jvm {
  }
  if (kmpJsEnabled) {
    configureOrCreateJsPlatforms()
  }
  if (kmpNativeEnabled) {
    configureOrCreateNativePlatforms()
  }
  if (kmpWasmEnabled) {
    configureOrCreateWasmPlatform()
  }
}

fun KotlinMultiplatformExtension.configureOrCreateNativePlatforms() {
  iosArm64()
  iosSimulatorArm64()
  configureOhosArm64Target()
}

private fun KotlinMultiplatformExtension.configureOhosArm64Target() {
  val target = javaClass.methods
    .firstOrNull { it.name == "ohosArm64" && it.parameterCount == 0 }
    ?.invoke(this)
  if (target != null) return

  val presets = javaClass.methods
    .firstOrNull { it.name == "getPresets" && it.parameterCount == 0 }
    ?.invoke(this)
  val preset = presets
    ?.javaClass
    ?.methods
    ?.firstOrNull { it.name == "getByName" && it.parameterTypes.contentEquals(arrayOf(String::class.java)) }
    ?.invoke(presets, "ohosArm64")
  val targetFromPreset = javaClass.methods.firstOrNull { it.name == "targetFromPreset" && it.parameterCount == 1 }
  if (preset != null && targetFromPreset != null) {
    targetFromPreset.invoke(this, preset)
    return
  }

  error("Kotlin Multiplatform does not expose mandatory ohosArm64 target under the current Gradle/KGP classpath.")
}

val appleTargets = listOf(
  "iosArm64",
  "iosSimulatorArm64",
)

val mingwTargets = emptyList<String>()

val linuxTargets = emptyList<String>()

val ohosTargets = listOf(
  "ohosArm64",
)

val unixTargets = appleTargets + linuxTargets + ohosTargets

val nativeTargets = unixTargets + mingwTargets

val wasmTargets = listOf(
  "wasmJs",
  "wasmWasi",
)

/**
 * Creates a source set for a directory that isn't already a built-in platform. Use this to create
 * custom shared directories like `nonJvmMain` or `unixMain`.
 */
fun NamedDomainObjectContainer<KotlinSourceSet>.createSourceSet(
  name: String,
  parent: KotlinSourceSet? = null,
  children: List<String> = listOf()
): KotlinSourceSet {
  val result = create(name)

  if (parent != null) {
    result.dependsOn(parent)
  }

  val suffix = when {
    name.endsWith("Main") -> "Main"
    name.endsWith("Test") -> "Test"
    else -> error("unexpected source set name: ${name}")
  }

  for (childTarget in children) {
    val childSourceSet = get("${childTarget}$suffix")
    childSourceSet.dependsOn(result)
  }

  return result
}

fun KotlinMultiplatformExtension.configureOrCreateJsPlatforms() {
  js {
    compilerOptions {
      moduleKind.set(MODULE_UMD)
      sourceMap.set(true)
    }
    nodejs {
      testTask {
        useMocha {
          timeout = "30s"
        }
      }
    }
    browser {
    }
  }
}

fun KotlinMultiplatformExtension.configureOrCreateWasmPlatform(
  js: Boolean = true,
  wasi: Boolean = true,
) {
  if (js) {
    wasmJs {
      nodejs()
    }
  }
  if (wasi) {
    wasmWasi {
      nodejs()
    }
  }
}
