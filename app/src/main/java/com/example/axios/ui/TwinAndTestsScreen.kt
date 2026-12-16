package com.example.axios.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.axios.engine.AcceptanceTestCase
import com.example.axios.engine.PeriodDigitalTwin
import com.example.ui.theme.EmeraldResonance
import com.example.ui.theme.KleinViolet
import com.example.ui.theme.RoseAlert

@Composable
fun TwinAndTestsScreen(
    twin: PeriodDigitalTwin?,
    acceptanceTests: List<AcceptanceTestCase>,
    onUpdateTwinProfile: (name: String, birthSeed: String, objectivesCsv: String) -> Unit,
    onRunAcceptanceTests: () -> Unit
) {
    var nameInput by remember { mutableStateOf("Explorer") }
    var birthSeedInput by remember { mutableStateOf("1996-04-04") }
    var objectivesInput by remember {
        mutableStateOf("Discover individual purpose|Compose reusable XNOR tools|Cultivate YOU-N-I-VERSE")
    }

    LaunchedEffect(twin?.humanName, twin?.birthSeed) {
        if (twin != null) {
            nameInput = twin.humanName
            birthSeedInput = twin.birthSeed
            objectivesInput = twin.informedObjectives.joinToString("|")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("twin_tests_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Digital Twin & Acceptance Verification",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "PERIOD developmental twin with verifiable Human Design correspondence and executable Tests A–I.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // PERIOD Digital Twin Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = KleinViolet)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PERIOD Digital Twin Blueprint", style = MaterialTheme.typography.titleMedium)
                            if (twin != null) {
                                Text(
                                    text = "Human ${twin.humanBlueprint.canonicalCode} ↔ Twin ${twin.twinBlueprint.canonicalCode} · " +
                                        "${(twin.correspondenceXnor * 100).toInt()}% XNOR Match",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldResonance
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Human Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = birthSeedInput,
                        onValueChange = { birthSeedInput = it },
                        label = { Text("Blueprint Seed (YYYY-MM-DD / Design Seed)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = objectivesInput,
                        onValueChange = { objectivesInput = it },
                        label = { Text("Informed Objectives (separated by |)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilledTonalButton(
                        onClick = { onUpdateTwinProfile(nameInput, birthSeedInput, objectivesInput) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update PERIOD Twin Correspondence")
                    }

                    if (twin != null) {
                        PeriodDimensionRow("P · Perspective", twin.perspective)
                        PeriodDimensionRow("E · Experience", "${twin.experienceCount} verified executions & solved encounters")
                        PeriodDimensionRow("R · Relating", twin.relatingChannels.joinToString("\n"))
                        PeriodDimensionRow("I · Informed Objectives", twin.informedObjectives.joinToString(" • "))
                        PeriodDimensionRow(
                            "D · Development",
                            "Value Score: ${String.format("%.2f", twin.accumulatedValue)}\n" +
                                twin.developmentCapabilities.joinToString("\n")
                        )
                    }
                }
            }
        }

        // Acceptance Suite Runner Card
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Acceptance Test Suite (Tests A–I)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Executes real ingestion, addressing, Rhino JS execution, recursive ATO composition, missing synthesis, Gate 4.4 fantasy solving, PERIOD value, and LLM-free operation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRunAcceptanceTests,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_acceptance_tests_button")
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Execute Acceptance Tests A–I (LLM-Free)")
                    }
                }
            }
        }

        items(acceptanceTests, key = { it.code }) { tc ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (tc.passed) EmeraldResonance.copy(alpha = 0.5f) else RoseAlert.copy(alpha = 0.5f),
                        MaterialTheme.shapes.medium
                    )
                    .testTag("test_result_${tc.code.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (tc.passed) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = if (tc.passed) "Passed" else "Failed",
                        tint = if (tc.passed) EmeraldResonance else RoseAlert,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tc.code}: ${tc.title}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = tc.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tc.evidence,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodDimensionRow(label: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
