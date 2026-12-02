package com.example

import com.example.ui.screens.platform.NEXORA_UNIT_SPECS
import com.example.ui.screens.platform.convertAllUnitsInCategory
import com.example.ui.screens.platform.convertUnitValueWithFormula
import com.example.ui.screens.platform.formatLocalizedValue
import com.example.ui.screens.platform.parseLocalizedDouble
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class NexoraUnitConverterTest {

    @Test
    fun localizedParsingAndFormatting_handlesUsAndGermanLocalesStrictlyOnDevice() {
        val usParsed = parseLocalizedDouble("1,234.56", Locale.US)
        assertNotNull(usParsed)
        assertEquals(1234.56, usParsed!!, 1e-6)
        assertEquals("1,234.56", formatLocalizedValue(1234.56, precision = 2, locale = Locale.US))

        val deParsed = parseLocalizedDouble("1.234,56", Locale.GERMANY)
        assertNotNull(deParsed)
        assertEquals(1234.56, deParsed!!, 1e-6)
        assertEquals("1.234,56", formatLocalizedValue(1234.56, precision = 2, locale = Locale.GERMANY))

        // Simple comma-decimal typing in German locale
        assertEquals(42.75, parseLocalizedDouble("42,75", Locale.GERMANY)!!, 1e-6)
        assertNull(parseLocalizedDouble("", Locale.US))
    }

    @Test
    fun temperatureConversions_areExactAcrossCelsiusFahrenheitAndKelvin() {
        val (f, fFormula) = convertUnitValueWithFormula("Temperature", "Celsius", "Fahrenheit", 100.0, Locale.US)
        assertEquals(212.0, f, 1e-6)
        assertTrue(fFormula.contains("9/5"))

        val (c, _) = convertUnitValueWithFormula("Temperature", "Fahrenheit", "Celsius", 32.0, Locale.US)
        assertEquals(0.0, c, 1e-6)

        val (k, _) = convertUnitValueWithFormula("Temperature", "Celsius", "Kelvin", 25.0, Locale.US)
        assertEquals(298.15, k, 1e-6)
    }

    @Test
    fun allNineCategories_roundTripAccuratelyAndPopulateMatrix() {
        assertEquals(9, NEXORA_UNIT_SPECS.size)

        NEXORA_UNIT_SPECS.forEach { (category, specs) ->
            assertTrue("Category $category should have >= 3 units", specs.size >= 3)
            val from = specs[0].name
            val to = specs[1].name
            val forward = convertUnitValueWithFormula(category, from, to, 123.45, Locale.US).first
            val back = convertUnitValueWithFormula(category, to, from, forward, Locale.US).first
            assertEquals("Round-trip failed for $category ($from <-> $to)", 123.45, back, 1e-4)

            val matrix = convertAllUnitsInCategory(category, from, 10.0, precision = 4, locale = Locale.US)
            assertEquals(specs.size, matrix.size)
            assertTrue(matrix.all { it.formattedValue.isNotBlank() })
        }
    }
}
