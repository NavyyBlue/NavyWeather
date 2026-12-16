package com.navyblue.navyweather.architecture

import kotlin.test.Test

/** Every screen follows the MVI contract of `core:mvi`. */
class MviContractTest {

    private val adr = "0003-in-house-mvi-contract.md"

    private val presentationFiles = filesIn(Layer.PRESENTATION)

    private fun typesWithParent(name: String) = presentationFiles
        .flatMap { it.classesAndInterfacesAndObjects(includeNested = false) }
        .filter { type -> name in type.parentNames }

    @Test
    fun `every feature has a state, intents, effects, a reducer and a store`() = checkRule(
        rule = "every feature has a state, intents, effects, a reducer and a store",
        adr = adr,
        subjects = featureModules,
    ) { feature ->
        listOf("UiState", "UiIntent", "UiEffect", "Reducer", "MviViewModel")
            .filterNot { parent ->
                typesWithParent(parent).any { it.resideInPackage("$ROOT_PACKAGE.feature.$feature..") }
            }
            .map { "feature:$feature has no type that implements $it" }
    }

    @Test
    fun `every ViewModel is an MVI store`() = checkRule(
        rule = "every ViewModel is an MVI store",
        adr = adr,
        subjects = presentationFiles.flatMap { it.classes() }.filter { it.name.endsWith("ViewModel") },
    ) { viewModel ->
        if ("MviViewModel" in viewModel.parentNames) emptyList()
        else listOf("${viewModel.name} does not extend MviViewModel")
    }

    @Test
    fun `states are immutable data classes`() = checkRule(
        rule = "states are immutable data classes",
        adr = adr,
        subjects = typesWithParent("UiState"),
    ) { state ->
        val declaration = presentationFiles.flatMap { it.classes() }.find { it.name == state.name }
        val constructorProperties = declaration?.primaryConstructor?.parameters.orEmpty()
        val properties = declaration?.properties(includeNested = false).orEmpty()
        buildList {
            if (declaration?.hasDataModifier != true) add("${state.name} is not a data class")
            (constructorProperties.filter { it.hasVarModifier }.map { it.name } +
                properties.filter { it.hasVarModifier }.map { it.name })
                .distinct().forEach { add("${state.name}.$it is a var") }
            constructorProperties.filter { "Mutable" in it.type.text }
                .forEach { add("${state.name}.${it.name} is a mutable ${it.type.text}") }
        }
    }

    @Test
    fun `intents and effects are closed sets`() = checkRule(
        rule = "intents and effects are closed sets",
        adr = adr,
        subjects = typesWithParent("UiIntent") + typesWithParent("UiEffect"),
    ) { type ->
        val sealed = presentationFiles.flatMap { it.classesAndInterfaces() }
            .any { it.name == type.name && it.hasSealedModifier }
        if (sealed) emptyList() else listOf("${type.name} is not sealed")
    }

    @Test
    fun `reducers are pure`() = checkRule(
        rule = "reducers are pure",
        adr = adr,
        subjects = presentationFiles.filter { file ->
            file.classesAndInterfacesAndObjects().any { type -> "Reducer" in type.parentNames }
        },
    ) { file ->
        buildList {
            file.classes().filter { type -> "Reducer" in type.parentNames }
                .forEach { add("${it.name} is a class; a reducer is an object, so it cannot receive dependencies") }
            file.properties().filter { it.hasVarModifier }
                .forEach { add("${file.nameWithExtension} keeps mutable state in ${it.name}") }
            file.references.filter { it.isIn("kotlinx.coroutines") }.forEach { add(file.describe(it)) }
        }
    }
}
