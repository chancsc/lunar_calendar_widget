package com.skyblue.simplecalendar

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Language picker shown when a Weekday or Gregorian widget is
 * added (spec v0.4: pick a language, then tap Add). Lunar has no
 * config screen — it adds straight away.
 *
 * Default language: Weekday → the phone's language; Gregorian →
 * copy the weekday widget's setting when one exists, otherwise
 * the phone's language.
 */
abstract class BaseConfigActivity(
    private val kind: WidgetRenderer.Kind,
    private val titleRes: Int,
) : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        // Back / cancel leaves the widget un-added.
        val cancelIntent = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(Activity.RESULT_CANCELED, cancelIntent)

        val defaultLanguage = if (kind == WidgetRenderer.Kind.GREGORIAN) {
            WidgetPrefs.defaultGregorianLanguage(WidgetUpdater.weekdayWidgetLanguages(this))
        } else {
            WidgetLanguage.fromPhoneLocale()
        }

        setContent {
            SimpleCalendarTheme {
                var selected by remember { mutableStateOf(defaultLanguage) }
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = getString(titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    for (language in WidgetLanguage.entries) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selected == language,
                                    onClick = { selected = language },
                                    role = Role.RadioButton,
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected == language,
                                onClick = { selected = language },
                            )
                            Text(
                                text = language.label,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            WidgetPrefs.setLanguage(this@BaseConfigActivity, appWidgetId, selected)
                            val manager = AppWidgetManager.getInstance(this@BaseConfigActivity)
                            val (kindResolved, size) = WidgetUpdater.kindAndSizeFor(
                                when (kind) {
                                    WidgetRenderer.Kind.WEEKDAY -> WeekdayMediumWidgetProvider::class.java
                                    else -> GregorianMediumWidgetProvider::class.java
                                },
                            )
                            // Size comes from the provider that owns
                            // this widget id, not from a fixed class:
                            // re-read it from the widget info.
                            val info = manager.getAppWidgetInfo(appWidgetId)
                            val actualSize = if (info != null && info.minWidth >= 200) {
                                WidgetRenderer.Size.BIG
                            } else {
                                WidgetRenderer.Size.MEDIUM
                            }
                            WidgetUpdater.updateWidget(
                                this@BaseConfigActivity, manager, appWidgetId,
                                kindResolved, actualSize,
                            )
                            val result = Intent().apply {
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            }
                            setResult(Activity.RESULT_OK, result)
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = getString(R.string.config_add))
                    }
                }
            }
        }
    }
}

class WeekdayConfigActivity :
    BaseConfigActivity(WidgetRenderer.Kind.WEEKDAY, R.string.config_weekday_title)

class GregorianConfigActivity :
    BaseConfigActivity(WidgetRenderer.Kind.GREGORIAN, R.string.config_gregorian_title)
