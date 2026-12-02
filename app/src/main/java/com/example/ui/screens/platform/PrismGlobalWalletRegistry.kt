package com.example.ui.screens.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SwissAmber
import com.example.ui.theme.SwissCoral
import com.example.ui.theme.SwissEmerald
import com.example.ui.theme.SwissPrimaryBlue
import com.example.ui.theme.SwissViolet

@Immutable
data class PrismChainSpec(
    val code: String,
    val displayName: String,
    val nativeSymbol: String,
    val addressHint: String,
    val explorerBaseUrl: String
)

@Immutable
data class GlobalWalletProvider(
    val id: String,
    val name: String,
    val ecosystem: String,
    val regionNote: String,
    val deepLinkUri: String,
    val fallbackUrl: String,
    val defaultChainCode: String,
    val accent: Color
)

val PRISM_GLOBAL_CHAINS: List<PrismChainSpec> = listOf(
    PrismChainSpec("ETH", "Ethereum", "ETH", "0x...", "https://etherscan.io/address/"),
    PrismChainSpec("BTC", "Bitcoin", "BTC", "bc1... / 1... / 3...", "https://mempool.space/address/"),
    PrismChainSpec("SOL", "Solana", "SOL", "Base58 (32–44 chars)", "https://solscan.io/account/"),
    PrismChainSpec("BSC", "BNB Chain", "BNB", "0x...", "https://bscscan.com/address/"),
    PrismChainSpec("MATIC", "Polygon", "POL", "0x...", "https://polygonscan.com/address/"),
    PrismChainSpec("ARB", "Arbitrum", "ETH", "0x...", "https://arbiscan.io/address/"),
    PrismChainSpec("OP", "Optimism", "ETH", "0x...", "https://optimistic.etherscan.io/address/"),
    PrismChainSpec("BASE", "Base", "ETH", "0x...", "https://basescan.org/address/"),
    PrismChainSpec("AVAX", "Avalanche", "AVAX", "0x...", "https://snowtrace.io/address/"),
    PrismChainSpec("TRX", "TRON", "TRX", "T... (34 chars)", "https://tronscan.org/#/address/"),
    PrismChainSpec("TON", "TON", "TON", "EQ... / UQ...", "https://tonviewer.com/"),
    PrismChainSpec("XRP", "XRP Ledger", "XRP", "r... (25–35 chars)", "https://xrpscan.com/account/")
)

private val SwissTextDarkAccent = Color(0xFF141B2D)

val PRISM_GLOBAL_WALLET_PROVIDERS: List<GlobalWalletProvider> = listOf(
    GlobalWalletProvider("metamask", "MetaMask", "EVM Multi-Chain", "Global", "metamask://", "https://metamask.io", "ETH", SwissAmber),
    GlobalWalletProvider("trust", "Trust Wallet", "100+ Chains", "Global", "trust://", "https://trustwallet.com", "ETH", SwissPrimaryBlue),
    GlobalWalletProvider("phantom", "Phantom", "Solana · ETH · BTC", "Global", "phantom://", "https://phantom.app", "SOL", SwissViolet),
    GlobalWalletProvider("coinbase", "Coinbase Wallet", "EVM · Base · SOL", "Americas / EU", "cbwallet://", "https://www.coinbase.com/wallet", "BASE", SwissPrimaryBlue),
    GlobalWalletProvider("okx", "OKX Wallet", "Multi-Chain Web3", "APAC / Global", "okx://", "https://www.okx.com/web3", "ETH", SwissTextDarkAccent),
    GlobalWalletProvider("binance", "Binance Web3", "BNB · EVM · BTC", "Global", "bnc://", "https://www.binance.com/web3wallet", "BSC", SwissAmber),
    GlobalWalletProvider("bitget", "Bitget Wallet", "100+ Chains", "APAC / Global", "bitkeep://", "https://web3.bitget.com", "ETH", SwissEmerald),
    GlobalWalletProvider("tonkeeper", "Tonkeeper", "TON Network", "Global / CIS", "tonkeeper://", "https://tonkeeper.com", "TON", SwissPrimaryBlue),
    GlobalWalletProvider("tronlink", "TronLink", "TRON · USDT-TRC20", "Asia / Global", "tronlinkoutside://", "https://www.tronlink.org", "TRX", SwissCoral),
    GlobalWalletProvider("rainbow", "Rainbow", "Ethereum & L2s", "Global", "rainbow://", "https://rainbow.me", "ETH", SwissViolet),
    GlobalWalletProvider("ledger", "Ledger Live", "Hardware Cold", "Global", "ledgerlive://", "https://www.ledger.com/ledger-live", "BTC", SwissEmerald),
    GlobalWalletProvider("safepal", "SafePal", "Hardware & App", "Global", "safepalwallet://", "https://www.safepal.com", "BSC", SwissPrimaryBlue),
    GlobalWalletProvider("exodus", "Exodus", "BTC · SOL · Multi", "Global", "exodus://", "https://www.exodus.com", "BTC", SwissViolet),
    GlobalWalletProvider("walletconnect", "WalletConnect", "Universal Bridge", "Worldwide", "wc:", "https://walletconnect.network", "ETH", SwissPrimaryBlue)
)

fun prismExplorerUrlFor(chainCode: String, address: String): String {
    val clean = address.trim()
    val spec = PRISM_GLOBAL_CHAINS.firstOrNull {
        it.code.equals(chainCode, ignoreCase = true) || (chainCode.equals("EVM", ignoreCase = true) && it.code == "ETH")
    } ?: PRISM_GLOBAL_CHAINS.first()
    return "${spec.explorerBaseUrl}$clean"
}

fun launchGlobalWalletConnector(
    context: Context,
    provider: GlobalWalletProvider
): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(provider.deepLinkUri)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "${provider.name} app not installed — paste your public ${provider.defaultChainCode} address below to connect & monitor live.",
            Toast.LENGTH_LONG
        ).show()
        false
    } catch (_: Exception) {
        Toast.makeText(context, "Paste your ${provider.name} public address below to connect.", Toast.LENGTH_SHORT).show()
        false
    }
}

fun openPrismBlockExplorer(context: Context, chainCode: String, address: String) {
    runCatching {
        val url = prismExplorerUrlFor(chainCode, address)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "No browser available to open explorer", Toast.LENGTH_SHORT).show()
    }
}
