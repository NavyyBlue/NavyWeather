package com.navyblue.navyweather.architecture

import kotlin.test.Test

/** `app → shared → feature → core`, and features never know each other. */
class ModuleBoundariesTest {

    private val adr = "0002-clean-architecture-layers-as-packages.md"

    private val featureScope = "$ROOT_PACKAGE.feature"
    private val sharedScope = "$ROOT_PACKAGE.shared"

    @Test
    fun `a feature does not use another feature or the composition root`() = checkRule(
        rule = "a feature does not use another feature or the composition root",
        adr = adr,
        subjects = allFiles.filter { it.feature != null },
    ) { file ->
        file.references
            .filter { it.isIn(sharedScope) || (it.isIn(featureScope) && !it.isIn("$featureScope.${file.feature}")) }
            .map(file::describe)
    }

    @Test
    fun `a core module does not use a feature or the composition root`() = checkRule(
        rule = "a core module does not use a feature or the composition root",
        adr = adr,
        subjects = allFiles.filter { it.packageName.isIn("$ROOT_PACKAGE.core") },
    ) { file ->
        file.references.filter { it.isIn(featureScope) || it.isIn(sharedScope) }.map(file::describe)
    }

    /** Catches a declared dependency before any code uses it, also when a convention plugin adds it. */
    @Test
    fun `feature and core build files do not depend on a feature or the composition root`() {
        val forbidden = Regex("""["']:(?:feature:[\w:-]+|shared)["']|\bprojects\.(?:feature\.\w+|shared)\b""")
        val buildFiles = listOf("feature", "core").flatMap { group ->
            projectRoot.resolve(group).walk().onEnter { it.name != "build" && it.name != "src" }
                .filter { it.name == "build.gradle.kts" }
        }
        val plugins = projectRoot.resolve("build-logic").walk().onEnter { it.name != "build" }
            .filter { it.name.endsWith("ConventionPlugin.kt") }

        checkRule(
            rule = "feature and core build files do not depend on a feature or the composition root",
            adr = adr,
            subjects = buildFiles + plugins,
        ) { file ->
            forbidden.findAll(file.readText().withoutComments())
                .map { "${file.relativeTo(projectRoot)} depends on ${it.value}" }.toList()
        }
    }
}
