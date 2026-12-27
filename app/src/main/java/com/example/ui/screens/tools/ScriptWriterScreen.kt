package com.example.ui.screens.tools

import androidx.compose.runtime.Composable
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolCreatorScaffold

@Composable
fun ScriptWriterScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onFormatSelect: (String) -> Unit,
    onToneSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    ToolCreatorScaffold(
        tool = CreatorTool.SCRIPT,
        formState = formState,
        primaryLabel = "Video Format",
        primaryOptions = listOf("Reel / Short", "YouTube Video", "Podcast Intro", "Promo Spot"),
        secondaryLabel = "Delivery Tone",
        secondaryOptions = listOf("Punchy", "Storytelling", "Educational", "Conversational"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onFormatSelect,
        onSecondarySelect = onToneSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Generates timestamped hook, problem, value steps, and CTA."
    )
}
