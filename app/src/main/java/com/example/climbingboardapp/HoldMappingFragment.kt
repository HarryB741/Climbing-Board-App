package com.example.climbingboardapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class HoldMappingFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hold_mapping, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBoardImage = view.findViewById<ImageView>(R.id.ivBoardImage)
        val holdOverlayView = view.findViewById<HoldOverlayView>(R.id.holdOverlayView)
        val tvHoldCount = view.findViewById<TextView>(R.id.tvHoldCount)
        val btnUndoHold = view.findViewById<Button>(R.id.btnUndoHold)
        val btnClearHolds = view.findViewById<Button>(R.id.btnClearHolds)
        val btnSaveHolds = view.findViewById<Button>(R.id.btnSaveHolds)

        val imageUriString = arguments?.getString("imageUri")
        val boardName = arguments?.getString("boardName")

        if (imageUriString != null) {
            ivBoardImage.setImageURI(imageUriString.toUri())
        }

        holdOverlayView.setOnHoldCountChangedListener { count ->
            tvHoldCount.text = getString(R.string.holds_mapped_format, count)
        }

        btnUndoHold.setOnClickListener {
            holdOverlayView.undoLastHold()
        }

        btnClearHolds.setOnClickListener {
            holdOverlayView.clearHolds()
        }

        btnSaveHolds.setOnClickListener {
            val holds = holdOverlayView.getHolds()
            if (holds.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    R.string.please_map_at_least_one,
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val holdsString = holds.joinToString(";") { "${it.x},${it.y}" }

            val bundle = Bundle().apply {
                putString("imageUri", imageUriString)
                putString("boardName", boardName)
                putString("holds", holdsString)
            }
            findNavController().navigate(R.id.createClimbFragment, bundle)
        }
    }
}