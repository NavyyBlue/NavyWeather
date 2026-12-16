package com.navyblue.navyweather.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import kotlin.test.Test

/** What each layer of a feature may use. The layers are packages, so the compiler does not check it. */
class LayerBoundariesTest {

    private val adr = "0002-clean-architecture-layers-as-packages.md"

    private val KoFileDeclaration.ownPackage get() = "$ROOT_PACKAGE.feature.$feature"

    /** Without this, code in an unknown package (or in a renamed layer) would escape every other rule. */
    @Test
    fun `every feature file belongs to a known layer`() = checkRule(
        rule = "every feature file belongs to a known layer",
        adr = adr,
        subjects = productionFiles.filter { it.path.removePrefix(projectRoot.path).startsWith("/feature/") },
    ) { file ->
        if (file.layer != null) emptyList() else listOf(file.describe("package ${file.packageName}, which is not a layer"))
    }

    @Test
    fun `every feature has every layer`() = checkRule(
        rule = "every feature has every layer",
        adr = adr,
        subjects = featureModules,
    ) { feature ->
        (Layer.entries - featureFiles.filter { it.feature == feature }.mapNotNull { it.layer }.toSet())
            .map { "feature:$feature has no ${it.name.lowercase()} package" }
    }

    /** An allow list: a library nobody thought about is rejected by default. */
    @Test
    fun `domain uses only Kotlin and contracts`() = checkRule(
        rule = "domain uses only Kotlin and contracts",
        adr = adr,
        subjects = filesIn(Layer.DOMAIN),
    ) { file ->
        val allowed = listOf(
            "kotlin",
            "kotlinx.coroutines",
            "kotlinx.datetime",
            "$ROOT_PACKAGE.core.common",
            // The contract and its enum, not the DataStore implementation next to them.
            "$ROOT_PACKAGE.core.datastore.UserPreferencesRepository",
            "$ROOT_PACKAGE.core.datastore.TemperatureUnit",
            "${file.ownPackage}.domain",
        )
        file.references.filterNot { name -> allowed.any(name::isIn) }.map(file::describe)
    }

    @Test
    fun `data does not use presentation or UI`() = checkRule(
        rule = "data does not use presentation or UI",
        adr = adr,
        subjects = filesIn(Layer.DATA),
    ) { file ->
        val forbidden = listOf(
            "${file.ownPackage}.presentation",
            "${file.ownPackage}.navigation",
            "${file.ownPackage}.di",
            "$ROOT_PACKAGE.core.mvi",
            "$ROOT_PACKAGE.core.designsystem",
            "$ROOT_PACKAGE.core.navigation",
            "androidx.compose",
            "androidx.lifecycle",
            "androidx.navigation",
            "org.jetbrains.compose",
        )
        file.references.filter { name -> forbidden.any(name::isIn) }.map(file::describe)
    }

    @Test
    fun `presentation reaches data only through use cases`() = checkRule(
        rule = "presentation reaches data only through use cases",
        adr = adr,
        subjects = filesIn(Layer.PRESENTATION),
    ) { file ->
        val forbidden = listOf(
            "${file.ownPackage}.data",
            "${file.ownPackage}.domain.repository",
            "${file.ownPackage}.di",
            "$ROOT_PACKAGE.core.network",
            "$ROOT_PACKAGE.core.database",
            "$ROOT_PACKAGE.core.weather",
            "$ROOT_PACKAGE.core.datastore.UserPreferencesRepository",
            "$ROOT_PACKAGE.core.datastore.DataStoreUserPreferencesRepository",
            "io.ktor",
            "androidx.room",
            "androidx.sqlite",
            "androidx.datastore",
        )
        file.references.filter { name -> forbidden.any(name::isIn) || name.isWildcardOver(forbidden) }
            .map(file::describe)
    }

    @Test
    fun `navigation only connects routes to screens`() = checkRule(
        rule = "navigation only connects routes to screens",
        adr = "0014-navigation-owned-by-the-composition-root.md",
        subjects = filesIn(Layer.NAVIGATION),
    ) { file ->
        val allowed = listOf(
            "kotlin",
            "androidx.navigation",
            "$ROOT_PACKAGE.core.navigation",
            "${file.ownPackage}.presentation",
        )
        file.references.filterNot { name -> allowed.any(name::isIn) }.map(file::describe)
    }

    /** `import core.datastore.*` brings in a forbidden type without naming it. */
    private fun String.isWildcardOver(forbidden: List<String>): Boolean =
        endsWith(".*") && forbidden.any { it.startsWith(removeSuffix("*")) }
}
