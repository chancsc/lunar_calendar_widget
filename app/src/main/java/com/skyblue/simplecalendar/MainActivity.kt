package com.skyblue.simplecalendar

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Info screen (spec v0.4): app name, version, how to add a widget,
 * and the added widgets — tap one to change its language. Lunar
 * widgets are always Chinese, so they have no language to change.
 * Tapping a widget on the home screen does nothing; this screen is
 * where language is changed.
 */
class MainActivity : ComponentActivity() {
    private var widgetsVersion by mutableStateOf(0)
    private var editingWidget by mutableStateOf<WidgetEntry?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SimpleCalendarTheme {
                val widgets = listAddedWidgets()
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                ) {
                    Text(
                        text = getString(R.string.info_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME} · build ${BuildConfig.VERSION_CODE}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = getString(R.string.info_how_to_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = getString(R.string.info_how_to_body),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = getString(R.string.info_widgets_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = getString(R.string.info_tap_to_change),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (widgets.isEmpty()) {
                        Text(
                            text = getString(R.string.info_no_widgets),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        for (entry in widgets) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable(
                                        enabled = entry.kind != WidgetRenderer.Kind.LUNAR,
                                    ) { editingWidget = entry },
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = entry.label,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = entry.languageText,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }

                val editing = editingWidget
                if (editing != null) {
                    AlertDialog(
                        onDismissRequest = { editingWidget = null },
                        title = { Text(text = getString(R.string.info_language_title)) },
                        text = {
                            Column {
                                for (language in WidgetLanguage.entries) {
                                    TextButton(
                                        onClick = {
                                            WidgetPrefs.setLanguage(
                                                this@MainActivity, editing.appWidgetId, language,
                                            )
                                            val manager = AppWidgetManager.getInstance(this@MainActivity)
                                            WidgetUpdater.updateWidget(
                                                this@MainActivity, manager, editing.appWidgetId,
                                                editing.kind, editing.size,
                                            )
                                            editingWidget = null
                                            widgetsVersion++
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(text = language.label)
                                    }
                                }
                            }
                        },
                        confirmButton = {},
                    )
                }
                // Refresh the list when returning to this screen.
                @Suppress("UNUSED_EXPRESSION")
                widgetsVersion
            }
        }
    }

    override fun onResume() {
        super.onResume()
        widgetsVersion++
    }

    private fun listAddedWidgets(): List<WidgetEntry> {
        // Depend on widgetsVersion so onResume re-reads the list.
        @Suppress("UNUSED_EXPRESSION")
        widgetsVersion
        val manager = AppWidgetManager.getInstance(this)
        val out = mutableListOf<WidgetEntry>()
        val providers = listOf(
            WeekdaySmallWidgetProvider::class.java to "Weekday",
            WeekdayMediumWidgetProvider::class.java to "Weekday",
            WeekdayBigWidgetProvider::class.java to "Weekday",
            LunarSmallWidgetProvider::class.java to "Lunar",
            LunarMediumWidgetProvider::class.java to "Lunar",
            LunarBigWidgetProvider::class.java to "Lunar",
            GregorianSmallWidgetProvider::class.java to "Gregorian",
            GregorianMediumWidgetProvider::class.java to "Gregorian",
            GregorianBigWidgetProvider::class.java to "Gregorian",
        )
        for ((provider, name) in providers) {
            val (kind, size) = WidgetUpdater.kindAndSizeFor(provider)
            for (id in manager.getAppWidgetIds(ComponentName(this, provider))) {
                val languageText = if (kind == WidgetRenderer.Kind.LUNAR) {
                    "中文 (always)"
                } else if (WidgetPrefs.hasLanguage(this, id)) {
                    WidgetPrefs.language(this, id).label
                } else {
                    WidgetLanguage.fromPhoneLocale().label
                }
                out += WidgetEntry(
                    appWidgetId = id,
                    kind = kind,
                    size = size,
                    label = "$name — ${when (size) {
                        WidgetRenderer.Size.SMALL -> "Small"
                        WidgetRenderer.Size.MEDIUM -> "Medium"
                        WidgetRenderer.Size.BIG -> "Big"
                    }}",
                    languageText = languageText,
                )
            }
        }
        return out
    }
}

data class WidgetEntry(
    val appWidgetId: Int,
    val kind: WidgetRenderer.Kind,
    val size: WidgetRenderer.Size,
    val label: String,
    val languageText: String,
)
