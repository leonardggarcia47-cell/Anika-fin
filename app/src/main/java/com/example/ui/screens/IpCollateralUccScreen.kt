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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IpCollateralAsset
import com.example.data.model.UccFilingRecord
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FinOsGold
import com.example.ui.theme.FinOsSurface
import com.example.ui.theme.FinOsSurfaceElevated
import com.example.ui.theme.FinOsSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun IpCollateralUccScreen(
    assets: List<IpCollateralAsset>,
    uccFilings: List<UccFilingRecord>,
    onOpenFileUcc: () -> Unit,
    onNavigateToUccManagement: () -> Unit = {}
) {
    val totalValuation = assets.sumOf { it.verifiedValuationCents }
    val perfectedCount = assets.count { it.perfectionStatus == "PERFECTED" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ANIKA COLLATERAL & UCC ARTICLE 9 ENGINE", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("IP Digital Vault, Valuation & Statutory Perfection", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Total Verified IP Valuation", color = TextSecondary, fontSize = 12.sp)
                            Text("$${totalValuation / 100.0}", color = FinOsGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("UCC Perfection Ratio", color = TextSecondary, fontSize = 12.sp)
                            Text("$perfectedCount / ${assets.size} Perfected", color = EmeraldSuccess, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenFileUcc,
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Record UCC-1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = onNavigateToUccManagement,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_ucc_management_button")
                        ) {
                            Text("UCC Hub & Adapters", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("STATUTORY UCC ARTICLE 9 FILING STATEMENTS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(uccFilings) { record ->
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
                            Text(record.filingNumber, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Office: ${record.jurisdictionCode} • ${record.filingType}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(record.status, color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Debtor: ${record.debtorName}", color = TextPrimary, fontSize = 13.sp)
                    Text("Secured Party: ${record.securedPartyName}", color = TextSecondary, fontSize = 12.sp)
                    Text("Collateral: ${record.collateralSummary}", color = TextMuted, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Statutory Fee: $${record.statutoryFeeCents / 100.0}", color = TextSecondary, fontSize = 11.sp)
                        Text("Receipt: ${record.acknowledgmentReceiptUrl.take(30)}...", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        item {
            Text("REGISTERED IP COLLATERAL ASSETS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                            Text(asset.category.replace("_", " "), color = TextSecondary, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (asset.perfectionStatus == "PERFECTED") EmeraldSuccess.copy(alpha = 0.2f) else FinOsSurfaceElevated, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(asset.perfectionStatus, color = if (asset.perfectionStatus == "PERFECTED") EmeraldSuccess else FinOsGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Declared: $${asset.declaredValuationCents / 100.0}", color = TextSecondary, fontSize = 12.sp)
                        Text("Verified: $${asset.verifiedValuationCents / 100.0}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    if (asset.uccFilingNumber != null) {
                        Text("Linked UCC-1: ${asset.uccFilingNumber}", color = EmeraldSuccess, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
