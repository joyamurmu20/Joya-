package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CreatorTool
import com.example.model.GeneratedDraft
import com.example.ui.components.StudioAmbientBackground
import com.example.ui.components.StudioGlassCard
import com.example.ui.components.ToolBadgePill
import com.example.ui.screens.tools.ThumbnailLivePreviewCard
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    draft: GeneratedDraft?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onEditPrompt: (CreatorTool) -> Unit,
    onRegenerate: () -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.action_copied)
    val savedMessage = "Saved to local History"

    val accent = draft?.tool?.accentColor ?: PurplePrimary
    val isSaved = draft?.savedProjectId != null

    val sections = remember(draft?.content) {
        parseDraftSections(draft?.content.orEmpty())
    }

    StudioAmbientBackground(glowAccent = accent) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = draft?.tool?.title ?: "Generated Result",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("result_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = TextPrimary
                            )
                        }
                    },
                    actions = {
                        if (draft != null) {
                            IconButton(
                                onClick = {
                                    onRegenerate()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Fresh variation generated")
                                    }
                                },
                                modifier = Modifier.testTag("result_regenerate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_regenerate),
                                    tint = accent
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            bottomBar = {
                if (draft != null) {
                    Surface(
                        color = NavyVoid.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, draft.title, "${draft.title}\n\n${draft.content}")
                                    scope.launch {
                                        snackbarHostState.showSnackbar(copiedMessage)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("result_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = accent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.action_copy),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Button(
                                onClick = {
                                    if (!isSaved && !isSaving) {
                                        onSave()
                                        scope.launch {
                                            snackbarHostState.showSnackbar(savedMessage)
                                        }
                                    }
                                },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSaved) SuccessMint.copy(alpha = 0.2f) else accent,
                                    contentColor = if (isSaved) SuccessMint else NavyVoid
                                ),
                                border = if (isSaved) BorderStroke(1.dp, SuccessMint.copy(alpha = 0.6f)) else null,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 52.dp)
                                    .testTag("result_save_button")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(if (isSaved) R.string.action_saved else R.string.action_save),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (draft == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select any tool to generate your first draft.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Metadata Header
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ToolBadgePill(text = draft.optionsSummary, accent = accent)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NavySurfaceElevated.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "MOCK AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = draft.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )

                        // Prompt Summary + Edit Shortcut
                        StudioGlassCard(
                            contentPadding = PaddingValues(14.dp),
                            borderColor = NavyBorder.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PROMPT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextTertiary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = draft.prompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onEditPrompt(draft.tool) },
                                    modifier = Modifier.testTag("result_edit_prompt_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = stringResource(R.string.action_edit_prompt),
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Special visual thumbnail mockup preview for Thumbnail Maker
                        if (draft.tool == CreatorTool.THUMBNAIL) {
                            ThumbnailLivePreviewCard(
                                overlayText = draft.thumbnailOverlay ?: "PRO SECRET",
                                styleLabel = draft.optionsSummary.substringBefore("•").trim()
                            )
                        }

                        // Structured Result Cards
                        sections.forEach { section ->
                            StudioGlassCard(
                                borderColor = accent.copy(alpha = 0.25f),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                if (section.heading.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 4.dp, height = 16.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(accent)
                                        )
                                        Text(
                                            text = section.heading,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = accent
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                Text(
                                    text = section.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.mock_ai_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class DraftSection(
    val heading: String,
    val body: String
)

private fun parseDraftSections(raw: String): List<DraftSection> {
    if (raw.isBlank()) return emptyList()
    val blocks = raw.split(Regex("\\n\\s*\\n"))
    return blocks.mapNotNull { block ->
        val lines = block.trim().lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return@mapNotNull null
        val first = lines.first().trim()
        val isHeading = lines.size > 1 &&
            first.length <= 52 &&
            first == first.uppercase() &&
            first.any { it.isLetter() }
        if (isHeading) {
            DraftSection(
                heading = first,
                body = lines.drop(1).joinToString("\n")
            )
        } else {
            DraftSection(
                heading = "",
                body = lines.joinToString("\n")
            )
        }
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
