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
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CapitalFacility
import com.example.data.model.CapitalRepayment
import com.example.data.model.IpCollateralAsset
import com.example.ui.theme.BaseBlue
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
fun CapitalFinancingScreen(
    facilities: List<CapitalFacility>,
    repayments: List<CapitalRepayment>,
    assets: List<IpCollateralAsset>,
    onOpenOriginate: () -> Unit,
    onProcessRepayment: (CapitalRepayment, CapitalFacility) -> Unit
) {
    val totalPrincipal = facilities.sumOf { it.principalCents }
    val totalRepaid = facilities.sumOf { it.repaidCents }
    val totalOutstanding = facilities.sumOf { it.outstandingCents }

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
                    Text("ANIKA CAPITAL & LENDING ENGINE", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("IP-Backed Credit Facilities & Repayment Management", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Active Principal", color = TextSecondary, fontSize = 12.sp)
                            Text("$${totalPrincipal / 100.0}", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Repaid", color = TextSecondary, fontSize = 12.sp)
                            Text("$${totalRepaid / 100.0}", color = EmeraldSuccess, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Outstanding", color = TextSecondary, fontSize = 12.sp)
                            Text("$${totalOutstanding / 100.0}", color = FinOsGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenOriginate,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = TextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Originate New Capital Facility", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("CREDIT FACILITIES & LOAN AGREEMENTS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(facilities) { facility ->
            val collateral = assets.firstOrNull { it.id == facility.collateralAssetId }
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
                            Text(facility.facilityNumber, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Borrower: ${facility.borrowerEntity}", color = TextPrimary, fontSize = 13.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (facility.status == "ACTIVE") EmeraldSuccess.copy(alpha = 0.2f) else FinOsSurfaceElevated, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(facility.status, color = if (facility.status == "ACTIVE") EmeraldSuccess else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Secured By: ${collateral?.title ?: facility.collateralAssetId}", color = TextSecondary, fontSize = 12.sp)
                    Text("Interest Rate: ${facility.interestRateBps / 100.0}% • Counterparty: ${facility.counterpartyName}", color = TextMuted, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Disbursed: $${facility.disbursedCents / 100.0}", color = TextSecondary, fontSize = 12.sp)
                        Text("Outstanding: $${facility.outstandingCents / 100.0}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Text("AMORTIZATION & REPAYMENT INSTALLMENTS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(repayments) { rep ->
            val fac = facilities.firstOrNull { it.id == rep.facilityId }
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
                    Column {
                        Text("Installment #${rep.installmentNumber} (${fac?.facilityNumber ?: rep.facilityId})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Principal: $${rep.principalDueCents / 100.0} + Interest: $${rep.interestDueCents / 100.0}", color = TextMuted, fontSize = 11.sp)
                    }
                    if (rep.status == "PAID") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(end = 4.dp))
                            Text("Paid $${rep.paidCents / 100.0}", color = EmeraldSuccess, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (fac != null) {
                        Button(
                            onClick = { onProcessRepayment(rep, fac) },
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface)
                        ) {
                            Text("Pay $${rep.totalDueCents / 100.0}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
