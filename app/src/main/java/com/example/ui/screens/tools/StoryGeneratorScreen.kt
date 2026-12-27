package com.example.ui.screens.tools

import androidx.compose.runtime.Composable
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolCreatorScaffold

@Composable
fun StoryGeneratorScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onLengthSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    ToolCreatorScaffold(
        tool = CreatorTool.STORY,
        formState = formState,
        primaryLabel = "Genre & Mood",
        primaryOptions = listOf("Sci-Fi", "Mystery", "Fantasy", "Motivational", "Slice of Life"),
        secondaryLabel = "Story Length",
        secondaryOptions = listOf("Short", "Medium", "Long"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onGenreSelect,
        onSecondarySelect = onLengthSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Tip: Include a setting, character, or surprise detail for richer beats."
    )
}
