package com.example.axios.engine

enum class HumanDesignCenter(val label: String, val domainRole: String) {
    HEAD("Head", "Inquiry & Pressure Seed"),
    AJNA("Ajna", "Conceptualization & Formula"),
    THROAT("Throat", "Manifestation & Expression"),
    G_CENTER("G Center", "Identity, Direction & World Axis"),
    HEART("Heart / Ego", "Will, Commitment & Value Ledger"),
    SPLEEN("Spleen", "Intuition, Diagnostics & Guard"),
    SOLAR_PLEXUS("Solar Plexus", "Emotional Wave & Experience"),
    SACRAL("Sacral", "Generative Power & Reactor"),
    ROOT("Root", "Adrenal Drive & Scheduler")
}

enum class Circuitry(val label: String) {
    INDIVIDUAL("Individual"),
    COLLECTIVE("Collective"),
    TRIBAL("Tribal"),
    INTEGRATION("Integration")
}

enum class KleinTransform(val symbol: String, val description: String) {
    IDENTITY("I", "Identity (preserves polarity & line order)"),
    REVERSE("R", "Polarity Inversion (bitwise NOT / Yin-Yang complement)"),
    CONJUGATE("C", "Structural Mirror (reverses line order 1..6 -> 6..1)"),
    REVERSE_CONJUGATE("RC", "Dual Symmetry (inverts polarity & mirrors line order)")
}

enum class ScaleLevel(val label: String, val rank: Int) {
    FUNCTION("Function", 1),
    TOOL("Tool", 2),
    APPLICATION("Application", 3),
    ESTABLISHMENT("Establishment", 4),
    WORLD("World", 5)
}

enum class MovementMode(val label: String) {
    STATIONARY("Stationary Hub (traversed by others)"),
    MOBILE_AGENT("Autonomous Mobile Agent (acts & traverses)"),
    INTERACTIVE_OBJECT("Interactive Artifact (manipulated directly)"),
    TEMPORAL_EXPERIENCE("Temporal Experience (unfolds through interaction)")
}

data class HexagramGate(
    val number: Int,
    val name: String,
    val keynote: String,
    val binary6: String,
    val lowerTrigram: String,
    val upperTrigram: String,
    val center: HumanDesignCenter,
    val circuitry: Circuitry
) {
    val bitValue: Int get() = binary6.toInt(2)
}

data class OntologicalAddress(
    val gate: Int,
    val line: Int,
    val color: Int,
    val tone: Int,
    val base: Int,
    val gateInfo: HexagramGate,
    val lineRole: String,
    val binary6: String,
    val extendedBits12: Int,
    val semanticVector: List<Double>,
    val kleinOrbit: Map<KleinTransform, Int>
) {
    val canonicalCode: String
        get() = "G${gate}.L${line}.C${color}.T${tone}.B${base}"

    val fullDescriptor: String
        get() = "$canonicalCode · ${gateInfo.name} (${gateInfo.center.label})"
}

data class AddressExamination(
    val form: String,
    val function: String,
    val behavior: String,
    val movement: MovementMode,
    val scale: ScaleLevel,
    val duration: String,
    val interactions: List<String>,
    val dependencies: List<String>,
    val appropriateContext: String,
    val twinExpressionTitle: String
)

data class TzolskinResult(
    val tone: Int,
    val toneName: String,
    val seal: Int,
    val sealName: String,
    val kin: Int,
    val interactionDelta: Int,
    val residueBits: Int,
    val residueBinary: String,
    val conservedRatio: Double,
    val transformationSummary: String
)

data class ExecutableFunctionSpec(
    val name: String,
    val params: List<String>,
    val returnHint: String,
    val sourceLanguage: String
)

data class AnalyzedArtifact(
    val sourceName: String,
    val detectedLanguage: String,
    val constituentQualities: List<String>,
    val functions: List<ExecutableFunctionSpec>,
    val dependencies: List<String>,
    val inputs: List<String>,
    val outputs: List<String>,
    val requirements: List<String>,
    val missingCapabilities: List<String>,
    val detectedFormulas: List<String>,
    val intentSummary: String
)

data class Constituent(
    val id: String,
    val name: String,
    val sourceOrigin: String,
    val provenanceNote: String,
    val sourceCode: String,
    val language: String,
    val analysis: AnalyzedArtifact,
    val address: OntologicalAddress,
    val examination: AddressExamination,
    val tzolskin: TzolskinResult,
    val isSynthesized: Boolean = false,
    val parentIds: List<String> = emptyList(),
    val verifiedExecutions: Int = 0,
    val lastOutput: String = "",
    val humanValueScore: Double = 0.0,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

data class AtoAnalogyResult(
    val sourceAName: String,
    val targetBName: String,
    val subjectCName: String,
    val synthesizedDName: String,
    val bitsA: Int,
    val bitsB: Int,
    val bitsC: Int,
    val synthesizedBitsD: Int,
    val deltaMask: Int,
    val xnorMask: Int,
    val hammingDistanceAB: Int,
    val hammingDistanceCD: Int,
    val equivalenceScore: Double,
    val productionRule: String,
    val synthesizedAddress: OntologicalAddress,
    val executableJsSource: String
)

data class ExecutionResult(
    val success: Boolean,
    val output: String,
    val logs: List<String>,
    val durationMs: Long,
    val errorMessage: String? = null
)

enum class FantasyDomain(val title: String, val gateLineRef: String, val mathFamily: String) {
    BALANCE_SCALES("The Gatekeeper's Scales", "Gate 4.4 · Linear Equilibrium", "Linear Systems"),
    KLEIN_MIRROR("The Klein Mirror Chamber", "Gate 4.4 · V4 Group Symmetry", "Klein Four-Group & Boolean ATO"),
    RESONANCE_CONDUIT("The Resonance Conduit", "Gate 4.4 · XNOR Phase Alignment", "Hamming & XNOR Equivalence"),
    HARMONIC_BRIDGE("The Tzolskin Harmonic Bridge", "Gate 4.4 · CRT 13×20 Residue", "Modular Arithmetic & Invariants")
}

data class FantasyEncounter(
    val id: String,
    val domain: FantasyDomain,
    val narrativePrompt: String,
    val underlyingFormula: String,
    val targetValue: Int,
    val controlLabels: List<String>,
    val initialControls: List<Int>,
    val minControl: Int,
    val maxControl: Int,
    val targetDescription: String,
    val rewardAlignmentNote: String
)

data class FantasyEvaluation(
    val encounterId: String,
    val currentControls: List<Int>,
    val computedValue: Int,
    val residualError: Int,
    val solved: Boolean,
    val rewardAlignmentScore: Double,
    val mathematicalTrace: String,
    val retainedRule: String?
)

data class PeriodDigitalTwin(
    val humanName: String,
    val birthSeed: String,
    val humanBlueprint: OntologicalAddress,
    val twinBlueprint: OntologicalAddress,
    val correspondenceXnor: Double,
    val perspective: String,
    val experienceCount: Int,
    val relatingChannels: List<String>,
    val informedObjectives: List<String>,
    val developmentCapabilities: List<String>,
    val accumulatedValue: Double
)

data class AcceptanceTestCase(
    val code: String,
    val title: String,
    val passed: Boolean,
    val summary: String,
    val evidence: String
)

data class RepositoryAuditItem(
    val name: String,
    val urlOrFile: String,
    val availability: String,
    val status: String,
    val details: String
)
