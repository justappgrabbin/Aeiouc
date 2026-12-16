package com.example.axios.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.axios.data.ProductionRuleEntity
import com.example.axios.engine.Constituent
import com.example.axios.engine.HumanDesignCenter
import com.example.axios.engine.OntologyAndAddressing
import com.example.axios.engine.PeriodDigitalTwin
import com.example.axios.engine.RepositoryAuditItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldResonance
import com.example.ui.theme.KleinViolet
import com.example.ui.theme.RadiantCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObservatoryScreen(
    constituents: List<Constituent>,
    rules: List<ProductionRuleEntity>,
    twin: PeriodDigitalTwin?,
    auditItems: List<RepositoryAuditItem>,
    onNavigateToIngest: () -> Unit,
    onNavigateToReality: (String?) -> Unit,
    onNavigateToTests: () -> Unit
) {
    var auditExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("observatory_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_axios_manifold),
                        contentDescription = stringResource(id = R.string.cd_manifold_banner),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text(
                                    text = "LLM-FREE · LOCAL-FIRST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text(
                                    text = "${constituents.size} ADDRESSED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "AXIOS Computer",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Ingest → Analyze → Understand → Address → Examine → Tzolskin",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToIngest,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_ingest_button")
                ) {
                    Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ingest Source", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onNavigateToTests,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_tests_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tests A–I", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Interactive 64-Gate & Center Resonance Lattice Canvas
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YOU-N-I-VERSE Resonance Manifold",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "64 I Ching Gates · 9 Centers · XNOR Coupling Edges",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Hub,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ResonanceManifoldCanvas(
                        constituents = constituents,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetricPill("Constituents", "${constituents.size}", RadiantCyan)
                        MetricPill("Synthesized", "${constituents.count { it.isSynthesized }}", KleinViolet)
                        MetricPill("DEG Rules", "${rules.size}", AmberGold)
                        MetricPill(
                            "Human Value",
                            String.format("%.1f", twin?.accumulatedValue ?: 0.0),
                            EmeraldResonance
                        )
                    }
                }
            }
        }

        // Read-Only Repository Audit & Provenance
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { auditExpanded = !auditExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column {
                                Text(
                                    text = "Source Material & Provenance Audit",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Honest access status for ${auditItems.size} architectural references",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = if (auditExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle audit details"
                        )
                    }

                    AnimatedVisibility(visible = auditExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            auditItems.forEach { item ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${item.availability} · ${item.status}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.details,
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

        // Ecosystem Constituents Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Addressed Ecosystem Constituents",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${constituents.size} active",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Constituent Preview Cards
        items(constituents.take(8), key = { it.id }) { constituent ->
            ConstituentCompactCard(
                constituent = constituent,
                onClick = { onNavigateToReality(constituent.id) }
            )
        }
    }
}

@Composable
fun ResonanceManifoldCanvas(
    constituents: List<Constituent>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerRadius = (minOf(size.width, size.height) * 0.43f)
        val innerRadius = outerRadius * 0.52f

        // 64-Gate Ring
        drawCircle(
            color = outlineColor.copy(alpha = 0.4f),
            radius = outerRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
        drawCircle(
            color = primaryColor.copy(alpha = 0.2f),
            radius = innerRadius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2f)
        )

        // Draw 64 gate ticks around outer mandala
        val activeGates = constituents.map { it.address.gate }.toSet()
        for (g in 1..64) {
            val angle = ((g - 1) / 64.0) * 2.0 * PI - PI / 2.0
            val p1 = Offset(
                cx + (outerRadius * 0.94f * cos(angle)).toFloat(),
                cy + (outerRadius * 0.94f * sin(angle)).toFloat()
            )
            val p2 = Offset(
                cx + (outerRadius * 1.03f * cos(angle)).toFloat(),
                cy + (outerRadius * 1.03f * sin(angle)).toFloat()
            )
            val active = g in activeGates
            drawLine(
                color = if (active) secondaryColor else outlineColor.copy(alpha = 0.35f),
                start = p1,
                end = p2,
                strokeWidth = if (active) 3.5f else 1.2f
            )
        }

        // Draw XNOR coupling chords between resonant constituents
        val pts = constituents.take(14).map { c ->
            val angle = ((c.address.gate - 1) / 64.0) * 2.0 * PI - PI / 2.0
            val r = outerRadius * 0.85f
            c to Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
        }

        for (i in pts.indices) {
            for (j in i + 1 until pts.size) {
                val sim = OntologyAndAddressing.xnorSimilarity(
                    pts[i].first.address.gateInfo.bitValue,
                    pts[j].first.address.gateInfo.bitValue,
                    6
                )
                if (sim >= 0.66) {
                    drawLine(
                        color = primaryColor.copy(alpha = (sim.toFloat() * 0.45f)),
                        start = pts[i].second,
                        end = pts[j].second,
                        strokeWidth = 1.6f
                    )
                }
            }
        }

        // Draw 9 Human Design Center nodes along inner ring
        val centers = HumanDesignCenter.entries
        centers.forEachIndexed { idx, center ->
            val angle = (idx / centers.size.toDouble()) * 2.0 * PI - PI / 2.0
            val pos = Offset(
                cx + (innerRadius * cos(angle)).toFloat(),
                cy + (innerRadius * sin(angle)).toFloat()
            )
            val hasCenterConstituent = constituents.any { it.address.gateInfo.center == center }
            drawCircle(
                color = if (hasCenterConstituent) tertiaryColor else outlineColor.copy(alpha = 0.5f),
                radius = if (hasCenterConstituent) 6.5f else 4f,
                center = pos
            )
        }

        // Draw active constituent nodes
        pts.forEach { (c, pos) ->
            drawCircle(
                color = if (c.isSynthesized) tertiaryColor else secondaryColor,
                radius = 5.5f,
                center = pos
            )
        }
    }
}

@Composable
fun MetricPill(label: String, value: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.border(1.dp, accent.copy(alpha = 0.35f), MaterialTheme.shapes.small)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(text = "$label:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ConstituentCompactCard(
    constituent: Constituent,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("constituent_card_${constituent.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HexagramMiniBadge(
                binary6 = constituent.address.binary6,
                accent = if (constituent.isSynthesized) KleinViolet else RadiantCyan
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = constituent.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${constituent.address.canonicalCode} · ${constituent.address.gateInfo.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${constituent.examination.movement.label} · Kin ${constituent.tzolskin.kin}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Inspect constituent",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun HexagramMiniBadge(binary6: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .size(48.dp)
            .border(1.dp, accent.copy(alpha = 0.4f), MaterialTheme.shapes.small)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val lineSpacing = size.height / 6f
            // Draw 6 hexagram lines from top (bit 5) to bottom (bit 0)
            for (i in 0 until 6) {
                val bitChar = binary6.getOrElse(5 - i) { '0' }
                val y = i * lineSpacing + lineSpacing / 2f
                if (bitChar == '1') {
                    drawLine(
                        color = accent,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 3f
                    )
                } else {
                    val gap = size.width * 0.22f
                    val seg = (size.width - gap) / 2f
                    drawLine(color = accent, start = Offset(0f, y), end = Offset(seg, y), strokeWidth = 3f)
                    drawLine(color = accent, start = Offset(seg + gap, y), end = Offset(size.width, y), strokeWidth = 3f)
                }
            }
        }
    }
}
