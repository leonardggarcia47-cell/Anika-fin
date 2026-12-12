package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IpCollateralAsset
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccVerificationLogEntity
import com.example.ui.components.ConfigureUccAdapterDialog
import com.example.ui.components.CreateUccFilingWizardDialog
import com.example.ui.components.UccAmendmentDialog
import com.example.ui.components.UccFilingManagementCard
import com.example.ui.components.UccReceiptDetailsDialog
import com.example.ui.components.UccVerificationAdapterCard
import com.example.ui.components.UccVerificationLogCard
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
fun UccFilingManagementScreen(
    assets: List<IpCollateralAsset>,
    uccFilings: List<UccFilingRecord>,
    uccAdapters: List<UccVerificationAdapterEntity>,
    verificationLogs: List<UccVerificationLogEntity>,
    selectedBaseChainId: Long,
    isVerifying: Boolean,
    onSelectBaseChain: (Long) -> Unit,
    onCreateDraft: (asset: IpCollateralAsset, debtorName: String, debtorState: String) -> Unit,
    onSubmitNewUcc1WriteGate: (asset: IpCollateralAsset, debtorName: String, debtorState: String) -> Unit,
    onValidateFiling: (UccFilingRecord) -> Unit,
    onRecordDraftWriteGate: (UccFilingRecord) -> Unit,
    onVerifyFilingWithAdapters: (UccFilingRecord) -> Unit,
    onRequestUcc3Continuation: (UccFilingRecord) -> Unit,
    onRequestUcc3Amendment: (UccFilingRecord, String) -> Unit,
    onRequestUcc3Termination: (UccFilingRecord) -> Unit,
    onUpdateSevenState: (UccFilingRecord, String, String) -> Unit,
    onCheckAdapterHealth: (String) -> Unit,
    onVerifyAllAdaptersOnDemand: () -> Unit,
    onBindAdapterCredentials: (adapterId: String, primaryId: String, secretToken: String) -> Unit,
    onClearAdapterCredentials: (adapterId: String) -> Unit,
    onOpenStateAdapterManager: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var selectedJurisdictionFilter by remember { mutableStateOf("ALL") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }

    var showCreateWizard by remember { mutableStateOf(false) }
    var adapterToConfigure by remember { mutableStateOf<UccVerificationAdapterEntity?>(null) }
    var filingToAmend by remember { mutableStateOf<UccFilingRecord?>(null) }
    var filingForReceipt by remember { mutableStateOf<UccFilingRecord?>(null) }

    val filteredFilings = remember(uccFilings, selectedJurisdictionFilter, selectedStatusFilter) {
        uccFilings.filter { filing ->
            val jMatch = selectedJurisdictionFilter == "ALL" || filing.jurisdictionCode == selectedJurisdictionFilter
            val sMatch = selectedStatusFilter == "ALL" || filing.status == selectedStatusFilter
            jMatch && sMatch
        }
    }

    val recordedCount = uccFilings.count { it.status == "RECORDED" || it.status == "AMENDED" }
    val perfectedAssetsCount = assets.count { it.perfectionStatus == "PERFECTED" }
    val activeStatesCount = uccFilings.map { it.jurisdictionCode }.distinct().size
    val onlineOrConfiguredAdapters = uccAdapters.count {
        it.lastHealthStatus == "VERIFIED" || it.lastHealthStatus == "RPC_ONLINE"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("ucc_management_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FinOsGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(FinOsSurfaceElevated, FinOsSurfaceVariant)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "UCC ARTICLE 9 COMMAND CENTER",
                            color = FinOsGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "READ-ONLY RPC + WRITE-GATE",
                                color = EmeraldSuccess,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Multi-State Filing & Perfection Management",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Anchor: leonardg.base.eth • 0x2E85...dF16 • Max 40% LTV Guardrail",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedBaseChainId == 8453L,
                            onClick = { onSelectBaseChain(8453L) },
                            label = { Text("Base Mainnet (8453)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BaseBlue.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("ucc_chain_mainnet_chip")
                        )
                        FilterChip(
                            selected = selectedBaseChainId == 84532L,
                            onClick = { onSelectBaseChain(84532L) },
                            label = { Text("Base Sepolia (84532)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BaseBlue.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("ucc_chain_sepolia_chip")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UccHeaderStat("Filings", "${uccFilings.size}", FinOsGold)
                        UccHeaderStat("Recorded", "$recordedCount", EmeraldSuccess)
                        UccHeaderStat("States", "$activeStatesCount Offices", BaseBlue)
                        UccHeaderStat("Adapters", "$onlineOrConfiguredAdapters/${uccAdapters.size}", EmeraldSuccess)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showCreateWizard = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ucc_new_filing_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New UCC Filing", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onVerifyAllAdaptersOnDemand,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ucc_verify_all_button")
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Verify Adapters", color = EmeraldSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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

        // Screen Sub-Navigation Tabs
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
                    text = { Text("Filings (${uccFilings.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("ucc_subtab_filings")
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Adapters (${uccAdapters.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("ucc_subtab_adapters")
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Audit Log (${verificationLogs.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("ucc_subtab_logs")
                )
            }
        }

        when (selectedSubTab) {
            0 -> {
                // Multi-State Jurisdiction Filter Strip
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "MULTI-STATE JURISDICTION & LIFECYCLE FILTERS",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("ALL", "WA_DOL", "GA_GSCCCA", "NY_DOS", "DE_SOS").forEach { jCode ->
                                FilterChip(
                                    selected = selectedJurisdictionFilter == jCode,
                                    onClick = { selectedJurisdictionFilter = jCode },
                                    label = { Text(jCode, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FinOsGold.copy(alpha = 0.2f),
                                        selectedLabelColor = FinOsGold
                                    ),
                                    modifier = Modifier.testTag("ucc_filter_jurisdiction_$jCode")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("ALL", "DRAFT", "VALIDATED", "RECORDED", "AMENDED", "TERMINATED").forEach { st ->
                                FilterChip(
                                    selected = selectedStatusFilter == st,
                                    onClick = { selectedStatusFilter = st },
                                    label = { Text(st, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BaseBlue.copy(alpha = 0.25f),
                                        selectedLabelColor = TextPrimary
                                    ),
                                    modifier = Modifier.testTag("ucc_filter_status_$st")
                                )
                            }
                        }
                    }
                }

                if (filteredFilings.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = FinOsSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No UCC filings match the active filter", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Reset filters or stage a new multi-state UCC-1 filing above.", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    items(filteredFilings, key = { it.id }) { filing ->
                        UccFilingManagementCard(
                            filing = filing,
                            onValidate = { onValidateFiling(filing) },
                            onRecordWithWriteGate = { onRecordDraftWriteGate(filing) },
                            onVerifyAdapters = { onVerifyFilingWithAdapters(filing) },
                            onFileContinuation = { onRequestUcc3Continuation(filing) },
                            onFileAmendment = { filingToAmend = filing },
                            onFileTermination = { onRequestUcc3Termination(filing) },
                            onInspectReceipt = { filingForReceipt = filing },
                            onCycleSevenState = { fieldKey, nextVal ->
                                onUpdateSevenState(filing, fieldKey, nextVal)
                            }
                        )
                    }
                }
            }

            1 -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = FinOsSurfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = BaseBlue, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Adapters default to Read-Only / Schema Validation until session credentials are bound. Strictly event-driven on user tap.",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onOpenStateAdapterManager,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ucc_open_state_adapter_manager_button")
                            ) {
                                Text("Configure Commercial & Gov Endpoints / Nexus Dossier", color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }

                items(uccAdapters, key = { it.adapterId }) { adapter ->
                    UccVerificationAdapterCard(
                        adapter = adapter,
                        onCheckHealth = { onCheckAdapterHealth(adapter.adapterId) },
                        onConfigureCredentials = { adapterToConfigure = adapter }
                    )
                }
            }

            2 -> {
                if (verificationLogs.isEmpty()) {
                    item {
                        Text("No verification events logged yet.", color = TextMuted, fontSize = 13.sp)
                    }
                } else {
                    items(verificationLogs, key = { it.id }) { log ->
                        UccVerificationLogCard(log = log)
                    }
                }
            }
        }

        item {
            Text(
                "Perfected IP Basis: $perfectedAssetsCount / ${assets.size} assets anchored under AnikaRWAVerifier",
                color = TextMuted,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showCreateWizard) {
        CreateUccFilingWizardDialog(
            assets = assets,
            onDismiss = { showCreateWizard = false },
            onSaveDraft = onCreateDraft,
            onSubmitWriteGate = onSubmitNewUcc1WriteGate
        )
    }

    adapterToConfigure?.let { adapter ->
        ConfigureUccAdapterDialog(
            adapter = adapter,
            onDismiss = { adapterToConfigure = null },
            onBindCredentials = { primaryId, secret ->
                onBindAdapterCredentials(adapter.adapterId, primaryId, secret)
            },
            onClearCredentials = {
                onClearAdapterCredentials(adapter.adapterId)
            }
        )
    }

    filingToAmend?.let { filing ->
        UccAmendmentDialog(
            filing = filing,
            onDismiss = { filingToAmend = null },
            onConfirmAmendment = { summary ->
                onRequestUcc3Amendment(filing, summary)
            }
        )
    }

    filingForReceipt?.let { filing ->
        UccReceiptDetailsDialog(
            filing = filing,
            onDismiss = { filingForReceipt = null }
        )
    }
}

@Composable
private fun UccHeaderStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
