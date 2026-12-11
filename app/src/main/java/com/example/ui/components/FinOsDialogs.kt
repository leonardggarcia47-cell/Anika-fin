package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankingAccount
import com.example.data.model.IpCollateralAsset
import com.example.engine.MetaMuseOrchestrator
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
fun TransferFundsDialog(
    accounts: List<BankingAccount>,
    onDismiss: () -> Unit,
    onConfirm: (sourceId: String, destId: String, amountCents: Long, notes: String) -> Unit
) {
    var sourceId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: "") }
    var destId by remember { mutableStateOf(accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id ?: "") }
    var amountInput by remember { mutableStateOf("50000") }
    var notesInput by remember { mutableStateOf("Internal treasury rebalancing") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Inter-Entity Treasury Transfer", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Source Account:", color = TextSecondary, fontSize = 12.sp)
                accounts.forEach { acc ->
                    val isSelected = acc.id == sourceId
                    Card(
                        onClick = { sourceId = acc.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) FinOsSurfaceElevated else FinOsSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(acc.accountName, color = if (isSelected) FinOsGold else TextPrimary, fontSize = 13.sp)
                            Text("$${acc.availableBalanceCents / 100.0}", color = EmeraldSuccess, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Destination Account:", color = TextSecondary, fontSize = 12.sp)
                accounts.forEach { acc ->
                    val isSelected = acc.id == destId
                    Card(
                        onClick = { destId = acc.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) FinOsSurfaceElevated else FinOsSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(acc.accountName, color = if (isSelected) FinOsGold else TextPrimary, fontSize = 13.sp)
                            Text(acc.accountType, color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("transfer_amount_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Transfer Memo") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("transfer_memo_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = (amountInput.toDoubleOrNull() ?: 0.0) * 100
                    onConfirm(sourceId, destId, amount.toLong(), notesInput)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("transfer_confirm_button")
            ) {
                Text("Execute Transfer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun TokenizeIpDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, creator: String, category: String, valuationCents: Long, royaltyBps: Int, standard: String) -> Unit
) {
    var title by remember { mutableStateOf("Garcia Sounds Holographic Symphony") }
    var creator by remember { mutableStateOf("Leonard G. Garcia / Garcia Sounds") }
    var category by remember { mutableStateOf("MUSIC_CATALOG") }
    var valuation by remember { mutableStateOf("25000000") }
    var royaltyBps by remember { mutableStateOf("500") } // 5%
    var standard by remember { mutableStateOf("ERC721") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Token, contentDescription = null, tint = BaseBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Base Mainnet IP Tokenization", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Network: Base Mainnet (Chain ID 8453)", color = BaseBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Asset Title") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("tokenize_title_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = creator,
                    onValueChange = { creator = it },
                    label = { Text("Creator / Owner") },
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
                    value = valuation,
                    onValueChange = { valuation = it },
                    label = { Text("Declared Valuation (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("tokenize_valuation_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = royaltyBps,
                        onValueChange = { royaltyBps = it },
                        label = { Text("EIP-2981 Bps (500=5%)") },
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
                        value = standard,
                        onValueChange = { standard = it },
                        label = { Text("Standard") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = FinOsGold,
                            unfocusedBorderColor = BorderSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = (valuation.toDoubleOrNull() ?: 0.0) * 100
                    val bps = royaltyBps.toIntOrNull() ?: 500
                    onConfirm(title, creator, category, amount.toLong(), bps, standard)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                modifier = Modifier.testTag("tokenize_confirm_button")
            ) {
                Text("Mint Deed on Base", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun FileUccDialog(
    assets: List<IpCollateralAsset>,
    onDismiss: () -> Unit,
    onConfirm: (asset: IpCollateralAsset, debtorName: String, debtorState: String) -> Unit
) {
    var selectedAssetId by remember { mutableStateOf(assets.firstOrNull()?.id ?: "") }
    var debtorName by remember { mutableStateOf("Garcia Sounds LLC") }
    var debtorState by remember { mutableStateOf("WA") }

    val selectedAsset = assets.firstOrNull { it.id == selectedAssetId } ?: assets.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("File UCC-1 Financing Statement", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Select Collateral Asset:", color = TextSecondary, fontSize = 12.sp)
                assets.forEach { ast ->
                    val isSelected = ast.id == selectedAssetId
                    Card(
                        onClick = { selectedAssetId = ast.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) FinOsSurfaceElevated else FinOsSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ast.title.take(28) + if (ast.title.length > 28) "..." else "", color = if (isSelected) FinOsGold else TextPrimary, fontSize = 12.sp)
                            Text(ast.perfectionStatus, color = if (ast.perfectionStatus == "PERFECTED") EmeraldSuccess else FinOsGold, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = debtorName,
                    onValueChange = { debtorName = it },
                    label = { Text("Debtor Legal Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("ucc_debtor_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = debtorState,
                    onValueChange = { debtorState = it },
                    label = { Text("Debtor State (WA, GA, NY, DE)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("ucc_state_input")
                )
                Text("UCC § 9-301 routing: WA routes to WA DOL ($25), GA to GSCCCA ($25), NY to NY DOS ($40), DE to DE SOS ($35).", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedAsset?.let { onConfirm(it, debtorName, debtorState) }
                },
                enabled = selectedAsset != null,
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("ucc_confirm_button")
            ) {
                Text("Record UCC-1", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun OriginateFacilityDialog(
    assets: List<IpCollateralAsset>,
    onDismiss: () -> Unit,
    onConfirm: (asset: IpCollateralAsset, borrower: String, counterparty: String, principalCents: Long) -> Unit
) {
    val eligibleAssets = assets.filter { !it.isPledged }
    var selectedAssetId by remember { mutableStateOf(eligibleAssets.firstOrNull()?.id ?: "") }
    var borrower by remember { mutableStateOf("GARCIA SOUNDS LLC") }
    var counterparty by remember { mutableStateOf("Global Media Capital Syndicate") }
    var principalInput by remember { mutableStateOf("5000000") }

    val selectedAsset = eligibleAssets.firstOrNull { it.id == selectedAssetId } ?: eligibleAssets.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Paid, contentDescription = null, tint = EmeraldSuccess)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Originate Capital Facility", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (eligibleAssets.isEmpty()) {
                    Text("No unpledged IP assets available. Please tokenize a new asset first.", color = TextMuted)
                } else {
                    Text("Select Unpledged Collateral (Max 35% LTV):", color = TextSecondary, fontSize = 12.sp)
                    eligibleAssets.forEach { ast ->
                        val isSelected = ast.id == selectedAssetId
                        Card(
                            onClick = { selectedAssetId = ast.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) FinOsSurfaceElevated else FinOsSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(ast.title, color = if (isSelected) FinOsGold else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Val: $${ast.verifiedValuationCents / 100.0}", color = TextSecondary, fontSize = 12.sp)
                                    Text("Max Credit: $${(ast.verifiedValuationCents * 0.35).toLong() / 100.0}", color = EmeraldSuccess, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = principalInput,
                        onValueChange = { principalInput = it },
                        label = { Text("Disbursement Amount (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = FinOsGold,
                            unfocusedBorderColor = BorderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("originate_principal_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = borrower,
                        onValueChange = { borrower = it },
                        label = { Text("Borrower Entity") },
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
                        value = counterparty,
                        onValueChange = { counterparty = it },
                        label = { Text("Syndicate / Counterparty") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = FinOsGold,
                            unfocusedBorderColor = BorderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = (principalInput.toDoubleOrNull() ?: 0.0) * 100
                    selectedAsset?.let { onConfirm(it, borrower, counterparty, amount.toLong()) }
                },
                enabled = selectedAsset != null,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = TextPrimary),
                modifier = Modifier.testTag("originate_confirm_button")
            ) {
                Text("Disburse Capital", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun SystemAuditDialog(
    report: MetaMuseOrchestrator.SystemDiagnosticReport,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess)
                Spacer(modifier = Modifier.width(8.dp))
                Text("META MUSE 8-Engine Audit", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinOsSurfaceElevated),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SYSTEM STATUS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(report.overallHealth, color = EmeraldSuccess, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Active Engines: ${report.activeEnginesCount}/8", color = TextPrimary, fontSize = 13.sp)
                        Text("Consolidated Assets: $${report.totalAssetsValuationCents / 100.0}", color = FinOsGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(if (report.trialBalanceBalanced) "✓ Double-Entry GL Balanced (0 Variance)" else "⚠ GL Variance Detected", color = if (report.trialBalanceBalanced) EmeraldSuccess else CrimsonAlert, fontSize = 12.sp)
                    }
                }

                Text("Verification Findings:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                report.findings.forEach { finding ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(finding, color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface)
            ) {
                Text("Acknowledge Audit", fontWeight = FontWeight.Bold)
            }
        }
    )
}
