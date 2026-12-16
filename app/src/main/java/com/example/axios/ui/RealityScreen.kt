package com.example.axios.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.axios.engine.AtoAnalogyResult
import com.example.axios.engine.Constituent
import com.example.axios.engine.ExecutionResult
import com.example.axios.engine.KleinTransform
import com.example.axios.engine.MovementMode
import com.example.axios.engine.OntologyAndAddressing
import com.example.axios.engine.SourceIngestionAndJsRuntime
import com.example.ui.theme.EmeraldResonance
import com.example.ui.theme.KleinViolet
import com.example.ui.theme.RadiantCyan
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RealityScreen(
    constituents: List<Constituent>,
    selectedId: String?,
    isBusy: Boolean,
    lastExecution: ExecutionResult?,
    lastAnalogy: AtoAnalogyResult?,
    onSelectConstituent: (String?) -> Unit,
    onExecuteFunction: (Constituent, String?, List<String>) -> Unit,
    onSynthesizeAnalogy: (Constituent, Constituent, Constituent) -> Unit,
    onDeleteConstituent: (String) -> Unit
) {
    var movementFilter by remember { mutableStateOf<MovementMode?>(null) }
    val filtered = remember(constituents, movementFilter) {
        if (movementFilter == null) constituents else constituents.filter { it.examination.movement == movementFilter }
    }
    val selected = constituents.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()

    var selectedFunctionIndex by remember(selected?.id) { mutableIntStateOf(0) }
    var showSourceCode by remember(selected?.id) { mutableStateOf(false) }

    var arg1 by remember { mutableStateOf("10") }
    var arg2 by remember { mutableStateOf("7") }
    var arg3 by remember { mutableStateOf("2") }

    var idxA by remember { mutableIntStateOf(0) }
    var idxB by remember { mutableIntStateOf(1) }
    var idxC by remember { mutableIntStateOf(2) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selected?.id) {
        if (selected != null && selected.id != selectedId) {
            onSelectConstituent(selected.id)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("reality_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "YOU-N-I-VERSE Reality & Execution",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Inspect address-derived twin expressions, execute live Rhino JS / Python / formulas, and compose new constituents via Boolean ATO.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Movement Mode Filter Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = movementFilter == null,
                    onClick = { movementFilter = null },
                    label = { Text("All (${constituents.size})") }
                )
                MovementMode.entries.forEach { mode ->
                    val shortLabel = when (mode) {
                        MovementMode.STATIONARY -> "Hubs"
                        MovementMode.MOBILE_AGENT -> "Agents"
                        MovementMode.INTERACTIVE_OBJECT -> "Tools"
                        MovementMode.TEMPORAL_EXPERIENCE -> "Experiences"
                    }
                    FilterChip(
                        selected = movementFilter == mode,
                        onClick = { movementFilter = mode },
                        label = { Text(shortLabel) }
                    )
                }
            }
        }

        // Selected Twin Inspector & Live Executor
        if (selected != null) {
            item {
                val fnList = selected.analysis.functions
                val safeFnIdx = selectedFunctionIndex.coerceIn(0, (fnList.size - 1).coerceAtLeast(0))
                val activeFn = fnList.getOrNull(safeFnIdx)
                val formulaVars = remember(selected.id, selected.analysis.detectedFormulas) {
                    selected.analysis.detectedFormulas.firstOrNull()?.let {
                        SourceIngestionAndJsRuntime.extractFormulaVariables(it)
                    } ?: emptyList()
                }
                val paramLabels = when {
                    activeFn != null && activeFn.params.isNotEmpty() -> activeFn.params
                    activeFn != null -> emptyList()
                    formulaVars.isNotEmpty() -> formulaVars
                    else -> listOf("arg1", "arg2")
                }
                val paramCount = paramLabels.size.coerceAtMost(3)

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HexagramMiniBadge(
                                binary6 = selected.address.binary6,
                                accent = if (selected.isSynthesized) KleinViolet else RadiantCyan
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selected.examination.twinExpressionTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${selected.address.canonicalCode} · ${selected.address.gateInfo.center.label} · ${selected.verifiedExecutions} runs",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (selected.isSynthesized || !selected.id.startsWith("seed_")) {
                                IconButton(onClick = { onDeleteConstituent(selected.id) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Remove constituent"
                                    )
                                }
                            }
                        }

                        // Derived Qualities
                        Text(
                            text = "Form: ${selected.examination.form}\n" +
                                "Movement: ${selected.examination.movement.label}\n" +
                                "Function: ${selected.examination.function}\n" +
                                "Tzolskin: ${selected.tzolskin.transformationSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Klein-4 Orbit Strip
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            KleinTransform.entries.forEach { kt ->
                                val bits = selected.address.kleinOrbit[kt] ?: 0
                                val g = OntologyAndAddressing.gateForBits(bits)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = MaterialTheme.shapes.extraSmall
                                ) {
                                    Text(
                                        text = "${kt.symbol}: G${g.number} (${bits.toString(2).padStart(6, '0')})",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Function Selector (if constituent exposes functions)
                        if (fnList.size > 1) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                fnList.forEachIndexed { idx, fn ->
                                    FilterChip(
                                        selected = idx == safeFnIdx,
                                        onClick = { selectedFunctionIndex = idx },
                                        label = { Text("${fn.name}()") }
                                    )
                                }
                            }
                        }

                        // Toggle Source Code Preview
                        OutlinedButton(
                            onClick = { showSourceCode = !showSourceCode },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showSourceCode) "Hide Executable Source" else "Inspect Executable Source (${selected.language})")
                        }

                        AnimatedVisibility(visible = showSourceCode) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selected.sourceCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Argument inputs for active function / formula
                        if (paramCount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = arg1,
                                    onValueChange = { arg1 = it },
                                    label = { Text(paramLabels.getOrElse(0) { "arg1" }) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                if (paramCount >= 2) {
                                    OutlinedTextField(
                                        value = arg2,
                                        onValueChange = { arg2 = it },
                                        label = { Text(paramLabels.getOrElse(1) { "arg2" }) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (paramCount >= 3) {
                                    OutlinedTextField(
                                        value = arg3,
                                        onValueChange = { arg3 = it },
                                        label = { Text(paramLabels.getOrElse(2) { "arg3" }) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val args = listOf(arg1, arg2, arg3).take(paramCount)
                                onExecuteFunction(selected, activeFn?.name, args)
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("execute_twin_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Executing...")
                            } else {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = stringResource(id = R.string.cd_run),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    when {
                                        activeFn != null && selected.language == "Python" -> "Execute ${activeFn.name}() (Python)"
                                        activeFn != null -> "Execute ${activeFn.name}() in Rhino"
                                        selected.analysis.detectedFormulas.isNotEmpty() -> "Evaluate Formula"
                                        else -> "Execute / Step Constituent"
                                    }
                                )
                            }
                        }

                        // Execution Console Output (Live or Persisted)
                        val displayOutput = when {
                            lastExecution != null -> lastExecution.output.ifBlank { lastExecution.errorMessage ?: "" }
                            selected.lastOutput.isNotBlank() -> selected.lastOutput
                            else -> null
                        }
                        if (displayOutput != null) {
                            val isError = lastExecution != null && !lastExecution.success
                            Surface(
                                color = if (isError) MaterialTheme.colorScheme.errorContainer else EmeraldResonance.copy(alpha = 0.14f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isError) MaterialTheme.colorScheme.error else EmeraldResonance.copy(alpha = 0.4f),
                                        MaterialTheme.shapes.small
                                    )
                                    .testTag("execution_output_box")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = when {
                                            isError -> "Execution Error"
                                            lastExecution != null -> "Live Output (${lastExecution.durationMs}ms) · Run #${selected.verifiedExecutions}"
                                            else -> "Last Verified Output · Run #${selected.verifiedExecutions}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isError) MaterialTheme.colorScheme.error else EmeraldResonance
                                    )
                                    Text(
                                        text = displayOutput,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    if (lastExecution != null && lastExecution.logs.isNotEmpty()) {
                                        Text(
                                            text = "Console Logs:\n" + lastExecution.logs.joinToString("\n"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recursive Boolean ATO Composition Card
        if (constituents.size >= 3) {
            item {
                val safeA = constituents[idxA % constituents.size]
                val safeB = constituents[idxB % constituents.size]
                val safeC = constituents[idxC % constituents.size]

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Recursive Boolean ATO Synthesizer (A : B :: C : D)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Cycles A, B, and C from addressed primitives to synthesize a new executable constituent D = C XOR (A XOR B).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelectorChip("A: ${safeA.name}", Modifier.weight(1f)) {
                                idxA = (idxA + 1) % constituents.size
                            }
                            SelectorChip("B: ${safeB.name}", Modifier.weight(1f)) {
                                idxB = (idxB + 1) % constituents.size
                            }
                            SelectorChip("C: ${safeC.name}", Modifier.weight(1f)) {
                                idxC = (idxC + 1) % constituents.size
                            }
                        }
                        Button(
                            onClick = { onSynthesizeAnalogy(safeA, safeB, safeC) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("synthesize_ato_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Construct & Register Constituent D")
                        }

                        if (lastAnalogy != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Synthesized: ${lastAnalogy.synthesizedDName} (${lastAnalogy.synthesizedAddress.canonicalCode})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "${lastAnalogy.productionRule} · XNOR=${(lastAnalogy.equivalenceScore * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Constituent Pool List
        item {
            Text(
                text = "Constituent Pool (${filtered.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(filtered, key = { it.id }) { item ->
            ConstituentCompactCard(
                constituent = item,
                onClick = {
                    onSelectConstituent(item.id)
                    coroutineScope.launch {
                        listState.animateScrollToItem(2)
                    }
                }
            )
        }
    }
}

@Composable
private fun SelectorChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
            .height(48.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
