package com.navyblue.navyweather.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.provider.KoParentProvider
import java.io.File

internal const val ROOT_PACKAGE = "com.navyblue.navyweather"

/** The packages a feature is made of. */
internal enum class Layer { DOMAIN, DATA, PRESENTATION, NAVIGATION, DI }

/** Every Kotlin file of the project, tests included. */
internal val allFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProject().files }

/** Files that ship in the apps. */
internal val productionFiles: List<KoFileDeclaration> by lazy { Konsist.scopeFromProduction().files }

internal val projectRoot: File by lazy { File(Konsist.projectRootPath) }

private val featurePackage = Regex("""${Regex.escape(ROOT_PACKAGE)}\.feature\.(\w+)(?:\.(\w+))?.*""")

internal val KoFileDeclaration.packageName: String get() = packagee?.name.orEmpty()

/** `search` for a file in `...feature.search.domain.usecase`, or `null` outside the features. */
internal val KoFileDeclaration.feature: String?
    get() = featurePackage.matchEntire(packageName)?.groupValues?.get(1)

internal val KoFileDeclaration.layer: Layer?
    get() = featurePackage.matchEntire(packageName)?.groupValues?.get(2)
        ?.let { name -> Layer.entries.find { it.name.equals(name, ignoreCase = true) } }

internal val featureFiles: List<KoFileDeclaration> by lazy { productionFiles.filter { it.feature != null } }

internal fun filesIn(layer: Layer): List<KoFileDeclaration> = featureFiles.filter { it.layer == layer }

/** Names of the feature modules, taken from the folders so a new one is covered automatically. */
internal val featureModules: List<String> by lazy {
    projectRoot.resolve("feature").listFiles { dir -> dir.resolve("build.gradle.kts").isFile }
        .orEmpty().map { it.name }.sorted()
}

private val comments = Regex("""/\*.*?\*/|//[^\n]*""", RegexOption.DOT_MATCHES_ALL)
private val strings = Regex("\"\"\".*?\"\"\"|\"(?:\\\\.|[^\"\\\\\n])*\"", RegexOption.DOT_MATCHES_ALL)
private val packageAndImports = Regex("""^\s*(?:package|import)\s.*$""", RegexOption.MULTILINE)
private val qualifiedName =
    Regex("""(?<![\w.])(?:com|org|io|dev|androidx?|javax?|platform|okio|kotlinx?)\.\w[\w.]*""")

internal fun String.withoutComments(): String = replace(comments, "")

/**
 * Every qualified name a file uses: its imports, plus names written in full in the code, which
 * need no import and would otherwise escape the rules.
 */
internal val KoFileDeclaration.references: Set<String>
    get() {
        val code = text.replace(strings, "\"\"").withoutComments().replace(packageAndImports, "")
        return imports.map { if (it.isWildcard) "${it.name}.*" else it.name }.toSet() + qualifiedName.findAll(code).map { it.value }
    }

/** `true` when this name is [scope] or something inside it (`a.b` contains `a.b.C`, not `a.bc`). */
internal fun String.isIn(scope: String): Boolean = this == scope || startsWith("$scope.")

internal fun KoFileDeclaration.describe(reference: String): String =
    "${path.removePrefix(projectRoot.path).trimStart('/')} uses $reference"

/** Direct parents without type arguments: `Reducer` for `Reducer<SearchState, SearchIntent>`. */
internal val KoParentProvider.parentNames: List<String>
    get() = parents().map { it.name.substringBefore('<').trim() }
