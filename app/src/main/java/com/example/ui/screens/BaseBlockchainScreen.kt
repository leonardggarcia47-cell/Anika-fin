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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun BaseBlockchainScreen(
    assets: List<IpCollateralAsset>,
    onOpenTokenize: () -> Unit
) {
    var simPrice by remember { mutableStateOf("1000000") }
    var simBps by remember { mutableStateOf("500") }

    val calculatedRoyalty = ((simPrice.toDoubleOrNull() ?: 0.0) * ((simBps.toDoubleOrNull() ?: 500.0) / 10000.0))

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
}
