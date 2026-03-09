package com.notes.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.notes.domain.analytics.AnalyticsEvents
import com.notes.domain.analytics.AnalyticsTracker
import com.notes.presentation.addeditnote.AddEditNoteScreen
import com.notes.presentation.notelist.NoteListScreen
import com.notes.presentation.settings.SettingsScreen
import com.notes.presentation.trash.TrashScreen

@Composable
fun NavGraph(analyticsTracker: AnalyticsTracker) {
    val navController = rememberNavController()

    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            val route = entry.destination.route ?: return@collect
            val screenName =
                when {
                    route.startsWith(Screen.NoteList.route) -> AnalyticsEvents.Screen.NOTE_LIST
                    route.startsWith(Screen.AddEditNote.route) -> AnalyticsEvents.Screen.ADD_EDIT_NOTE
                    route.startsWith(Screen.Trash.route) -> AnalyticsEvents.Screen.TRASH
                    route.startsWith(Screen.Settings.route) -> AnalyticsEvents.Screen.SETTINGS
                    else -> route
                }
            analyticsTracker.trackScreen(screenName)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.NoteList.route,
    ) {
        composable(
            route = Screen.NoteList.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
        ) {
            NoteListScreen(
                onNavigateToAddNote = {
                    navController.navigate(
                        Screen.AddEditNote.route + "?noteId=-1&noteColor=-1",
                    )
                },
                onNavigateToEditNote = { noteId, noteColor ->
                    navController.navigate(
                        Screen.AddEditNote.route + "?noteId=$noteId&noteColor=$noteColor",
                    )
                },
                onNavigateToTrash = {
                    navController.navigate(Screen.Trash.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
            )
        }
        composable(
            route = Screen.AddEditNote.route + "?noteId={noteId}&noteColor={noteColor}",
            arguments =
                listOf(
                    navArgument("noteId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                    navArgument("noteColor") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                ),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            AddEditNoteScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.Trash.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            TrashScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.Settings.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300),
                )
            },
        ) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
