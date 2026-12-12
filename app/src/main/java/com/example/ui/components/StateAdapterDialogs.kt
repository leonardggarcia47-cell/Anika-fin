package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NexusCapitalizationEntryEntity
import com.example.data.model.UccVerificationAdapterEntity
import com.example.engine.NexusUccDossierEngine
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditAdapterEndpointDialog(
    adapter: UccVerificationAdapterEntity,
    onDismiss: () -> Unit,
    onSave: (
        endpointUrl: String,
        environmentMode: String,
        webhookIngressUrl: String,
        timeoutSeconds: Int,
        tlsStrictMode: Boolean,
        statutoryFeeCents: Long,
        isEnabled: Boolean
    ) -> Unit
) {
    var endpointUrl by remember { mutableStateOf(adapter.endpointUrl) }
    var environmentMode by remember { mutableStateOf(adapter.environmentMode) }
    var webhookIngressUrl by remember { mutableStateOf(adapter.webhookIngressUrl) }
    var timeoutText by remember { mutableStateOf(adapter.timeoutSeconds.toString()) }
    var feeDollarsText by remember { mutableStateOf("%.2f".format(adapter.statutoryFeeCents / 100.0)) }
    var tlsStrict by remember { mutableStateOf(adapter.tlsStrictMode) }
    var isEnabled by remember { mutableStateOf(adapter.isEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Configure Endpoint", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(adapter.displayName, color = FinOsGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${adapter.adapterCategory} • ${adapter.protocolType} • ${adapter.authScheme}", color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = { endpointUrl = it },
                    label = { Text("Filing / API Endpoint URL") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_adapter_url_input")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = webhookIngressUrl,
                    onValueChange = { webhookIngressUrl = it },
                    label = { Text("Webhook Ingress / Callback Route (${adapter.hmacHeaderName})") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_adapter_webhook_input")
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text("Environment Mode", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SANDBOX", "PRODUCTION").forEach { mode ->
                        FilterChip(
                            selected = environmentMode == mode,
                            onClick = { environmentMode = mode },
                            label = { Text(mode, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (mode == "PRODUCTION") EmeraldSuccess.copy(alpha = 0.22f) else FinOsGold.copy(alpha = 0.22f),
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("edit_adapter_env_$mode")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeoutText,
                        onValueChange = { timeoutText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Timeout (sec)") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = feeDollarsText,
                        onValueChange = { feeDollarsText = it },
                        label = { Text("Fee (USD)") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TLS Strict Verification (HTTPS)", color = TextPrimary, fontSize = 12.sp)
                    Switch(
                        checked = tlsStrict,
                        onCheckedChange = { tlsStrict = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldSuccess, checkedTrackColor = EmeraldSuccess.copy(alpha = 0.3f))
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Endpoint Enabled", color = TextPrimary, fontSize = 12.sp)
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = FinOsGold, checkedTrackColor = FinOsGold.copy(alpha = 0.3f))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val timeout = timeoutText.toIntOrNull() ?: 15
                    val feeCents = ((feeDollarsText.toDoubleOrNull() ?: 0.0) * 100.0).toLong()
                    onSave(endpointUrl, environmentMode, webhookIngressUrl, timeout, tlsStrict, feeCents, isEnabled)
                    onDismiss()
                },
                enabled = endpointUrl.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("edit_adapter_save_button")
            ) {
                Text("Save & Verify", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomAdapterDialog(
    onDismiss: () -> Unit,
    onAdd: (
        displayName: String,
        adapterCategory: String,
        jurisdictionCode: String,
        protocolType: String,
        endpointUrl: String,
        authScheme: String,
        environmentMode: String,
        statutoryFeeCents: Long
    ) -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("COMMERCIAL") }
    var jurisdictionCode by remember { mutableStateOf("CA_SOS") }
    var protocolType by remember { mutableStateOf("REST_JSON_TLS") }
    var endpointUrl by remember { mutableStateOf("https://") }
    var authScheme by remember { mutableStateOf("OAUTH2_CLIENT_CREDENTIALS") }
    var environmentMode by remember { mutableStateOf("SANDBOX") }
    var feeDollars by remember { mutableStateOf("30.00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Register UCC Endpoint", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Endpoint Type", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("COMMERCIAL", "GOVERNMENT").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                protocolType = if (cat == "COMMERCIAL") "REST_JSON_TLS" else "B2G_XML_HTTPS"
                                authScheme = if (cat == "COMMERCIAL") "OAUTH2_CLIENT_CREDENTIALS" else "SUBSCRIBER_API_KEY"
                            },
                            label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("add_adapter_category_$cat")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Provider / State Office Name") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_adapter_name_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jurisdictionCode,
                        onValueChange = { jurisdictionCode = it },
                        label = { Text("Jurisdiction Code") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_adapter_jurisdiction_input")
                    )
                    OutlinedTextField(
                        value = feeDollars,
                        onValueChange = { feeDollars = it },
                        label = { Text("Fee (USD)") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = { endpointUrl = it },
                    label = { Text("HTTPS Endpoint URL") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_adapter_url_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = protocolType,
                    onValueChange = { protocolType = it },
                    label = { Text("Protocol (e.g. REST_JSON_TLS / SOAP_1_1_TLS)") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = authScheme,
                    onValueChange = { authScheme = it },
                    label = { Text("Auth Scheme") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cents = ((feeDollars.toDoubleOrNull() ?: 0.0) * 100.0).toLong()
                    onAdd(displayName, category, jurisdictionCode, protocolType, endpointUrl, authScheme, environmentMode, cents)
                    onDismiss()
                },
                enabled = displayName.isNotBlank() && jurisdictionCode.isNotBlank() && endpointUrl.startsWith("https://"),
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("add_adapter_confirm_button")
            ) {
                Text("Register Endpoint", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun IngestNexusEventDialog(
    onDismiss: () -> Unit,
    onIngest: (NexusUccDossierEngine.UccVerifiedEventInput) -> Unit
) {
    val defaultInput = remember { NexusUccDossierEngine.UccVerifiedEventInput() }
    var eventId by remember { mutableStateOf("evt_ucc_${System.currentTimeMillis() % 100000}") }
    var stateCode by remember { mutableStateOf(defaultInput.stateCode) }
    var filingOffice by remember { mutableStateOf(defaultInput.filingOffice) }
    var filingNumber by remember { mutableStateOf(defaultInput.filingNumber) }
    var filingType by remember { mutableStateOf(defaultInput.filingType) }
    var filingDate by remember { mutableStateOf(defaultInput.filingDateIso) }
    var assetId by remember { mutableStateOf(defaultInput.assetId) }
    var valuationUsd by remember { mutableStateOf("100000000.00") }
    var receiptSha256 by remember { mutableStateOf(defaultInput.receiptSha256) }
    var baseTxHash by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Hub, contentDescription = null, tint = BaseBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ingest ucc.filing.verified", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "POST /api/v1/nexus/ucc-ingest • X-Muse-Signature (HMAC-SHA256)",
                    color = FinOsGold,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = eventId,
                    onValueChange = { eventId = it },
                    label = { Text("Event ID") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nexus_ingest_event_id")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = stateCode,
                        onValueChange = { stateCode = it },
                        label = { Text("State") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(0.5f)
                    )
                    OutlinedTextField(
                        value = filingType,
                        onValueChange = { filingType = it },
                        label = { Text("Type") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = filingDate,
                        onValueChange = { filingDate = it },
                        label = { Text("Filing Date") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = filingNumber,
                    onValueChange = { filingNumber = it },
                    label = { Text("SOS Filing Number") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nexus_ingest_filing_number")
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = filingOffice,
                    onValueChange = { filingOffice = it },
                    label = { Text("Filing Office") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = assetId,
                        onValueChange = { assetId = it },
                        label = { Text("Asset ID") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = valuationUsd,
                        onValueChange = { valuationUsd = it },
                        label = { Text("Appraised USD") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = receiptSha256,
                    onValueChange = { receiptSha256 = it },
                    label = { Text("Official Receipt SHA-256 (64 hex chars)") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = baseTxHash,
                    onValueChange = { baseTxHash = it },
                    label = { Text("Optional Base 8453 Tx Hash (0x...)") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onIngest(
                        defaultInput.copy(
                            eventId = eventId,
                            stateCode = stateCode,
                            filingOffice = filingOffice,
                            filingNumber = filingNumber,
                            filingType = filingType,
                            filingDateIso = filingDate,
                            lapseDateIso = NexusUccDossierEngine.computeFiveYearLapseDateIso(filingDate),
                            assetId = assetId,
                            appraisedValueUsd = valuationUsd.toDoubleOrNull() ?: 100_000_000.0,
                            receiptSha256 = receiptSha256,
                            baseTxHash = baseTxHash
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = FinOsGold, contentColor = FinOsSurface),
                modifier = Modifier.testTag("nexus_ingest_confirm_button")
            ) {
                Text("Ingest & Compile Dossier", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun PartnerDossierExportDialog(
    entry: NexusCapitalizationEntryEntity,
    defaultWebhookUrl: String,
    onDismiss: () -> Unit,
    onVerifyBaseTx: (txHash: String) -> Unit,
    onRequestWebhookDispatch: (targetUrl: String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var txHashInput by remember { mutableStateOf(entry.baseTxHash) }
    var targetWebhookUrl by remember { mutableStateOf(defaultWebhookUrl) }
    var copiedBanner by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FinOsSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = FinOsGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Partner Submission Dossier", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "${entry.assetId} • ${entry.filingNumber} (${entry.stateCode})",
                    color = FinOsGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    "Lapse: ${entry.lapseDateIso} • Status: ${entry.encumbranceStatus} • RPC: ${entry.baseReceiptStatus}",
                    color = EmeraldSuccess,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = txHashInput,
                        onValueChange = { txHashInput = it },
                        label = { Text("Base 8453 Tx Hash") },
                        colors = adapterTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { onVerifyBaseTx(txHashInput) },
                        enabled = txHashInput.startsWith("0x")
                    ) {
                        Text("Check 0x1", color = BaseBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = targetWebhookUrl,
                    onValueChange = { targetWebhookUrl = it },
                    label = { Text("Partner / Nexus Webhook Target URL") },
                    colors = adapterTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FinOsSurfaceVariant, RoundedCornerShape(8.dp))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                        .horizontalScroll(rememberScrollState())
                ) {
                    Text(
                        entry.compiledDossierJson,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (copiedBanner) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Dossier JSON copied to clipboard.", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(entry.compiledDossierJson))
                        copiedBanner = true
                    },
                    modifier = Modifier.testTag("dossier_copy_json_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = FinOsGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy JSON", color = FinOsGold, fontSize = 11.sp)
                }
                Button(
                    onClick = {
                        onRequestWebhookDispatch(targetWebhookUrl)
                        onDismiss()
                    },
                    enabled = targetWebhookUrl.startsWith("https://") || targetWebhookUrl.startsWith("http://"),
                    colors = ButtonDefaults.buttonColors(containerColor = BaseBlue, contentColor = TextPrimary),
                    modifier = Modifier.testTag("dossier_dispatch_webhook_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Write-Gate Dispatch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun adapterTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = FinOsGold,
    unfocusedBorderColor = BorderSubtle,
    focusedLabelColor = FinOsGold,
    unfocusedLabelColor = TextSecondary
)
