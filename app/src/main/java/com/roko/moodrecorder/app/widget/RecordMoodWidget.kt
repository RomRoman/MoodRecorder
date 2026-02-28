package com.roko.moodrecorder.app.widget

import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import com.roko.moodrecorder.R
import com.roko.moodrecorder.app.MainActivity
import com.roko.moodrecorder.app.navigation.ACTION_CREATE_MOOD_RECORDING

class RecordMoodWidgetReceiver: GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = RecordMoodWidget()
}

class RecordMoodWidget: GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetDescription = context.getString(R.string.record_new_mood) // Get string here instead
        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .clickable {
                            val intent = Intent(context, MainActivity::class.java).also {
                                it.data = "https://moodrecordings.com/records/true".toUri()
                                it.action = ACTION_CREATE_MOOD_RECORDING
                            }
                            val pendingIntent = TaskStackBuilder
                                .create(context)
                                .addNextIntentWithParentStack(intent)
                                .getPendingIntent(0, PendingIntent.FLAG_IMMUTABLE)

                            pendingIntent.send()
                        }
                ) {
                    Image(
                        provider = ImageProvider(resId = R.drawable.widget),
                        contentDescription = widgetDescription // can't use stringResource composable here, Glance is complying
                    )
                }
            }
        }
    }

}