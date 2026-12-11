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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Receipt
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
import com.example.data.model.CommerceCustomer
import com.example.data.model.CommerceInvoice
import com.example.data.model.CommerceSubscription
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
fun CommerceBillingScreen(
    customers: List<CommerceCustomer>,
    subscriptions: List<CommerceSubscription>,
    invoices: List<CommerceInvoice>,
    onCollectInvoice: (CommerceSubscription, CommerceCustomer) -> Unit
) {
    val totalRevenueCollected = invoices.filter { it.status == "PAID" }.sumOf { it.amountPaidCents }
    val outstandingInvoices = invoices.filter { it.status == "ISSUED" }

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
                    Text("ANIKA COMMERCE & REVENUE ENGINE", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("SaaS Subscriptions, Recurring Billing & Invoicing", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Total Recognized Revenue", color = TextSecondary, fontSize = 12.sp)
                            Text("$${totalRevenueCollected / 100.0}", color = EmeraldSuccess, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Active Subscribers", color = TextSecondary, fontSize = 12.sp)
                            Text("${customers.size} Enterprise Clients", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("ACTIVE RECURRING SUBSCRIPTIONS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(subscriptions) { sub ->
            val customer = customers.firstOrNull { it.id == sub.customerId }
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
                            Text(sub.planName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Client: ${customer?.name ?: sub.customerId}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(sub.status, color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Billing: ${sub.billingInterval}", color = TextMuted, fontSize = 12.sp)
                            Text("Rate: $${sub.amountCents / 100.0} / cycle", color = FinOsGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (customer != null) {
                            Button(
                                onClick = { onCollectInvoice(sub, customer) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = TextPrimary)
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                Text("Bill Cycle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("COMMERCE INVOICE LEDGER", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(invoices) { inv ->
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
                        Text(inv.invoiceNumber, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(inv.customerName, color = TextPrimary, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$${inv.amountDueCents / 100.0}", color = if (inv.status == "PAID") EmeraldSuccess else FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(if (inv.status == "PAID") "✓ Paid & Recognized" else "Issued (Pending)", color = if (inv.status == "PAID") EmeraldSuccess else TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
