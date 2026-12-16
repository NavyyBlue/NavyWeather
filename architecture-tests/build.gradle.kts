plugins {
    // Not navyweather.kmp.library: the rules only read source code, so the JVM is the only target.
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    jvm()

    sourceSets {
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.konsist)
        }
    }
}

// The rules read the source of every module without depending on it. Without these inputs Gradle
// would reuse the last result after a change in another module, and a violation would go unnoticed.
tasks.withType<Test>().configureEach {
    inputs.files(
        fileTree(rootDir) {
            include("**/src/**/*.kt", "**/build.gradle.kts")
            exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**", "iosApp/**")
        },
    ).withPropertyName("projectSources").withPathSensitivity(PathSensitivity.RELATIVE)
}
