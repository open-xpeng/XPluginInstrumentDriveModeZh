/*
 * Copyright 2026 OpenXpeng
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.xiaopeng.xposed.instrument.drive.mode.module.instrument"
    compileSdk {
        version = release(version = libs.versions.sdkCompile.get().toInt())
    }

    defaultConfig {
        minSdk = libs.versions.sdkMin.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        freeCompilerArgs.add("-Xstring-concat=inline")
    }
}

// 仪表盘进程专用（`com.xiaopeng.instrument`）：只做文案替换，
// 不依赖任何车控/服务侧模块，进程内不会出现与本需求无关的 Hook 类。
dependencies {
    compileOnly(libs.common.xposed)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)

    implementation(libs.slf4j.api)
    implementation(libs.slf4j.logback)

    implementation(libs.rxjava.core)

    testImplementation(libs.common.junit)
}
