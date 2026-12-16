package com.example.via

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File

class LogsFragment : Fragment() {

    // Declare the views
    private lateinit var logTextView: TextView
    private lateinit var logScrollView: ScrollView
    private lateinit var logsToolbar: androidx.appcompat.widget.Toolbar

    // Only shows the newest lines so a 2MB log file doesn't choke the TextView
    private val maxLines = 1000

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_logs, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        logTextView = view.findViewById(R.id.logTextView)
        logScrollView = view.findViewById(R.id.logScrollView)
        logsToolbar = view.findViewById(R.id.logs_toolbar)

        // Make the back arrow actually pop the fragment
        logsToolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Load the log file when the screen opens
        loadLogs()

        // Clear button (hold only, so a stray tap can't wipe field-test logs)
        val clearLogsButton = view.findViewById<Button>(R.id.clearLogsButton)
        clearLogsButton.setOnClickListener {
            Toast.makeText(context, "Hold to clear logs", Toast.LENGTH_SHORT).show()
        }
        clearLogsButton.setOnLongClickListener {
            clearLogs()
            true
        }
    }

    // Gets the file FileLoggingTree writes every Timber call into
    private fun getLogFile(): File = File(requireContext().filesDir, "app_logs.txt")

    // Reads the tail of app_logs.txt off the main thread and shows it
    private fun loadLogs() {
        val logFile = getLogFile()

        viewLifecycleOwner.lifecycleScope.launch {
            val logText = withContext(Dispatchers.IO) {
                try {
                    if (logFile.exists()) {
                        logFile.readLines().takeLast(maxLines).joinToString("\n")
                    } else {
                        ""
                    }
                } catch (e: Exception) {
                    "Failed to read app_logs.txt: ${e.message}"
                }
            }

            logTextView.text = logText.ifEmpty { "No logs yet." }

            logScrollView.post {
                logScrollView.fullScroll(ScrollView.FOCUS_DOWN)
            }
        }
    }

    // Deletes app_logs.txt and reloads the (now almost empty) view
    private fun clearLogs() {
        val logFile = getLogFile()
        val isCleared = !logFile.exists() || logFile.delete()

        if (isCleared) {
            // Becomes the first line of the fresh log file
            Timber.i("VIA_Admin: app_logs.txt cleared from the Logs screen.")
            Toast.makeText(context, "Logs cleared", Toast.LENGTH_SHORT).show()
        } else {
            Timber.e("VIA_Admin: Failed to delete app_logs.txt.")
            Toast.makeText(context, "Failed to clear logs!", Toast.LENGTH_SHORT).show()
        }

        loadLogs()
    }
}
