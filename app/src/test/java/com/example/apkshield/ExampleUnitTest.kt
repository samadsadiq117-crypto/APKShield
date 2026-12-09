package com.example.apkshield

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allPermissionSpecsHaveEnglishAndKannadaContent() {
        val allSpecs = AppLocalization.highRiskSpecs +
            AppLocalization.dangerousSpecs +
            AppLocalization.normalSpecs

        assertTrue(allSpecs.isNotEmpty())

        allSpecs.forEach { (permName, spec) ->
            assertTrue("Missing EN title for $permName", spec.title.en.isNotBlank())
            assertTrue("Missing KN title for $permName", spec.title.kn.isNotBlank())
            assertTrue("Missing EN category for $permName", spec.category.en.isNotBlank())
            assertTrue("Missing KN category for $permName", spec.category.kn.isNotBlank())
            assertTrue("Missing EN meaning for $permName", spec.simpleMeaning.en.isNotBlank())
            assertTrue("Missing KN meaning for $permName", spec.simpleMeaning.kn.isNotBlank())
            assertTrue("Missing EN damage for $permName", spec.possibleDamage.en.isNotBlank())
            assertTrue("Missing KN damage for $permName", spec.possibleDamage.kn.isNotBlank())
        }
    }

    @Test
    fun englishAndKannadaUiStringsAreDistinct() {
        val en = AppLocalization.ui(AppLanguage.ENGLISH)
        val kn = AppLocalization.ui(AppLanguage.KANNADA)

        assertNotEquals(en.emptyTitle, kn.emptyTitle)
        assertNotEquals(en.selectApkButton, kn.selectApkButton)
        assertNotEquals(en.riskGradeCritical, kn.riskGradeCritical)
        assertNotEquals(en.possibleDamageLabel, kn.possibleDamageLabel)
        assertNotEquals(en.codeWarningsTitle, kn.codeWarningsTitle)
    }
}
