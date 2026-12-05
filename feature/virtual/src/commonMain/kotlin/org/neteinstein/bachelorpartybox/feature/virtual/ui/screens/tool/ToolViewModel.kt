package org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.tool

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.feature.virtual.domain.GetVirtualToolUseCase

data class ToolUiState(
    val tool: VirtualTool? = null,
    val notFound: Boolean = false,
    val pageLoading: Boolean = true,
    val error: Boolean = false,
    /** Bumped by [ToolViewModel.onRetry] so the web view reloads. */
    val reloadKey: Int = 0,
)

class ToolViewModel(
    toolId: String,
    private val getTool: GetVirtualToolUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ToolUiState())
    val state: StateFlow<ToolUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val tool = getTool(toolId)
            _state.update { it.copy(tool = tool, notFound = tool == null) }
        }
    }

    // A finished load after an error (e.g. the browser's error page) must not hide the error.
    fun onLoadingChange(loading: Boolean) = _state.update { it.copy(pageLoading = loading) }

    fun onError() = _state.update { it.copy(error = true, pageLoading = false) }

    fun onRetry() = _state.update { it.copy(error = false, pageLoading = true, reloadKey = it.reloadKey + 1) }
}
