package com.example.axios.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.axios.data.AxiosDatabase
import com.example.axios.data.AxiosRepository
import com.example.axios.data.ProductionRuleEntity
import com.example.axios.engine.AcceptanceTestCase
import com.example.axios.engine.AtoAnalogyResult
import com.example.axios.engine.Constituent
import com.example.axios.engine.ExecutionResult
import com.example.axios.engine.FantasyEncounter
import com.example.axios.engine.FantasyEvaluation
import com.example.axios.engine.FormulaFantasyAndTwinEngine
import com.example.axios.engine.PeriodDigitalTwin
import com.example.axios.engine.RepositoryAuditItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AxiosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AxiosRepository = AxiosRepository(
        dao = AxiosDatabase.getInstance(application).axiosDao(),
        appContext = application
    )

    val constituents: StateFlow<List<Constituent>> = repository.constituents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productionRules: StateFlow<List<ProductionRuleEntity>> = repository.productionRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val digitalTwin: StateFlow<PeriodDigitalTwin?> = repository.digitalTwin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val auditItems: List<RepositoryAuditItem> = FormulaFantasyAndTwinEngine.initialAuditItems()
    val fantasyEncounters: List<FantasyEncounter> = FormulaFantasyAndTwinEngine.encounters

    private val _selectedConstituentId = MutableStateFlow<String?>(null)
    val selectedConstituentId: StateFlow<String?> = _selectedConstituentId.asStateFlow()

    private val _lastIngested = MutableStateFlow<Constituent?>(null)
    val lastIngested: StateFlow<Constituent?> = _lastIngested.asStateFlow()

    private val _lastExecution = MutableStateFlow<ExecutionResult?>(null)
    val lastExecution: StateFlow<ExecutionResult?> = _lastExecution.asStateFlow()

    private val _lastAnalogy = MutableStateFlow<AtoAnalogyResult?>(null)
    val lastAnalogy: StateFlow<AtoAnalogyResult?> = _lastAnalogy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _selectedEncounterIndex = MutableStateFlow(0)
    val selectedEncounterIndex: StateFlow<Int> = _selectedEncounterIndex.asStateFlow()

    private val _encounterControls = MutableStateFlow(
        FormulaFantasyAndTwinEngine.encounters.first().initialControls
    )
    val encounterControls: StateFlow<List<Int>> = _encounterControls.asStateFlow()

    private val _encounterEvaluation = MutableStateFlow(
        FormulaFantasyAndTwinEngine.evaluateEncounter(
            FormulaFantasyAndTwinEngine.encounters.first(),
            FormulaFantasyAndTwinEngine.encounters.first().initialControls
        )
    )
    val encounterEvaluation: StateFlow<FantasyEvaluation> = _encounterEvaluation.asStateFlow()

    private val _acceptanceTests = MutableStateFlow<List<AcceptanceTestCase>>(emptyList())
    val acceptanceTests: StateFlow<List<AcceptanceTestCase>> = _acceptanceTests.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun selectConstituent(id: String?) {
        if (_selectedConstituentId.value != id) {
            _selectedConstituentId.value = id
            _lastExecution.value = null
        }
    }

    fun ingestPastedSource(sourceName: String, sourceCode: String, intentHint: String) {
        if (sourceCode.isBlank()) {
            _statusBanner.value = "Provide source code, formula, or document text to ingest."
            return
        }
        val effectiveName = sourceName.ifBlank { "ingested_module.js" }
        viewModelScope.launch {
            _isBusy.value = true
            val created = repository.ingestSource(
                sourceName = effectiveName,
                sourceCode = sourceCode,
                origin = "Direct Input ($effectiveName)",
                intentHint = intentHint
            )
            _lastIngested.value = created
            _selectedConstituentId.value = created.id
            _statusBanner.value = "Addressed ${created.name} as ${created.address.canonicalCode}"
            _isBusy.value = false
        }
    }

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.importDocumentUri(uri)
                .onSuccess { created ->
                    _lastIngested.value = created
                    _selectedConstituentId.value = created.id
                    _statusBanner.value = "Ingested file ${created.name} -> ${created.address.canonicalCode}"
                }
                .onFailure { err ->
                    _statusBanner.value = "File ingestion failed: ${err.message}"
                }
            _isBusy.value = false
        }
    }

    fun fetchUrl(url: String) {
        if (url.isBlank()) {
            _statusBanner.value = "Enter a raw or public GitHub URL to fetch."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.fetchFromUrl(url)
                .onSuccess { created ->
                    _lastIngested.value = created
                    _selectedConstituentId.value = created.id
                    _statusBanner.value = "Fetched & addressed ${created.name} -> ${created.address.canonicalCode}"
                }
                .onFailure { err ->
                    _statusBanner.value = "Fetch failed: ${err.message}"
                }
            _isBusy.value = false
        }
    }

    fun executeConstituentFunction(constituent: Constituent, fnName: String?, argStrings: List<String>) {
        viewModelScope.launch {
            _isBusy.value = true
            val parsedArgs: List<Any?> = argStrings.map { raw ->
                raw.trim().let { s ->
                    s.toDoubleOrNull() ?: s
                }
            }
            val result = repository.executeConstituent(constituent, fnName, parsedArgs)
            _lastExecution.value = result
            _statusBanner.value = if (result.success) {
                "Executed ${fnName ?: constituent.name} in ${result.durationMs}ms · Tzolskin Kin ${constituent.tzolskin.kin}"
            } else {
                "Execution error: ${result.errorMessage}"
            }
            _isBusy.value = false
        }
    }

    fun synthesizeAnalogy(a: Constituent, b: Constituent, c: Constituent) {
        viewModelScope.launch {
            _isBusy.value = true
            val (analogy, created) = repository.synthesizeFromAnalogy(a, b, c)
            _lastAnalogy.value = analogy
            _selectedConstituentId.value = created.id
            _statusBanner.value = "Synthesized ${created.name} at ${created.address.canonicalCode}"
            _isBusy.value = false
        }
    }

    fun synthesizeMissingCapability(capability: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val created = repository.synthesizeMissingForConstituent(capability, constituents.value)
            if (created != null) {
                _lastIngested.value = created
                _selectedConstituentId.value = created.id
                _statusBanner.value = "Generated bridge ${created.name} (${created.address.canonicalCode})"
            } else {
                _statusBanner.value = "Need at least 1 constituent in pool to synthesize bridge."
            }
            _isBusy.value = false
        }
    }

    fun selectFantasyEncounter(index: Int) {
        val safeIdx = index.coerceIn(0, fantasyEncounters.lastIndex)
        _selectedEncounterIndex.value = safeIdx
        val enc = fantasyEncounters[safeIdx]
        _encounterControls.value = enc.initialControls
        _encounterEvaluation.value = FormulaFantasyAndTwinEngine.evaluateEncounter(enc, enc.initialControls)
    }

    fun updateFantasyControl(controlIndex: Int, newValue: Int) {
        val enc = fantasyEncounters[_selectedEncounterIndex.value]
        val clamped = newValue.coerceIn(enc.minControl, enc.maxControl)
        val updated = _encounterControls.value.toMutableList().apply {
            if (controlIndex in indices) set(controlIndex, clamped)
        }
        _encounterControls.value = updated
        _encounterEvaluation.value = FormulaFantasyAndTwinEngine.evaluateEncounter(enc, updated)
    }

    fun retainSolvedFantasyDiscovery() {
        val eval = _encounterEvaluation.value
        val enc = fantasyEncounters[_selectedEncounterIndex.value]
        val rule = eval.retainedRule ?: return
        viewModelScope.launch {
            repository.retainFantasyDiscovery(
                ruleText = rule,
                domainTitle = enc.domain.title,
                rewardScore = eval.rewardAlignmentScore
            )
            _statusBanner.value = "Retained Gate 4.4 discovery: $rule"
        }
    }

    fun updateTwinProfile(humanName: String, birthSeed: String, objectivesCsv: String) {
        viewModelScope.launch {
            repository.saveTwinProfile(humanName, birthSeed, objectivesCsv)
            _statusBanner.value = "Updated PERIOD Digital Twin blueprint for $humanName"
        }
    }

    fun runAllAcceptanceTests() {
        viewModelScope.launch {
            _isBusy.value = true
            val snapshot = constituents.value
            val results = withContext(Dispatchers.Default) {
                FormulaFantasyAndTwinEngine.runAcceptanceSuite(snapshot)
            }
            _acceptanceTests.value = results
            val passedCount = results.count { it.passed }
            _statusBanner.value = "Acceptance Suite: $passedCount / ${results.size} passed (LLM-Free)"
            _isBusy.value = false
        }
    }

    fun deleteConstituent(id: String) {
        viewModelScope.launch {
            repository.deleteConstituent(id)
            if (_selectedConstituentId.value == id) {
                _selectedConstituentId.value = null
            }
        }
    }
}
