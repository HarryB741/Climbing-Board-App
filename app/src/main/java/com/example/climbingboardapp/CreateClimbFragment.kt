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
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

class CreateClimbFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create_climb, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize UI components
        val ivBoard = view.findViewById<ImageView>(R.id.ivBoardImageClimb)
        val overlayView = view.findViewById<HoldOverlayView>(R.id.climbOverlayView)
        val tvSelectedCount = view.findViewById<TextView>(R.id.tvSelectedCount)
        val etClimbName = view.findViewById<EditText>(R.id.etClimbName)
        val spinnerGrade = view.findViewById<Spinner>(R.id.spinnerGrade)
        val btnClearSelection = view.findViewById<Button>(R.id.btnClearSelection)
        val btnSaveClimb = view.findViewById<Button>(R.id.btnSaveClimb)

        // Set up the grade selector
        val grades = listOf("V0", "V1", "V2", "V3", "V4", "V5",
            "V6", "V7", "V8", "V9", "V10", "V11", "V12")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            grades
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGrade.adapter = adapter

        // Retrieve board data from the mapping screen
        val imageUriString = arguments?.getString("imageUri")
        val boardName = arguments?.getString("boardName")
        val holdsString = arguments?.getString("holds")

        // Display the board image
        if (imageUriString != null) {
            ivBoard.setImageURI(imageUriString.toUri())
        }

        // Parse and load the mapped holds into the overlay view
        if (holdsString != null) {
            val holdList = holdsString.split(";").map { pair ->
                val (x, y) = pair.split(",")
                PointF(x.toFloat(), y.toFloat())
            }
            overlayView.setHolds(holdList)
        }

        // Enable climb mode. This allows holds to be selected not created
        overlayView.mode = HoldOverlayView.Mode.CLIMB

        // Set initial state for the selection counter
        tvSelectedCount.text = getString(R.string.holds_selected_format, 0)

        // Listen for selection changes and update the UI counter
        overlayView.setOnSelectionChangedListener { count ->
            tvSelectedCount.text = getString(R.string.holds_selected_format, count)
        }

        // Button to deselect all holds
        btnClearSelection.setOnClickListener {
            overlayView.clearSelection()
        }

        // Validate input and navigate to the climb view screen on save
        btnSaveClimb.setOnClickListener {
            val climbName = etClimbName.text.toString()
            val selectedGrade = spinnerGrade.selectedItem.toString()
            val selectedHolds = overlayView.getSelectedHolds()

            // Ensure a name is entered
            if (climbName.isEmpty()) {
                etClimbName.error = getString(R.string.error_enter_climb_name)
                return@setOnClickListener
            }
            
            // Ensure at least one hold is selected
            if (selectedHolds.isEmpty()) {
                Toast.makeText(requireContext(),
                    getString(R.string.error_select_holds), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Convert selected holds to a string format for navigation arguments
            val selectedHoldsString = selectedHolds
                .joinToString(";") { "${it.x},${it.y}" }

            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(requireContext())

                // Save the board first if it hasn't been saved yet
                val boardIdFromArgs = arguments?.getInt("boardId", -1) ?: -1
                val finalBoardId: Int

                if (boardIdFromArgs == -1) {
                    val newBoard = Board(
                        name = boardName ?: "My Board",
                        imageUri = imageUriString ?: "",
                        holds = holdsString ?: ""
                    )
                    finalBoardId = db.boardDao().insertBoard(newBoard).toInt()
                } else {
                    finalBoardId = boardIdFromArgs
                }

                // Save the climb
                val climb = Climb(
                    boardId = finalBoardId,
                    name = climbName,
                    grade = selectedGrade,
                    selectedHolds = selectedHoldsString
                )
                val climbId = db.climbDao().insertClimb(climb).toInt()

                val bundle = Bundle().apply {
                    putInt("climbId", climbId)
                    putInt("boardId", finalBoardId)
                }

                requireActivity().runOnUiThread {
                    findNavController().navigate(R.id.climbViewFragment, bundle)
                }
            }

        }
    }
}
