package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankingAccount
import com.example.data.model.BusinessEntity
import com.example.data.model.CapitalFacility
import com.example.data.model.IpCollateralAsset
import com.example.data.model.MetaMuseAgentLog
import com.example.data.model.UniversalTransaction
import com.example.ui.FinOsNavSection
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExecutiveDashboardScreen(
    entities: List<BusinessEntity>,
    accounts: List<BankingAccount>,
    assets: List<IpCollateralAsset>,
    facilities: List<CapitalFacility>,
    transactions: List<UniversalTransaction>,
    logs: List<MetaMuseAgentLog>,
    onNavigate: (FinOsNavSection) -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenTokenize: () -> Unit,
    onOpenFileUcc: () -> Unit,
    onOpenOriginate: () -> Unit,
    onRunAudit: () -> Unit,
    isDecoyMode: Boolean = false
) {
    val totalCashCents = if (isDecoyMode) 1_250_00L else accounts.sumOf { it.availableBalanceCents }
    val totalAssetValuationCents = if (isDecoyMode) 5_000_00L else assets.sumOf { it.verifiedValuationCents }
    val totalFinancingOutstandingCents = if (isDecoyMode) 0L else facilities.sumOf { it.outstandingCents }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Terminal Header Banner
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(FinOsGold.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ANIKA FinOS v86.0", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(BaseBlue.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Base Mainnet • 8453", color = BaseBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("● 100% OPERATIONAL", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Universal Financial Technology & Transaction Operating System",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Banking · Commerce · Capital · IP Collateral · Base Blockchain · Double-Entry Ledger · META MUSE",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Top Metrics Grid
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                maxItemsInEachRow = 2
            ) {
                MetricCard(
                    title = "CONSOLIDATED IP VAULT",
                    value = "$${totalAssetValuationCents / 100.0}",
                    subtitle = "${assets.size} Base Tokenized Deeds",
                    accentColor = FinOsGold,
                    icon = Icons.Default.Token,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "TREASURY & CASH",
                    value = "$${totalCashCents / 100.0}",
                    subtitle = "${accounts.size} Multi-Entity Accounts",
                    accentColor = EmeraldSuccess,
                    icon = Icons.Default.AccountBalance,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "CAPITAL FINANCING",
                    value = "$${totalFinancingOutstandingCents / 100.0}",
                    subtitle = "${facilities.size} Active Loan Facilities",
                    accentColor = BaseBlue,
                    icon = Icons.Default.Paid,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "ACTIVE ENTITIES",
                    value = "${entities.size} Entities",
                    subtitle = "DE & WA Jurisdictions",
                    accentColor = Color(0xFFA855F7),
                    icon = Icons.Default.Lan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Command Actions
        item {
            Text("FINANCIAL CONTROL ACTIONS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenTransfer,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                    modifier = Modifier.testTag("action_transfer_button")
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Treasury Transfer", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = onOpenTokenize,
                    colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                    modifier = Modifier.testTag("action_tokenize_button")
                ) {
                    Icon(Icons.Default.Token, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Tokenize IP on Base", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = onOpenFileUcc,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsSurfaceElevated, contentColor = FinOsGold),
                    modifier = Modifier.testTag("action_file_ucc_button")
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Record UCC-1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = onOpenOriginate,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsSurfaceElevated, contentColor = EmeraldSuccess),
                    modifier = Modifier.testTag("action_originate_button")
                ) {
                    Icon(Icons.Default.Paid, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Originate Credit", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onRunAudit,
                    modifier = Modifier.testTag("action_audit_button")
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(end = 4.dp))
                    Text("Run AI System Audit", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Business Entity Hierarchy Cards
        item {
            Text("MULTI-ENTITY CORPORATE ARCHITECTURE", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            entities.forEach { entity ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(entity.legalName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${entity.entityType} • ${entity.jurisdiction}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(FinOsGold.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Target: $${entity.treasuryTargetCents / 100.0}", color = FinOsGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Recent Universal Transactions Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("RECENT UNIVERSAL TRANSACTIONS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { onNavigate(FinOsNavSection.TRANSACTIONS) }) {
                    Text("View All", fontSize = 11.sp, color = FinOsGold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(transactions.take(4)) { tx ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.category.replace("_", " "), color = FinOsGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(tx.notes.ifBlank { tx.counterparty }, color = TextPrimary, fontSize = 13.sp)
                        Text("Hash: ${tx.txHash.take(16)}... • ${tx.executionProvider}", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$${tx.amountCents / 100.0}", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(tx.settlementStatus, color = EmeraldSuccess, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.padding(2.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = accentColor, fontSize = 11.sp)
        }
    }
}
