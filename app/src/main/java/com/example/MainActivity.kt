package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CreatorDatabase
import com.example.data.ProjectRepository
import com.example.model.CreatorTool
import com.example.ui.CreatorViewModel
import com.example.ui.ToolFormState
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.tools.IdeaGeneratorScreen
import com.example.ui.screens.tools.ScenePlannerScreen
import com.example.ui.screens.tools.ScriptWriterScreen
import com.example.ui.screens.tools.StoryGeneratorScreen
import com.example.ui.screens.tools.ThumbnailMakerScreen
import com.example.ui.screens.tools.YoutubeSeoScreen
import com.example.ui.theme.CreatorMateTheme
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyBase
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

object Routes {
    const val HOME = "dashboard"
    const val HISTORY = "history"
    const val PREMIUM = "premium"
    const val RESULT = "result"
}

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val activeAccent: Color,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = Routes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        activeAccent = PurplePrimary,
        testTag = "nav_home"
    ),
    TopDestination(
        route = Routes.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        activeAccent = PurplePrimary,
        testTag = "nav_history"
    ),
    TopDestination(
        route = Routes.PREMIUM,
        labelRes = R.string.nav_premium,
        selectedIcon = Icons.Rounded.WorkspacePremium,
        unselectedIcon = Icons.Outlined.WorkspacePremium,
        activeAccent = GoldAccent,
        testTag = "nav_premium"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(transparent),
            navigationBarStyle = SystemBarStyle.dark(NavyVoid.toArgb())
        )

        val database = CreatorDatabase.getInstance(applicationContext)
        val repository = ProjectRepository(database.creatorProjectDao())

        setContent {
            CreatorMateTheme {
                val creatorViewModel: CreatorViewModel = viewModel(
                    factory = CreatorViewModel.Factory(repository)
                )
                CreatorMateApp(viewModel = creatorViewModel)
            }
        }
    }
}

@Composable
fun CreatorMateApp(viewModel: CreatorViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toolForms by viewModel.toolForms.collectAsStateWithLifecycle()

    val showTopLevelChrome = currentRoute in topDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = NavyVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    Surface(
                        color = NavyBase,
                        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.5f))
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(text = stringResource(dest.labelRes))
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = dest.activeAccent,
                                        selectedTextColor = TextPrimary,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = PurpleContainer.copy(alpha = 0.85f)
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail(
                        containerColor = NavyBase,
                        contentColor = TextPrimary
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = dest.activeAccent,
                                    selectedTextColor = TextPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = PurpleContainer.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeDashboardScreen(
                            savedProjects = savedProjects,
                            onOpenTool = { tool -> navController.navigate(tool.route) },
                            onOpenProject = { project ->
                                viewModel.openProject(project)
                                navController.navigate(Routes.RESULT)
                            },
                            onOpenHistory = { navigateTopLevel(Routes.HISTORY) },
                            onOpenPremium = { navigateTopLevel(Routes.PREMIUM) }
                        )
                    }

                    composable(CreatorTool.STORY.route) {
                        StoryGeneratorScreen(
                            formState = toolForms[CreatorTool.STORY] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.STORY, it) },
                            onGenreSelect = { viewModel.updatePrimaryOption(CreatorTool.STORY, it) },
                            onLengthSelect = { viewModel.updateSecondaryOption(CreatorTool.STORY, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.STORY) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(CreatorTool.SCRIPT.route) {
                        ScriptWriterScreen(
                            formState = toolForms[CreatorTool.SCRIPT] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.SCRIPT, it) },
                            onFormatSelect = { viewModel.updatePrimaryOption(CreatorTool.SCRIPT, it) },
                            onToneSelect = { viewModel.updateSecondaryOption(CreatorTool.SCRIPT, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.SCRIPT) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(CreatorTool.SCENE.route) {
                        ScenePlannerScreen(
                            formState = toolForms[CreatorTool.SCENE] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.SCENE, it) },
                            onPacingSelect = { viewModel.updatePrimaryOption(CreatorTool.SCENE, it) },
                            onShotCountSelect = { viewModel.updateSecondaryOption(CreatorTool.SCENE, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.SCENE) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(CreatorTool.THUMBNAIL.route) {
                        ThumbnailMakerScreen(
                            formState = toolForms[CreatorTool.THUMBNAIL] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.THUMBNAIL, it) },
                            onStyleSelect = { viewModel.updatePrimaryOption(CreatorTool.THUMBNAIL, it) },
                            onMoodSelect = { viewModel.updateSecondaryOption(CreatorTool.THUMBNAIL, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.THUMBNAIL) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(CreatorTool.SEO.route) {
                        YoutubeSeoScreen(
                            formState = toolForms[CreatorTool.SEO] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.SEO, it) },
                            onGoalSelect = { viewModel.updatePrimaryOption(CreatorTool.SEO, it) },
                            onAudienceSelect = { viewModel.updateSecondaryOption(CreatorTool.SEO, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.SEO) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(CreatorTool.IDEA.route) {
                        IdeaGeneratorScreen(
                            formState = toolForms[CreatorTool.IDEA] ?: ToolFormState(),
                            onBack = { navController.popBackStack() },
                            onPromptChange = { viewModel.updatePrompt(CreatorTool.IDEA, it) },
                            onPlatformSelect = { viewModel.updatePrimaryOption(CreatorTool.IDEA, it) },
                            onAngleSelect = { viewModel.updateSecondaryOption(CreatorTool.IDEA, it) },
                            onGenerate = {
                                viewModel.generate(CreatorTool.IDEA) {
                                    navController.navigate(Routes.RESULT)
                                }
                            }
                        )
                    }

                    composable(Routes.RESULT) {
                        ResultScreen(
                            draft = uiState.currentDraft,
                            isSaving = uiState.isSaving,
                            onBack = { navController.popBackStack() },
                            onEditPrompt = { tool ->
                                navController.navigate(tool.route) {
                                    popUpTo(Routes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            onRegenerate = { viewModel.regenerateCurrentDraft() },
                            onSave = { viewModel.saveCurrentDraft {} }
                        )
                    }

                    composable(Routes.HISTORY) {
                        HistoryScreen(
                            projects = savedProjects,
                            selectedToolId = uiState.historyFilterToolId,
                            searchQuery = uiState.historySearchQuery,
                            onSelectFilter = { viewModel.setHistoryFilter(it) },
                            onSearchChange = { viewModel.setHistorySearch(it) },
                            onOpenProject = { project ->
                                viewModel.openProject(project)
                                navController.navigate(Routes.RESULT)
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onExploreTools = { navigateTopLevel(Routes.HOME) }
                        )
                    }

                    composable(Routes.PREMIUM) {
                        PremiumScreen(
                            selectedTier = uiState.selectedMembershipTier,
                            onSelectTier = { viewModel.setMembershipTier(it) },
                            onBackToStudio = { navigateTopLevel(Routes.HOME) }
                        )
                    }
                }
            }
        }
    }
}
