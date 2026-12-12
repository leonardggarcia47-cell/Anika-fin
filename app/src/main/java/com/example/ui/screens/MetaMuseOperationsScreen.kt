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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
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
import com.example.data.model.MetaMuseAgentLog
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MetaMuseOperationsScreen(
    agentLogs: List<MetaMuseAgentLog>,
    aiInsightText: String?,
    onRunSystemAudit: () -> Unit,
    onQueryAi: (String) -> Unit
) {
    val dateFormat = SimpleDateFormat("MM/dd HH:mm:ss", Locale.US)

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("META MUSE UNIVERSAL INTELLIGENCE", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("GEMINI 2.5 FLASH ACTIVE", color = EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("AI Financial Coordination & Gemini LLM Analysis", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Coordinates Banking, Billing, Capital, Collateral, Blockchain, and Accounting reconciliation with Google Gemini AI intelligence.", color = TextSecondary, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRunSystemAudit,
                        colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Execute 8-Engine Deep Diagnostic Sweep", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Gemini AI Insight Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BaseBlue, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BaseBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("META MUSE Gemini AI Intelligence Feed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(FinOsSurfaceElevated, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Text(aiInsightText ?: "Tap below to query Gemini AI engine.", color = TextPrimary, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onQueryAi("Analyze current multi-entity treasury liquidity and Base Mainnet collateral standing.") },
                            colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Analyze Treasury", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onQueryAi("Evaluate UCC Article 9 perfection standing and capital facility risk metrics.") },
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsSurfaceElevated, contentColor = FinOsGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Assess Collateral", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("META MUSE RECONCILIATION & AUDIT LOGS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(agentLogs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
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
                            Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(end = 4.dp))
                            Text(log.operationType.replace("_", " "), color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text("${(log.confidenceScore * 100).toInt()}% Confidence", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(log.summary, color = TextPrimary, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Authorized By: ${log.authorizedBy}", color = TextMuted, fontSize = 11.sp)
                        Text(dateFormat.format(Date(log.timestamp)), color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
