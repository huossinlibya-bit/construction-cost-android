package com.construction.costcalculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.construction.costcalculator.data.LibyaMarketPriceService
import com.construction.costcalculator.data.ProjectRepository
import com.construction.costcalculator.engine.BlueprintParser
import com.construction.costcalculator.engine.ConstructionCalculator
import com.construction.costcalculator.model.BuildingBlueprint
import com.construction.costcalculator.model.CalculationResult
import com.construction.costcalculator.model.CurrencyOption
import com.construction.costcalculator.model.FinishingRates
import com.construction.costcalculator.model.LibyaRegion
import com.construction.costcalculator.model.MaterialPrices
import com.construction.costcalculator.model.ParsedCodeResult
import com.construction.costcalculator.model.ProjectInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.sqrt

enum class AppTab(val title: String) {
    INPUT("المشروع"),
    BLUEPRINT("كود المبنى"),
    RESULTS("التكلفة"),
    PRICES("الأسعار"),
    TOOLS("حاسبات")
}

data class MainUiState(
    val activeTab: AppTab = AppTab.INPUT,
    val input: ProjectInput = ProjectInput(),
    val result: CalculationResult = ConstructionCalculator.calculate(ProjectInput()),
    val savedProjects: List<ProjectInput> = emptyList(),
    val isSyncingPrices: Boolean = false,
    val marketPriceLastUpdated: String = "2026-12-29",
    val marketPriceIsLive: Boolean = false,
    val codeInputText: String = "",
    val activeBlueprint: BuildingBlueprint = BuildingBlueprint(),
    val activeHtmlDocument: String? = null,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProjectRepository(application.applicationContext)
    private val marketService = LibyaMarketPriceService(application.applicationContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            savedProjects = repository.loadProjects()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.input.autoSyncLibyaPrices && _uiState.value.input.currency == CurrencyOption.LYD) {
            syncLibyaPricesNow(showSuccessBanner = false)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateCodeText(text: String) {
        _uiState.update { it.copy(codeInputText = text) }
    }

    fun applyBuildingCode(rawCode: String) {
        when (val parsed = BlueprintParser.parse(rawCode)) {
            is ParsedCodeResult.Blueprint -> {
                val bp = parsed.blueprint
                _uiState.update { state ->
                    val newInput = state.input.copy(
                        projectName = bp.projectName,
                        landAreaSqm = bp.landAreaSqm,
                        buildingFootprintSqm = bp.footprintSqm,
                        floorsCount = bp.floorsCount,
                        hasBasement = bp.hasBasement,
                        floorHeightMeters = bp.floorHeightMeters,
                        foundationType = bp.foundationType,
                        slabType = bp.slabType,
                        finishingLevel = bp.finishingLevel
                    )
                    state.copy(
                        input = newInput,
                        result = ConstructionCalculator.calculate(newInput),
                        activeBlueprint = bp,
                        activeHtmlDocument = null,
                        statusMessage = "تم تطبيق كود \"${bp.projectName}\" وحساب التكلفة ورسم المناظير الثلاثة"
                    )
                }
            }
            is ParsedCodeResult.HtmlDocument -> {
                _uiState.update {
                    it.copy(
                        activeHtmlDocument = parsed.html,
                        statusMessage = "تم تشغيل كود المخطط HTML بنجاح"
                    )
                }
            }
            is ParsedCodeResult.Error -> {
                showStatus(parsed.message)
            }
        }
    }

    fun updateInput(transform: (ProjectInput) -> ProjectInput) {
        _uiState.update { state ->
            val newInput = transform(state.input)
            val side = sqrt(newInput.buildingFootprintSqm.coerceAtLeast(16.0))
            val syncedBlueprint = state.activeBlueprint.copy(
                projectName = newInput.projectName,
                landAreaSqm = newInput.landAreaSqm,
                widthMeters = side,
                lengthMeters = side,
                floorsCount = newInput.floorsCount,
                hasBasement = newInput.hasBasement,
                floorHeightMeters = newInput.floorHeightMeters,
                foundationType = newInput.foundationType,
                slabType = newInput.slabType,
                finishingLevel = newInput.finishingLevel
            )
            state.copy(
                input = newInput,
                result = ConstructionCalculator.calculate(newInput),
                activeBlueprint = syncedBlueprint
            )
        }
    }

    fun changeLibyaRegion(region: LibyaRegion) {
        updateInput { current ->
            current.copy(
                currency = CurrencyOption.LYD,
                libyaRegion = region,
                prices = MaterialPrices.defaultForLibyaRegion(region),
                finishingRates = FinishingRates.defaultForLibyaRegion(region)
            )
        }
        if (_uiState.value.input.autoSyncLibyaPrices) {
            syncLibyaPricesNow(showSuccessBanner = true)
        }
    }

    fun toggleAutoSyncLibyaPrices(enabled: Boolean) {
        updateInput { it.copy(autoSyncLibyaPrices = enabled) }
        if (enabled && _uiState.value.input.currency == CurrencyOption.LYD) {
            syncLibyaPricesNow(showSuccessBanner = true)
        }
    }

    fun syncLibyaPricesNow(showSuccessBanner: Boolean = true) {
        val region = _uiState.value.input.libyaRegion
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingPrices = true) }
            val sync = marketService.fetchLatestForRegion(region)
            _uiState.update { state ->
                val updatedInput = state.input.copy(
                    currency = CurrencyOption.LYD,
                    prices = sync.prices,
                    finishingRates = sync.finishingRates
                )
                state.copy(
                    input = updatedInput,
                    result = ConstructionCalculator.calculate(updatedInput),
                    isSyncingPrices = false,
                    marketPriceLastUpdated = sync.lastUpdated,
                    marketPriceIsLive = sync.isLive,
                    statusMessage = if (showSuccessBanner) {
                        if (sync.isLive) "تم تحديث أسعار السوق الليبي (${region.arabicName}) تلقائياً"
                        else "تم تحميل أسعار السوق الليبي المحفوظة (${region.arabicName})"
                    } else state.statusMessage
                )
            }
        }
    }

    fun changeCurrency(currency: CurrencyOption, resetPricesToDefault: Boolean) {
        updateInput { current ->
            if (resetPricesToDefault) {
                current.copy(
                    currency = currency,
                    prices = MaterialPrices.defaultFor(currency),
                    finishingRates = FinishingRates.defaultFor(currency)
                )
            } else {
                current.copy(currency = currency)
            }
        }
        if (currency == CurrencyOption.LYD && _uiState.value.input.autoSyncLibyaPrices) {
            syncLibyaPricesNow(showSuccessBanner = false)
        }
    }

    fun resetPricesToDefaults() {
        val cur = _uiState.value.input.currency
        if (cur == CurrencyOption.LYD) {
            syncLibyaPricesNow(showSuccessBanner = true)
        } else {
            updateInput { current ->
                current.copy(
                    prices = MaterialPrices.defaultFor(current.currency),
                    finishingRates = FinishingRates.defaultFor(current.currency)
                )
            }
            showStatus("تمت استعادة الأسعار الافتراضية لعملة ${cur.arabicName}")
        }
    }

    fun saveCurrentProject() {
        val updatedList = repository.saveProject(_uiState.value.input)
        _uiState.update {
            it.copy(
                savedProjects = updatedList,
                statusMessage = "تم حفظ المشروع \"${it.input.projectName}\" بنجاح"
            )
        }
    }

    fun loadProject(project: ProjectInput) {
        val side = sqrt(project.buildingFootprintSqm.coerceAtLeast(16.0))
        _uiState.update {
            it.copy(
                input = project,
                result = ConstructionCalculator.calculate(project),
                activeBlueprint = it.activeBlueprint.copy(
                    projectName = project.projectName,
                    landAreaSqm = project.landAreaSqm,
                    widthMeters = side,
                    lengthMeters = side,
                    floorsCount = project.floorsCount,
                    hasBasement = project.hasBasement,
                    floorHeightMeters = project.floorHeightMeters
                ),
                activeTab = AppTab.RESULTS,
                statusMessage = "تم تحميل مشروع \"${project.projectName}\""
            )
        }
    }

    fun deleteProject(projectId: String) {
        val updatedList = repository.deleteProject(projectId)
        _uiState.update {
            it.copy(
                savedProjects = updatedList,
                statusMessage = "تم حذف المشروع"
            )
        }
    }

    fun createNewProject() {
        val current = _uiState.value.input
        val fresh = ProjectInput(
            id = UUID.randomUUID().toString(),
            projectName = "مشروع جديد",
            currency = current.currency,
            libyaRegion = current.libyaRegion,
            autoSyncLibyaPrices = current.autoSyncLibyaPrices,
            prices = current.prices,
            finishingRates = current.finishingRates
        )
        _uiState.update {
            it.copy(
                input = fresh,
                result = ConstructionCalculator.calculate(fresh),
                activeBlueprint = BuildingBlueprint(),
                activeHtmlDocument = null,
                activeTab = AppTab.INPUT,
                statusMessage = "تم إنشاء مشروع جديد"
            )
        }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun showStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }
}
