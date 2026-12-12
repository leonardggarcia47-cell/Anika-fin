package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NexusCapitalizationEntryEntity
import com.example.data.model.UccVerificationAdapterEntity
import com.example.engine.NexusUccDossierEngine
import com.example.ui.components.AddCustomAdapterDialog
import com.example.ui.components.ConfigureUccAdapterDialog
import com.example.ui.components.EditAdapterEndpointDialog
import com.example.ui.components.IngestNexusEventDialog
import com.example.ui.components.PartnerDossierExportDialog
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StateAdapterManagementScreen(
    uccAdapters: List<UccVerificationAdapterEntity>,
    nexusEntries: List<NexusCapitalizationEntryEntity>,
    selectedBaseChainId: Long,
    isVerifying: Boolean,
    onSelectBaseChain: (Long) -> Unit,
    onCheckAdapterHealth: (String) -> Unit,
    onVerifyAllAdaptersOnDemand: () -> Unit,
    onSaveEndpointConfig: (
        adapterId: String,
        endpointUrl: String,
        environmentMode: String,
        webhookIngressUrl: String,
        timeoutSeconds: Int,
        tlsStrictMode: Boolean,
        statutoryFeeCents: Long,
        isEnabled: Boolean
    ) -> Unit,
    onAddCustomAdapter: (
        displayName: String,
        adapterCategory: String,
        jurisdictionCode: String,
        protocolType: String,
        endpointUrl: String,
        authScheme: String,
        environmentMode: String,
        statutoryFeeCents: Long
    ) -> Unit,
    onToggleAdapterEnabled: (UccVerificationAdapterEntity) -> Unit,
    onBindAdapterCredentials: (adapterId: String, primaryId: String, secretToken: String) -> Unit,
    onClearAdapterCredentials: (adapterId: String) -> Unit,
    onIngestCanonicalEvent: (NexusUccDossierEngine.UccVerifiedEventInput) -> Unit,
    onVerifyBaseReceiptForEntry: (NexusCapitalizationEntryEntity, String) -> Unit,
    onRequestWebhookDispatch: (targetUrl: String, entry: NexusCapitalizationEntryEntity) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("ALL") }

    var adapterToEdit by remember { mutableStateOf<UccVerificationAdapterEntity?>(null) }
    var adapterForCredentials by remember { mutableStateOf<UccVerificationAdapterEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showIngestDialog by remember { mutableStateOf(false) }
    var dossierEntryToInspect by remember { mutableStateOf<NexusCapitalizationEntryEntity?>(null) }

    val filteredAdapters = remember(uccAdapters, selectedCategory) {
        if (selectedCategory == "ALL") {
            uccAdapters
        } else {
            uccAdapters.filter { it.adapterCategory.equals(selectedCategory, ignoreCase = true) }
        }
    }

    val govCount = uccAdapters.count { it.adapterCategory == "GOVERNMENT" }
    val commercialCount = uccAdapters.count { it.adapterCategory == "COMMERCIAL" }
    val rpcCount = uccAdapters.count { it.adapterCategory == "ONCHAIN_ANCHOR" }
    val defaultNexusUrl = uccAdapters.firstOrNull { it.adapterId == "ANIKA_NEXUS_INGEST" }?.endpointUrl
        ?: "https://nexus.anika.internal/api/v1/nexus/ucc-ingest"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("state_adapter_management_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Unified Architecture Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FinOsGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(FinOsSurfaceElevated, FinOsSurfaceVariant)))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // GCLS reserved strictly for visual logo badge usage per architecture spec
                            Box(
                                modifier = Modifier
                                    .background(FinOsGold, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text("GCLS", color = FinOsSurface, fontWeight = FontWeight.Black, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ANIKA INC • GARCIA HOLDINGS LLC",
                                color = FinOsGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("EVENT-DRIVEN ONLY", color = EmeraldSuccess, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "State Adapter & Endpoint Registry",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Custodian: Leonard Joseph Garcia • Anchor: leonardg.base.eth (0x2E85...dF16)",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = BaseBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "432 Hz Reference Pitch / 528 Hz Harmonic Center",
                            color = BaseBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedBaseChainId == 8453L,
                            onClick = { onSelectBaseChain(8453L) },
                            label = { Text("Base Mainnet (8453)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BaseBlue.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("adapter_chain_mainnet_chip")
                        )
                        FilterChip(
                            selected = selectedBaseChainId == 84532L,
                            onClick = { onSelectBaseChain(84532L) },
                            label = { Text("Base Sepolia (84532)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BaseBlue.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("adapter_chain_sepolia_chip")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AdapterSummaryStat("Government", "$govCount", BaseBlue)
                        AdapterSummaryStat("Commercial", "$commercialCount", FinOsGold)
                        AdapterSummaryStat("On-Chain", "$rpcCount", EmeraldSuccess)
                        AdapterSummaryStat("Nexus Ledger", "${nexusEntries.size}", FinOsGold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("state_adapter_add_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Endpoint", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onVerifyAllAdaptersOnDemand,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("state_adapter_health_sweep_button")
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Health Sweep", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (isVerifying) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            color = FinOsGold,
                            trackColor = FinOsSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Sub-Tabs: Endpoint Configuration vs Nexus Ledger & Partner Dossier Exporter
        item {
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = FinOsSurface,
                contentColor = FinOsGold,
                indicator = { tabPositions ->
                    if (selectedSubTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                            color = FinOsGold
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Endpoints (${uccAdapters.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("state_adapter_tab_endpoints")
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Nexus & Dossier (${nexusEntries.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("state_adapter_tab_nexus")
                )
            }
        }

        when (selectedSubTab) {
            0 -> {
                // Category Filter Chips (ALL, GOVERNMENT, COMMERCIAL, ONCHAIN_ANCHOR)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ALL", "GOVERNMENT", "COMMERCIAL", "ONCHAIN_ANCHOR").forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        when (cat) {
                                            "ONCHAIN_ANCHOR" -> "BASE 8453 RPC"
                                            else -> cat
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FinOsGold.copy(alpha = 0.22f),
                                    selectedLabelColor = FinOsGold
                                ),
                                modifier = Modifier.testTag("state_adapter_filter_$cat")
                            )
                        }
                    }
                }

                items(filteredAdapters, key = { it.adapterId }) { adapter ->
                    ConfigurableStateAdapterCard(
                        adapter = adapter,
                        onToggleEnabled = { onToggleAdapterEnabled(adapter) },
                        onConfigureEndpoint = { adapterToEdit = adapter },
                        onBindCredentials = { adapterForCredentials = adapter },
                        onCheckHealth = { onCheckAdapterHealth(adapter.adapterId) }
                    )
                }
            }

            1 -> {
                // Part 1: Meta Muse UCC Connect -> Anika Nexus Pipeline Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BaseBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Hub, contentDescription = null, tint = BaseBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "META MUSE -> ANIKA NEXUS PIPELINE",
                                        color = BaseBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text("HMAC-SHA256", color = EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "POST /api/v1/nexus/ucc-ingest • Header: X-Muse-Signature",
                                color = FinOsGold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Event-driven SOS acknowledgment ingestion -> canonical keccak256 & Base Mainnet (8453) eth_getTransactionReceipt verification -> 5-year lapse ledger & institutional Partner Dossier export.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { showIngestDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nexus_open_ingest_dialog_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ingest ucc.filing.verified Event", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                items(nexusEntries, key = { it.eventId }) { entry ->
                    NexusCapitalizationEntryCard(
                        entry = entry,
                        onOpenDossier = { dossierEntryToInspect = entry }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    adapterToEdit?.let { adapter ->
        EditAdapterEndpointDialog(
            adapter = adapter,
            onDismiss = { adapterToEdit = null },
            onSave = { url, env, webhook, timeout, tls, feeCents, enabled ->
                onSaveEndpointConfig(adapter.adapterId, url, env, webhook, timeout, tls, feeCents, enabled)
            }
        )
    }

    adapterForCredentials?.let { adapter ->
        ConfigureUccAdapterDialog(
            adapter = adapter,
            onDismiss = { adapterForCredentials = null },
            onBindCredentials = { primaryId, secret ->
                onBindAdapterCredentials(adapter.adapterId, primaryId, secret)
            },
            onClearCredentials = {
                onClearAdapterCredentials(adapter.adapterId)
            }
        )
    }

    if (showAddDialog) {
        AddCustomAdapterDialog(
            onDismiss = { showAddDialog = false },
            onAdd = onAddCustomAdapter
        )
    }

    if (showIngestDialog) {
        IngestNexusEventDialog(
            onDismiss = { showIngestDialog = false },
            onIngest = onIngestCanonicalEvent
        )
    }

    dossierEntryToInspect?.let { entry ->
        PartnerDossierExportDialog(
            entry = entry,
            defaultWebhookUrl = defaultNexusUrl,
            onDismiss = { dossierEntryToInspect = null },
            onVerifyBaseTx = { txHash ->
                onVerifyBaseReceiptForEntry(entry, txHash)
            },
            onRequestWebhookDispatch = { targetUrl ->
                onRequestWebhookDispatch(targetUrl, entry)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfigurableStateAdapterCard(
    adapter: UccVerificationAdapterEntity,
    onToggleEnabled: () -> Unit,
    onConfigureEndpoint: () -> Unit,
    onBindCredentials: () -> Unit,
    onCheckHealth: () -> Unit
) {
    val categoryColor = when (adapter.adapterCategory) {
        "COMMERCIAL" -> FinOsGold
        "ONCHAIN_ANCHOR" -> EmeraldSuccess
        else -> BaseBlue
    }
    val statusColor = when (adapter.lastHealthStatus) {
        "VERIFIED", "RPC_ONLINE" -> EmeraldSuccess
        "STANDBY_CONFIG_REQUIRED" -> AmberPending
        "DISABLED" -> TextMuted
        else -> CrimsonAlert
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, categoryColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .testTag("state_adapter_card_${adapter.adapterId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(categoryColor.copy(alpha = 0.18f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(adapter.adapterCategory, color = categoryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .background(FinOsSurfaceElevated, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(adapter.environmentMode, color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .background(statusColor.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(adapter.lastHealthStatus, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(adapter.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${adapter.jurisdictionCode} • ${adapter.protocolType}", color = BaseBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Switch(
                    checked = adapter.isEnabled,
                    onCheckedChange = { onToggleEnabled() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = EmeraldSuccess,
                        checkedTrackColor = EmeraldSuccess.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.testTag("state_adapter_switch_${adapter.adapterId}")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(adapter.endpointUrl, color = FinOsGold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            if (adapter.webhookIngressUrl.isNotBlank()) {
                Text(
                    "Webhook Route: ${adapter.webhookIngressUrl} (${adapter.hmacHeaderName})",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(adapter.lastDiagnosticMessage, color = TextSecondary, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Auth: ${adapter.authScheme} • ${adapter.timeoutSeconds}s${if (adapter.tlsStrictMode) " • TLS Strict" else ""}",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text(
                    if (adapter.statutoryFeeCents > 0L) "$${"%.2f".format(adapter.statutoryFeeCents / 100.0)}" else "Zero Fee",
                    color = FinOsGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onConfigureEndpoint,
                    colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("state_adapter_edit_btn_${adapter.adapterId}")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Configure Endpoint", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                if (adapter.authScheme != "READ_ONLY_RPC") {
                    OutlinedButton(
                        onClick = onBindCredentials,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("state_adapter_secret_btn_${adapter.adapterId}")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = BaseBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (adapter.credentialStatus == "CONFIGURED") "Update Secret" else "Bind Secret",
                            color = BaseBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCheckHealth,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("state_adapter_check_btn_${adapter.adapterId}")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun NexusCapitalizationEntryCard(
    entry: NexusCapitalizationEntryEntity,
    onOpenDossier: () -> Unit
) {
    val appraisedUsd = "$${"%,.2f".format(entry.appraisedValueCents / 100.0)}"
    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FinOsGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .testTag("nexus_entry_card_${entry.eventId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${entry.assetId} • ${entry.filingNumber}", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${entry.filingOffice} (${entry.stateCode})", color = TextSecondary, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .background(EmeraldSuccess.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(entry.encumbranceStatus, color = EmeraldSuccess, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(entry.collateralDescription, color = TextPrimary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Appraised Value: $appraisedUsd", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("Lien Priority #${entry.lienPriority}", color = BaseBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Filing: ${entry.filingDateIso} -> Lapse: ${entry.lapseDateIso} | Receipt: ${entry.baseReceiptStatus}",
                color = TextSecondary,
                fontSize = 11.sp
            )
            Text(
                "keccak256: ${entry.canonicalKeccak256.take(26)}... • Sig: ${entry.hmacSignature.take(22)}",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onOpenDossier,
                colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nexus_export_dossier_btn_${entry.eventId}")
            ) {
                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inspect & Export Partner Submission Dossier", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun AdapterSummaryStat(label: String, value: String, color: Color) {
    Column {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
