package me.bhaad.taskit

import android.Manifest
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import me.bhaad.taskit.ui.screens.HomeScreen
import me.bhaad.taskit.ui.screens.OnboardingScreen
import me.bhaad.taskit.ui.theme.TaskItTheme

class MainActivity : ComponentActivity() {
    private var calendarPermissionRequested = false
    private var sharedText: String? = null

    private var pendingCalendarTitle: String? = null
    private var pendingStartTime: Long? = null
    private var pendingEndTime: Long? = null
    private var pendingFullText: String? = null

    private var showOnboarding by mutableStateOf(false)
    private lateinit var calendarPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        calendarPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                Log.d(TAG, "Calendar permission granted via launcher")
                if (pendingCalendarTitle != null) {
                    redirectToCalendar(
                        pendingCalendarTitle,
                        pendingStartTime,
                        pendingEndTime,
                        pendingFullText
                    )
                }
            } else {
                Log.w(TAG, "Calendar permission denied via launcher")
                if (pendingCalendarTitle != null) {
                    finish()
                }
            }
            calendarPermissionRequested = false
        }

        val isShareOrProcessLaunch = handleIntent(intent)
        if (!isShareOrProcessLaunch) {
            requestCalendarPermissionIfNeeded()
            checkFirstRun()
        }

        setContent {
            TaskItTheme {
                if (showOnboarding) {
                    BackHandler {
                        showOnboarding = false
                    }
                    OnboardingScreen(
                        onRequestAddTile = { requestAddTileService() },
                        onExit = { showOnboarding = false }
                    )
                } else {
                    HomeScreen(
                        onCreateFromText = { text ->
                            val (title, startTime, endTime) = CalendarHelper.parseTextForEventDetails(text)
                            Log.i("TaskItParser", "Processed -> Title: '$title', Start: $startTime")
                            redirectToCalendar(title, startTime, endTime, text)
                        },
                        onRequestAddTile = { requestAddTileService() },
                        onOpenOnboarding = { showOnboarding = true }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent): Boolean {
        val action = intent.action
        val type = intent.type
        sharedText = when {
            Intent.ACTION_PROCESS_TEXT == action && type == "text/plain" -> {
                intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT).also {
                    Log.d(TAG, "Received 'Create Task' text: $it")
                }
            }
            Intent.ACTION_SEND == action && type == "text/plain" -> {
                intent.getStringExtra(Intent.EXTRA_TEXT).also {
                    Log.d(TAG, "Received 'Share' text: $it")
                }
            }
            else -> null
        }

        val textToProcess = sharedText
        if (!textToProcess.isNullOrBlank()) {
            Log.d(TAG, "Scheduling redirect for text: $textToProcess")
            val (title, startTime, endTime) = CalendarHelper.parseTextForEventDetails(textToProcess)
            pendingCalendarTitle = title
            pendingStartTime = startTime
            pendingEndTime = endTime
            pendingFullText = textToProcess
            window.decorView.post {
                redirectToCalendar(title, startTime, endTime, textToProcess)
            }
            return true
        }
        return false
    }

    private fun checkFirstRun() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasSeenOnboarding = prefs.getBoolean(KEY_HAS_SEEN_ONBOARDING, false)
        if (!hasSeenOnboarding) {
            prefs.edit().putBoolean(KEY_HAS_SEEN_ONBOARDING, true).apply()
            showOnboarding = true
        }
    }

    private fun requestCalendarPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR)
            != PackageManager.PERMISSION_GRANTED && !calendarPermissionRequested
        ) {
            calendarPermissionRequested = true
            calendarPermissionLauncher.launch(Manifest.permission.WRITE_CALENDAR)
        }
    }

    private fun redirectToCalendar(
        title: String?,
        startTime: Long? = null,
        endTime: Long? = null,
        fullText: String? = null
    ) {
        if (title.isNullOrBlank()) {
            Log.w(TAG, "Title is null or blank, skipping redirect")
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR)
            != PackageManager.PERMISSION_GRANTED
        ) {
            if (!calendarPermissionRequested) {
                calendarPermissionRequested = true
                Log.w(TAG, "Calendar permission not granted, requesting...")
                pendingCalendarTitle = title
                pendingStartTime = startTime
                pendingEndTime = endTime
                pendingFullText = fullText
                calendarPermissionLauncher.launch(Manifest.permission.WRITE_CALENDAR)
            } else {
                Log.w(TAG, "Calendar permission request already in progress")
            }
            return
        }

        val success = CalendarHelper.dispatchCalendarIntent(
            this,
            title,
            startTime,
            endTime,
            fullText ?: pendingFullText ?: title
        )
        if (success) {
            pendingCalendarTitle = null
            pendingStartTime = null
            pendingEndTime = null
            pendingFullText = null
            finish()
        } else {
            Toast.makeText(this, "Failed to launch calendar application.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun requestAddTileService(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = getSystemService(Context.STATUS_BAR_SERVICE) as StatusBarManager
            val componentName = ComponentName(this, TaskitTileService::class.java)
            statusBarManager.requestAddTileService(
                componentName,
                "TaskIt",
                Icon.createWithResource(this, R.mipmap.ic_launcher),
                mainExecutor
            ) { statusCode ->
                Log.d("TaskItTile", "Tile addition request status code: $statusCode")
            }
            return true
        }
        return false
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val PREFS_NAME = "taskit_prefs"
        private const val KEY_HAS_SEEN_ONBOARDING = "hasSeenOnboarding"
    }
}
