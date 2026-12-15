package com.example.wingprint.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wingprint.audio.WingprintAudioEngine
import com.example.wingprint.data.BriefingPreferences
import com.example.wingprint.model.AppTab
import com.example.wingprint.model.DetectionEvent
import com.example.wingprint.model.SpeciesFilter
import com.example.wingprint.model.WingprintUiState
import com.example.wingprint.sim.WingprintSimulator
import com.example.wingprint.sim.WingprintSites
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WingprintViewModel(application: Application) : AndroidViewModel(application) {

    private val briefingPrefs = BriefingPreferences(application.applicationContext)
    private val simulator = WingprintSimulator()
    private val audioEngine = WingprintAudioEngine(viewModelScope)

    private val maxHistoryColumns = 84
    private val maxDetections = 36

    private val _uiState = MutableStateFlow(
        WingprintUiState(
            groves = WingprintSites.all,
            selectedGroveId = "vineyard",
            selectedNodeId = "N2",
            isolatedSpeciesId = "swd"
        )
    )
    val uiState: StateFlow<WingprintUiState> = _uiState.asStateFlow()

    init {
        val initialGrove = WingprintSites.byId["vineyard"] ?: WingprintSites.all.first()
        simulator.resetForGrove(initialGrove)

        viewModelScope.launch {
            val seen = briefingPrefs.hasSeenBriefing.first()
            _uiState.update { it.copy(showBriefing = !seen, briefingLoaded = true) }
        }

        viewModelScope.launch {
            while (isActive) {
                tickSimulation()
                delay(50L) // ~20 fps smooth waterfall spectrogram
            }
        }
    }

    private fun tickSimulation() {
        val state = _uiState.value
        val grove = WingprintSites.byId[state.selectedGroveId] ?: return
        val node = grove.nodes.firstOrNull { it.id == state.selectedNodeId } ?: grove.nodes.first()

        val result = simulator.step(
            grove = grove,
            selectedNode = node,
            isolatedSpeciesId = state.isolatedSpeciesId,
            edgeAiEnabled = state.edgeAiEnabled,
            tempOverrideOffsetC = state.tempOverrideOffsetC,
            windEnabled = state.windEnabled,
            irrigationEnabled = state.irrigationEnabled
        )

        val nodeTempC = grove.ambientTempC + node.tempOffsetC + state.tempOverrideOffsetC
        val windGain = if (state.windEnabled) (grove.windLevel * node.windExposure).toFloat() else 0f
        val irrigGain = if (state.irrigationEnabled && node.irrigationActive) grove.irrigationLevel.toFloat() else 0f

        audioEngine.updateSnapshot(
            WingprintAudioEngine.buildSnapshot(
                speciesIdsAndAmplitudes = result.activeInsectsAtSelectedNode.map { it.speciesId to it.amplitude },
                nodeTempC = nodeTempC,
                windGain = windGain,
                irrigationGain = irrigGain,
                isolatedSpeciesId = state.isolatedSpeciesId,
                edgeAiEnabled = state.edgeAiEnabled
            )
        )

        _uiState.update { current ->
            val updatedHistory = (current.spectrogramHistory + result.frame).takeLast(maxHistoryColumns)
            val updatedDetections = if (result.newDetections.isNotEmpty()) {
                (result.newDetections + current.detections).take(maxDetections)
            } else {
                current.detections
            }
            current.copy(
                spectrogramHistory = updatedHistory,
                latestFrame = result.frame,
                detections = updatedDetections,
                nodePulses = result.nodePulses
            )
        }
    }

    fun dismissBriefing() {
        _uiState.update { it.copy(showBriefing = false) }
        viewModelScope.launch {
            briefingPrefs.setBriefingSeen(true)
        }
    }

    fun reopenBriefing() {
        _uiState.update { it.copy(showBriefing = true) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectGrove(groveId: String) {
        val grove = WingprintSites.byId[groveId] ?: return
        simulator.resetForGrove(grove)
        val defaultNode = grove.nodes.getOrNull(1)?.id ?: grove.nodes.first().id
        val topPest = grove.speciesPressure.entries
            .filter { it.key != "honeybee" && it.key != "bumblebee" }
            .maxByOrNull { it.value }
            ?.key

        _uiState.update {
            it.copy(
                selectedGroveId = grove.id,
                selectedNodeId = defaultNode,
                isolatedSpeciesId = topPest,
                spectrogramHistory = emptyList(),
                detections = emptyList(),
                selectedDetection = null
            )
        }
    }

    fun selectNode(nodeId: String) {
        val grove = WingprintSites.byId[_uiState.value.selectedGroveId] ?: return
        if (grove.nodes.none { it.id == nodeId }) return
        _uiState.update { it.copy(selectedNodeId = nodeId) }
    }

    fun toggleIsolateSpecies(speciesId: String) {
        _uiState.update { state ->
            val next = if (state.isolatedSpeciesId == speciesId) null else speciesId
            state.copy(isolatedSpeciesId = next)
        }
    }

    fun isolateAndMonitor(speciesId: String) {
        _uiState.update {
            it.copy(
                isolatedSpeciesId = speciesId,
                edgeAiEnabled = true,
                currentTab = AppTab.MONITOR
            )
        }
    }

    fun clearIsolation() {
        _uiState.update { it.copy(isolatedSpeciesId = null) }
    }

    fun toggleEdgeAi() {
        _uiState.update { it.copy(edgeAiEnabled = !it.edgeAiEnabled) }
    }

    fun toggleAudio() {
        val next = !_uiState.value.audioEnabled
        audioEngine.setPlaying(next)
        _uiState.update { it.copy(audioEnabled = next) }
    }

    fun setAudioPlayingFromLifecycle(active: Boolean) {
        if (!active && _uiState.value.audioEnabled) {
            audioEngine.setPlaying(false)
        } else if (active && _uiState.value.audioEnabled) {
            audioEngine.setPlaying(true)
        }
    }

    fun updateTempOffset(offsetC: Double) {
        _uiState.update { it.copy(tempOverrideOffsetC = offsetC) }
    }

    fun toggleWind() {
        _uiState.update { it.copy(windEnabled = !it.windEnabled) }
    }

    fun toggleIrrigation() {
        _uiState.update { it.copy(irrigationEnabled = !it.irrigationEnabled) }
    }

    fun openDetectionDetail(event: DetectionEvent) {
        _uiState.update { it.copy(selectedDetection = event) }
    }

    fun closeDetectionDetail() {
        _uiState.update { it.copy(selectedDetection = null) }
    }

    fun updateSpeciesSearch(query: String) {
        _uiState.update { it.copy(speciesSearchQuery = query) }
    }

    fun selectSpeciesFilter(filter: SpeciesFilter) {
        _uiState.update { it.copy(speciesFilter = filter) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
