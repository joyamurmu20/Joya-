package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CreatorProject
import com.example.model.CreatorTool
import com.example.ui.components.StudioAmbientBackground
import com.example.ui.components.StudioGlassCard
import com.example.ui.components.ToolBadgePill
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    projects: List<CreatorProject>,
    selectedToolId: String?,
    searchQuery: String,
    onSelectFilter: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenProject: (CreatorProject) -> Unit,
    onToggleFavorite: (CreatorProject) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onExploreTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMsg = stringResource(R.string.action_copied)

    var pendingDeleteProject by remember { mutableStateOf<CreatorProject?>(null) }

    val filtered = remember(projects, selectedToolId, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.getDefault())
        projects.filter { project ->
            val matchesTool = selectedToolId == null || project.toolId == selectedToolId
            val matchesQuery = query.isEmpty() ||
                project.title.lowercase(Locale.getDefault()).contains(query) ||
                project.prompt.lowercase(Locale.getDefault()).contains(query) ||
                project.content.lowercase(Locale.getDefault()).contains(query)
            matchesTool && matchesQuery
        }
    }

    StudioAmbientBackground(modifier = modifier, glowAccent = PurplePrimary) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .weight(1f)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Screen Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Project History",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${projects.size} saved locally on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                        ToolBadgePill(text = "OFFLINE VAULT", accent = PurplePrimary)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.history_search_hint),
                                color = TextTertiary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NavySurface.copy(alpha = 0.9f),
                            unfocusedContainerColor = NavySurface.copy(alpha = 0.65f),
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = NavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tool Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedToolId == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text("All (${projects.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NavySurfaceElevated,
                                selectedContainerColor = PurplePrimary.copy(alpha = 0.24f),
                                labelColor = TextSecondary,
                                selectedLabelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedToolId == null,
                                borderColor = NavyBorder,
                                selectedBorderColor = PurplePrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        CreatorTool.entries.forEach { tool ->
                            val isSelected = selectedToolId == tool.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectFilter(if (isSelected) null else tool.id) },
                                label = { Text(tool.shortTitle) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = NavySurfaceElevated,
                                    selectedContainerColor = tool.accentColor.copy(alpha = 0.22f),
                                    labelColor = TextSecondary,
                                    selectedLabelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = NavyBorder,
                                    selectedBorderColor = tool.accentColor
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            StudioGlassCard(
                                contentPadding = PaddingValues(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(PurplePrimary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = PurplePrimary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Text(
                                        text = if (projects.isEmpty()) {
                                            stringResource(R.string.history_empty_title)
                                        } else {
                                            "No matching drafts"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (projects.isEmpty()) {
                                            stringResource(R.string.history_empty_subtitle)
                                        } else {
                                            "Try clearing your search or switching tool filters."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (projects.isEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Button(
                                            onClick = onExploreTools,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PurplePrimary,
                                                contentColor = NavyVoid
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("history_explore_button")
                                        ) {
                                            Text(
                                                text = "Open Studio Tools",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filtered, key = { it.id }) { project ->
                                val tool = CreatorTool.fromId(project.toolId)
                                StudioGlassCard(
                                    onClick = { onOpenProject(project) },
                                    borderColor = tool.accentColor.copy(alpha = 0.28f),
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("history_item_${project.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ToolBadgePill(text = tool.shortTitle, accent = tool.accentColor)
                                        Text(
                                            text = formatTimestamp(project.createdAt),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextTertiary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = project.prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = project.optionsSummary,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onToggleFavorite(project) },
                                                modifier = Modifier.testTag("favorite_project_${project.id}")
                                            ) {
                                                Icon(
                                                    imageVector = if (project.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                    contentDescription = stringResource(R.string.cd_favorite),
                                                    tint = if (project.isFavorite) GoldAccent else TextSecondary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    copyToClipboard(context, project.title, "${project.title}\n\n${project.content}")
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(copiedMsg)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = stringResource(R.string.cd_copy_project),
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { pendingDeleteProject = project },
                                                modifier = Modifier.testTag("delete_project_${project.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = stringResource(R.string.cd_delete_project),
                                                    tint = ErrorCoral,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }

    pendingDeleteProject?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProject = null },
            containerColor = NavySurface,
            title = {
                Text(
                    text = stringResource(R.string.delete_dialog_title),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.delete_dialog_body),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProject(toDelete.id)
                        pendingDeleteProject = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorCoral,
                        contentColor = NavyVoid
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProject = null }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = TextSecondary
                    )
                }
            }
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
