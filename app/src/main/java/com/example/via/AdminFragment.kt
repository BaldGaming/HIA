package com.example.via

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.Fragment

// Base class for every admin screen (the hub and its sub-screens).
// The admin screens are for people with normal vision, so they render at the default text size
// even when the phone's font-size setting is maxed out (the main screen still follows that setting).
abstract class AdminFragment : Fragment() {

    // Inflates this fragment's views with a context whose font scale is locked to 1.0
    override fun onGetLayoutInflater(savedInstanceState: Bundle?): LayoutInflater {
        val inflater = super.onGetLayoutInflater(savedInstanceState)
        return inflater.cloneInContext(fixedFontContext(inflater.context))
    }

    // Wraps a context so everything built from it (views, dialogs) ignores the phone's font-size setting
    protected fun fixedFontContext(base: Context): Context {
        val config = Configuration(base.resources.configuration)
        config.fontScale = 1.0f

        return ContextThemeWrapper(base, R.style.Theme_VIA).apply {
            applyOverrideConfiguration(config)
        }
    }
}
