package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.ToolIdeaAccent
import com.example.ui.theme.ToolSceneAccent
import com.example.ui.theme.ToolScriptAccent
import com.example.ui.theme.ToolSeoAccent
import com.example.ui.theme.ToolStoryAccent
import com.example.ui.theme.ToolThumbnailAccent

enum class CreatorTool(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val badge: String,
    val route: String,
    val accentColor: Color,
    val icon: ImageVector,
    val inputLabel: String,
    val inputPlaceholder: String,
    val quickPrompts: List<String>
) {
    STORY(
        id = "story",
        title = "Story Generator",
        shortTitle = "Stories",
        subtitle = "Vivid hooks, arcs & twists",
        badge = "FICTION & HOOKS",
        route = "tool_story",
        accentColor = ToolStoryAccent,
        icon = Icons.Rounded.AutoStories,
        inputLabel = "What is your story concept?",
        inputPlaceholder = "e.g., A midnight radio host receives broadcasts from tomorrow's city skyline…",
        quickPrompts = listOf(
            "Time-traveling barista",
            "Lost lighthouse signal",
            "Rooftop robot gardener"
        )
    ),
    SCRIPT(
        id = "script",
        title = "Script Writer",
        shortTitle = "Scripts",
        subtitle = "Retention-ready video scripts",
        badge = "VIDEO & AUDIO",
        route = "tool_script",
        accentColor = ToolScriptAccent,
        icon = Icons.Rounded.Description,
        inputLabel = "Describe your video topic",
        inputPlaceholder = "e.g., 5 smartphone camera habits that instantly make videos look cinematic…",
        quickPrompts = listOf(
            "Desk setup glow-up",
            "Morning focus routine",
            "Budget mic comparison"
        )
    ),
    SCENE(
        id = "scene",
        title = "Scene Planner",
        shortTitle = "Scenes",
        subtitle = "Shot lists, framing & B-roll",
        badge = "STORYBOARD",
        route = "tool_scene",
        accentColor = ToolSceneAccent,
        icon = Icons.Rounded.MovieCreation,
        inputLabel = "Outline the sequence to shoot",
        inputPlaceholder = "e.g., Opening montage of making pour-over coffee in a rainy neon studio…",
        quickPrompts = listOf(
            "Rainy coffee montage",
            "Unboxing desk gadget",
            "City night walk intro"
        )
    ),
    THUMBNAIL(
        id = "thumbnail",
        title = "Thumbnail Maker",
        shortTitle = "Thumbnails",
        subtitle = "High-CTR text & layout briefs",
        badge = "VISUAL CTR",
        route = "tool_thumbnail",
        accentColor = ToolThumbnailAccent,
        icon = Icons.Rounded.Image,
        inputLabel = "What is your video about?",
        inputPlaceholder = "e.g., I tried editing with one hand on a tablet for 7 days straight…",
        quickPrompts = listOf(
            "30-day creator sprint",
            "Zero-budget lighting",
            "AI workflow secrets"
        )
    ),
    SEO(
        id = "seo",
        title = "YouTube SEO Studio",
        shortTitle = "SEO",
        subtitle = "Titles, tags & descriptions",
        badge = "DISCOVERY",
        route = "tool_seo",
        accentColor = ToolSeoAccent,
        icon = Icons.Rounded.TrendingUp,
        inputLabel = "Enter your core video subject",
        inputPlaceholder = "e.g., Complete beginner guide to color grading dark moody videos…",
        quickPrompts = listOf(
            "Dark moody color grading",
            "YouTube growth roadmap",
            "Sound design for reels"
        )
    ),
    IDEA(
        id = "idea",
        title = "Idea Generator",
        shortTitle = "Ideas",
        subtitle = "Fresh viral angles & series",
        badge = "BRAINSTORM",
        route = "tool_idea",
        accentColor = ToolIdeaAccent,
        icon = Icons.Rounded.Lightbulb,
        inputLabel = "Share your niche or audience",
        inputPlaceholder = "e.g., Minimalist productivity and cozy tech setups for remote students…",
        quickPrompts = listOf(
            "Cozy tech setups",
            "Solo filmmaking tips",
            "Indie app building"
        )
    );

    companion object {
        val defaultIcon: ImageVector = Icons.Rounded.AutoAwesome

        fun fromId(id: String): CreatorTool =
            entries.firstOrNull { it.id == id } ?: STORY
    }
}

data class GeneratedDraft(
    val tool: CreatorTool,
    val title: String,
    val prompt: String,
    val optionsSummary: String,
    val content: String,
    val thumbnailOverlay: String? = null,
    val savedProjectId: Long? = null
)
