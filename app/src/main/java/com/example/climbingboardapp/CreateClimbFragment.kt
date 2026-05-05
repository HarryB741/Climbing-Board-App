package com.example.climbingboardapp

import android.graphics.PointF
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController

class CreateClimbFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_create_climb, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivBoard = view.findViewById<ImageView>(R.id.ivBoardImageClimb)
        val overlayView = view.findViewById<HoldOverlayView>(R.id.climbOverlayView)
        val tvSelectedCount = view.findViewById<TextView>(R.id.tvSelectedCount)
        val etClimbName = view.findViewById<EditText>(R.id.etClimbName)
        val spinnerGrade = view.findViewById<Spinner>(R.id.spinnerGrade)
        val btnClearSelection = view.findViewById<Button>(R.id.btnClearSelection)
        val btnSaveClimb = view.findViewById<Button>(R.id.btnSaveClimb)

        // Set up grade selector
        val grades = listOf("V0", "V1", "V2", "V3", "V4", "V5",
            "V6", "V7", "V8", "V9", "V10", "V11", "V12")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            grades
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGrade.adapter = adapter

        // Load image
        val imageUriString = arguments?.getString("imageUri")
        val boardName = arguments?.getString("boardName")
        val holdsString = arguments?.getString("holds")

        if (imageUriString != null) {
            ivBoard.setImageURI(imageUriString.toUri())
        }

        // Load holds from previous screen
        if (holdsString != null) {
            val holdList = holdsString.split(";").map { pair ->
                val (x, y) = pair.split(",")
                PointF(x.toFloat(), y.toFloat())
            }
            overlayView.setHolds(holdList)
        }

        // Set to climb mode
        overlayView.mode = HoldOverlayView.Mode.CLIMB

        // Initial count display
        tvSelectedCount.text = getString(R.string.holds_selected_format, 0)

        // Update selected count on touch via listener
        overlayView.setOnSelectionChangedListener { count ->
            tvSelectedCount.text = getString(R.string.holds_selected_format, count)
        }

        btnClearSelection.setOnClickListener {
            overlayView.clearSelection()
        }

        btnSaveClimb.setOnClickListener {
            val climbName = etClimbName.text.toString()
            val selectedGrade = spinnerGrade.selectedItem.toString()
            val selectedHolds = overlayView.getSelectedHolds()

            if (climbName.isEmpty()) {
                etClimbName.error = getString(R.string.error_enter_climb_name)
                return@setOnClickListener
            }
            if (selectedHolds.isEmpty()) {
                Toast.makeText(requireContext(),
                    getString(R.string.error_select_holds), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedHoldsString = selectedHolds
                .joinToString(";") { "${it.x},${it.y}" }

            val bundle = Bundle().apply {
                putString("imageUri", imageUriString)
                putString("boardName", boardName)
                putString("allHolds", holdsString)
                putString("selectedHolds", selectedHoldsString)
                putString("climbName", climbName)
                putString("grade", selectedGrade)
            }
            findNavController().navigate(R.id.climbViewFragment, bundle)
        }
    }
}
