package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccVerificationLogEntity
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UccFilingManagementCard(
    filing: UccFilingRecord,
    onValidate: () -> Unit,
    onRecordWithWriteGate: () -> Unit,
    onVerifyAdapters: () -> Unit,
    onFileContinuation: () -> Unit,
    onFileAmendment: () -> Unit,
    onFileTermination: () -> Unit,
    onInspectReceipt: () -> Unit,
    onCycleSevenState: (fieldKey: String, nextValue: String) -> Unit
) {
    var expandedMatrix by remember { mutableStateOf(false) }
    val statusColor = when (filing.status) {
        "RECORDED", "AMENDED" -> EmeraldSuccess
        "VALIDATED", "SUBMITTED" -> BaseBlue
        "DRAFT" -> AmberPending
        "TERMINATED", "LAPSED" -> CrimsonAlert
        else -> TextSecondary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .testTag("ucc_filing_card_${filing.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(filing.filingNumber, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${filing.jurisdictionCode} • ${filing.filingType}", color = TextSecondary, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(filing.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            UccLifecycleStepper(currentStatus = filing.status)

            Spacer(modifier = Modifier.height(8.dp))
            Text("Debtor: ${filing.debtorName}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Secured Party: ${filing.securedPartyName}", color = TextSecondary, fontSize = 11.sp)
            Text(filing.collateralSummary, color = TextMuted, fontSize = 11.sp, maxLines = 2)

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FinOsSurfaceElevated, RoundedCornerShape(8.dp))
                    .clickable { expandedMatrix = !expandedMatrix }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "7-State Perfection Matrix • ${filing.perfectionStatus} / ${filing.priorityStatus}",
                    color = FinOsGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (expandedMatrix) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle 7-State Matrix",
                    tint = FinOsGold,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expandedMatrix) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    val stateEntries = listOf(
                        Triple("OWNERSHIP", filing.ownershipStatus, if (filing.ownershipStatus == "VERIFIED") "PENDING" else "VERIFIED"),
                        Triple("ATTACHMENT", filing.attachmentStatus, if (filing.attachmentStatus == "ATTACHED") "UNATTACHED" else "ATTACHED"),
                        Triple("PERFECTION", filing.perfectionStatus, if (filing.perfectionStatus == "PERFECTED") "TEMPORARY" else "PERFECTED"),
                        Triple("PRIORITY", filing.priorityStatus, if (filing.priorityStatus == "FIRST_LIEN") "JUNIOR" else "FIRST_LIEN"),
                        Triple("ACCEPTANCE", filing.filingAcceptanceStatus, if (filing.filingAcceptanceStatus == "ACCEPTED") "PENDING_REVIEW" else "ACCEPTED"),
                        Triple("FUNDING", filing.fundingStatus, if (filing.fundingStatus == "SETTLED") "ESCROW_HELD" else "SETTLED"),
                        Triple("RELEASE", filing.releaseStatus, if (filing.releaseStatus == "ACTIVE_LIEN") "PARTIAL_RELEASE" else "ACTIVE_LIEN")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stateEntries.forEach { (key, currentVal, nextVal) ->
                            val isGreen = currentVal in listOf("VERIFIED", "ATTACHED", "PERFECTED", "FIRST_LIEN", "ACCEPTED", "SETTLED", "ACTIVE_LIEN")
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isGreen) EmeraldSuccess.copy(alpha = 0.14f) else AmberPending.copy(alpha = 0.14f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isGreen) EmeraldSuccess.copy(alpha = 0.4f) else AmberPending.copy(alpha = 0.4f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onCycleSevenState(key, nextVal) }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    "$key: $currentVal",
                                    color = if (isGreen) EmeraldSuccess else AmberPending,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (filing.onChainAnchorRef.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Anchor: ${filing.onChainAnchorRef}",
                            color = BaseBlue,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (filing.status == "DRAFT") {
                    Button(
                        onClick = onValidate,
                        colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("ucc_validate_btn_${filing.id}")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Validate Schema", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (filing.status in listOf("DRAFT", "VALIDATED", "SUBMITTED")) {
                    Button(
                        onClick = onRecordWithWriteGate,
                        colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("ucc_record_gate_btn_${filing.id}")
                    ) {
                        Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Write-Gate Record", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onVerifyAdapters,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("ucc_verify_adapter_btn_${filing.id}")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verify Adapter", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                if (filing.status in listOf("RECORDED", "AMENDED")) {
                    OutlinedButton(
                        onClick = onFileContinuation,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Continue +5Y", color = FinOsGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onFileAmendment,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("UCC-3 Amend", color = TextPrimary, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onFileTermination,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Terminate", color = CrimsonAlert, fontSize = 11.sp)
                    }
                }

                OutlinedButton(
                    onClick = onInspectReceipt,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Digest", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun UccLifecycleStepper(currentStatus: String) {
    val stages = listOf("DRAFT", "VALIDATED", "SUBMITTED", "RECORDED")
    val activeIdx = when (currentStatus) {
        "DRAFT" -> 0
        "VALIDATED" -> 1
        "SUBMITTED" -> 2
        "RECORDED", "AMENDED" -> 3
        "TERMINATED", "LAPSED" -> 3
        else -> 0
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        stages.forEachIndexed { idx, label ->
            val reached = idx <= activeIdx
            val stepColor = when {
                currentStatus == "TERMINATED" && idx == 3 -> CrimsonAlert
                reached -> EmeraldSuccess
                else -> BorderSubtle
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(stepColor, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    if (currentStatus == "TERMINATED" && idx == 3) "TERMINATED" else label,
                    color = if (reached) stepColor else TextMuted,
                    fontSize = 9.sp,
                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun UccVerificationAdapterCard(
    adapter: UccVerificationAdapterEntity,
    onCheckHealth: () -> Unit,
    onConfigureCredentials: () -> Unit
) {
    val statusColor = when (adapter.lastHealthStatus) {
        "VERIFIED", "RPC_ONLINE" -> EmeraldSuccess
        "STANDBY_CONFIG_REQUIRED" -> AmberPending
        else -> CrimsonAlert
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            .testTag("ucc_adapter_card_${adapter.adapterId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(adapter.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${adapter.jurisdictionCode} • ${adapter.protocolType}", color = BaseBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(adapter.lastHealthStatus, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(adapter.endpointUrl, color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(4.dp))
            Text(adapter.lastDiagnosticMessage, color = TextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Auth: ${adapter.authScheme}",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text(
                    "Capabilities: ${if (adapter.supportsFilingSubmission) "File" else "ReadOnly"}${if (adapter.supportsDebtorSearch) " · Search" else ""}${if (adapter.supportsReceiptVerification) " · Verify" else ""}",
                    color = FinOsGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCheckHealth,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsSurfaceElevated, contentColor = EmeraldSuccess),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("adapter_check_btn_${adapter.adapterId}")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run On-Demand Check", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (adapter.authScheme != "READ_ONLY_RPC") {
                    OutlinedButton(
                        onClick = onConfigureCredentials,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adapter_config_btn_${adapter.adapterId}")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = FinOsGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (adapter.credentialStatus == "CONFIGURED") "Update Session Key" else "Bind Credentials",
                            color = FinOsGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UccVerificationLogCard(log: UccVerificationLogEntity) {
    val dateFmt = SimpleDateFormat("MM/dd HH:mm:ss", Locale.US)
    val badgeColor: Color = when (log.resultStatus) {
        "VERIFIED", "RPC_VERIFIED", "PASSED" -> EmeraldSuccess
        "CONFIGURATION_REQUIRED" -> AmberPending
        else -> CrimsonAlert
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = badgeColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${log.actionType} • ${log.jurisdictionCode}", color = FinOsGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(log.resultStatus, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(log.details, color = TextPrimary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${log.filingNumber} • ${log.signatureOrDigest.take(18)}", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                Text(dateFmt.format(Date(log.timestamp)), color = TextSecondary, fontSize = 10.sp)
            }
        }
    }
}
