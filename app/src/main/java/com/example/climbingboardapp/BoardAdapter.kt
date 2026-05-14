package com.example.climbingboardapp

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BoardAdapter(
    private val onBoardClick: (Board) -> Unit,
    private val onDeleteClick: (Board) -> Unit
) : RecyclerView.Adapter<BoardAdapter.BoardViewHolder>() {

    private val boards = mutableListOf<Board>()
    private val climbCounts = mutableMapOf<Int, Int>()

    fun submitData(newBoards: List<Board>, counts: Map<Int, Int>) {
        boards.clear()
        boards.addAll(newBoards)
        climbCounts.clear()
        climbCounts.putAll(counts)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_board, parent, false)
        return BoardViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
        holder.bind(boards[position])
    }

    override fun getItemCount() = boards.size

    inner class BoardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(board: Board) {
            itemView.findViewById<TextView>(R.id.tvBoardName).text = board.name
            val count = climbCounts[board.id] ?: 0
            itemView.findViewById<TextView>(R.id.tvBoardClimbCount).text =
                "$count ${if (count == 1) "climb" else "climbs"}"
            itemView.findViewById<ImageView>(R.id.ivBoardThumbnail)
                .setImageURI(Uri.parse(board.imageUri))
            itemView.setOnClickListener { onBoardClick(board) }
            itemView.findViewById<Button>(R.id.btnDeleteBoard).setOnClickListener {
                onDeleteClick(board)
            }
        }
    }
}