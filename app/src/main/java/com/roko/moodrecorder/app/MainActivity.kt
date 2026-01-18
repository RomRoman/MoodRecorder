package com.roko.moodrecorder.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.roko.moodrecorder.app.navigation.NavigationRoot
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.records.presentation.records_list.RecordsListScreen
import com.roko.moodrecorder.records.presentation.records_list.RecordsListState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoodRecorderTheme {
                NavigationRoot(
                    navController = rememberNavController()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MoodRecorderTheme {
        RecordsListScreen(
            state = RecordsListState(),
            onAction = {}
        )
    }
}