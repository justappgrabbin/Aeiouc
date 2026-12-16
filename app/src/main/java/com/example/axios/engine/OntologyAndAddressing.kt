package com.example.axios.engine

import kotlin.math.abs

object OntologyAndAddressing {

    private val lineRoles = mapOf(
        1 to "Foundation / Investigator (inward structural bedrock)",
        2 to "Hermit / Natural (intrinsic call & innate talent)",
        3 to "Martyr / Experiential (trial, error & adaptive mutation)",
        4 to "Opportunist / Externalizer (network bridge & formula-through-fantasy)",
        5 to "Heretic / Universalizer (practical projection across collective)",
        6 to "Role Model / Transition (meta-systemic synthesis & overview)"
    )

    private fun trigramName(bits3: String): String = when (bits3) {
        "111" -> "Heaven (Qian)"
        "000" -> "Earth (Kun)"
        "100" -> "Thunder (Zhen)"
        "010" -> "Water (Kan)"
        "001" -> "Mountain (Gen)"
        "110" -> "Wind (Xun)"
        "101" -> "Fire (Li)"
        "011" -> "Lake (Dui)"
        else -> "Unknown"
    }

    // Complete canonical 64 Human Design / I Ching Gates with 6-bit hexagram signatures (bottom->top)
    val allGates: List<HexagramGate> = listOf(
        gate(1, "The Creative", "Self-Expression", "111111", HumanDesignCenter.G_CENTER, Circuitry.INDIVIDUAL),
        gate(2, "The Receptive", "Direction of the Self", "000000", HumanDesignCenter.G_CENTER, Circuitry.INDIVIDUAL),
        gate(3, "Difficulty at the Beginning", "Ordering", "100010", HumanDesignCenter.SACRAL, Circuitry.INDIVIDUAL),
        gate(4, "Youthful Folly", "Formulization (Fantasy Conduit)", "010001", HumanDesignCenter.AJNA, Circuitry.COLLECTIVE),
        gate(5, "Waiting", "Fixed Rhythms", "111010", HumanDesignCenter.SACRAL, Circuitry.COLLECTIVE),
        gate(6, "Conflict", "Friction & Intimacy", "010111", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.TRIBAL),
        gate(7, "The Army", "Role of the Self", "010000", HumanDesignCenter.G_CENTER, Circuitry.COLLECTIVE),
        gate(8, "Holding Together", "Contribution", "000010", HumanDesignCenter.THROAT, Circuitry.INDIVIDUAL),
        gate(9, "Taming Power of the Small", "Focus", "111110", HumanDesignCenter.SACRAL, Circuitry.COLLECTIVE),
        gate(10, "Treading", "Behavior of the Self", "011111", HumanDesignCenter.G_CENTER, Circuitry.INTEGRATION),
        gate(11, "Peace", "Ideas", "111000", HumanDesignCenter.AJNA, Circuitry.COLLECTIVE),
        gate(12, "Standstill", "Caution", "000111", HumanDesignCenter.THROAT, Circuitry.INDIVIDUAL),
        gate(13, "Fellowship", "The Listener", "101111", HumanDesignCenter.G_CENTER, Circuitry.COLLECTIVE),
        gate(14, "Possession in Great Measure", "Power Skills", "111101", HumanDesignCenter.SACRAL, Circuitry.INDIVIDUAL),
        gate(15, "Modesty", "Extremes", "001000", HumanDesignCenter.G_CENTER, Circuitry.COLLECTIVE),
        gate(16, "Enthusiasm", "Skills", "000100", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(17, "Following", "Opinions", "100011", HumanDesignCenter.AJNA, Circuitry.COLLECTIVE),
        gate(18, "Work on What Has Been Spoilt", "Correction", "110001", HumanDesignCenter.SPLEEN, Circuitry.COLLECTIVE),
        gate(19, "Approach", "Wanting", "011000", HumanDesignCenter.ROOT, Circuitry.TRIBAL),
        gate(20, "Contemplation", "The Now", "000011", HumanDesignCenter.THROAT, Circuitry.INTEGRATION),
        gate(21, "Biting Through", "The Hunter/Huntress", "100101", HumanDesignCenter.HEART, Circuitry.TRIBAL),
        gate(22, "Grace", "Openness", "101001", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.INDIVIDUAL),
        gate(23, "Splitting Apart", "Assimilation", "000001", HumanDesignCenter.THROAT, Circuitry.INDIVIDUAL),
        gate(24, "Return", "Rationalization", "100000", HumanDesignCenter.AJNA, Circuitry.INDIVIDUAL),
        gate(25, "Innocence", "Spirit of the Self", "100111", HumanDesignCenter.G_CENTER, Circuitry.INDIVIDUAL),
        gate(26, "Taming Power of the Great", "The Egoist", "111001", HumanDesignCenter.HEART, Circuitry.TRIBAL),
        gate(27, "Nourishment", "Caring", "100001", HumanDesignCenter.SACRAL, Circuitry.TRIBAL),
        gate(28, "Preponderance of the Great", "The Game Player", "011110", HumanDesignCenter.SPLEEN, Circuitry.INDIVIDUAL),
        gate(29, "The Abysmal", "Perseverance", "010010", HumanDesignCenter.SACRAL, Circuitry.COLLECTIVE),
        gate(30, "The Clinging Fire", "Recognition of Feelings", "101101", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.COLLECTIVE),
        gate(31, "Influence", "Leading", "001011", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(32, "Duration", "Continuity", "011100", HumanDesignCenter.SPLEEN, Circuitry.TRIBAL),
        gate(33, "Retreat", "Privacy", "001111", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(34, "Power of the Great", "Power", "111100", HumanDesignCenter.SACRAL, Circuitry.INTEGRATION),
        gate(35, "Progress", "Change", "000101", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(36, "Darkening of the Light", "Crisis", "101000", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.COLLECTIVE),
        gate(37, "The Family", "Friendship", "101110", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.TRIBAL),
        gate(38, "Opposition", "The Fighter", "011101", HumanDesignCenter.ROOT, Circuitry.INDIVIDUAL),
        gate(39, "Obstruction", "Provocation", "001010", HumanDesignCenter.ROOT, Circuitry.INDIVIDUAL),
        gate(40, "Deliverance", "Aloneness", "010100", HumanDesignCenter.HEART, Circuitry.TRIBAL),
        gate(41, "Decrease", "Contraction", "011001", HumanDesignCenter.ROOT, Circuitry.COLLECTIVE),
        gate(42, "Increase", "Growth", "100011", HumanDesignCenter.SACRAL, Circuitry.COLLECTIVE),
        gate(43, "Breakthrough", "Insight", "111011", HumanDesignCenter.AJNA, Circuitry.INDIVIDUAL),
        gate(44, "Coming to Meet", "Alertness", "110111", HumanDesignCenter.SPLEEN, Circuitry.TRIBAL),
        gate(45, "Gathering Together", "The Gatherer", "000110", HumanDesignCenter.THROAT, Circuitry.TRIBAL),
        gate(46, "Pushing Upward", "Determination of the Self", "011110", HumanDesignCenter.G_CENTER, Circuitry.COLLECTIVE),
        gate(47, "Oppression", "Realizing", "010011", HumanDesignCenter.AJNA, Circuitry.COLLECTIVE),
        gate(48, "The Well", "Depth", "110010", HumanDesignCenter.SPLEEN, Circuitry.COLLECTIVE),
        gate(49, "Revolution", "Principles", "101011", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.TRIBAL),
        gate(50, "The Cauldron", "Values", "110101", HumanDesignCenter.SPLEEN, Circuitry.TRIBAL),
        gate(51, "The Arousing", "Shock", "100100", HumanDesignCenter.HEART, Circuitry.INDIVIDUAL),
        gate(52, "Keeping Still", "Stillness", "001001", HumanDesignCenter.ROOT, Circuitry.COLLECTIVE),
        gate(53, "Development", "Beginnings", "001110", HumanDesignCenter.ROOT, Circuitry.COLLECTIVE),
        gate(54, "The Marrying Maiden", "Ambition", "011100", HumanDesignCenter.ROOT, Circuitry.TRIBAL),
        gate(55, "Abundance", "Spirit", "101100", HumanDesignCenter.SOLAR_PLEXUS, Circuitry.INDIVIDUAL),
        gate(56, "The Wanderer", "Stimulation", "001101", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(57, "The Gentle", "Intuitive Clarity", "110110", HumanDesignCenter.SPLEEN, Circuitry.INTEGRATION),
        gate(58, "The Joyous", "Vitality", "011011", HumanDesignCenter.ROOT, Circuitry.COLLECTIVE),
        gate(59, "Dispersion", "Sexuality / Intimacy", "010110", HumanDesignCenter.SACRAL, Circuitry.TRIBAL),
        gate(60, "Limitation", "Acceptance", "011000", HumanDesignCenter.ROOT, Circuitry.INDIVIDUAL),
        gate(61, "Inner Truth", "Mystery", "011110", HumanDesignCenter.HEAD, Circuitry.INDIVIDUAL),
        gate(62, "Preponderance of the Small", "Details", "001100", HumanDesignCenter.THROAT, Circuitry.COLLECTIVE),
        gate(63, "After Completion", "Doubt", "101010", HumanDesignCenter.HEAD, Circuitry.COLLECTIVE),
        gate(64, "Before Completion", "Confusion", "010101", HumanDesignCenter.HEAD, Circuitry.COLLECTIVE)
    )

    private val gateByNumber: Map<Int, HexagramGate> = allGates.associateBy { it.number }

    private fun gate(
        number: Int,
        name: String,
        keynote: String,
        binary6: String,
        center: HumanDesignCenter,
        circuitry: Circuitry
    ): HexagramGate = HexagramGate(
        number = number,
        name = name,
        keynote = keynote,
        binary6 = binary6,
        lowerTrigram = trigramName(binary6.substring(0, 3)),
        upperTrigram = trigramName(binary6.substring(3, 6)),
        center = center,
        circuitry = circuitry
    )

    fun gateInfo(gateNumber: Int): HexagramGate {
        val clamped = ((gateNumber - 1).mod(64)) + 1
        return gateByNumber[clamped] ?: allGates.first()
    }

    fun applyKlein(bits6: Int, transform: KleinTransform): Int {
        val masked = bits6 and 0b111111
        return when (transform) {
            KleinTransform.IDENTITY -> masked
            KleinTransform.REVERSE -> masked xor 0b111111
            KleinTransform.CONJUGATE -> reverseBits6(masked)
            KleinTransform.REVERSE_CONJUGATE -> reverseBits6(masked) xor 0b111111
        }
    }

    private fun reverseBits6(value: Int): Int {
        var out = 0
        for (i in 0 until 6) {
            if (((value shr i) and 1) == 1) {
                out = out or (1 shl (5 - i))
            }
        }
        return out
    }

    fun gateForBits(bits6: Int): HexagramGate {
        val masked = bits6 and 0b111111
        val targetStr = masked.toString(2).padStart(6, '0')
        return allGates.minByOrNull { hammingDistance(it.bitValue, masked) }
            ?.let { best ->
                allGates.firstOrNull { it.binary6 == targetStr } ?: best
            } ?: allGates.first()
    }

    fun hammingDistance(a: Int, b: Int): Int = Integer.bitCount(a xor b)

    fun xnorSimilarity(a: Int, b: Int, widthBits: Int = 6): Double {
        val mask = (1 shl widthBits) - 1
        val diff = Integer.bitCount((a xor b) and mask)
        return (widthBits - diff).toDouble() / widthBits.toDouble()
    }

    fun deriveAddress(analysis: AnalyzedArtifact, sourceCode: String): OntologicalAddress {
        val signature = buildStructuralSignature(analysis, sourceCode)
        val gateIdx = (abs(signature.hashCode()) % 64) + 1
        val gInfo = selectGateByCenterAffinity(analysis, gateIdx)
        val line = ((abs(signature.fold(7) { acc, c -> acc * 31 + c.code }) % 6) + 1)
        val color = ((analysis.functions.size + analysis.dependencies.size) % 6) + 1
        val tone = ((analysis.detectedFormulas.size + analysis.constituentQualities.size) % 6) + 1
        val base = (sourceCode.lines().size % 5) + 1
        return buildAddress(gInfo.number, line, color, tone, base)
    }

    fun buildAddress(
        gateNumber: Int,
        line: Int,
        color: Int = 1,
        tone: Int = 1,
        base: Int = 1
    ): OntologicalAddress {
        val gInfo = gateInfo(gateNumber)
        val safeLine = ((line - 1).mod(6)) + 1
        val safeColor = ((color - 1).mod(6)) + 1
        val safeTone = ((tone - 1).mod(6)) + 1
        val safeBase = ((base - 1).mod(5)) + 1

        val bits6 = gInfo.bitValue
        val extended12 = (bits6 shl 6) or ((safeLine and 0b111) shl 3) or (safeTone and 0b111)
        val orbit = KleinTransform.entries.associateWith { t -> applyKlein(bits6, t) }

        val semanticCoords = listOf(
            bits6 / 63.0,
            safeLine / 6.0,
            safeColor / 6.0,
            safeTone / 6.0,
            safeBase / 5.0,
            Integer.bitCount(bits6) / 6.0
        )

        return OntologicalAddress(
            gate = gInfo.number,
            line = safeLine,
            color = safeColor,
            tone = safeTone,
            base = safeBase,
            gateInfo = gInfo,
            lineRole = lineRoles[safeLine] ?: "Structural Line $safeLine",
            binary6 = gInfo.binary6,
            extendedBits12 = extended12,
            semanticVector = semanticCoords,
            kleinOrbit = orbit
        )
    }

    fun examineAddress(address: OntologicalAddress, analysis: AnalyzedArtifact): AddressExamination {
        val center = address.gateInfo.center
        val hasExecutableFuncs = analysis.functions.isNotEmpty()
        val hasFormulas = analysis.detectedFormulas.isNotEmpty()
        val isWorldOrSite = analysis.constituentQualities.any {
            it.contains("world", ignoreCase = true) ||
                it.contains("ecosystem", ignoreCase = true) ||
                it.contains("network", ignoreCase = true)
        }

        val scale = when {
            isWorldOrSite -> ScaleLevel.WORLD
            analysis.functions.size >= 4 && analysis.dependencies.size >= 2 -> ScaleLevel.ESTABLISHMENT
            analysis.functions.size >= 2 -> ScaleLevel.APPLICATION
            hasExecutableFuncs || hasFormulas -> ScaleLevel.TOOL
            else -> ScaleLevel.FUNCTION
        }

        val movement = when {
            center == HumanDesignCenter.G_CENTER || center == HumanDesignCenter.ROOT ->
                MovementMode.STATIONARY
            center == HumanDesignCenter.THROAT || center == HumanDesignCenter.HEART ||
                analysis.constituentQualities.any { it.contains("agent", ignoreCase = true) } ->
                MovementMode.MOBILE_AGENT
            center == HumanDesignCenter.SOLAR_PLEXUS || address.gate == 4 && address.line == 4 ->
                MovementMode.TEMPORAL_EXPERIENCE
            else -> MovementMode.INTERACTIVE_OBJECT
        }

        val form = when (movement) {
            MovementMode.STATIONARY ->
                "${center.label} Manifold Node (${address.gateInfo.upperTrigram} over ${address.gateInfo.lowerTrigram})"
            MovementMode.MOBILE_AGENT ->
                "Autonomous ${address.gateInfo.circuitry.label} Envoy (${address.gateInfo.name})"
            MovementMode.TEMPORAL_EXPERIENCE ->
                "Interactive ${address.gateInfo.keynote} Circumstance (Line ${address.line})"
            MovementMode.INTERACTIVE_OBJECT ->
                "Executable ${center.domainRole} Instrument"
        }

        val functionDesc = buildString {
            append("${address.gateInfo.keynote} via ${address.gateInfo.center.domainRole}")
            if (analysis.functions.isNotEmpty()) {
                append(" · Exposes ${analysis.functions.joinToString(", ") { it.name }}()")
            }
        }

        val behavior = "Operates through Line ${address.line} (${address.lineRole}); " +
            "Klein-4 polarity ${address.binary6} with ${Integer.bitCount(address.gateInfo.bitValue)} active Yang lines."

        val duration = when (address.line) {
            1, 2 -> "Foundational & Persistent across cycles"
            3, 4 -> "Interactive & Adaptive per encounter"
            else -> "Trans-cycle & Collective accumulation"
        }

        val interactions = buildList {
            if (hasExecutableFuncs) add("Direct JS/Formula invocation (${analysis.functions.size} entry points)")
            add("XNOR Resonance coupling with ${address.gateInfo.circuitry.label} nodes")
            if (address.gate == 4 && address.line == 4) {
                add("Formula-through-Fantasy projection")
            }
            add("Tzolskin 13×20 post-interaction residue extraction")
        }

        val context = "${address.gateInfo.circuitry.label} Field · ${center.label} Sector · Scale: ${scale.label}"

        val twinTitle = when (movement) {
            MovementMode.STATIONARY -> "${analysis.sourceName.substringBeforeLast('.')} · ${address.gateInfo.name} Sanctuary"
            MovementMode.MOBILE_AGENT -> "${analysis.sourceName.substringBeforeLast('.')} · Envoy G${address.gate}"
            MovementMode.TEMPORAL_EXPERIENCE -> "${analysis.sourceName.substringBeforeLast('.')} · Encounter ${address.canonicalCode}"
            MovementMode.INTERACTIVE_OBJECT -> "${analysis.sourceName.substringBeforeLast('.')} · Instrument ${address.canonicalCode}"
        }

        return AddressExamination(
            form = form,
            function = functionDesc,
            behavior = behavior,
            movement = movement,
            scale = scale,
            duration = duration,
            interactions = interactions,
            dependencies = analysis.dependencies,
            appropriateContext = context,
            twinExpressionTitle = twinTitle
        )
    }

    private fun buildStructuralSignature(analysis: AnalyzedArtifact, sourceCode: String): String {
        return listOf(
            analysis.sourceName.lowercase(),
            analysis.detectedLanguage.lowercase(),
            analysis.functions.joinToString(",") { it.name },
            analysis.detectedFormulas.joinToString(","),
            analysis.intentSummary.lowercase(),
            sourceCode.length.toString()
        ).joinToString("|")
    }

    private fun selectGateByCenterAffinity(analysis: AnalyzedArtifact, fallbackGate: Int): HexagramGate {
        val text = (analysis.sourceName + " " + analysis.intentSummary + " " +
            analysis.constituentQualities.joinToString(" ")).lowercase()

        val preferredCenter: HumanDesignCenter? = when {
            "fantasy" in text || "formula" in text || "4.4" in text -> return gateInfo(4)
            "xnor" in text || "boolean" in text || "ato" in text || "logic" in text -> HumanDesignCenter.AJNA
            "resonance" in text || "network" in text || "swarm" in text -> HumanDesignCenter.G_CENTER
            "script" in text || "pharma" in text || "tool" in text || "factory" in text -> HumanDesignCenter.THROAT
            "engine" in text || "generator" in text || "foundry" in text -> HumanDesignCenter.SACRAL
            "audit" in text || "diagnos" in text || "guard" in text || "test" in text -> HumanDesignCenter.SPLEEN
            "drama" in text || "experience" in text || "narrative" in text -> HumanDesignCenter.SOLAR_PLEXUS
            "value" in text || "will" in text || "ledger" in text -> HumanDesignCenter.HEART
            else -> null
        }

        if (preferredCenter != null) {
            val candidates = allGates.filter { it.center == preferredCenter }
            if (candidates.isNotEmpty()) {
                return candidates[abs(text.hashCode()) % candidates.size]
            }
        }
        return gateInfo(fallbackGate)
    }
}
