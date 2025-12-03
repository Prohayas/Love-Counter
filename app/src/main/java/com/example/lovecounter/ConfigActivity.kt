package com.example.lovecounter

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.DatePicker
import androidx.activity.ComponentActivity
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.lifecycle.lifecycleScope
import com.example.lovecounter.LoveWidget
import kotlinx.coroutines.launch
import java.time.LocalDate

class ConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Simple UI creation without XML (keeping it simple for this tutorial)
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
        }
        val datePicker = DatePicker(this)
        val saveButton = Button(this).apply { text = "Save Date" }

        layout.addView(datePicker)
        layout.addView(saveButton)
        setContentView(layout)

        // Handle Save
        saveButton.setOnClickListener {
            val appWidgetId = intent?.extras?.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )?: AppWidgetManager.INVALID_APPWIDGET_ID

            val selectedDate = LocalDate.of(datePicker.year, datePicker.month + 1, datePicker.dayOfMonth)

            lifecycleScope.launch {
                // 1. Find the Glance ID for this widget
                val manager = GlanceAppWidgetManager(this@ConfigActivity)
                val glanceId = manager.getGlanceIdBy(appWidgetId)

                // 2. Save the date
                updateAppWidgetState(this@ConfigActivity, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                    prefs.toMutablePreferences().apply {
                        this[longPreferencesKey("start_date")] = selectedDate.toEpochDay()
                    }
                }

                // 3. Force Update
                LoveWidget().update(this@ConfigActivity, glanceId)

                // 4. Schedule the first midnight alarm
                MidnightReceiver.scheduleNext(this@ConfigActivity)

                // 5. Close Activity
                val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                setResult(RESULT_OK, resultValue)
                finish()
            }
        }
    }
}