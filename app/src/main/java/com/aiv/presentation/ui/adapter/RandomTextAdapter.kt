package com.aiv.presentation.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aiv.R
import com.aiv.domain.model.RandomTextItem

class RandomTextAdapter(
    private val onDeleteClick: (RandomTextItem) -> Unit = {}
) : RecyclerView.Adapter<RandomTextAdapter.RandomTextViewHolder>() {

    private var items: List<RandomTextItem> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun updateItems(newItems: List<RandomTextItem>) {
        items = newItems
        notifyDataSetChanged()
    }
    
    fun addItemAtTop(newItem: RandomTextItem) {
        val mutableItems = items.toMutableList()
        mutableItems.add(0, newItem)
        items = mutableItems
        notifyItemInserted(0)
    }
    
    fun removeItem(item: RandomTextItem) {
        val position = items.indexOfFirst { it.id == item.id }
        if (position != -1) {
            val mutableItems = items.toMutableList()
            mutableItems.removeAt(position)
            items = mutableItems
            notifyItemRemoved(position)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RandomTextViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_random_text, parent, false)
        return RandomTextViewHolder(view)
    }

    override fun onBindViewHolder(holder: RandomTextViewHolder, position: Int) {
        holder.bind(items[position])
    }



    inner class RandomTextViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textValue: TextView = itemView.findViewById(R.id.tv_text_value)
        private val textLength: TextView = itemView.findViewById(R.id.tv_text_length)
        private val textCreated: TextView = itemView.findViewById(R.id.tv_text_created)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.btn_delete)

        fun bind(item: RandomTextItem) {
            textValue.text = item.getPreviewText()
            textLength.text = "Length: ${item.length}"

            textCreated.text = item.getFormattedDate()

            deleteButton.setOnClickListener { onDeleteClick(item) }
        }
    }
}
