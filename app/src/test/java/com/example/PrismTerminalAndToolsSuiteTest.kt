package com.example

import com.example.prism.NexoraPrismDeskEngine
import com.example.prism.NexoraPrismDeskStore
import com.example.prism.NexoraPrismTerminalEngine
import com.example.prism.PrismPersistedState
import com.example.prism.PrismPortfolioHolding
import com.example.prism.PrismProvenanceInfo
import com.example.prism.PrismSavedCase
import com.example.prism.PrismSavedRoom
import com.example.prism.PrismScreenerFilter
import com.example.prism.PrismWorkspaceTab
import com.example.prism.ScreenerCapTier
import com.example.prism.ScreenerChangeBand
import com.example.prism.ScreenerSortBy
import com.example.tools.NexoraToolsCoreEngine
import com.example.tools.NexoraToolsLocalFileEngine
import com.example.tools.NexoraToolsMathAndUtilityEngines
import com.example.tools.NexoraToolsVaultStore
import com.example.tools.ToolConsoleId
import com.example.tools.VaultFileEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PrismTerminalAndToolsSuiteTest {

    // =========================================================================
    // PART A: NEXORA PRISM TERMINAL TESTS
    // =========================================================================

    @Test
    fun prismTerminal_hasAllNineWorkspacesAndEightEntities() {
        assertEquals(9, PrismWorkspaceTab.entries.size)
        assertEquals(8, NexoraPrismTerminalEngine.LABELED_ENTITIES.size)
        assertTrue(NexoraPrismTerminalEngine.DATA_FEEDS.size >= 4)
    }

    @Test
    fun prismScreener_filtersByCapTierChangeBandAndSorts() {
        val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
        val megaFilter = PrismScreenerFilter(
            capTier = ScreenerCapTier.MEGA,
            changeBand = ScreenerChangeBand.GAINERS,
            minPrismScore = 70,
            sortBy = ScreenerSortBy.CHANGE_24H
        )
        val res = NexoraPrismTerminalEngine.filterAndSortAssets(snapshot.assets, megaFilter)
        assertTrue(res.isNotEmpty())
        assertTrue(res.all { it.marketCapUsd >= 50_000_000_000.0 })
        assertTrue(res.all { it.change24hPct > 0.0 })
        assertTrue(res.all { it.prismScore.total >= 70 })
        if (res.size >= 2) {
            assertTrue(res[0].change24hPct >= res[1].change24hPct)
        }
    }

    @Test
    fun prismPortfolio_computesUsdInrAndAllocation() {
        val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
        val holdings = listOf(
            PrismPortfolioHolding("h1", "BTC", 1.0, 80_000.0),
            PrismPortfolioHolding("h2", "ETH", 10.0, 3_000.0)
        )
        val summary = NexoraPrismTerminalEngine.computePortfolioSummary(
            holdings = holdings,
            assets = snapshot.assets,
            fxRatesPerUsd = snapshot.fxRatesPerUsd
        )
        assertTrue(summary.totalValueUsd > 100_000.0)
        assertTrue(summary.totalValueInr > summary.totalValueUsd * 80.0)
        assertEquals(2, summary.rows.size)
        assertEquals(100, summary.rows.sumOf { it.allocationPct })
    }

    @Test
    fun prismLiveActivityEntitiesAndExecutiveReportWorkOffline() {
        val snapshot = NexoraPrismDeskEngine.fallbackSnapshot()
        val feed = NexoraPrismTerminalEngine.buildLiveActivityFeed(snapshot)
        assertTrue(feed.size >= 5)

        val walletDetail = NexoraPrismTerminalEngine.inspectWalletDeep(
            NexoraPrismTerminalEngine.LABELED_ENTITIES.first().primaryAddress,
            snapshot.assets
        )
        assertTrue(walletDetail.totalValueUsd > 1_000_000.0)
        assertEquals(3, walletDetail.balances.size)

        val room = PrismSavedRoom("r1", "Alpha Room", "Test room")
        val caseItem = PrismSavedCase("c1", "BTC Thesis", "BTC", "Strong spot depth", 90, 1L)
        val report = NexoraPrismTerminalEngine.generateExecutiveCaseReport(room, listOf(caseItem), snapshot)
        assertTrue(report.contains("NEXORA PRISM — EXECUTIVE INTELLIGENCE BRIEF"))
        assertTrue(report.contains("Alpha Room"))
        assertTrue(report.contains("BTC Thesis"))

        val prov = PrismProvenanceInfo("CoinGecko", 1000L, "Invalidated on >1.5% move")
        assertEquals("14s ago", prov.readingAgeLabel(15_000L))
    }

    @Test
    fun prismDeskStore_persistsExtendedWatchlistPortfolioAndRooms() {
        val tmp = File.createTempFile("prism_terminal_state_", ".json")
        tmp.deleteOnExit()
        val store = NexoraPrismDeskStore(tmp)
        val state = PrismPersistedState(
            watchlistSymbols = listOf("BTC", "SOL", "AAVE"),
            portfolioHoldings = listOf(PrismPortfolioHolding("p1", "SOL", 25.0, 180.0)),
            savedRooms = listOf(PrismSavedRoom("r_custom", "L2 Rotation", "Arbitrum & OP")),
            activeRoomId = "r_custom"
        )
        store.save(state)
        val loaded = store.load()
        assertEquals(listOf("BTC", "SOL", "AAVE"), loaded.watchlistSymbols)
        assertEquals(1, loaded.portfolioHoldings.size)
        assertEquals("r_custom", loaded.activeRoomId)
    }

    // =========================================================================
    // PART B: NEXORA TOOLS SUITE TESTS
    // =========================================================================

    @Test
    fun nexoraTools_hasAll15ConsolesAndAlphabeticalAzDirectory() {
        assertEquals(15, ToolConsoleId.entries.size)
        val az = NexoraToolsCoreEngine.ALL_AZ_TOOLS
        assertTrue("Expected 90+ A-Z utilities, got ${az.size}", az.size >= 90)
        val names = az.map { it.name.lowercase() }
        assertEquals(names.sorted(), names)
    }

    @Test
    fun nexoraTools_cryptoReceiptEngineHashesAndDetectsTampering() {
        val input = "Original File Payload".toByteArray()
        val output = "Processed Zero-Upload Output".toByteArray()
        val rcpt = NexoraToolsCoreEngine.createReceipt(
            toolName = "Text Cleaner",
            consoleId = ToolConsoleId.TEXT_DEV.id,
            inputBytes = input,
            outputBytes = output,
            inputSummary = "raw",
            outputSummary = "clean",
            processingMs = 3L
        )
        assertEquals(64, rcpt.inputSha256.length)
        assertEquals(64, rcpt.outputSha256.length)
        assertEquals(0, rcpt.bytesSentOverNetwork)

        val valid = NexoraToolsCoreEngine.verifyOutputAgainstReceipt(rcpt.outputSha256, output)
        assertTrue(valid.isValid)

        val tampered = NexoraToolsCoreEngine.verifyOutputAgainstReceipt(rcpt.outputSha256, "Altered Output".toByteArray())
        assertFalse(tampered.isValid)
    }

    @Test
    fun nexoraTools_vaultStorePersistsReceiptsAndFilesAtomically() {
        val tmp = File.createTempFile("nexora_tools_vault_", ".json")
        tmp.deleteOnExit()
        val store = NexoraToolsVaultStore(tmp)
        val rcpt = NexoraToolsCoreEngine.createReceipt("QR Maker", "console_qr", byteArrayOf(1), byteArrayOf(2), "a", "b", 2L)
        store.recordReceipt(rcpt, VaultFileEntry("f1", "qr.png", "QR Maker", 2048L, rcpt.outputSha256))
        val loaded = store.load()
        assertEquals(1, loaded.receipts.size)
        assertEquals(rcpt.outputSha256, loaded.receipts.first().outputSha256)
        assertEquals(1, loaded.recentFiles.size)
        assertTrue(loaded.savedChains.size >= 2)
    }

    @Test
    fun nexoraTools_omnibarEvaluatesInstantUnitAndCurrencyMath() {
        val km = NexoraToolsCoreEngine.evaluateOmnibarInstant("/ 5 km in miles")
        assertNotNull(km)
        assertTrue(km!!.answer.startsWith("3.106"))

        val fx = NexoraToolsCoreEngine.evaluateOmnibarInstant("100 USD to INR")
        assertNotNull(fx)
        assertTrue(fx!!.answer.contains("8460"))

        val temp = NexoraToolsCoreEngine.evaluateOmnibarInstant("250 C to F")
        assertNotNull(temp)
        assertTrue(temp!!.answer.startsWith("482"))

        val pct = NexoraToolsCoreEngine.evaluateOmnibarInstant("18% of 4500")
        assertNotNull(pct)
        assertEquals("810", pct!!.answer)

        val pdfSuggestions = NexoraToolsCoreEngine.suggestConsolesForFile("contract.pdf")
        assertEquals(ToolConsoleId.PDF, pdfSuggestions.first())
    }

    @Test
    fun nexoraTools_convertFinanceDatesSecurityAndColourEnginesAreAccurate() {
        // Convert: Roman Numerals & Amount in Words & Length
        for (mode in 0 until 25) {
            val out = NexoraToolsMathAndUtilityEngines.convertAllUnits(mode, "100")
            assertTrue("Convert mode $mode should return rows", out.isNotEmpty())
        }
        val roman = NexoraToolsMathAndUtilityEngines.convertAllUnits(23, "2026")
        assertEquals("MMXXVI", roman.first { it.first == "Roman Numeral" }.second)

        // Finance: Loan EMI
        val emiRows = NexoraToolsMathAndUtilityEngines.computeFinanceMode(0, 1_000_000.0, 12.0, 1.0)
        assertTrue(emiRows.first().second.contains("88,848"))

        // Dates: all 12 modes safe on minSdk 24
        for (mode in 0 until 12) {
            val dOut = NexoraToolsMathAndUtilityEngines.computeDateTimeMode(mode, "2026-01-01", "2026-01-31")
            assertTrue("Date mode $mode should return rows", dOut.isNotEmpty())
        }

        // Base64 & AES-256-GCM roundtrip
        val b64 = NexoraToolsMathAndUtilityEngines.base64Encode("Nexora2026".toByteArray())
        assertEquals("Nexora2026", String(NexoraToolsMathAndUtilityEngines.base64Decode(b64)))

        val enc = NexoraToolsMathAndUtilityEngines.encryptTextAesGcm("Secret Payload", "pass123")
        assertTrue(enc.startsWith("NXAES1:"))
        assertEquals("Secret Payload", NexoraToolsMathAndUtilityEngines.decryptTextAesGcm(enc, "pass123"))

        // Colour OKLCH + WCAG Contrast (Black vs White = 21.0:1, passes AA & AAA)
        val col = NexoraToolsMathAndUtilityEngines.convertColour("#06B6D4")
        assertTrue(col.oklch.startsWith("oklch("))
        val (ratio, aa, aaa) = NexoraToolsMathAndUtilityEngines.computeWcagContrast("#000000", "#FFFFFF")
        assertEquals(21.0, ratio, 0.05)
        assertTrue(aa && aaa)
    }

    @Test
    fun nexoraTools_onChainKeccakEip55MerkleAndTradingImpermanentLossAreExact() {
        // Real Ethereum Keccak-256 vector: keccak256("transfer(address,uint256)") starts with 0xa9059cbb
        val selectorHash = NexoraToolsMathAndUtilityEngines.keccak256Hex("transfer(address,uint256)")
        assertTrue("Expected ERC20 transfer selector 0xa9059cbb, got $selectorHash", selectorHash.startsWith("0xa9059cbb"))

        // Real EIP-55 official test vector
        val (valid, checksum) = NexoraToolsMathAndUtilityEngines.toEip55Checksum("0x5aaeb6053f3e94c9b9a09f33669435e7ef1beaed")
        assertTrue(valid)
        assertEquals("0x5aAeb6053F3E94C9b9A09f33669435E7Ef1BeAed", checksum)

        // Merkle Root
        val merkle = NexoraToolsMathAndUtilityEngines.buildMerkleRoot("alice,100\nbob,200\ncharlie,300")
        assertTrue(merkle.any { it.first.contains("Merkle Root") && it.second.startsWith("0x") && it.second.length == 66 })

        // Trading Maths: Impermanent Loss at 2x price = -5.72%
        val ilRows = NexoraToolsMathAndUtilityEngines.computeTradingMode(1, 1.0, 2.0, 0.0)
        assertEquals("-5.72%", ilRows.first { it.first == "Impermanent Loss" }.second)
    }

    @Test
    fun nexoraTools_receiptJsonPdfReorderAndZipRoundtripWorkLocally() {
        val outBytes = "PDF-Reordered-Bytes".toByteArray()
        val rcpt = NexoraToolsCoreEngine.createReceipt(
            toolName = "PDF: Reorder Pages",
            consoleId = ToolConsoleId.PDF.id,
            inputBytes = "Original".toByteArray(),
            outputBytes = outBytes,
            inputSummary = "3 pages",
            outputSummary = "reordered.pdf",
            processingMs = 12L
        )
        val json = NexoraToolsCoreEngine.receiptToJson(rcpt)
        val parsed = NexoraToolsCoreEngine.parseReceiptJson(json)
        assertNotNull(parsed)
        assertEquals(rcpt.outputSha256, parsed!!.outputSha256)
        assertEquals(0, parsed.bytesSentOverNetwork)

        // Verify directly using pasted Receipt JSON
        val okCheck = NexoraToolsCoreEngine.verifyOutputAgainstReceipt(json, outBytes)
        assertTrue(okCheck.isValid)
        assertTrue(okCheck.summary.contains("PDF: Reorder Pages"))

        val badCheck = NexoraToolsCoreEngine.verifyOutputAgainstReceipt(json, "Tampered".toByteArray())
        assertFalse(badCheck.isValid)

        // PDF Reorder Page Spec parser (1-indexed -> 0-indexed)
        assertEquals(listOf(2, 0, 1), NexoraToolsLocalFileEngine.parsePageOrderSpec("3,1,2", 4))
        assertEquals(listOf(1, 2, 3, 0), NexoraToolsLocalFileEngine.parsePageOrderSpec("2-4,1", 4))

        // Real ZIP build & inspect roundtrip
        val zipBytes = NexoraToolsLocalFileEngine.buildZipBytes(
            listOf("notes.txt" to "Hello Nexora".toByteArray(), "data.csv" to "a,b\n1,2".toByteArray())
        )
        val entries = NexoraToolsMathAndUtilityEngines.inspectZipBytes(zipBytes)
        assertEquals(2, entries.size)
        assertTrue(entries.any { it.contains("notes.txt") })
        assertTrue(entries.any { it.contains("data.csv") })
    }
}
