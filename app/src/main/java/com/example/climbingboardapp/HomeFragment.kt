package com.example.climbingboardapp

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {

    override fun onCreateView( //Loads the XML layout and returns it as the visible screen
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        //Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated( //Runs after the layout is ready. Logic for buttons
        view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewBoards)
        val tvEmptyState = view.findViewById<TextView>(R.id.tvEmptyState)
        val btnAddBoard = view.findViewById<Button>(R.id.btnAddBoard)
        //Finds the button using the id

        val adapter = BoardAdapter(
            onBoardClick = { board ->
                val bundle = Bundle().apply {
                    putInt("boardId", board.id)
                }
                findNavController().navigate(R.id.action_home_to_climbList, bundle)
            },
            onDeleteClick = { board ->
                showDeleteConfirmation(board)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAddBoard.setOnClickListener { // When the user clicks this is run
            findNavController().navigate(R.id.action_home_to_addBoard)
            //Switch to the Add Board screen/fragment
        }

        loadBoards(adapter, tvEmptyState)
    }

    override fun onResume() {
        super.onResume()
        val recyclerView = view?.findViewById<RecyclerView>(R.id.recyclerViewBoards)
        val tvEmptyState = view?.findViewById<TextView>(R.id.tvEmptyState)
        val adapter = recyclerView?.adapter as? BoardAdapter
        if (adapter != null && tvEmptyState != null) {
            loadBoards(adapter, tvEmptyState)
        }
    }

    private fun loadBoards(adapter: BoardAdapter, tvEmptyState: TextView) {
        val db = AppDatabase.getDatabase(requireContext())
        lifecycleScope.launch {
            val boards = db.boardDao().getAllBoards()
            val climbCounts = mutableMapOf<Int, Int>()
            for (board in boards) {
                climbCounts[board.id] =
                    db.climbDao().getClimbsForBoard(board.id).size
            }
            requireActivity().runOnUiThread {
                if (boards.isEmpty()) {
                    tvEmptyState.visibility = View.VISIBLE
                } else {
                    tvEmptyState.visibility = View.GONE
                }
                adapter.submitData(boards, climbCounts)
            }
        }
    }

    private fun showDeleteConfirmation(board: Board) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Board")
            .setMessage(
                "Are you sure you want to delete '${board.name}'? "
            )
            .setPositiveButton("Delete") { _, _ ->
                deleteBoard(board)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteBoard(board: Board) {
        val db = AppDatabase.getDatabase(requireContext())
        lifecycleScope.launch {
            val climbs = db.climbDao().getClimbsForBoard(board.id)
            for (climb in climbs) {
                db.climbDao().deleteClimb(climb)
            }
            db.boardDao().deleteBoard(board)
            val recyclerView = view?.findViewById<RecyclerView>(R.id.recyclerViewBoards)
            val tvEmptyState = view?.findViewById<TextView>(R.id.tvEmptyState)
            val adapter = recyclerView?.adapter as? BoardAdapter
            if (adapter != null && tvEmptyState != null) {
                requireActivity().runOnUiThread {
                    loadBoards(adapter, tvEmptyState)
                }
            }
        }
    }

}