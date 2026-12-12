package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FileUccDialog
import com.example.ui.components.OriginateFacilityDialog
import com.example.ui.components.SystemAuditDialog
import com.example.ui.components.TokenizeIpDialog
import com.example.ui.components.TransferFundsDialog
import com.example.ui.components.UccWriteGateDialog
import com.example.ui.screens.BankingTreasuryScreen
import com.example.ui.screens.BaseBlockchainScreen
import com.example.ui.screens.CapitalFinancingScreen
import com.example.ui.screens.CommerceBillingScreen
import com.example.ui.screens.DoubleEntryLedgerScreen
import com.example.ui.screens.ExecutiveDashboardScreen
import com.example.ui.screens.IpCollateralUccScreen
import com.example.ui.screens.MetaMuseOperationsScreen
import com.example.ui.screens.RealMarketScreen
import com.example.ui.screens.StateAdapterManagementScreen
import com.example.ui.screens.UccFilingManagementScreen
import com.example.ui.screens.UniversalTransactionsScreen
import com.example.ui.theme.BaseBlue
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FinOsBackground
import com.example.ui.theme.FinOsGold
import com.example.ui.theme.FinOsSurface
import com.example.ui.theme.FinOsSurfaceElevated
import com.example.ui.theme.FinOsSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AnikaFinOsApp(viewModel: FinOsViewModel) {
    val currentSection by viewModel.currentSection.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val auditReport by viewModel.systemAuditReport.collectAsState()

    val entities by viewModel.entities.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val ledgerEntries by viewModel.ledgerEntries.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val subscriptions by viewModel.subscriptions.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val facilities by viewModel.facilities.collectAsState()
    val repayments by viewModel.repayments.collectAsState()
    val collateralAssets by viewModel.collateralAssets.collectAsState()
    val uccFilings by viewModel.uccFilings.collectAsState()
    val uccAdapters by viewModel.uccAdapters.collectAsState()
    val uccVerificationLogs by viewModel.uccVerificationLogs.collectAsState()
    val nexusEntries by viewModel.nexusEntries.collectAsState()
    val selectedBaseChainId by viewModel.selectedBaseChainId.collectAsState()
    val isVerifyingUcc by viewModel.isVerifyingUcc.collectAsState()
    val pendingWriteGate by viewModel.pendingWriteGate.collectAsState()
    val agentLogs by viewModel.agentLogs.collectAsState()
    val vaultShardState by viewModel.vaultShardState.collectAsState()
    val stealthAddressResult by viewModel.stealthAddressResult.collectAsState()
    val isDecoyMode by viewModel.isDecoyMode.collectAsState()
    val aiInsightText by viewModel.aiInsightText.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var showTransferDialog by remember { mutableStateOf(false) }
    var showTokenizeDialog by remember { mutableStateOf(false) }
    var showFileUccDialog by remember { mutableStateOf(false) }
    var showOriginateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = FinOsBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            FinOsHeader(
                isDecoyMode = isDecoyMode,
                onToggleDecoy = { viewModel.toggleDecoyMode() },
                onRunAudit = { viewModel.runSystemAudit() }
            )
        },
        bottomBar = {
            FinOsNavigationRail(
                selectedSection = currentSection,
                onSelectSection = { viewModel.navigateTo(it) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentSection) {
                FinOsNavSection.DASHBOARD -> ExecutiveDashboardScreen(
                    entities = entities,
                    accounts = accounts,
                    assets = collateralAssets,
                    facilities = facilities,
                    transactions = transactions,
                    logs = agentLogs,
                    onNavigate = { viewModel.navigateTo(it) },
                    onOpenTransfer = { showTransferDialog = true },
                    onOpenTokenize = { showTokenizeDialog = true },
                    onOpenFileUcc = { showFileUccDialog = true },
                    onOpenOriginate = { showOriginateDialog = true },
                    onRunAudit = { viewModel.runSystemAudit() },
                    isDecoyMode = isDecoyMode
                )
                FinOsNavSection.REAL_MARKET -> RealMarketScreen(viewModel = viewModel)
                FinOsNavSection.BANKING -> BankingTreasuryScreen(
                    entities = entities,
                    accounts = accounts,
                    onOpenTransfer = { showTransferDialog = true }
                )
                FinOsNavSection.COMMERCE -> CommerceBillingScreen(
                    customers = customers,
                    subscriptions = subscriptions,
                    invoices = invoices,
                    onCollectInvoice = { sub, cust -> viewModel.issueAndCollectInvoice(sub, cust) }
                )
                FinOsNavSection.CAPITAL -> CapitalFinancingScreen(
                    facilities = facilities,
                    repayments = repayments,
                    assets = collateralAssets,
                    onOpenOriginate = { showOriginateDialog = true },
                    onProcessRepayment = { rep, fac -> viewModel.processFacilityRepayment(rep, fac) }
                )
                FinOsNavSection.BLOCKCHAIN -> BaseBlockchainScreen(
                    assets = collateralAssets,
                    vaultShardState = vaultShardState,
                    stealthResult = stealthAddressResult,
                    onOpenTokenize = { showTokenizeDialog = true },
                    onExecuteSecretFlip = { label -> viewModel.executeSecretFlip(label) },
                    onGenerateStealthAddress = { master -> viewModel.generateStealthAddress(master) },
                    onToggleDecoyMode = { viewModel.toggleDecoyMode() },
                    onClearStealthResult = { viewModel.clearStealthAddress() }
                )
                FinOsNavSection.COLLATERAL_UCC -> IpCollateralUccScreen(
                    assets = collateralAssets,
                    uccFilings = uccFilings,
                    onOpenFileUcc = { showFileUccDialog = true },
                    onNavigateToUccManagement = { viewModel.navigateTo(FinOsNavSection.UCC_FILINGS) }
                )
                FinOsNavSection.UCC_FILINGS -> UccFilingManagementScreen(
                    assets = collateralAssets,
                    uccFilings = uccFilings,
                    uccAdapters = uccAdapters,
                    verificationLogs = uccVerificationLogs,
                    selectedBaseChainId = selectedBaseChainId,
                    isVerifying = isVerifyingUcc,
                    onSelectBaseChain = { viewModel.setTargetBaseChain(it) },
                    onCreateDraft = { asset, debtor, state ->
                        viewModel.createDraftUccFiling(asset, debtor, state)
                    },
                    onSubmitNewUcc1WriteGate = { asset, debtor, state ->
                        viewModel.requestWriteGateNewUcc1(asset, debtor, state)
                    },
                    onValidateFiling = { filing -> viewModel.validateUccFiling(filing) },
                    onRecordDraftWriteGate = { filing -> viewModel.requestWriteGateRecordDraft(filing) },
                    onVerifyFilingWithAdapters = { filing -> viewModel.verifyUccFiling(filing) },
                    onRequestUcc3Continuation = { filing -> viewModel.requestWriteGateUcc3Continuation(filing) },
                    onRequestUcc3Amendment = { filing, summary -> viewModel.requestWriteGateUcc3Amendment(filing, summary) },
                    onRequestUcc3Termination = { filing -> viewModel.requestWriteGateUcc3Termination(filing) },
                    onUpdateSevenState = { filing, key, newVal -> viewModel.updateUccSevenState(filing, key, newVal) },
                    onCheckAdapterHealth = { adapterId -> viewModel.checkUccAdapterHealth(adapterId) },
                    onVerifyAllAdaptersOnDemand = { viewModel.verifyAllUccAdaptersOnDemand() },
                    onBindAdapterCredentials = { adapterId, primaryId, secret ->
                        viewModel.bindUccAdapterCredentials(adapterId, primaryId, secret)
                    },
                    onClearAdapterCredentials = { adapterId ->
                        viewModel.clearUccAdapterCredentials(adapterId)
                    },
                    onOpenStateAdapterManager = { viewModel.navigateTo(FinOsNavSection.STATE_ADAPTERS) }
                )
                FinOsNavSection.STATE_ADAPTERS -> StateAdapterManagementScreen(
                    uccAdapters = uccAdapters,
                    nexusEntries = nexusEntries,
                    selectedBaseChainId = selectedBaseChainId,
                    isVerifying = isVerifyingUcc,
                    onSelectBaseChain = { viewModel.setTargetBaseChain(it) },
                    onCheckAdapterHealth = { adapterId -> viewModel.checkUccAdapterHealth(adapterId) },
                    onVerifyAllAdaptersOnDemand = { viewModel.verifyAllUccAdaptersOnDemand() },
                    onSaveEndpointConfig = { id, url, env, webhook, timeout, tls, fee, enabled ->
                        viewModel.saveAdapterEndpointConfig(id, url, env, webhook, timeout, tls, fee, enabled)
                    },
                    onAddCustomAdapter = { name, cat, jCode, proto, url, auth, env, fee ->
                        viewModel.addCustomStateAdapter(name, cat, jCode, proto, url, auth, env, fee)
                    },
                    onToggleAdapterEnabled = { adapter -> viewModel.toggleAdapterEnabled(adapter) },
                    onBindAdapterCredentials = { adapterId, primaryId, secret ->
                        viewModel.bindUccAdapterCredentials(adapterId, primaryId, secret)
                    },
                    onClearAdapterCredentials = { adapterId ->
                        viewModel.clearUccAdapterCredentials(adapterId)
                    },
                    onIngestCanonicalEvent = { input ->
                        viewModel.ingestCanonicalUccEvent(input)
                    },
                    onVerifyBaseReceiptForEntry = { entry, txHash ->
                        viewModel.verifyBaseReceiptForNexusEntry(entry, txHash)
                    },
                    onRequestWebhookDispatch = { targetUrl, entry ->
                        viewModel.requestWriteGateWebhookDispatch(targetUrl, entry)
                    }
                )
                FinOsNavSection.ACCOUNTING -> DoubleEntryLedgerScreen(
                    ledgerEntries = ledgerEntries,
                    trialBalance = viewModel.computeTrialBalance(),
                    statements = viewModel.computeFinancialStatements()
                )
                FinOsNavSection.META_MUSE -> MetaMuseOperationsScreen(
                    agentLogs = agentLogs,
                    aiInsightText = aiInsightText,
                    onRunSystemAudit = { viewModel.runSystemAudit() },
                    onQueryAi = { prompt -> viewModel.requestAiInsight(prompt) }
                )
                FinOsNavSection.TRADING -> com.example.ui.screens.AgenticTradingScreen(
                    onExecuteTrade = { token, side, amountCents, type, mev ->
                        viewModel.executeTrade(token, side, amountCents, type, mev)
                    }
                )
                FinOsNavSection.TRANSACTIONS -> UniversalTransactionsScreen(
                    transactions = transactions
                )
            }
        }
    }

    // Modal Dialogs
    if (showTransferDialog) {
        TransferFundsDialog(
            accounts = accounts,
            onDismiss = { showTransferDialog = false },
            onConfirm = { src, dst, amt, memo ->
                viewModel.transferFunds(src, dst, amt, memo)
                showTransferDialog = false
            }
        )
    }

    if (showTokenizeDialog) {
        TokenizeIpDialog(
            onDismiss = { showTokenizeDialog = false },
            onConfirm = { title, creator, category, valCents, royaltyBps, std ->
                viewModel.tokenizeIpAsset(title, creator, category, valCents, royaltyBps, std)
                showTokenizeDialog = false
            }
        )
    }

    if (showFileUccDialog) {
        FileUccDialog(
            assets = collateralAssets,
            onDismiss = { showFileUccDialog = false },
            onConfirm = { asset, debtor, state ->
                viewModel.fileUcc1Statement(asset, debtor, state)
                showFileUccDialog = false
            }
        )
    }

    if (showOriginateDialog) {
        OriginateFacilityDialog(
            assets = collateralAssets,
            onDismiss = { showOriginateDialog = false },
            onConfirm = { asset, borrower, counterparty, principal ->
                viewModel.originateCapitalFacility(asset, borrower, counterparty, principal)
                showOriginateDialog = false
            }
        )
    }

    auditReport?.let { report ->
        SystemAuditDialog(
            report = report,
            onDismiss = { viewModel.clearAuditReport() }
        )
    }

    pendingWriteGate?.let { gateReq ->
        UccWriteGateDialog(
            request = gateReq,
            onApprove = { viewModel.confirmWriteGateRequest() },
            onCancel = { viewModel.dismissWriteGateRequest() }
        )
    }
}

@Composable
fun FinOsHeader(
    isDecoyMode: Boolean,
    onToggleDecoy: () -> Unit,
    onRunAudit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(FinOsGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("ANIKA", color = FinOsSurface, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("ANIKA INC FinOS", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("FOUNDER: LEONARD G. GARCIA", color = FinOsGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isDecoyMode) {
                    Box(
                        modifier = Modifier
                            .background(com.example.ui.theme.CrimsonAlert.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text("DECOY MASKED", color = com.example.ui.theme.CrimsonAlert, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Box(
                    modifier = Modifier
                        .background(BaseBlue.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text("Base 8453", color = BaseBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onToggleDecoy,
                    modifier = Modifier.testTag("top_bar_decoy_flip_button")
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = "Toggle Decoy Mode",
                        tint = if (isDecoyMode) com.example.ui.theme.CrimsonAlert else FinOsGold
                    )
                }
                IconButton(
                    onClick = onRunAudit,
                    modifier = Modifier.testTag("top_bar_audit_button")
                ) {
                    Icon(androidx.compose.material.icons.Icons.Default.Security, contentDescription = "Run META MUSE Audit", tint = EmeraldSuccess)
                }
            }
        }
    }
}

@Composable
fun FinOsNavigationRail(
    selectedSection: FinOsNavSection,
    onSelectSection: (FinOsNavSection) -> Unit
) {
    val navItems = listOf(
        Pair(FinOsNavSection.DASHBOARD, Icons.Default.Dashboard),
        Pair(FinOsNavSection.REAL_MARKET, Icons.Default.Paid),
        Pair(FinOsNavSection.BANKING, Icons.Default.AccountBalance),
        Pair(FinOsNavSection.COMMERCE, Icons.Default.ReceiptLong),
        Pair(FinOsNavSection.CAPITAL, Icons.Default.Paid),
        Pair(FinOsNavSection.BLOCKCHAIN, Icons.Default.Token),
        Pair(FinOsNavSection.COLLATERAL_UCC, Icons.Default.Description),
        Pair(FinOsNavSection.UCC_FILINGS, Icons.Default.Gavel),
        Pair(FinOsNavSection.STATE_ADAPTERS, Icons.Default.Hub),
        Pair(FinOsNavSection.ACCOUNTING, Icons.Default.MenuBook),
        Pair(FinOsNavSection.META_MUSE, Icons.Default.Psychology),
        Pair(FinOsNavSection.TRADING, Icons.Default.SwapHoriz),
        Pair(FinOsNavSection.TRANSACTIONS, Icons.Default.SyncAlt)
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = FinOsSurface),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        ScrollableTabRow(
            selectedTabIndex = navItems.indexOfFirst { it.first == selectedSection }.coerceAtLeast(0),
            containerColor = FinOsSurface,
            contentColor = FinOsGold,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                val index = navItems.indexOfFirst { it.first == selectedSection }.coerceAtLeast(0)
                if (index < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[index]),
                        color = FinOsGold
                    )
                }
            }
        ) {
            navItems.forEach { (section, icon) ->
                val isSelected = section == selectedSection
                Tab(
                    selected = isSelected,
                    onClick = { onSelectSection(section) },
                    text = {
                        Text(
                            section.title,
                            color = if (isSelected) FinOsGold else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    icon = {
                        Icon(
                            icon,
                            contentDescription = section.title,
                            tint = if (isSelected) FinOsGold else TextMuted
                        )
                    },
                    modifier = Modifier.testTag("nav_tab_${section.name.lowercase()}")
                )
            }
        }
    }
}
