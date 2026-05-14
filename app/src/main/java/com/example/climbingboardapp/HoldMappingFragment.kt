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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_hold_mapping, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize UI components
        val ivBoardImage = view.findViewById<ImageView>(R.id.ivBoardImage)
        val holdOverlayView = view.findViewById<HoldOverlayView>(R.id.holdOverlayView)
        val tvHoldCount = view.findViewById<TextView>(R.id.tvHoldCount)
        val btnUndoHold = view.findViewById<Button>(R.id.btnUndoHold)
        val btnClearHolds = view.findViewById<Button>(R.id.btnClearHolds)
        val btnSaveHolds = view.findViewById<Button>(R.id.btnSaveHolds)

        // Retrieve the image URI and board name from navigation arguments
        val imageUriString = arguments?.getString("imageUri")
        val boardName = arguments?.getString("boardName")

        // Display the board image using the URI
        if (imageUriString != null) {
            ivBoardImage.setImageURI(imageUriString.toUri())
        }

        // Update the counter text whenever a new hold is added or removed
        holdOverlayView.setOnHoldCountChangedListener { count ->
            tvHoldCount.text = getString(R.string.holds_mapped_format, count)
        }

        // Undo the last hold
        btnUndoHold.setOnClickListener {
            holdOverlayView.undoLastHold()
        }

        // Remove all holds
        btnClearHolds.setOnClickListener {
            holdOverlayView.clearHolds()
        }

        // Validate that holds exist. then navigate to the climb creation screen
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

            // Turn holds into a string format (x1,y1;x2,y2) for passing between fragments
            val holdsString = holds.joinToString(";") { "${it.x},${it.y}" }

            val existingBoardId = arguments?.getInt("boardId", -1) ?: -1

            val bundle = Bundle().apply {
                putString("imageUri", imageUriString)
                putString("boardName", boardName)
                putString("holds", holdsString)
                if (existingBoardId != -1) putInt("boardId", existingBoardId)

            }
            findNavController().navigate(R.id.createClimbFragment, bundle)
        }
    }
}
