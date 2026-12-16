package com.example.axios.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.axios.data.ProductionRuleEntity
import com.example.axios.engine.FantasyDomain
import com.example.axios.engine.FantasyEncounter
import com.example.axios.engine.FantasyEvaluation
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldResonance
import com.example.ui.theme.KleinViolet
import com.example.ui.theme.RadiantCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FantasyScreen(
    encounters: List<FantasyEncounter>,
    selectedIndex: Int,
    controls: List<Int>,
    evaluation: FantasyEvaluation,
    retainedRules: List<ProductionRuleEntity>,
    onSelectEncounter: (Int) -> Unit,
    onControlChange: (Int, Int) -> Unit,
    onRetainDiscovery: () -> Unit
) {
    val encounter = encounters[selectedIndex]
    var showMathLens by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fantasy_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Gate 4.4 · Formula Through Fantasy",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Solve real mathematical systems through world interaction. ReWARD tracks structural alignment without requiring manual translation.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Encounter Selector Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                encounters.forEachIndexed { idx, enc ->
                    FilterChip(
                        selected = idx == selectedIndex,
                        onClick = { onSelectEncounter(idx) },
                        label = { Text(enc.domain.title) }
                    )
                }
            }
        }

        // Interactive World Canvas Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (evaluation.solved) EmeraldResonance else MaterialTheme.colorScheme.outlineVariant,
                        shape = MaterialTheme.shapes.medium
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = encounter.domain.gateLineRef,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = encounter.narrativePrompt,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    FantasyWorldCanvas(
                        domain = encounter.domain,
                        controls = controls,
                        evaluation = evaluation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )

                    // ReWARD Alignment Progress
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ReWARD Cross-Domain Alignment",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(evaluation.rewardAlignmentScore * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (evaluation.solved) EmeraldResonance else RadiantCyan
                            )
                        }
                        LinearProgressIndicator(
                            progress = { evaluation.rewardAlignmentScore.toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = if (evaluation.solved) EmeraldResonance else RadiantCyan
                        )
                    }

                    // Interactive Narrative Object Controls (48dp+ touch targets)
                    encounter.controlLabels.forEachIndexed { cIdx, label ->
                        val valNow = controls.getOrElse(cIdx) { 0 }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Current setting: $valNow",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onControlChange(cIdx, valNow - 1) },
                                    modifier = Modifier.testTag("fantasy_dec_$cIdx")
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease $label")
                                }
                                Text(
                                    text = "$valNow",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.width(32.dp)
                                )
                                FilledTonalIconButton(
                                    onClick = { onControlChange(cIdx, valNow + 1) },
                                    modifier = Modifier.testTag("fantasy_inc_$cIdx")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase $label")
                                }
                            }
                        }
                    }

                    // Toggle Mathematical Correspondence Lens
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Inspect Underlying Formula Correspondence",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = showMathLens,
                            onCheckedChange = { showMathLens = it }
                        )
                    }

                    if (showMathLens || evaluation.solved) {
                        Surface(
                            color = if (evaluation.solved) EmeraldResonance.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Formula: ${encounter.underlyingFormula}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = evaluation.mathematicalTrace,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    if (evaluation.solved) {
                        Button(
                            onClick = onRetainDiscovery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("retain_fantasy_discovery_button")
                        ) {
                            Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retain Verified Solution to AXIOS Knowledge")
                        }
                    }
                }
            }
        }

        // Retained Discoveries / DEG Production Rules
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Retained DEG Production Rules (${retainedRules.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (retainedRules.isEmpty()) {
                        Text(
                            text = "Solve any Gate 4.4 encounter or run ATO synthesis to accumulate reusable rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        retainedRules.take(8).forEach { r ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(r.ruleText, style = MaterialTheme.typography.labelMedium, color = RadiantCyan)
                                    Text(
                                        "${r.sourceDomain} · Value +${String.format("%.2f", r.valueReward)}",
                                        style = MaterialTheme.typography.bodySmall,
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
}

@Composable
private fun FantasyWorldCanvas(
    domain: FantasyDomain,
    controls: List<Int>,
    evaluation: FantasyEvaluation,
    modifier: Modifier = Modifier
) {
    val activeColor = if (evaluation.solved) EmeraldResonance else AmberGold
    val waveColor = RadiantCyan
    val mirrorColor = KleinViolet

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (domain) {
            FantasyDomain.BALANCE_SCALES -> {
                val tilt = ((evaluation.computedValue - 42).coerceIn(-20, 20) / 20f) * 26f
                // Fulcrum
                drawLine(
                    color = waveColor,
                    start = Offset(cx, cy + 45f),
                    end = Offset(cx, cy - 10f),
                    strokeWidth = 5f
                )
                // Balance beam
                val leftY = cy - 10f - tilt
                val rightY = cy - 10f + tilt
                drawLine(
                    color = activeColor,
                    start = Offset(cx - 110f, leftY),
                    end = Offset(cx + 110f, rightY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = waveColor, radius = 14f + controls.getOrElse(0) { 1 }, center = Offset(cx - 95f, leftY + 26f))
                drawCircle(color = mirrorColor, radius = 12f + controls.getOrElse(1) { 1 }, center = Offset(cx, cy - 35f))
                drawCircle(color = activeColor, radius = 18f, center = Offset(cx + 95f, rightY + 26f))
            }
            FantasyDomain.KLEIN_MIRROR -> {
                val r = minOf(w, h) * 0.36f
                drawCircle(color = mirrorColor.copy(alpha = 0.4f), radius = r, center = Offset(cx, cy))
                val matches = evaluation.computedValue.coerceIn(0, 6)
                for (i in 0 until 6) {
                    val angle = (i / 6.0) * 2.0 * PI - PI / 2.0
                    val p = Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
                    val lit = i < matches
                    drawCircle(
                        color = if (lit) EmeraldResonance else AmberGold.copy(alpha = 0.4f),
                        radius = if (lit) 13f else 8f,
                        center = p
                    )
                    drawLine(color = waveColor.copy(alpha = 0.35f), start = Offset(cx, cy), end = p, strokeWidth = 2f)
                }
            }
            FantasyDomain.RESONANCE_CONDUIT, FantasyDomain.HARMONIC_BRIDGE -> {
                val steps = 32
                val amp = (evaluation.rewardAlignmentScore.toFloat().coerceIn(0.15f, 1f)) * (h * 0.3f)
                var prev = Offset(16f, cy)
                val freq = 1f + (controls.getOrElse(0) { 1 } % 5) * 0.5f
                for (i in 1..steps) {
                    val x = 16f + ((w - 32f) * i / steps.toFloat())
                    val y = cy + amp * sin(i * 0.4f * freq).toFloat()
                    val next = Offset(x, y)
                    drawLine(color = activeColor, start = prev, end = next, strokeWidth = 4f, cap = StrokeCap.Round)
                    prev = next
                }
                drawCircle(
                    color = if (evaluation.solved) EmeraldResonance else waveColor,
                    radius = 12f,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}
