package com.example.climbingboardapp

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ClimbListAdapter(
    private val onClimbClick: (Climb, Int) -> Unit,
    private val onAddClimbClick: (Board) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_BOARD_HEADER = 0
        const val TYPE_CLIMB = 1
    }

    private val items = mutableListOf<ListItem>()

    sealed class ListItem {
        data class BoardHeader(val board: Board, val climbCount: Int) : ListItem()
        data class ClimbItem(val climb: Climb, val boardId: Int) : ListItem()
    }

    fun submitData(boards: List<Board>, climbsByBoard: Map<Int, List<Climb>>) {
        items.clear()
        for (board in boards) {
            val climbs = climbsByBoard[board.id] ?: emptyList()
            items.add(ListItem.BoardHeader(board, climbs.size))
            for (climb in climbs) {
                items.add(ListItem.ClimbItem(climb, board.id))
            }
        }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is ListItem.BoardHeader -> TYPE_BOARD_HEADER
            is ListItem.ClimbItem -> TYPE_CLIMB
        }
    }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_BOARD_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_board_header, parent, false)
                BoardHeaderViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_climb, parent, false)
                ClimbViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ListItem.BoardHeader -> (holder as BoardHeaderViewHolder).bind(item)
            is ListItem.ClimbItem -> (holder as ClimbViewHolder).bind(item)
        }
    }

    inner class BoardHeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        @SuppressLint("SetTextI18n")
        fun bind(item: ListItem.BoardHeader) {
            itemView.findViewById<TextView>(R.id.tvBoardHeaderName).text = item.board.name
            itemView.findViewById<TextView>(R.id.tvBoardHeaderCount).text =
                "${item.climbCount} ${if (item.climbCount == 1) "climb" else "climbs"}"
            itemView.findViewById<View>(R.id.btnAddClimb).setOnClickListener {
                onAddClimbClick(item.board)
            }
        }
    }

    inner class ClimbViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(item: ListItem.ClimbItem) {
            itemView.findViewById<TextView>(R.id.tvClimbItemName).text = item.climb.name
            itemView.findViewById<TextView>(R.id.tvClimbItemGrade).text = item.climb.grade
            val tvCompleted = itemView.findViewById<TextView>(R.id.tvClimbItemCompleted)
            tvCompleted.visibility = if (item.climb.isCompleted) View.VISIBLE else View.GONE
            itemView.setOnClickListener {
                onClimbClick(item.climb, item.boardId)
            }
        }
    }
}