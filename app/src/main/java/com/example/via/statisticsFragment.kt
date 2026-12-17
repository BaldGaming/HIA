package com.example.via

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatisticsFragment : AdminFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_statistics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Make the back arrow actually pop the fragment
        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.statistics_toolbar)
        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Shows this month's Azure TTS usage (counted by MainActivity in "via_prefs")
        val prefs = requireContext().getSharedPreferences("via_prefs", Context.MODE_PRIVATE)
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
        val savedMonth = prefs.getString("tts_month", "")

        // The counter only resets on the next Azure request, so a stale month means 0 used so far
        val usedChars = if (savedMonth == currentMonth) prefs.getInt("tts_char_count", 0) else 0
        val percent = usedChars * 100.0 / 500_000

        val usageText = view.findViewById<TextView>(R.id.azure_usage_text)
        usageText.text = String.format(
            Locale.US,
            "Azure TTS (%s):\n%,d / 500,000 characters (%.1f%%)",
            currentMonth, usedChars, percent
        )

        // TODO: CODE HERE vvv

    }
}
