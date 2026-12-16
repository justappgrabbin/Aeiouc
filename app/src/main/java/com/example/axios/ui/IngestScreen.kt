package com.example.axios.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.axios.engine.Constituent
import com.example.axios.engine.ExecutionResult
import com.example.ui.theme.EmeraldResonance

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngestScreen(
    lastIngested: Constituent?,
    lastExecution: ExecutionResult?,
    isBusy: Boolean,
    onImportUri: (android.net.Uri) -> Unit,
    onFetchUrl: (String) -> Unit,
    onIngestSource: (sourceName: String, sourceCode: String, intentHint: String) -> Unit,
    onExecuteConstituent: (Constituent) -> Unit,
    onSynthesizeMissing: (String) -> Unit,
    onOpenInReality: (String) -> Unit
) {
    var sourceName by remember { mutableStateOf("custom_ato_module.mjs") }
    var intentHint by remember { mutableStateOf("Compute Boolean ATO resonance and Klein transformation") }
    var sourceCode by remember {
        mutableStateOf(
            """
            import { kleinTransform } from './klein-agent.mjs';
            
            export function resonanceBridge(a, b) {
                var va = Number(a) & 63;
                var vb = Number(b) & 63;
                var xnor = (~(va ^ vb)) & 63;
                var hamming = 0;
                var d = va ^ vb;
                while (d > 0) { hamming += (d & 1); d >>= 1; }
                return { xnorMask: xnor, hamming: hamming, resonance: (6 - hamming) / 6 };
            }
            """.trimIndent()
        )
    }
    var remoteUrl by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportUri(uri)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ingest_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Ingestion & Addressing Pipeline",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Import real JS/MJS/Python/HTML/Math artifacts, inspect functions & dependencies, and derive Human Design addresses.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // File & URL Ingestion Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Import From Device or Raw URL",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(
                        onClick = { filePicker.launch(arrayOf("*/*")) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_file_button")
                    ) {
                        Icon(
                            Icons.Default.FileOpen,
                            contentDescription = stringResource(id = R.string.cd_import_file),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import Source File (.js, .mjs, .py, .html, .md, .json)")
                    }
                    OutlinedTextField(
                        value = remoteUrl,
                        onValueChange = { remoteUrl = it },
                        label = { Text("Public / Raw GitHub File URL (optional)") },
                        placeholder = { Text("https://raw.githubusercontent.com/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onFetchUrl(remoteUrl) },
                        enabled = !isBusy && remoteUrl.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fetch_url_button")
                    ) {
                        Icon(
                            Icons.Default.CloudDownload,
                            contentDescription = stringResource(id = R.string.cd_fetch_url),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fetch & Ingest URL")
                    }
                }
            }
        }

        // Direct Source / Formula Authoring Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Direct Source / Formula Ingestion",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                sourceName = "boolean_ato_probe.mjs"
                                intentHint = "Boolean ATO XNOR & Hamming resonance"
                                sourceCode = """
                                    export function xnorAnalogy(a, b, c) {
                                        var delta = (Number(a) ^ Number(b)) & 63;
                                        var d = (Number(c) ^ delta) & 63;
                                        return { delta: delta, synthesizedD: d };
                                    }
                                """.trimIndent()
                            },
                            label = { Text("Boolean ATO") }
                        )
                        AssistChip(
                            onClick = {
                                sourceName = "incomplete_foundry.js"
                                intentHint = "Foundry module with missing stabilizer capability"
                                sourceCode = """
                                    import { phaseLock } from './missing_phase_lock.js';
                                    // TODO: stabilize output phase
                                    function draftTool(x) {
                                        return Number(x) * 3 + 7;
                                    }
                                """.trimIndent()
                            },
                            label = { Text("Incomplete Tool") }
                        )
                        AssistChip(
                            onClick = {
                                sourceName = "gate4_formula.md"
                                intentHint = "Gate 4.4 linear harmonic formula"
                                sourceCode = """
                                    # Gate 4.4 Formulization Spec
                                    energy = 3 * x + 2 * y - 4
                                """.trimIndent()
                            },
                            label = { Text("Math Formula") }
                        )
                    }

                    OutlinedTextField(
                        value = sourceName,
                        onValueChange = { sourceName = it },
                        label = { Text("Artifact Filename") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ingest_filename_input")
                    )
                    OutlinedTextField(
                        value = intentHint,
                        onValueChange = { intentHint = it },
                        label = { Text("Known Intent / Human Context") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = sourceCode,
                        onValueChange = { sourceCode = it },
                        label = { Text("Executable Source / Formula / Spec") },
                        minLines = 6,
                        maxLines = 12,
                        textStyle = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ingest_source_input")
                    )
                    Button(
                        onClick = { onIngestSource(sourceName, sourceCode, intentHint) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_ingest_pipeline_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Run INGEST → ADDRESS → TZOLSKIN")
                    }
                }
            }
        }

        // Last Ingested Pipeline Report
        if (lastIngested != null) {
            item {
                PipelineInspectionCard(
                    constituent = lastIngested,
                    lastExecution = lastExecution,
                    isBusy = isBusy,
                    onExecuteConstituent = { onExecuteConstituent(lastIngested) },
                    onSynthesizeMissing = onSynthesizeMissing,
                    onOpenInReality = { onOpenInReality(lastIngested.id) }
                )
            }
        }
    }
}

@Composable
private fun PipelineInspectionCard(
    constituent: Constituent,
    lastExecution: ExecutionResult?,
    isBusy: Boolean,
    onExecuteConstituent: () -> Unit,
    onSynthesizeMissing: (String) -> Unit,
    onOpenInReality: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
            .testTag("pipeline_inspection_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HexagramMiniBadge(constituent.address.binary6, MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(constituent.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = constituent.address.fullDescriptor,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            PipelineStageRow("ANALYZE", "${constituent.analysis.detectedLanguage} · ${constituent.analysis.functions.size} functions · ${constituent.analysis.dependencies.size} deps")
            PipelineStageRow("UNDERSTAND", constituent.analysis.intentSummary)
            PipelineStageRow("ADDRESS", "${constituent.address.canonicalCode} | Binary ${constituent.address.binary6} | ${constituent.address.lineRole}")
            PipelineStageRow("EXAMINE", "${constituent.examination.form} · ${constituent.examination.movement.label} · Scale: ${constituent.examination.scale.label}")
            PipelineStageRow("TZOLSKIN", constituent.tzolskin.transformationSummary)

            if (constituent.analysis.missingCapabilities.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Missing Capabilities Detected: ${constituent.analysis.missingCapabilities.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        FilledTonalButton(
                            onClick = { onSynthesizeMissing(constituent.analysis.missingCapabilities.first()) },
                            modifier = Modifier.testTag("synthesize_missing_button")
                        ) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Synthesize Missing Capability via ATO")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExecuteConstituent,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ingest_execute_now_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Execute Now")
                }
                OutlinedButton(
                    onClick = onOpenInReality,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Open in Reality")
                }
            }

            if (lastExecution != null) {
                Surface(
                    color = if (lastExecution.success) EmeraldResonance.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (lastExecution.success) "Executed (${lastExecution.durationMs}ms)" else "Execution Error",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (lastExecution.success) EmeraldResonance else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = lastExecution.output.ifBlank { lastExecution.errorMessage ?: "" },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PipelineStageRow(stage: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stage,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
