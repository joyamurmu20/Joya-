package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CreatorProject
import com.example.data.MockAiGenerator
import com.example.data.ProjectRepository
import com.example.model.CreatorTool
import com.example.model.GeneratedDraft
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ToolFormState(
    val prompt: String = "",
    val primaryOption: String = "",
    val secondaryOption: String = "",
    val isGenerating: Boolean = false
)

data class CreatorUiState(
    val currentDraft: GeneratedDraft? = null,
    val isSaving: Boolean = false,
    val historyFilterToolId: String? = null,
    val historySearchQuery: String = "",
    val selectedMembershipTier: String = "Yearly Preview",
    val variationCounter: Int = 0
)

class CreatorViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    val savedProjects: StateFlow<List<CreatorProject>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(CreatorUiState())
    val uiState: StateFlow<CreatorUiState> = _uiState.asStateFlow()

    private val _toolForms = MutableStateFlow(
        mapOf(
            CreatorTool.STORY to ToolFormState(primaryOption = "Sci-Fi", secondaryOption = "Medium"),
            CreatorTool.SCRIPT to ToolFormState(primaryOption = "Reel / Short", secondaryOption = "Punchy"),
            CreatorTool.SCENE to ToolFormState(primaryOption = "Cinematic", secondaryOption = "6 scenes"),
            CreatorTool.THUMBNAIL to ToolFormState(primaryOption = "Neon Glow", secondaryOption = "High Contrast"),
            CreatorTool.SEO to ToolFormState(primaryOption = "Search Discovery", secondaryOption = "Creators"),
            CreatorTool.IDEA to ToolFormState(primaryOption = "YouTube", secondaryOption = "Trending")
        )
    )
    val toolForms: StateFlow<Map<CreatorTool, ToolFormState>> = _toolForms.asStateFlow()

    fun updatePrompt(tool: CreatorTool, prompt: String) {
        _toolForms.update { map ->
            val current = map[tool] ?: ToolFormState()
            map + (tool to current.copy(prompt = prompt))
        }
    }

    fun updatePrimaryOption(tool: CreatorTool, option: String) {
        _toolForms.update { map ->
            val current = map[tool] ?: ToolFormState()
            map + (tool to current.copy(primaryOption = option))
        }
    }

    fun updateSecondaryOption(tool: CreatorTool, option: String) {
        _toolForms.update { map ->
            val current = map[tool] ?: ToolFormState()
            map + (tool to current.copy(secondaryOption = option))
        }
    }

    fun generate(tool: CreatorTool, onReady: () -> Unit) {
        val form = _toolForms.value[tool] ?: ToolFormState()
        if (form.isGenerating) return

        viewModelScope.launch {
            _toolForms.update { map ->
                map + (tool to form.copy(isGenerating = true))
            }
            // Brief tactile studio pause so users feel the crafting transition
            delay(550)

            val variation = _uiState.value.variationCounter
            val draft = buildDraft(tool, form, variation)

            _uiState.update {
                it.copy(
                    currentDraft = draft,
                    variationCounter = variation + 1
                )
            }
            _toolForms.update { map ->
                val latest = map[tool] ?: form
                map + (tool to latest.copy(isGenerating = false))
            }
            onReady()
        }
    }

    fun regenerateCurrentDraft() {
        val current = _uiState.value.currentDraft ?: return
        val form = _toolForms.value[current.tool] ?: ToolFormState(prompt = current.prompt)
        val mergedForm = form.copy(prompt = current.prompt)
        val nextVariation = _uiState.value.variationCounter

        viewModelScope.launch {
            val newDraft = buildDraft(current.tool, mergedForm, nextVariation)
            _uiState.update {
                it.copy(
                    currentDraft = newDraft.copy(savedProjectId = null),
                    variationCounter = nextVariation + 1
                )
            }
        }
    }

    private fun buildDraft(
        tool: CreatorTool,
        form: ToolFormState,
        variation: Int
    ): GeneratedDraft {
        val promptText = form.prompt.ifBlank { tool.quickPrompts.first() }
        return when (tool) {
            CreatorTool.STORY -> MockAiGenerator.generateStory(
                promptText,
                form.primaryOption.ifBlank { "Sci-Fi" },
                form.secondaryOption.ifBlank { "Medium" },
                variation
            )
            CreatorTool.SCRIPT -> MockAiGenerator.generateScript(
                promptText,
                form.primaryOption.ifBlank { "Reel / Short" },
                form.secondaryOption.ifBlank { "Punchy" },
                variation
            )
            CreatorTool.SCENE -> MockAiGenerator.generateScenes(
                promptText,
                form.primaryOption.ifBlank { "Cinematic" },
                form.secondaryOption.ifBlank { "6 scenes" },
                variation
            )
            CreatorTool.THUMBNAIL -> MockAiGenerator.generateThumbnail(
                promptText,
                form.primaryOption.ifBlank { "Neon Glow" },
                form.secondaryOption.ifBlank { "High Contrast" },
                variation
            )
            CreatorTool.SEO -> MockAiGenerator.generateSeo(
                promptText,
                form.primaryOption.ifBlank { "Search Discovery" },
                form.secondaryOption.ifBlank { "Creators" },
                variation
            )
            CreatorTool.IDEA -> MockAiGenerator.generateIdeas(
                promptText,
                form.primaryOption.ifBlank { "YouTube" },
                form.secondaryOption.ifBlank { "Trending" },
                variation
            )
        }
    }

    fun saveCurrentDraft(onSaved: () -> Unit) {
        val draft = _uiState.value.currentDraft ?: return
        if (draft.savedProjectId != null || _uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val entity = CreatorProject(
                toolId = draft.tool.id,
                title = draft.title,
                prompt = draft.prompt,
                optionsSummary = draft.optionsSummary,
                content = draft.content,
                thumbnailOverlay = draft.thumbnailOverlay
            )
            val newId = repository.save(entity)
            _uiState.update {
                it.copy(
                    currentDraft = draft.copy(savedProjectId = newId),
                    isSaving = false
                )
            }
            onSaved()
        }
    }

    fun openProject(project: CreatorProject) {
        _uiState.update {
            it.copy(
                currentDraft = GeneratedDraft(
                    tool = CreatorTool.fromId(project.toolId),
                    title = project.title,
                    prompt = project.prompt,
                    optionsSummary = project.optionsSummary,
                    content = project.content,
                    thumbnailOverlay = project.thumbnailOverlay,
                    savedProjectId = project.id
                )
            )
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            _uiState.update { state ->
                if (state.currentDraft?.savedProjectId == id) {
                    state.copy(currentDraft = state.currentDraft.copy(savedProjectId = null))
                } else {
                    state
                }
            }
        }
    }

    fun toggleFavorite(project: CreatorProject) {
        viewModelScope.launch {
            repository.toggleFavorite(project.id, project.isFavorite)
        }
    }

    fun setHistoryFilter(toolId: String?) {
        _uiState.update { it.copy(historyFilterToolId = toolId) }
    }

    fun setHistorySearch(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun setMembershipTier(tier: String) {
        _uiState.update { it.copy(selectedMembershipTier = tier) }
    }

    class Factory(private val repository: ProjectRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CreatorViewModel(repository) as T
        }
    }
}
