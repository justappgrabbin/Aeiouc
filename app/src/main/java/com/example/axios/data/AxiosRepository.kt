package com.example.axios.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.axios.engine.AtoAnalogyResult
import com.example.axios.engine.BooleanAtoEngine
import com.example.axios.engine.Constituent
import com.example.axios.engine.ExecutionResult
import com.example.axios.engine.FormulaFantasyAndTwinEngine
import com.example.axios.engine.OntologyAndAddressing
import com.example.axios.engine.PeriodDigitalTwin
import com.example.axios.engine.SourceIngestionAndJsRuntime
import com.example.axios.engine.TzolskinEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class AxiosRepository(
    private val dao: AxiosDao,
    private val appContext: Context
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val constituents: Flow<List<Constituent>> = dao.observeConstituents().map { list ->
        list.map { it.toDomain() }
    }

    val productionRules: Flow<List<ProductionRuleEntity>> = dao.observeProductionRules()

    val digitalTwin: Flow<PeriodDigitalTwin> = combine(
        dao.observeTwinProfile(),
        constituents,
        productionRules
    ) { profile, list, rules ->
        val p = profile ?: TwinProfileEntity(
            humanName = "Explorer",
            birthSeed = "1996-04-04",
            objectivesCsv = "Discover individual purpose|Compose reusable XNOR tools|Cultivate YOU-N-I-VERSE"
        )
        FormulaFantasyAndTwinEngine.buildPeriodTwin(
            humanName = p.humanName,
            birthSeed = p.birthSeed,
            objectives = p.objectivesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() },
            constituents = list,
            retainedRules = rules.map { it.ruleText }
        )
    }

    suspend fun ensureSeeded() {
        if (dao.countConstituents() == 0) {
            val seeded = FormulaFantasyAndTwinEngine.buildInitialEcosystemConstituents()
            dao.upsertAllConstituents(seeded.map { it.toEntity() })
            dao.saveTwinProfile(
                TwinProfileEntity(
                    humanName = "Explorer",
                    birthSeed = "1996-04-04",
                    objectivesCsv = "Discover individual purpose|Compose reusable XNOR tools|Cultivate YOU-N-I-VERSE"
                )
            )
        }
    }

    suspend fun ingestSource(
        sourceName: String,
        sourceCode: String,
        origin: String,
        intentHint: String = ""
    ): Constituent {
        val analysis = SourceIngestionAndJsRuntime.analyzeSource(sourceName, sourceCode, intentHint)
        val address = OntologyAndAddressing.deriveAddress(analysis, sourceCode)
        val examination = OntologyAndAddressing.examineAddress(address, analysis)
        val tzolskin = TzolskinEngine.transformAndExtractResidue(
            address = address,
            interactionDelta = analysis.functions.size + analysis.dependencies.size
        )

        val constituent = Constituent(
            id = "const_${System.currentTimeMillis()}_${sourceName.hashCode()}",
            name = sourceName.substringBeforeLast('.').ifBlank { sourceName },
            sourceOrigin = origin,
            provenanceNote = "Ingested from $origin (${sourceCode.lines().size} lines)",
            sourceCode = sourceCode,
            language = analysis.detectedLanguage,
            analysis = analysis,
            address = address,
            examination = examination,
            tzolskin = tzolskin,
            isSynthesized = false,
            humanValueScore = 1.0
        )
        dao.upsertConstituent(constituent.toEntity())
        return constituent
    }

    suspend fun importDocumentUri(uri: Uri): Result<Constituent> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = appContext.contentResolver
            var displayName = "imported_source.js"
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    displayName = cursor.getString(idx) ?: displayName
                }
            }
            val content = resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Unable to open file stream")
            ingestSource(
                sourceName = displayName,
                sourceCode = content,
                origin = "Device Document ($displayName)"
            )
        }
    }

    suspend fun fetchFromUrl(rawUrl: String): Result<Constituent> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUrl = normalizeGitHubUrl(rawUrl.trim())
            val req = Request.Builder().url(normalizedUrl).build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("HTTP ${resp.code}: unable to access $normalizedUrl (may be private or require auth)")
                }
                val body = resp.body?.string() ?: error("Empty response body")
                val fileName = normalizedUrl.substringAfterLast('/').ifBlank { "remote_source.js" }
                ingestSource(
                    sourceName = fileName,
                    sourceCode = body,
                    origin = normalizedUrl
                )
            }
        }
    }

    suspend fun executeConstituent(
        constituent: Constituent,
        functionName: String?,
        args: List<Any?>
    ): ExecutionResult = withContext(Dispatchers.Default) {
        val result = when {
            constituent.language == "JavaScript" || constituent.language == "HTML/JS" -> {
                SourceIngestionAndJsRuntime.executeJavaScript(constituent.sourceCode, functionName, args)
            }
            constituent.language == "Python" && constituent.analysis.functions.isNotEmpty() -> {
                SourceIngestionAndJsRuntime.executePythonSubset(constituent.sourceCode, functionName, args)
            }
            constituent.analysis.detectedFormulas.isNotEmpty() -> {
                val formula = constituent.analysis.detectedFormulas.first()
                val varNames = SourceIngestionAndJsRuntime.extractFormulaVariables(formula)
                val varMap = mutableMapOf<String, Double>()
                varNames.forEachIndexed { idx, vName ->
                    varMap[vName] = args.getOrNull(idx)?.toString()?.toDoubleOrNull() ?: 1.0
                }
                if (varMap.isEmpty()) {
                    varMap["x"] = args.firstOrNull()?.toString()?.toDoubleOrNull() ?: 1.0
                    varMap["y"] = args.getOrNull(1)?.toString()?.toDoubleOrNull() ?: 1.0
                }
                val evaluated = SourceIngestionAndJsRuntime.evaluateFormula(formula, varMap)
                val bindings = varMap.entries.joinToString(", ") { "${it.key}=${it.value}" }
                ExecutionResult(
                    success = true,
                    output = "$formula [$bindings] => $evaluated",
                    logs = listOf("Evaluated formula via deterministic math parser"),
                    durationMs = 1L
                )
            }
            constituent.analysis.functions.isNotEmpty() -> {
                SourceIngestionAndJsRuntime.executeJavaScript(constituent.sourceCode, functionName, args)
            }
            else -> {
                ExecutionResult(
                    success = true,
                    output = "Examined ${constituent.address.canonicalCode}: ${constituent.examination.form}",
                    logs = listOf("Declarative constituent inspection"),
                    durationMs = 1L
                )
            }
        }

        if (result.success) {
            val newTzolskin = TzolskinEngine.transformAndExtractResidue(
                address = constituent.address,
                interactionDelta = constituent.verifiedExecutions + 1
            )
            val updated = constituent.copy(
                tzolskin = newTzolskin,
                verifiedExecutions = constituent.verifiedExecutions + 1,
                lastOutput = result.output,
                humanValueScore = constituent.humanValueScore + newTzolskin.conservedRatio
            )
            dao.upsertConstituent(updated.toEntity())
        }
        result
    }

    suspend fun synthesizeFromAnalogy(
        a: Constituent,
        b: Constituent,
        c: Constituent
    ): Pair<AtoAnalogyResult, Constituent> {
        val analogy = BooleanAtoEngine.computeAnalogy(a, b, c)
        val analysis = SourceIngestionAndJsRuntime.analyzeSource(
            sourceName = "${BooleanAtoEngine.sanitizeJsIdentifier(analogy.synthesizedDName)}.mjs",
            sourceCode = analogy.executableJsSource,
            intentHint = "ATO Analogy: ${a.name} : ${b.name} :: ${c.name} : D"
        )
        val exam = OntologyAndAddressing.examineAddress(analogy.synthesizedAddress, analysis)
        val tzolskin = TzolskinEngine.transformAndExtractResidue(
            analogy.synthesizedAddress,
            analogy.deltaMask
        )
        val synthesized = Constituent(
            id = "ato_${System.currentTimeMillis()}",
            name = analogy.synthesizedDName,
            sourceOrigin = "ATO Analogy (${a.address.canonicalCode} -> ${b.address.canonicalCode})",
            provenanceNote = analogy.productionRule,
            sourceCode = analogy.executableJsSource,
            language = "JavaScript",
            analysis = analysis,
            address = analogy.synthesizedAddress,
            examination = exam,
            tzolskin = tzolskin,
            isSynthesized = true,
            parentIds = listOf(a.id, b.id, c.id).distinct(),
            humanValueScore = 1.5
        )
        dao.upsertConstituent(synthesized.toEntity())
        dao.insertRule(
            ProductionRuleEntity(
                ruleText = analogy.productionRule,
                sourceDomain = "Boolean ATO Analogy",
                valueReward = analogy.equivalenceScore
            )
        )
        return analogy to synthesized
    }

    suspend fun synthesizeMissingForConstituent(
        missingCapability: String,
        pool: List<Constituent>
    ): Constituent? {
        val synth = BooleanAtoEngine.synthesizeMissingCapability(missingCapability, pool) ?: return null
        dao.upsertConstituent(synth.toEntity())
        dao.insertRule(
            ProductionRuleEntity(
                ruleText = "BRIDGE_${missingCapability} -> ${synth.address.canonicalCode}",
                sourceDomain = "Missing Capability Synthesis",
                valueReward = 1.0
            )
        )
        return synth
    }

    suspend fun retainFantasyDiscovery(ruleText: String, domainTitle: String, rewardScore: Double) {
        dao.insertRule(
            ProductionRuleEntity(
                ruleText = ruleText,
                sourceDomain = domainTitle,
                valueReward = rewardScore
            )
        )
    }

    suspend fun saveTwinProfile(humanName: String, birthSeed: String, objectives: String) {
        dao.saveTwinProfile(
            TwinProfileEntity(
                id = 1,
                humanName = humanName.ifBlank { "Explorer" },
                birthSeed = birthSeed.ifBlank { "1996-04-04" },
                objectivesCsv = objectives.ifBlank { "Discover individual purpose" }
            )
        )
    }

    suspend fun deleteConstituent(id: String) {
        dao.deleteConstituent(id)
    }

    private fun normalizeGitHubUrl(url: String): String {
        if (url.contains("github.com/") && url.contains("/blob/")) {
            return url
                .replace("https://github.com/", "https://raw.githubusercontent.com/")
                .replace("/blob/", "/")
        }
        return url
    }

    private fun ConstituentEntity.toDomain(): Constituent {
        val analysis = SourceIngestionAndJsRuntime.analyzeSource(
            sourceName = name,
            sourceCode = sourceCode,
            intentHint = intentSummary,
            languageHint = language
        )
        val address = OntologyAndAddressing.buildAddress(gate, line, color, tone, base)
        val exam = OntologyAndAddressing.examineAddress(address, analysis)
        val tzolskin = TzolskinEngine.transformAndExtractResidue(
            address = address,
            interactionDelta = verifiedExecutions + analysis.functions.size
        )
        return Constituent(
            id = id,
            name = name,
            sourceOrigin = sourceOrigin,
            provenanceNote = provenanceNote,
            sourceCode = sourceCode,
            language = language,
            analysis = analysis,
            address = address,
            examination = exam,
            tzolskin = tzolskin,
            isSynthesized = isSynthesized,
            parentIds = parentIdsCsv.split(",").filter { it.isNotBlank() },
            verifiedExecutions = verifiedExecutions,
            lastOutput = lastOutput,
            humanValueScore = humanValueScore,
            createdAtEpochMs = createdAtEpochMs
        )
    }

    private fun Constituent.toEntity(): ConstituentEntity = ConstituentEntity(
        id = id,
        name = name,
        sourceOrigin = sourceOrigin,
        provenanceNote = provenanceNote,
        sourceCode = sourceCode,
        language = language,
        intentSummary = analysis.intentSummary,
        gate = address.gate,
        line = address.line,
        color = address.color,
        tone = address.tone,
        base = address.base,
        isSynthesized = isSynthesized,
        parentIdsCsv = parentIds.joinToString(","),
        verifiedExecutions = verifiedExecutions,
        lastOutput = lastOutput,
        humanValueScore = humanValueScore,
        createdAtEpochMs = createdAtEpochMs
    )
}
