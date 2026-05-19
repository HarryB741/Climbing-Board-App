package com.example.climbingboardapp

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.graphics.PointF
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

class ClimbViewFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_climb_view, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvClimbName = view.findViewById<TextView>(R.id.tvClimbName)
        val tvClimbGrade = view.findViewById<TextView>(R.id.tvClimbGrade)
        val tvCompletionStatus = view.findViewById<TextView>(R.id.tvCompletionStatus)
        val ivBoard = view.findViewById<ImageView>(R.id.ivClimbViewBoard)
        val overlayView = view.findViewById<HoldOverlayView>(R.id.climbViewOverlay)
        val btnMarkCompleted = view.findViewById<Button>(R.id.btnMarkCompleted)
        val btnDeleteClimb = view.findViewById<Button>(R.id.btnDeleteClimb)

        val climbId = arguments?.getInt("climbId") ?: return
        val boardId = arguments?.getInt("boardId") ?: return

        val db = AppDatabase.getDatabase(requireContext())

        lifecycleScope.launch {
            val climb = db.climbDao().getClimbById(climbId)
            val board = db.boardDao().getBoardById(boardId)

            if (climb == null || board == null) return@launch

            var isClimbCompleted = climb.isCompleted

            // Display climb info
            tvClimbName.text = climb.name
            tvClimbGrade.text = "Grade: ${climb.grade}"
            updateCompletionStatus(
                tvCompletionStatus,
                btnMarkCompleted, isClimbCompleted
            )

            // Load board image
            ivBoard.setImageURI(board.imageUri.toUri())

            // Set overlay to view mode
            overlayView.mode = HoldOverlayView.Mode.VIEW

            // Load all holds
            val allHolds = board.holds.split(";").map { pair ->
                val (x, y) = pair.split(",")
                PointF(x.toFloat(), y.toFloat())
            }
            overlayView.setHolds(allHolds)

            // Load selected holds for this climb
            val selectedHolds = climb.selectedHolds.split(";").map { pair ->
                val (x, y) = pair.split(",")
                PointF(x.toFloat(), y.toFloat())
            }
            overlayView.setSelectedHoldPositions(selectedHolds)

            // Mark completed button
            btnMarkCompleted.setOnClickListener {
                lifecycleScope.launch {
                    isClimbCompleted = !isClimbCompleted
                    val updatedClimb = climb.copy(isCompleted = isClimbCompleted)
                    db.climbDao().updateClimb(updatedClimb)
                    updateCompletionStatus(
                        tvCompletionStatus,
                        btnMarkCompleted, isClimbCompleted
                    )
                }
            }

            // Delete button
            btnDeleteClimb.setOnClickListener {
                showDeleteConfirmation(db, climb)
            }
        }
    }

    private fun updateCompletionStatus(
        tvStatus: TextView,
        btnMarkCompleted: Button,
        isCompleted: Boolean
    ) {
        if (isCompleted) {
            tvStatus.text = "Completed"
            tvStatus.setTextColor(
                resources.getColor(android.R.color.holo_green_dark, null))
            btnMarkCompleted.text = "Mark as Not Completed"
        } else {
            tvStatus.text = "Not Completed"
            tvStatus.setTextColor(
                resources.getColor(android.R.color.darker_gray, null))
            btnMarkCompleted.text = "Mark as Completed"
        }
    }

    private fun showDeleteConfirmation(db: AppDatabase, climb: Climb) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Climb")
            .setMessage("Are you sure you want to delete '${climb.name}'? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.climbDao().deleteClimb(climb)
                    findNavController().popBackStack()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}