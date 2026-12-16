package com.example.axios.engine

/**
 * Boolean Algebraic Transformation Operators (ATO), XNOR Equivalence,
 * Hamming Distance, Analogical Proportion (A : B :: C : D), and
 * Data-Efficient Production Rule Discovery for recursive construction.
 */
object BooleanAtoEngine {

    /**
     * Analogical Proportion in Boolean ATO:
     * Given A -> B (delta = A XOR B), projects the same structural transformation
     * onto C: D = C XOR (A XOR B) == XNOR(C, XNOR(A, B)) in 6-bit hexagram space.
     */
    fun computeAnalogy(
        constituentA: Constituent,
        constituentB: Constituent,
        constituentC: Constituent
    ): AtoAnalogyResult {
        val bitsA = constituentA.address.gateInfo.bitValue
        val bitsB = constituentB.address.gateInfo.bitValue
        val bitsC = constituentC.address.gateInfo.bitValue

        val deltaMask = (bitsA xor bitsB) and 0b111111
        val xnorMask = (deltaMask xor 0b111111) and 0b111111
        val bitsD = (bitsC xor deltaMask) and 0b111111

        val hammingAB = OntologyAndAddressing.hammingDistance(bitsA, bitsB)
        val hammingCD = OntologyAndAddressing.hammingDistance(bitsC, bitsD)
        val eqScore = OntologyAndAddressing.xnorSimilarity(bitsA, bitsB, 6)

        val targetGate = OntologyAndAddressing.gateForBits(bitsD)
        val targetLine = ((constituentC.address.line + hammingAB - 1) % 6) + 1
        val targetColor = ((constituentA.address.color xor constituentB.address.color) % 6) + 1
        val targetTone = ((constituentC.address.tone + 1) % 6) + 1
        val synthesizedAddress = OntologyAndAddressing.buildAddress(
            gateNumber = targetGate.number,
            line = targetLine,
            color = targetColor,
            tone = targetTone,
            base = constituentC.address.base
        )

        val ruleStr = "RULE[${bitsA.toString(2).padStart(6, '0')} -> ${bitsB.toString(2).padStart(6, '0')} " +
            "| Δ=${deltaMask.toString(2).padStart(6, '0')} | H=$hammingAB]"

        val dName = "${constituentC.name.substringBefore(" ")} × ${constituentB.name.substringBefore(" ")} (G${targetGate.number})"

        val jsSource = buildComposedJsOperator(
            opName = sanitizeJsIdentifier("compose_${constituentA.name}_${constituentB.name}_${constituentC.name}"),
            a = constituentA,
            b = constituentB,
            c = constituentC,
            deltaMask = deltaMask,
            targetBits = bitsD
        )

        return AtoAnalogyResult(
            sourceAName = constituentA.name,
            targetBName = constituentB.name,
            subjectCName = constituentC.name,
            synthesizedDName = dName,
            bitsA = bitsA,
            bitsB = bitsB,
            bitsC = bitsC,
            synthesizedBitsD = bitsD,
            deltaMask = deltaMask,
            xnorMask = xnorMask,
            hammingDistanceAB = hammingAB,
            hammingDistanceCD = hammingCD,
            equivalenceScore = eqScore,
            productionRule = ruleStr,
            synthesizedAddress = synthesizedAddress,
            executableJsSource = jsSource
        )
    }

    /**
     * Bridges a missing capability by finding the closest compatible constituent in Hamming/XNOR space
     * or applying a Klein-4 transformation to synthesize an executable JS bridge operator.
     */
    fun synthesizeMissingCapability(
        requiredCapability: String,
        pool: List<Constituent>
    ): Constituent? {
        if (pool.isEmpty()) return null
        val targetBits = (requiredCapability.lowercase().hashCode() and 0b111111)

        val ranked = pool.sortedBy { c ->
            val bestKleinDist = KleinTransform.entries.minOf { k ->
                OntologyAndAddressing.hammingDistance(
                    OntologyAndAddressing.applyKlein(c.address.gateInfo.bitValue, k),
                    targetBits
                )
            }
            bestKleinDist
        }

        val anchor = ranked.first()
        val partner = ranked.getOrElse(1) { anchor }

        val bestKlein = KleinTransform.entries.minBy { k ->
            OntologyAndAddressing.hammingDistance(
                OntologyAndAddressing.applyKlein(anchor.address.gateInfo.bitValue, k),
                targetBits
            )
        }

        val transformedBits = OntologyAndAddressing.applyKlein(anchor.address.gateInfo.bitValue, bestKlein)
        val bridgeMask = transformedBits xor targetBits
        val finalGate = OntologyAndAddressing.gateForBits(targetBits)
        val fnName = sanitizeJsIdentifier(requiredCapability)

        val jsCode = """
            // Synthesized by AXIOS Boolean ATO Engine
            // Bridge: ${anchor.name} --(${bestKlein.symbol} + XOR ${bridgeMask.toString(2).padStart(6, '0')})--> $requiredCapability
            function $fnName(inputA, inputB) {
                var a = Number(inputA || 0);
                var b = Number(inputB || 0);
                var xnorBits = (~((a & 63) ^ (b & 63))) & 63;
                var hamming = 0;
                var diff = ((a & 63) ^ (b & 63));
                while (diff > 0) { hamming += (diff & 1); diff >>= 1; }
                return {
                    capability: "$requiredCapability",
                    kleinTransform: "${bestKlein.symbol}",
                    xnorResonance: (6 - hamming) / 6,
                    xnorMask: xnorBits,
                    hammingDistance: hamming,
                    synthesizedValue: ((a ^ $bridgeMask) + b)
                };
            }
        """.trimIndent()

        val analysis = SourceIngestionAndJsRuntime.analyzeSource(
            sourceName = "$fnName.mjs",
            sourceCode = jsCode,
            intentHint = "Synthesized missing capability: $requiredCapability"
        )
        val address = OntologyAndAddressing.buildAddress(
            gateNumber = finalGate.number,
            line = anchor.address.line,
            color = partner.address.color,
            tone = anchor.address.tone,
            base = anchor.address.base
        )
        val exam = OntologyAndAddressing.examineAddress(address, analysis)
        val tzolskin = TzolskinEngine.transformAndExtractResidue(address, bridgeMask)

        return Constituent(
            id = "synth_${fnName}_${System.currentTimeMillis()}",
            name = "Synthesized: $requiredCapability",
            sourceOrigin = "ATO Bridge (${anchor.name} + ${bestKlein.symbol})",
            provenanceNote = "Generated locally via Boolean ATO from ${anchor.address.canonicalCode}",
            sourceCode = jsCode,
            language = "JavaScript",
            analysis = analysis,
            address = address,
            examination = exam,
            tzolskin = tzolskin,
            isSynthesized = true,
            parentIds = listOf(anchor.id, partner.id).distinct(),
            humanValueScore = 1.0
        )
    }

    private fun buildComposedJsOperator(
        opName: String,
        a: Constituent,
        b: Constituent,
        c: Constituent,
        deltaMask: Int,
        targetBits: Int
    ): String {
        val fnA = a.analysis.functions.firstOrNull()?.name
        val fnB = b.analysis.functions.firstOrNull()?.name
        val fnC = c.analysis.functions.firstOrNull()?.name

        val preamble = listOfNotNull(
            a.sourceCode.takeIf { fnA != null },
            b.sourceCode.takeIf { fnB != null && b.id != a.id },
            c.sourceCode.takeIf { fnC != null && c.id != a.id && c.id != b.id }
        ).joinToString("\n\n")

        return """
            $preamble

            // AXIOS Recursive Composition: ${a.name} : ${b.name} :: ${c.name} -> D
            function $opName(x, y) {
                var vx = Number(x || 0);
                var vy = Number(y || 0);
                var delta = $deltaMask;
                var projected = ((vx ^ delta) + vy);
                var xnorInvariant = (~(vx ^ $targetBits)) & 63;
                return {
                    composition: "$opName",
                    analogyDeltaMask: delta,
                    targetGateBits: $targetBits,
                    projectedResult: projected,
                    xnorInvariant: xnorInvariant
                };
            }
        """.trimIndent()
    }

    fun sanitizeJsIdentifier(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(36)
        return if (cleaned.isEmpty() || cleaned.first().isDigit()) "op_$cleaned" else cleaned
    }
}
