package com.example.lovecounter

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.currentState
import androidx.datastore.preferences.core.longPreferencesKey
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// 1. The Receiver (The entry point for Android System)
class LoveWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LoveWidget()
}

// 2. The Widget UI Definition
class LoveWidget : GlanceAppWidget() {

    // Tell Glance to use DataStore for saving/loading data
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            // Get data from storage
            val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
            val startEpoch = prefs[longPreferencesKey("start_date")]?: LocalDate.now().toEpochDay()

            val startDate = LocalDate.ofEpochDay(startEpoch)

            // Calculate
            val days = DateLogic.getDaysTogether(startDate).toString()
            val nextMonthsary = DateLogic.getNextMonthsary(startDate)
            val nextAnniversary = DateLogic.getNextAnniversary(startDate)
            
            val formatter = DateTimeFormatter.ofPattern("MMMM dd")
            val monthsaryText = nextMonthsary.format(formatter)
            val anniversaryText = nextAnniversary.format(formatter)

            // Draw the Bitmap
            val size = LocalSize.current
            val widthPx = size.width.value.toInt() * 4
            val heightPx = size.height.value.toInt() * 4

            val bitmap = WidgetDrawer(context).drawWidgetImage(widthPx, heightPx, days, monthsaryText, anniversaryText)

            // Render it
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = "Love Counter",
                modifier = GlanceModifier.fillMaxSize(),
                contentScale = ContentScale.Crop // This will crop the image to fill the bounds
            )
        }
    }
}