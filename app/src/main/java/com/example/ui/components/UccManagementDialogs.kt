package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IpCollateralAsset
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccWriteGateRequest
import com.example.ui.theme.AmberPending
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UccWriteGateDialog(
    request: UccWriteGateRequest,
    onApprove: () -> Unit,
    onCancel: () -> Unit
) {
    val chainLabel = if (request.targetChainId == 84532L) "Base Sepolia (84532)" else "Base Mainnet (8453)"
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = "Write Gate", tint = AmberPending)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explicit Write-Gate Approval", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AmberPending.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .border(1.dp, AmberPending.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        "Guardrail #4 Active: State changes and on-chain anchors require your explicit approval before dispatch.",
                        color = AmberPending,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                GateDetailRow("Operation", request.actionLabel)
                GateDetailRow("Filing Ref", request.filingNumber)
                GateDetailRow("Jurisdiction", request.jurisdictionCode)
                GateDetailRow("Debtor", request.debtorName)
                GateDetailRow("Statutory Fee", "$${"%.2f".format(request.statutoryFeeCents / 100.0)}")
                GateDetailRow("Target Network", chainLabel)
                GateDetailRow("Verifier Contract", request.targetContract)
                GateDetailRow("Signer Anchor", request.signerIdentity)
                if (request.amendmentSummary.isNotBlank()) {
                    GateDetailRow("Amendment", request.amendmentSummary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onApprove,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = TextPrimary),
                modifier = Modifier.testTag("ucc_write_gate_approve_button")
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                Text("Approve & Dispatch", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.testTag("ucc_write_gate_cancel_button")
            ) {
                Text("Keep Read-Only", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun GateDetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label.uppercase(), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateUccFilingWizardDialog(
    assets: List<IpCollateralAsset>,
    onDismiss: () -> Unit,
    onSaveDraft: (asset: IpCollateralAsset, debtorName: String, debtorState: String) -> Unit,
    onSubmitWriteGate: (asset: IpCollateralAsset, debtorName: String, debtorState: String) -> Unit
) {
    var selectedAssetId by remember { mutableStateOf(assets.firstOrNull()?.id ?: "") }
    var debtorName by remember { mutableStateOf("Garcia Sounds LLC") }
    var selectedState by remember { mutableStateOf("WA") }
    val selectedAsset = assets.firstOrNull { it.id == selectedAssetId } ?: assets.firstOrNull()

    val stateSpecs = listOf(
        Triple("WA", "WA_DOL", "$25.00 · B2G XML"),
        Triple("GA", "GA_GSCCCA", "$25.00 · SOAP 1.1"),
        Triple("NY", "NY_DOS", "$40.00 · XML 2025"),
        Triple("DE", "DE_SOS", "$35.00 · SOS Direct")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("New UCC-1 Multi-State Filing", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("1. Select Verified IP Collateral", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                assets.forEach { asset ->
                    val isSelected = asset.id == selectedAssetId
                    Card(
                        onClick = { selectedAssetId = asset.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) FinOsSurfaceElevated else FinOsSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .border(1.dp, if (isSelected) FinOsGold else BorderSubtle, RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                asset.title.take(26) + if (asset.title.length > 26) "..." else "",
                                color = if (isSelected) FinOsGold else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                asset.perfectionStatus,
                                color = if (asset.perfectionStatus == "PERFECTED") EmeraldSuccess else AmberPending,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("2. Article 9 Jurisdiction Office (UCC § 9-301 / 9-307)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stateSpecs.forEach { (code, office, feeInfo) ->
                        val selected = selectedState == code
                        FilterChip(
                            selected = selected,
                            onClick = { selectedState = code },
                            label = {
                                Column {
                                    Text(office, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(feeInfo, fontSize = 9.sp)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FinOsGold.copy(alpha = 0.22f),
                                selectedLabelColor = FinOsGold
                            ),
                            modifier = Modifier.testTag("ucc_state_chip_$code")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = debtorName,
                    onValueChange = { debtorName = it },
                    label = { Text("Debtor Registered Organization Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = FinOsGold,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ucc_wizard_debtor_input")
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        selectedAsset?.let {
                            onSaveDraft(it, debtorName, selectedState)
                            onDismiss()
                        }
                    },
                    enabled = selectedAsset != null && debtorName.isNotBlank(),
                    modifier = Modifier.testTag("ucc_wizard_draft_button")
                ) {
                    Text("Stage Draft", color = FinOsGold, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        selectedAsset?.let {
                            onSubmitWriteGate(it, debtorName, selectedState)
                            onDismiss()
                        }
                    },
                    enabled = selectedAsset != null && debtorName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                    modifier = Modifier.testTag("ucc_wizard_submit_button")
                ) {
                    Text("Record Filing", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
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
fun ConfigureUccAdapterDialog(
    adapter: UccVerificationAdapterEntity,
    onDismiss: () -> Unit,
    onBindCredentials: (primaryId: String, secretToken: String) -> Unit,
    onClearCredentials: () -> Unit
) {
    var primaryId by remember { mutableStateOf("") }
    var secretToken by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Key, contentDescription = null, tint = BaseBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Adapter Credentials", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column {
                Text(adapter.displayName, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${adapter.protocolType} • ${adapter.authScheme}", color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(end = 6.dp))
                        Text(
                            "Credentials are held strictly in volatile memory for this session and never stored in plaintext.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = primaryId,
                    onValueChange = { primaryId = it },
                    label = { Text("Subscriber / Vendor / Submitter ID") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BaseBlue,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adapter_primary_id_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = secretToken,
                    onValueChange = { secretToken = it },
                    label = { Text("API Key / Password / Escrow Token") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BaseBlue,
                        unfocusedBorderColor = BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adapter_secret_token_input")
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (adapter.credentialStatus == "CONFIGURED") {
                    OutlinedButton(onClick = {
                        onClearCredentials()
                        onDismiss()
                    }) {
                        Text("Clear", color = CrimsonAlert)
                    }
                }
                Button(
                    onClick = {
                        onBindCredentials(primaryId, secretToken)
                        onDismiss()
                    },
                    enabled = primaryId.isNotBlank() && secretToken.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                    modifier = Modifier.testTag("adapter_bind_confirm_button")
                ) {
                    Text("Bind & Verify", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
fun UccAmendmentDialog(
    filing: UccFilingRecord,
    onDismiss: () -> Unit,
    onConfirmAmendment: (summary: String) -> Unit
) {
    var summary by remember { mutableStateOf("Expand collateral schedule to include Base L2 EIP-2981 royalty streams.") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Text("UCC-3 Amendment (${filing.filingNumber})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column {
                Text("Jurisdiction: ${filing.jurisdictionCode} • Fee: $25.00", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Collateral / Party Amendment Summary") },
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
                onClick = {
                    onConfirmAmendment(summary)
                    onDismiss()
                },
                enabled = summary.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface)
            ) {
                Text("Stage Write-Gate", fontWeight = FontWeight.Bold)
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
fun UccReceiptDetailsDialog(
    filing: UccFilingRecord,
    onDismiss: () -> Unit
) {
    val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Acknowledgment & Digest", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                GateDetailRow("Filing Number", filing.filingNumber)
                GateDetailRow("Type & Status", "${filing.filingType} • ${filing.status}")
                GateDetailRow("Jurisdiction", filing.jurisdictionCode)
                GateDetailRow("Filing Date", dateFmt.format(Date(filing.filingDate)))
                GateDetailRow("Statutory Lapse Date", dateFmt.format(Date(filing.lapseDate)))
                GateDetailRow("Verification Digest", filing.verificationDigest.ifBlank { "Pending verification" })
                GateDetailRow("On-Chain RWA Anchor", filing.onChainAnchorRef.ifBlank { "Unanchored" })
                GateDetailRow("Receipt URL", filing.acknowledgmentReceiptUrl.ifBlank { "Pending recording receipt" })
                Spacer(modifier = Modifier.height(6.dp))
                Text("Collateral Schedule:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(filing.collateralSummary, color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface)
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}
