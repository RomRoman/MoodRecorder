package com.roko.moodrecorder.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.roko.moodrecorder.records.presentation.records_list.RecordsListRoot
import com.roko.moodrecorder.records.presentation.util.toCreateMoodRecordingRoute

@Composable
fun NavigationRoot(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = NavigationRoute.RecordsScreen,
    ) {

        composable<NavigationRoute.RecordsScreen> {
            RecordsListRoot(
                onNavigateToCreateMoodRecord = { details ->
                    navController.navigate(details.toCreateMoodRecordingRoute())
                }
            )
        }

        composable<NavigationRoute.CreateMoodRecord> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Create Mood Recording")
            }
        }
    }

}