package com.example

import com.example.prism.NexoraPrismDeskEngine
import com.example.prism.NexoraPrismDeskStore
import com.example.prism.PrismCategory
import com.example.prism.PrismPersistedState
import com.example.prism.PrismPriceAlert
import com.example.prism.PrismSavedCase
import com.example.quicktools.PercentageCalcMode
import com.example.quicktools.QuickToolsEngine
import com.example.quicktools.QuickUnitCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuickToolsAndPrismDeskTest {

    @Test
    fun pdfPageRangeParserHandlesRangesDuplicatesAndBounds() {
        val parsed = QuickToolsEngine.parsePageRanges("1-3, 5, 3, 99, 7-6", totalPages = 8)
        assertEquals(listOf(0, 1, 2, 4, 5, 6), parsed)

        val emptySpec = QuickToolsEngine.parsePageRanges("   ", totalPages = 4)
        assertEquals(listOf(0, 1, 2, 3), emptySpec)
    }

    @Test
    fun unitConverterConvertsLengthDataAndTemperatureAccurately() {
        val lengthUnits = QuickToolsEngine.UNITS_BY_CATEGORY[QuickUnitCategory.LENGTH]!!
        val km = lengthUnits.first { it.code == "km" }
        val m = lengthUnits.first { it.code == "m" }
        assertEquals(2500.0, QuickToolsEngine.convertUnit(2.5, km, m), 1e-6)

        val dataUnits = QuickToolsEngine.UNITS_BY_CATEGORY[QuickUnitCategory.DATA_STORAGE]!!
        val gb = dataUnits.first { it.code == "GB" }
        val mb = dataUnits.first { it.code == "MB" }
        assertEquals(2048.0, QuickToolsEngine.convertUnit(2.0, gb, mb), 1e-6)

        val tempUnits = QuickToolsEngine.UNITS_BY_CATEGORY[QuickUnitCategory.TEMPERATURE]!!
        val c = tempUnits.first { it.code == "C" }
        val f = tempUnits.first { it.code == "F" }
        val k = tempUnits.first { it.code == "K" }
        assertEquals(212.0, QuickToolsEngine.convertUnit(100.0, c, f), 1e-6)
        assertEquals(273.15, QuickToolsEngine.convertUnit(0.0, c, k), 1e-6)
    }

    @Test
    fun percentageAndDiscountCalculatorMatchesExpectedMath() {
        val discount = QuickToolsEngine.computePercentage(PercentageCalcMode.DISCOUNT, 200.0, 25.0)
        assertEquals("150", discount.primaryValue)
        assertEquals("50", discount.secondaryValue)

        val pctOf = QuickToolsEngine.computePercentage(PercentageCalcMode.PERCENT_OF, 15.0, 300.0)
        assertEquals("45", pctOf.primaryValue)

        val pctChange = QuickToolsEngine.computePercentage(PercentageCalcMode.PERCENT_CHANGE, 80.0, 100.0)
        assertEquals("+25%", pctChange.primaryValue)
    }

    @Test
    fun qrMatrixAndSvgRenderCustomColorsDeterministically() {
        val matrix = QuickToolsEngine.generateQrMatrix("https://nexora.ai/prism")
        assertEquals(29, matrix.size)
        assertTrue(matrix[0][0]) // top-left finder corner

        val svg = QuickToolsEngine.renderQrSvg(matrix, "#28C5F5", "#080D19")
        assertTrue(svg.contains("<svg"))
        assertTrue(svg.contains("#28C5F5"))
        assertTrue(svg.contains("#080D19"))
    }

    @Test
    fun prismScoreAndSnapshotMetricsStayWithinValidBounds() {
        val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
        assertTrue(snapshot.totalAssets >= 12)
        assertEquals(100, snapshot.upBreadthPct + snapshot.downBreadthPct)
        assertNotNull(snapshot.topGainer)
        assertNotNull(snapshot.topLoser)
        assertNotNull(snapshot.highestTurnover)

        snapshot.assets.forEach { asset ->
            assertTrue(asset.prismScore.total in 0..100)
            assertTrue(asset.prismScore.sizeScore in 0..35)
            assertTrue(asset.prismScore.liquidityScore in 0..35)
            assertTrue(asset.prismScore.calmScore in 0..30)
            assertTrue(asset.prismScore.riskRating in setOf("Low", "Moderate", "Elevated", "High"))
        }

        val btc = snapshot.assets.first { it.symbol == "BTC" }
        assertEquals(PrismCategory.MAJORS, btc.category)
        assertTrue(btc.prismScore.total >= 75)
    }

    @Test
    fun prismWalletLookupThreatScanAndCurrencyConverterWorkEndToEnd() {
        val evmAddress = "0xd8dA6BF26964aF9D7eEd9e03E53415D37aA96045"
        assertTrue(NexoraPrismDeskEngine.isWalletAddressQuery(evmAddress))
        val walletReport = NexoraPrismDeskEngine.inspectWalletAddress(evmAddress)
        assertTrue(walletReport.formatValid)
        assertTrue(walletReport.chain.contains("EVM"))

        assertFalse(NexoraPrismDeskEngine.isWalletAddressQuery("not_a_wallet"))

        val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
        val scan = NexoraPrismDeskEngine.runContractThreatScan("SOL", snapshot.assets)
        assertTrue(scan.liquidityLocked)
        assertFalse(scan.honeypotFlag)
        assertTrue(scan.safetyScore >= 60)

        val btcToInr = NexoraPrismDeskEngine.convertCurrency(
            amount = 1.0,
            fromCode = "BTC",
            toCode = "INR",
            assets = snapshot.assets,
            fxRatesPerUsd = snapshot.fxRatesPerUsd
        )
        val backToBtc = NexoraPrismDeskEngine.convertCurrency(
            amount = btcToInr,
            fromCode = "INR",
            toCode = "BTC",
            assets = snapshot.assets,
            fxRatesPerUsd = snapshot.fxRatesPerUsd
        )
        assertEquals(1.0, backToBtc, 1e-6)

        val prompt = NexoraPrismDeskEngine.buildAgentResearchPrompt(snapshot.assets.first())
        assertTrue(prompt.contains("NEXORA PRISM RESEARCH BRIEF REQUEST"))
        assertTrue(prompt.contains("Prism Score"))
    }

    @Test
    fun prismDeskStorePersistsCasesAndAlertsAtomically() {
        val tempFile = File.createTempFile("prism_desk_test_", ".json")
        tempFile.deleteOnExit()
        val store = NexoraPrismDeskStore(tempFile)
        val initial = PrismPersistedState(
            savedCases = listOf(
                PrismSavedCase("c1", "Bitcoin (BTC)", "BTC", "High liquidity major", 91, 123456L)
            ),
            priceAlerts = listOf(
                PrismPriceAlert("a1", "SOL", 250.0, "ABOVE", true, 123456L)
            )
        )
        store.save(initial)
        val reloaded = store.load()
        assertEquals(1, reloaded.savedCases.size)
        assertEquals("BTC", reloaded.savedCases.first().symbolOrTarget)
        assertEquals(1, reloaded.priceAlerts.size)
        assertEquals(250.0, reloaded.priceAlerts.first().targetPriceUsd, 1e-6)
    }
}
