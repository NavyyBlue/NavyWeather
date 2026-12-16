package com.navyblue.navyweather.architecture

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArchitectureRuleTest {

    @Test
    fun `a rule that matches nothing fails with its name`() {
        val error = assertFailsWith<AssertionError> {
            checkRule("domain is pure", "0002.md", emptyList<String>()) { emptyList() }
        }
        assertContains(error.message.orEmpty(), "\"domain is pure\" matched nothing")
    }

    @Test
    fun `a broken rule lists every violation and its ADR`() {
        val error = assertFailsWith<AssertionError> {
            checkRule("no b or c", "0002.md", listOf("a", "b", "c")) { if (it == "a") emptyList() else listOf("found $it") }
        }
        assertContains(error.message.orEmpty(), "found b")
        assertContains(error.message.orEmpty(), "found c")
        assertContains(error.message.orEmpty(), "docs/adr/0002.md")
    }

    @Test
    fun `a name is in a package only at a package boundary`() {
        assertTrue("io.ktor.client.HttpClient".isIn("io.ktor"))
        assertFalse("io.ktorfit.Ktorfit".isIn("io.ktor"))
    }
}
