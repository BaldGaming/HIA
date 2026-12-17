package com.example.via

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class OfflineFragment : AdminFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_offline, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Make the back arrow actually pop the fragment
        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.offline_toolbar)
        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // TODO: CODE HERE vvv

    }
}