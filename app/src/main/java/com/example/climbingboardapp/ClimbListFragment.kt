package com.example.climbingboardapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class ClimbListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_climb_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewClimbs)
        val tvEmptyState = view.findViewById<TextView>(R.id.tvEmptyState)

        val adapter = ClimbListAdapter(
            onClimbClick = { climb, boardId ->
                val bundle = Bundle().apply {
                    putInt("climbId", climb.id)
                    putInt("boardId", boardId)
                }
                findNavController().navigate(R.id.action_climbList_to_climbView, bundle)
            },
            onAddClimbClick = { board ->
                val bundle = Bundle().apply {
                    putInt("boardId", board.id)
                    putString("boardName", board.name)
                    putString("imageUri", board.imageUri)
                    putString("holds", board.holds)
                }
                findNavController().navigate(R.id.action_climbList_to_createClimb, bundle)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        loadClimbs(adapter, tvEmptyState)
    }

    override fun onResume() {
        super.onResume()
        val recyclerView = view?.findViewById<RecyclerView>(R.id.recyclerViewClimbs)
        val tvEmptyState = view?.findViewById<TextView>(R.id.tvEmptyState)
        val adapter = recyclerView?.adapter as? ClimbListAdapter
        if (adapter != null && tvEmptyState != null) {
            loadClimbs(adapter, tvEmptyState)
        }
    }

    private fun loadClimbs(adapter: ClimbListAdapter, tvEmptyState: TextView) {
        val db = AppDatabase.getDatabase(requireContext())
        val targetBoardId = arguments?.getInt("boardId", -1) ?: -1
        
        lifecycleScope.launch {
            val boards = if (targetBoardId != -1) {
                db.boardDao().getBoardById(targetBoardId)?.let { listOf(it) } ?: emptyList()
            } else {
                db.boardDao().getAllBoards()
            }
            
            val climbsByBoard = mutableMapOf<Int, List<Climb>>()
            for (board in boards) {
                climbsByBoard[board.id] = db.climbDao().getClimbsForBoard(board.id)
            }
            val totalClimbs = climbsByBoard.values.sumOf { it.size }
            requireActivity().runOnUiThread {
                if (totalClimbs == 0 && (boards.isEmpty() || targetBoardId != -1)) {
                    tvEmptyState.text = if (targetBoardId != -1) "No climbs created for this board yet." else "No boards created yet."
                    tvEmptyState.visibility = View.VISIBLE
                    adapter.submitData(boards, climbsByBoard) // Still submit boards to show headers if we want
                } else {
                    tvEmptyState.visibility = View.GONE
                    adapter.submitData(boards, climbsByBoard)
                }
            }
        }
    }
}