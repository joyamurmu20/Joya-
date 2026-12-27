package com.example.ui.screens.tools

import androidx.compose.runtime.Composable
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolCreatorScaffold

@Composable
fun IdeaGeneratorScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onPlatformSelect: (String) -> Unit,
    onAngleSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    ToolCreatorScaffold(
        tool = CreatorTool.IDEA,
        formState = formState,
        primaryLabel = "Primary Platform",
        primaryOptions = listOf("YouTube", "TikTok", "Instagram", "Newsletter"),
        secondaryLabel = "Creative Angle",
        secondaryOptions = listOf("Trending", "Evergreen", "How-To", "Challenge"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onPlatformSelect,
        onSecondarySelect = onAngleSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Generates 5 actionable video concepts with suggested opener hooks."
    )
}
