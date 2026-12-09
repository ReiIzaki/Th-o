package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.OutfitEngine
import com.example.model.BodyType
import com.example.model.GarmentItem
import com.example.model.GarmentSlot
import com.example.model.OutfitLook
import com.example.model.StyleCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StylistUiState(
    val budgetVnd: Long = 1_800_000L,
    val selectedCategory: StyleCategory = StyleCategory.ALL,
    val bodyFilter: BodyType? = null,
    val mannequinBodyType: BodyType = BodyType.FEMALE,
    val recommendedLooks: List<OutfitLook> = emptyList(),
    val selectedLookIndex: Int = 0,
    val activeGarmentDetail: GarmentItem? = null,
    val highlightedSlot: GarmentSlot? = null,
    val autoRotate3D: Boolean = true,
    val zoom3D: Float = 1.0f,
    val snapToken: Int = 0,
    val targetYawDeg: Float = 20f,
    val isBackView: Boolean = false,
    val showBudgetDialog: Boolean = false
) {
    val currentLook: OutfitLook?
        get() = recommendedLooks.getOrNull(selectedLookIndex) ?: recommendedLooks.firstOrNull()
}

class StylistViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StylistUiState())
    val uiState: StateFlow<StylistUiState> = _uiState.asStateFlow()

    init {
        recomputeRecommendations(keepSelection = false)
    }

    fun updateBudget(newBudgetVnd: Long) {
        val sanitized = newBudgetVnd.coerceIn(100_000L, 100_000_000L)
        _uiState.update { it.copy(budgetVnd = sanitized, showBudgetDialog = false) }
        recomputeRecommendations(keepSelection = false)
    }

    fun openBudgetDialog() {
        _uiState.update { it.copy(showBudgetDialog = true) }
    }

    fun dismissBudgetDialog() {
        _uiState.update { it.copy(showBudgetDialog = false) }
    }

    fun selectStyleCategory(category: StyleCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        recomputeRecommendations(keepSelection = false)
    }

    fun selectBodyFilter(bodyFilter: BodyType?) {
        _uiState.update { state ->
            state.copy(
                bodyFilter = bodyFilter,
                mannequinBodyType = bodyFilter ?: state.mannequinBodyType
            )
        }
        recomputeRecommendations(keepSelection = false)
    }

    fun toggleMannequinBodyType() {
        _uiState.update { state ->
            val next = if (state.mannequinBodyType == BodyType.FEMALE) BodyType.MALE else BodyType.FEMALE
            state.copy(mannequinBodyType = next)
        }
    }

    fun selectOutfitLook(index: Int) {
        _uiState.update { state ->
            val look = state.recommendedLooks.getOrNull(index) ?: return@update state
            state.copy(
                selectedLookIndex = index,
                mannequinBodyType = state.bodyFilter ?: look.recommendedBodyType,
                activeGarmentDetail = null,
                highlightedSlot = null
            )
        }
    }

    fun openGarmentDetail(item: GarmentItem) {
        _uiState.update {
            it.copy(
                activeGarmentDetail = item,
                highlightedSlot = item.slot
            )
        }
    }

    fun closeGarmentDetail() {
        _uiState.update {
            it.copy(
                activeGarmentDetail = null,
                highlightedSlot = null
            )
        }
    }

    fun swapGarment(newItem: GarmentItem) {
        _uiState.update { state ->
            val currentLook = state.currentLook ?: return@update state
            val updatedItems = currentLook.items.toMutableMap().apply {
                put(newItem.slot, newItem)
            }
            val updatedLook = currentLook.copy(items = updatedItems)
            val updatedList = state.recommendedLooks.toMutableList().apply {
                if (state.selectedLookIndex in indices) {
                    set(state.selectedLookIndex, updatedLook)
                }
            }
            state.copy(
                recommendedLooks = updatedList,
                activeGarmentDetail = newItem,
                highlightedSlot = newItem.slot
            )
        }
    }

    fun removeOptionalSlot(slot: GarmentSlot) {
        if (slot != GarmentSlot.OUTERWEAR && slot != GarmentSlot.ACCESSORY) return
        _uiState.update { state ->
            val currentLook = state.currentLook ?: return@update state
            val updatedItems = currentLook.items.toMutableMap().apply {
                remove(slot)
            }
            val updatedLook = currentLook.copy(items = updatedItems)
            val updatedList = state.recommendedLooks.toMutableList().apply {
                if (state.selectedLookIndex in indices) {
                    set(state.selectedLookIndex, updatedLook)
                }
            }
            state.copy(
                recommendedLooks = updatedList,
                activeGarmentDetail = null,
                highlightedSlot = null
            )
        }
    }

    fun setAutoRotate(enabled: Boolean) {
        _uiState.update { it.copy(autoRotate3D = enabled) }
    }

    fun adjustZoom(delta: Float) {
        _uiState.update {
            it.copy(zoom3D = (it.zoom3D + delta).coerceIn(0.68f, 1.85f))
        }
    }

    fun setZoom(zoom: Float) {
        _uiState.update {
            it.copy(zoom3D = zoom.coerceIn(0.68f, 1.85f))
        }
    }

    fun flipFrontBackView() {
        _uiState.update { state ->
            val nextBack = !state.isBackView
            state.copy(
                autoRotate3D = false,
                isBackView = nextBack,
                targetYawDeg = if (nextBack) 200f else 20f,
                snapToken = state.snapToken + 1
            )
        }
    }

    fun resetCameraView() {
        _uiState.update { state ->
            state.copy(
                autoRotate3D = true,
                zoom3D = 1.0f,
                isBackView = false,
                targetYawDeg = 20f,
                snapToken = state.snapToken + 1
            )
        }
    }

    fun alternativesFor(item: GarmentItem): List<GarmentItem> {
        return OutfitEngine.getAlternativesFor(item, _uiState.value.mannequinBodyType)
    }

    private fun recomputeRecommendations(keepSelection: Boolean) {
        _uiState.update { state ->
            val looks = OutfitEngine.recommendOutfits(
                budgetVnd = state.budgetVnd,
                styleCategory = state.selectedCategory,
                bodyFilter = state.bodyFilter
            )
            val nextIndex = if (keepSelection && state.selectedLookIndex in looks.indices) {
                state.selectedLookIndex
            } else {
                0
            }
            val activeLook = looks.getOrNull(nextIndex)
            state.copy(
                recommendedLooks = looks,
                selectedLookIndex = nextIndex,
                mannequinBodyType = state.bodyFilter ?: activeLook?.recommendedBodyType ?: state.mannequinBodyType,
                activeGarmentDetail = null,
                highlightedSlot = null
            )
        }
    }
}
