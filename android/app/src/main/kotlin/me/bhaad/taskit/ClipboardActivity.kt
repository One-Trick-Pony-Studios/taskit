package me.bhaad.taskit

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast

class ClipboardActivity : Activity() {
    private var hasProcessed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus && !hasProcessed) {
            hasProcessed = true
            readFromClipboardAndInsertEvent()
        }
    }

    private fun readFromClipboardAndInsertEvent() {
        // Read clipboard text
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = clipboard.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val copiedText = clipData.getItemAt(0).coerceToText(this)?.toString()
            if (!copiedText.isNullOrBlank()) {
                val (title, startTime, endTime) = CalendarHelper.parseTextForEventDetails(copiedText)
                android.util.Log.i("TaskItParser", "Processed -> Title: '$title', Start: $startTime")
                val success = CalendarHelper.dispatchCalendarIntent(this, title, startTime, endTime, copiedText)
                if (!success) {
                    Toast.makeText(this, getString(R.string.calendar_launch_failed), Toast.LENGTH_LONG).show()
                }
                finish()
                return
            } else {
                Toast.makeText(this, getString(R.string.clipboard_empty_short), Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, getString(R.string.clipboard_no_text), Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
