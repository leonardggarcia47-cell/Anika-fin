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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.engine.AgenticTradingDeskEngine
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
fun AgenticTradingScreen(
    onExecuteTrade: (String, String, Long, String, Boolean) -> Unit
) {
    var selectedToken by remember { mutableStateOf("ANIKA") }
    var orderSide by remember { mutableStateOf("BUY") }
    var orderType by remember { mutableStateOf("MARKET") }
    var amountUsdInput by remember { mutableStateOf("250000") } // $2,500.00
    var mevProtection by remember { mutableStateOf(true) }

    val tokens = listOf("ANIKA", "WETH", "USDC", "CBETH")
    val sides = listOf("BUY", "SELL")
    val types = listOf("MARKET", "LIMIT", "TWAP", "MEV_SNIPER")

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
                        Text("AGENTIC TRADING DESK v3.0", color = FinOsGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("FLASHBOTS PROTECT ACTIVE", color = EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Base Mainnet DEX Automated Order Routing & MEV Guard", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Execute high-frequency arbitrage, TWAP accumulation, and sandwich-resistant trades directly via Base liquidity pools.", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Order Form Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SELECT TOKEN PAIR", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tokens.forEach { token ->
                            val isSelected = selectedToken == token
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedToken = token },
                                label = { Text(token, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FinOsGold,
                                    selectedLabelColor = FinOsSurface,
                                    containerColor = FinOsSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("ORDER SIDE", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        sides.forEach { sd ->
                            val isSelected = orderSide == sd
                            Button(
                                onClick = { orderSide = sd },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) (if (sd == "BUY") EmeraldSuccess else com.example.ui.theme.CrimsonAlert) else FinOsSurfaceElevated,
                                    contentColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(sd, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("EXECUTION STRATEGY", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        types.forEach { tp ->
                            val isSelected = orderType == tp
                            FilterChip(
                                selected = isSelected,
                                onClick = { orderType = tp },
                                label = { Text(tp.replace("_", " "), fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BaseBlue,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = FinOsSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = amountUsdInput,
                        onValueChange = { amountUsdInput = it },
                        label = { Text("Order Size (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = FinOsGold,
                            unfocusedBorderColor = BorderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("trade_amount_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.padding(end = 4.dp))
                            Column {
                                Text("MEV Sandwich Protection", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Route via private Flashbots RPC", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                        Switch(
                            checked = mevProtection,
                            onCheckedChange = { mevProtection = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = FinOsGold, checkedTrackColor = BaseBlue)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val usdCents = (amountUsdInput.toDoubleOrNull() ?: 100.0) * 100
                            onExecuteTrade(selectedToken, orderSide, usdCents.toLong(), orderType, mevProtection)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                        modifier = Modifier.fillMaxWidth().testTag("execute_trade_button")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Execute $orderSide $selectedToken", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Live Base DEX Pool Liquidity Ticker
        item {
            Text("BASE DEX POOL LIQUIDITY METRICS", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        items(
            listOf(
                Triple("ANIKA/USDC", "$4,850,200", "$1,240,000 / 24h"),
                Triple("WETH/USDC", "$85,420,000", "$28,900,000 / 24h"),
                Triple("CBETH/WETH", "$32,100,000", "$8,450,000 / 24h")
            )
        ) { (pair, liq, vol) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurface),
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
                        Text(pair, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Base Uniswap v3 Pool • Fee: 0.3%", color = TextMuted, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(liq, color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Vol: $vol", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
