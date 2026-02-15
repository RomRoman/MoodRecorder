package com.roko.moodrecorder.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.roko.moodrecorder.records.presentation.create_record.CreateRecordRoot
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
            CreateRecordRoot(
                onConfirmLeave = navController::navigateUp
            )
        }
    }

}