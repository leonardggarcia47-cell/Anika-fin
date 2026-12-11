package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GeneralLedgerEntry
import com.example.engine.DoubleEntryAccountingEngine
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
fun DoubleEntryLedgerScreen(
    ledgerEntries: List<GeneralLedgerEntry>,
    trialBalance: DoubleEntryAccountingEngine.TrialBalance,
    statements: DoubleEntryAccountingEngine.FinancialStatements
) {
    val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.US)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Trial Balance Verification Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (trialBalance.isBalanced) FinOsSurfaceVariant else FinOsSurfaceElevated),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (trialBalance.isBalanced) EmeraldSuccess else CrimsonAlert, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (trialBalance.isBalanced) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (trialBalance.isBalanced) EmeraldSuccess else CrimsonAlert
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                if (trialBalance.isBalanced) "DOUBLE-ENTRY GENERAL LEDGER: BALANCED" else "GENERAL LEDGER: VARIANCE DETECTED",
                                color = if (trialBalance.isBalanced) EmeraldSuccess else CrimsonAlert,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Text("Variance: $${trialBalance.varianceCents / 100.0}", color = TextSecondary, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Total Ledger Debits", color = TextSecondary, fontSize = 12.sp)
                            Text("$${trialBalance.totalDebitsCents / 100.0}", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Ledger Credits", color = TextSecondary, fontSize = 12.sp)
                            Text("$${trialBalance.totalCreditsCents / 100.0}", color = FinOsGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Consolidated Financial Statements Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("CONSOLIDATED FINANCIAL STATEMENTS", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Assets (1000s):", color = TextSecondary, fontSize = 13.sp)
                        Text("$${statements.totalAssetsCents / 100.0}", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Liabilities (2000s):", color = TextSecondary, fontSize = 13.sp)
                        Text("$${statements.totalLiabilitiesCents / 100.0}", color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Equity (3000s):", color = TextSecondary, fontSize = 13.sp)
                        Text("$${statements.totalEquityCents / 100.0}", color = FinOsGold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderSubtle))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Recognized Revenue:", color = TextSecondary, fontSize = 13.sp)
                        Text("$${statements.totalRevenueCents / 100.0}", color = EmeraldSuccess, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Income:", color = TextSecondary, fontSize = 13.sp)
                        Text("$${statements.netIncomeCents / 100.0}", color = if (statements.netIncomeCents >= 0) EmeraldSuccess else CrimsonAlert, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            Text("GENERAL LEDGER JOURNAL ENTRIES", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(ledgerEntries) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.accountCode, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(entry.accountName, color = TextPrimary, fontSize = 12.sp)
                        }
                        Text("${entry.description} • ${dateFormat.format(Date(entry.timestamp))}", color = TextMuted, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (entry.debitCents > 0) {
                            Text("DR $${entry.debitCents / 100.0}", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Text("CR $${entry.creditCents / 100.0}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
