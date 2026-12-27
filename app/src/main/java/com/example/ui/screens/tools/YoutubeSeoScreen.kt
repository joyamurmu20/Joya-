package com.example.ui.screens.tools

import androidx.compose.runtime.Composable
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolCreatorScaffold

@Composable
fun YoutubeSeoScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onGoalSelect: (String) -> Unit,
    onAudienceSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    ToolCreatorScaffold(
        tool = CreatorTool.SEO,
        formState = formState,
        primaryLabel = "Optimization Goal",
        primaryOptions = listOf("Search Discovery", "High CTR", "Suggested Feed"),
        secondaryLabel = "Target Audience",
        secondaryOptions = listOf("Creators", "Beginners", "Tech Fans", "General"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onGoalSelect,
        onSecondarySelect = onAudienceSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Builds 3 title options, description with chapters, tags, and hashtags."
    )
}
