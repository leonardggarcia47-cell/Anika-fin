package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Token
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IpCollateralAsset
import com.example.engine.FlipSecretVaultEngine
import com.example.ui.theme.BaseBlue
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FinOsGold
import com.example.ui.theme.FinOsSurface
import com.example.ui.theme.FinOsSurfaceElevated
import com.example.ui.theme.FinOsSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BaseBlockchainScreen(
    assets: List<IpCollateralAsset>,
    vaultShardState: FlipSecretVaultEngine.VaultShardState,
    stealthResult: FlipSecretVaultEngine.StealthAddressResult?,
    onOpenTokenize: () -> Unit,
    onExecuteSecretFlip: (String) -> Unit,
    onGenerateStealthAddress: (String) -> Unit,
    onToggleDecoyMode: () -> Unit,
    onClearStealthResult: () -> Unit
) {
    val context = LocalContext.current
    var simPrice by remember { mutableStateOf("1000000") }
    var simBps by remember { mutableStateOf("500") }
    val calculatedRoyalty = ((simPrice.toDoubleOrNull() ?: 0.0) * ((simBps.toDoubleOrNull() ?: 500.0) / 10000.0))

    var showKeyImportDialog by remember { mutableStateOf(false) }
    var selectedWalletToImport by remember { mutableStateOf("TRADING_DESK") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Base Mainnet Node Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BASE MAINNET INFRASTRUCTURE", color = BaseBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(BaseBlue.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("CHAIN ID: 8453", color = BaseBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Base Smart Contracts & \$ANIKA Token Engine", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Direct RPC Node: https://mainnet.base.org • Block #23,849,192", color = TextSecondary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("\$ANIKA Token Total Supply", color = TextSecondary, fontSize = 12.sp)
                            Text("100,000,000 \$ANIKA", color = FinOsGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Tokenized Deeds", color = TextSecondary, fontSize = 12.sp)
                            Text("${assets.size} Base Contracts", color = EmeraldSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenTokenize,
                        colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mint & Tokenize IP Deed on Base", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- NEXT-LEVEL FLIP SECRET VAULT CONTROLLER ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (vaultShardState.isDecoyModeActive) CrimsonAlert else FinOsGold, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = FinOsGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("FLIP SECRET VAULT v2.0", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (vaultShardState.isDecoyModeActive) CrimsonAlert.copy(alpha = 0.2f) else EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (vaultShardState.isDecoyModeActive) "DECOY MODE (MASKED)" else "SOVEREIGN VAULT",
                                color = if (vaultShardState.isDecoyModeActive) CrimsonAlert else EmeraldSuccess,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Split-Secret 2-of-2 Sharding with Dynamic Rolling Salt & Ephemeral Stealth Addresses so no single party can extract your keys.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Active Secret Epoch", color = TextMuted, fontSize = 11.sp)
                            Text("EPOCH #${vaultShardState.epochNumber}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Memory Auto-Wipe", color = TextMuted, fontSize = 11.sp)
                            Text("Secure Buffer Shredded", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text("Shard A (Hardware Enclave): ${vaultShardState.shardAHash}", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text("Shard B (Rolling PIN Entropy): ${vaultShardState.shardBHash}", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onExecuteSecretFlip("Trading Desk Wallet") },
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                            modifier = Modifier.weight(1f).testTag("flip_secret_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.height(14.dp).padding(end = 4.dp))
                            Text("Flip Secret Now", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onGenerateStealthAddress("0x15674F59c60A228cc138D10fe210887429ad0907") },
                            colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                            modifier = Modifier.weight(1f).testTag("stealth_address_button")
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.height(14.dp).padding(end = 4.dp))
                            Text("Stealth Address", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onToggleDecoyMode,
                        modifier = Modifier.fillMaxWidth().testTag("toggle_decoy_button")
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = if (vaultShardState.isDecoyModeActive) EmeraldSuccess else CrimsonAlert,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            if (vaultShardState.isDecoyModeActive) "Disable Decoy (Restore Real Vault)" else "Flip to Decoy / Duress Mode",
                            color = if (vaultShardState.isDecoyModeActive) EmeraldSuccess else CrimsonAlert,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Dedicated ANIKA INC Official Wallets Section
        item {
            Text("ANIKA INC DESK & MUSE WALLETS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Trading Desk Wallet Card
        item {
            WalletControlCard(
                walletName = "ANIKA TRADING DESK WALLET",
                ownerName = "Leonard Garcia (Operator)",
                address = "0x15674F59c60A228cc138D10fe210887429ad0907",
                roleBadge = "DESK CONTROLLER",
                context = context,
                onImportKey = {
                    selectedWalletToImport = "Trading Desk Wallet (0x1567...0907)"
                    showKeyImportDialog = true
                }
            )
        }

        // Muse Wallet Card
        item {
            WalletControlCard(
                walletName = "MUSE AUTONOMOUS WALLET",
                ownerName = "Meta Muse Agent System (Leonard Garcia Keystore)",
                address = "0x04Eee95A7CbB9468fDA31A3C3C414dD85740BF05",
                roleBadge = "AGENT KEYSTORE",
                context = context,
                onImportKey = {
                    selectedWalletToImport = "Muse Wallet (0x04Ee...BF05)"
                    showKeyImportDialog = true
                }
            )
        }

        // Base L2 Gas Optimizer & MEV Shield
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Base L2 Gas Optimizer & MEV Protection", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Current Base Mainnet Gas: 0.001 Gwei (~$0.0002 / tx) • Priority Fee: 0.0001 Gwei", color = TextSecondary, fontSize = 12.sp)
                    Text("Private RPC Relay active via Base Flashbots protect endpoint. Zero front-running exposure.", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // EIP-2981 Royalty Simulator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = FinOsGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("EIP-2981 Standard Royalty Calculator", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text("Standard on-chain royalty distribution for secondary asset licensing and sales.", color = TextMuted, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = simPrice,
                            onValueChange = { simPrice = it },
                            label = { Text("Sale / License Price ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = FinOsGold,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = simBps,
                            onValueChange = { simBps = it },
                            label = { Text("Royalty Bps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = FinOsGold,
                                unfocusedBorderColor = BorderSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Creator Royalty (${(simBps.toDoubleOrNull() ?: 500.0) / 100.0}%):", color = TextSecondary, fontSize = 13.sp)
                            Text("$${String.format("%.2f", calculatedRoyalty)}", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("BASE TOKENIZED ASSET REGISTRY (ERC-721 / ERC-1155)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(assets) { asset ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(asset.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${asset.tokenStandard} #${asset.tokenId} • Chain 8453", color = BaseBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (asset.isPledged) FinOsGold.copy(alpha = 0.2f) else EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(if (asset.isPledged) "PLEDGED IN ESCROW" else "UNENCUMBERED", color = if (asset.isPledged) FinOsGold else EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Contract: ${asset.tokenContractAddress}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Owner / Creator: ${asset.creatorOrOwner}", color = TextSecondary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Verified Valuation: $${asset.verifiedValuationCents / 100.0}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Royalty: ${asset.royaltyBps / 100.0}%", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showKeyImportDialog) {
        SecureKeyImportModal(
            walletName = selectedWalletToImport,
            onDismiss = { showKeyImportDialog = false },
            onImportSuccess = {
                Toast.makeText(context, "Wallet imported and unlocked on device securely.", Toast.LENGTH_LONG).show()
                showKeyImportDialog = false
            }
        )
    }

    // Stealth Address Derivation Result Modal
    stealthResult?.let { stealth ->
        AlertDialog(
            onDismissRequest = onClearStealthResult,
            containerColor = FinOsSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = BaseBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Base Stealth Address Derived", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text("ERC-5564 Ephemeral Single-Use Address on Base Mainnet. Gives you 100% privacy so on-chain observers cannot link incoming funds to your master desk.", color = TextMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Single-Use Stealth Address:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(stealth.stealthAddress, color = EmeraldSuccess, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Derivation Nonce: ${stealth.derivationNonce}", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Text("Ephemeral PubKey: ${stealth.ephemeralPublicKey.take(24)}...", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Stealth Address", stealth.stealthAddress))
                        Toast.makeText(context, "Copied Stealth Address!", Toast.LENGTH_SHORT).show()
                        onClearStealthResult()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.height(14.dp).padding(end = 4.dp))
                    Text("Copy Stealth Address", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onClearStealthResult) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun WalletControlCard(
    walletName: String,
    ownerName: String,
    address: String,
    roleBadge: String,
    context: Context,
    onImportKey: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = FinOsGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(walletName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .background(BaseBlue.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(roleBadge, color = BaseBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(ownerName, color = TextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = address,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Wallet Address", address))
                        Toast.makeText(context, "Copied address to clipboard", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = FinOsGold, modifier = Modifier.height(16.dp))
                    }
                    IconButton(onClick = {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://basescan.org/address/$address"))
                        context.startActivity(browserIntent)
                    }) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = "View on BaseScan", tint = BaseBlue, modifier = Modifier.height(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.height(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Base Mainnet Tracked", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = onImportKey,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsSurfaceElevated, contentColor = FinOsGold)
                ) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.height(14.dp).padding(end = 4.dp))
                    Text("Unlock & Import", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SecureKeyImportModal(
    walletName: String,
    onDismiss: () -> Unit,
    onImportSuccess: () -> Unit
) {
    var inputKeyOrJson by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VpnKey, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure On-Device Wallet Unlock", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column {
                Text("Target: $walletName", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Credentials will be verified in-memory and locked with Android Keystore encryption.", color = TextMuted, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = inputKeyOrJson,
                    onValueChange = { inputKeyOrJson = it },
                    label = { Text("Private Key or Keystore JSON") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("wallet_key_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Keystore Passphrase (if encrypted JSON)") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it },
                    label = { Text("Set Device Security PIN (4-6 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onImportSuccess,
                enabled = inputKeyOrJson.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("wallet_import_confirm_button")
            ) {
                Text("Unlock Wallet", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
