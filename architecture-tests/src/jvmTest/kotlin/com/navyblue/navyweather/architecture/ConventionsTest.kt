package com.navyblue.navyweather.architecture

import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import kotlin.test.Test

/** Conventions that keep every feature shaped the same way. */
class ConventionsTest {

    private val adr = "0002-clean-architecture-layers-as-packages.md"

    private fun KoFileDeclaration.isInPackage(name: String) = packageName.isIn("$ROOT_PACKAGE.feature.$feature.$name")

    @Test
    fun `a use case exposes exactly one operation`() = checkRule(
        rule = "a use case exposes exactly one operation",
        adr = adr,
        subjects = filesIn(Layer.DOMAIN).filter { it.isInPackage("domain.usecase") }
            .flatMap { it.classes(includeNested = false) },
    ) { useCase ->
        val operations = useCase.functions(includeNested = false, includeLocal = false)
            .filter { it.hasPublicOrDefaultModifier }
        buildList {
            if (!useCase.name.endsWith("UseCase")) add("${useCase.name} is in domain.usecase but is not named *UseCase")
            if (operations.singleOrNull()?.let { it.name == "invoke" && it.hasOperatorModifier } != true) {
                add("${useCase.name} exposes ${operations.map { it.name }} instead of one operator fun invoke")
            }
        }
    }

    @Test
    fun `the data layer is not visible to other modules`() = checkRule(
        rule = "the data layer is not visible to other modules",
        adr = adr,
        subjects = filesIn(Layer.DATA),
    ) { file ->
        val types = file.classesAndInterfacesAndObjects(includeNested = false)
            .filter { it.hasPublicOrDefaultModifier }.map { it.name }
        val functions = file.functions(includeNested = false, includeLocal = false)
            .filter { it.hasPublicOrDefaultModifier }.map { it.name }
        val properties = file.properties(includeNested = false)
            .filter { it.hasPublicOrDefaultModifier }.map { it.name }
        (types + functions + properties).map { "$it in ${file.nameWithExtension} is public; make it internal" }
    }

    @Test
    fun `a repository implements a contract of its domain`() = checkRule(
        rule = "a repository implements a contract of its domain",
        adr = adr,
        subjects = filesIn(Layer.DATA).filter { it.isInPackage("data.repository") }
            .flatMap { file -> file.classes(includeNested = false).map { file to it } },
    ) { (file, repository) ->
        val contracts = filesIn(Layer.DOMAIN)
            .filter { it.feature == file.feature && it.isInPackage("domain.repository") }
            .flatMap { it.interfaces() }.map { it.name }
        if (repository.parentNames.any { it in contracts }) {
            emptyList()
        } else {
            listOf("${repository.name} implements none of $contracts")
        }
    }
}
