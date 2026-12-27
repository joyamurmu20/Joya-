package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CreatorTool
import com.example.ui.ToolFormState
import com.example.ui.components.ToolBadgePill
import com.example.ui.components.ToolCreatorScaffold
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.ToolThumbnailAccent
import java.util.Locale

@Composable
fun ThumbnailMakerScreen(
    formState: ToolFormState,
    onBack: () -> Unit,
    onPromptChange: (String) -> Unit,
    onStyleSelect: (String) -> Unit,
    onMoodSelect: (String) -> Unit,
    onGenerate: () -> Unit
) {
    val liveHeadline = formState.prompt
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(3)
        .joinToString(" ")
        .uppercase(Locale.getDefault())
        .ifBlank { "WATCH THIS" }

    ToolCreatorScaffold(
        tool = CreatorTool.THUMBNAIL,
        formState = formState,
        primaryLabel = "Visual Style",
        primaryOptions = listOf("Neon Glow", "Minimalist", "Bold Reaction", "Editorial Dark"),
        secondaryLabel = "Contrast Mood",
        secondaryOptions = listOf("High Contrast", "Cyber Violet", "Warm Pop", "Clean Studio"),
        onBack = onBack,
        onPromptChange = onPromptChange,
        onPrimarySelect = onStyleSelect,
        onSecondarySelect = onMoodSelect,
        onGenerate = onGenerate,
        inputHelperNote = "Creates a bold 3-word overlay hook, layout grid, and A/B test lines.",
        headerExtra = {
            ThumbnailLivePreviewCard(
                overlayText = liveHeadline,
                styleLabel = formState.primaryOption.ifBlank { "Neon Glow" }
            )
        }
    )
}

@Composable
fun ThumbnailLivePreviewCard(
    overlayText: String,
    styleLabel: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_thumbnail_preview)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, ToolThumbnailAccent.copy(alpha = 0.45f)),
        color = NavyVoid
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_thumbnail_preview,
                contentDescription = stringResource(R.string.cd_thumbnail_backdrop),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NavyVoid.copy(alpha = 0.85f),
                                NavyVoid.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                ToolBadgePill(text = styleLabel.uppercase(Locale.getDefault()), accent = ToolThumbnailAccent)
                Text(
                    text = overlayText,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .fillMaxWidth(0.75f)
                )
            }
        }
    }
}
