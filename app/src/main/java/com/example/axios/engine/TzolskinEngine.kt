package com.example.axios.engine

/**
 * Computational Tzolskin Operator (13 Tones × 20 Seals = 260-state CRT Phase Space).
 * Models post-interaction transformation and invariant structural residue:
 * given an ontological address and an interaction delta, computes both the transformed
 * phase (Kin = 1..260) and the invariant residue bits that survive interaction.
 */
object TzolskinEngine {

    private val toneNames = listOf(
        "Magnetic (Unify)", "Lunar (Polarize)", "Electric (Activate)",
        "Self-Existing (Define)", "Overtone (Empower)", "Rhythmic (Organize)",
        "Resonant (Channel)", "Galactic (Harmonize)", "Solar (Pulse)",
        "Planetary (Manifest)", "Spectral (Liberate)", "Crystal (Dedicate)",
        "Cosmic (Endure)"
    )

    private val sealNames = listOf(
        "Dragon (Nurture)", "Wind (Spirit)", "Night (Dream)", "Seed (Target)",
        "Serpent (Survive)", "Worldbridger (Equalize)", "Hand (Know)", "Star (Beautify)",
        "Moon (Purify)", "Dog (Love)", "Monkey (Play)", "Human (Influence)",
        "Skywalker (Explore)", "Wizard (Enchant)", "Eagle (Create)", "Warrior (Question)",
        "Earth (Navigate)", "Mirror (Reflect)", "Storm (Catalyze)", "Sun (Enlighten)"
    )

    fun transformAndExtractResidue(
        address: OntologicalAddress,
        interactionDelta: Int
    ): TzolskinResult {
        val bits6 = address.gateInfo.bitValue
        val delta6 = interactionDelta and 0b111111
        val popDelta = Integer.bitCount(delta6)

        // 13-Tone structural impulse & 20-Seal morphological state
        val tone = ((address.tone + address.line + popDelta - 1) % 13) + 1
        val seal = ((bits6 + address.color + delta6) % 20) + 1

        // Solve Kin (1..260) via Chinese Remainder Theorem for mod 13 & mod 20
        val kin = crtKin(tone, seal)

        // Invariant residue: bits conserved under XNOR between base state and interaction transform
        val transformedBits = bits6 xor delta6
        val residueBits = (bits6 and transformedBits) or (bits6 xor (bits6 and delta6))
        val xnorFixedPoint = ((bits6 xor transformedBits) xor 0b111111) and 0b111111
        val conservedRatio = Integer.bitCount(xnorFixedPoint) / 6.0

        val toneLabel = toneNames[tone - 1]
        val sealLabel = sealNames[seal - 1]

        val summary = "Kin $kin · Tone $tone $toneLabel · Seal $seal $sealLabel · " +
            "Conserved Residue ${xnorFixedPoint.toString(2).padStart(6, '0')} (${(conservedRatio * 100).toInt()}% invariant)"

        return TzolskinResult(
            tone = tone,
            toneName = toneLabel,
            seal = seal,
            sealName = sealLabel,
            kin = kin,
            interactionDelta = delta6,
            residueBits = xnorFixedPoint,
            residueBinary = xnorFixedPoint.toString(2).padStart(6, '0'),
            conservedRatio = conservedRatio,
            transformationSummary = summary
        )
    }

    private fun crtKin(tone1To13: Int, seal1To20: Int): Int {
        val t = (tone1To13 - 1) % 13
        val s = (seal1To20 - 1) % 20
        for (k in 0 until 260) {
            if (k % 13 == t && k % 20 == s) {
                return k + 1
            }
        }
        return 1
    }
}
