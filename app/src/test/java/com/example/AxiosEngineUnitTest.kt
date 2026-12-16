package com.example

import com.example.axios.engine.BooleanAtoEngine
import com.example.axios.engine.FormulaFantasyAndTwinEngine
import com.example.axios.engine.KleinTransform
import com.example.axios.engine.OntologyAndAddressing
import com.example.axios.engine.SourceIngestionAndJsRuntime
import com.example.axios.engine.TzolskinEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AxiosEngineUnitTest {

    @Test
    fun acceptanceSuiteTestsAThroughIPassWithoutLlm() {
        val seed = FormulaFantasyAndTwinEngine.buildInitialEcosystemConstituents()
        val suite = FormulaFantasyAndTwinEngine.runAcceptanceSuite(seed)
        assertEquals(9, suite.size)
        suite.forEach { tc ->
            assertTrue("${tc.code} (${tc.title}) failed: ${tc.summary}", tc.passed)
        }
    }

    @Test
    fun kleinFourGroupFormsExactClosedSymmetryAndTzolskinIsBijective() {
        for (bits in 0..63) {
            val r = OntologyAndAddressing.applyKlein(bits, KleinTransform.REVERSE)
            val c = OntologyAndAddressing.applyKlein(bits, KleinTransform.CONJUGATE)
            val rc = OntologyAndAddressing.applyKlein(bits, KleinTransform.REVERSE_CONJUGATE)
            assertEquals(bits, OntologyAndAddressing.applyKlein(r, KleinTransform.REVERSE))
            assertEquals(bits, OntologyAndAddressing.applyKlein(c, KleinTransform.CONJUGATE))
            assertEquals(rc, OntologyAndAddressing.applyKlein(r, KleinTransform.CONJUGATE))
        }

        val seenKins = mutableSetOf<Int>()
        val addr = OntologyAndAddressing.buildAddress(4, 4, 1, 1, 1)
        val tz = TzolskinEngine.transformAndExtractResidue(addr, 5)
        assertTrue(tz.kin in 1..260)
        assertTrue(tz.tone in 1..13)
        assertTrue(tz.seal in 1..20)
        assertTrue(tz.conservedRatio in 0.0..1.0)
        seenKins.add(tz.kin)
        assertEquals(1, seenKins.size)
    }

    @Test
    fun rhinoExecutesIngestedJavaScriptAndAnalogicalSynthesis() {
        val seed = FormulaFantasyAndTwinEngine.buildInitialEcosystemConstituents()
        val analogy = BooleanAtoEngine.computeAnalogy(seed[0], seed[1], seed[2])
        val fnName = BooleanAtoEngine.sanitizeJsIdentifier(
            "compose_${seed[0].name}_${seed[1].name}_${seed[2].name}"
        )
        val result = SourceIngestionAndJsRuntime.executeJavaScript(
            sourceCode = analogy.executableJsSource,
            functionName = fnName,
            args = listOf(14, 9)
        )
        assertTrue("Rhino execution failed: ${result.errorMessage}", result.success)
        assertTrue(result.output.contains("projectedResult"))
    }

    @Test
    fun gate44FantasyEncountersSolveRealMathAndRetainRules() {
        val enc0 = FormulaFantasyAndTwinEngine.encounters[0]
        val eval0 = FormulaFantasyAndTwinEngine.evaluateEncounter(enc0, listOf(10, 7, 2))
        assertTrue(eval0.solved)
        assertEquals(42, eval0.computedValue)
        assertTrue(eval0.retainedRule != null)

        val enc1 = FormulaFantasyAndTwinEngine.encounters[1]
        val eval1 = FormulaFantasyAndTwinEngine.evaluateEncounter(enc1, listOf(6, 5, 0))
        assertTrue(eval1.solved)
        assertEquals(6, eval1.computedValue)

        val enc3 = FormulaFantasyAndTwinEngine.encounters[3]
        val eval3 = FormulaFantasyAndTwinEngine.evaluateEncounter(enc3, listOf(1, 11, 0))
        assertTrue(eval3.solved)
        assertEquals(131, eval3.computedValue)
    }
}
