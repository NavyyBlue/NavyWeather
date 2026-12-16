package com.navyblue.navyweather.architecture

import kotlin.test.fail

/**
 * Checks [rule] on every one of [subjects] and fails listing all the violations found.
 *
 * A rule with nothing to check fails too: otherwise renaming a package would turn it off silently.
 *
 * @param adr file name in `docs/adr` of the decision behind the rule.
 * @param violations what is wrong with a subject; empty when it follows the rule.
 */
internal fun <T> checkRule(
    rule: String,
    adr: String,
    subjects: Collection<T>,
    violations: (T) -> List<String>,
) {
    if (subjects.isEmpty()) {
        fail("Rule \"$rule\" matched nothing, so it protects nothing. Was a package or module renamed?")
    }
    val found = subjects.flatMap(violations)
    if (found.isNotEmpty()) {
        fail(
            found.joinToString(
                separator = "\n  - ",
                prefix = "Rule \"$rule\" is broken:\n  - ",
                postfix = "\nWhy this rule exists: docs/adr/$adr",
            ),
        )
    }
}
