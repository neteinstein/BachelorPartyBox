package org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.LanguageProvider
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.feature.virtual.domain.GetVirtualToolsUseCase

data class VirtualToolsUiState(
    val loading: Boolean = true,
    val tools: List<VirtualTool> = emptyList(),
    /** The content language, so a card can say when its page is in another one. */
    val language: AppLanguage = AppLanguage.EN,
)

class VirtualToolsViewModel(
    private val getTools: GetVirtualToolsUseCase,
    private val languageProvider: LanguageProvider,
) : ViewModel() {
    private val _state = MutableStateFlow(VirtualToolsUiState())
    val state: StateFlow<VirtualToolsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val tools = getTools()
            _state.update { it.copy(loading = false, tools = tools, language = languageProvider.current()) }
        }
    }
}
