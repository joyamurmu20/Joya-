package com.example.ui.screens.tools

import androidx.compose.runtime.Composable
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolCreatorScaffold

@Composable
fun ScenePlannerScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onPacingSelect: (String) -> Unit,
    onShotCountSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    ToolCreatorScaffold(
        tool = CreatorTool.SCENE,
        formState = formState,
        primaryLabel = "Edit Pacing",
        primaryOptions = listOf("Cinematic", "Fast Cuts", "Balanced"),
        secondaryLabel = "Shot Count",
        secondaryOptions = listOf("4 scenes", "6 scenes", "8 scenes"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onPacingSelect,
        onSecondarySelect = onShotCountSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Outputs lens choices, camera movements, lighting, and audio cues."
    )
}
