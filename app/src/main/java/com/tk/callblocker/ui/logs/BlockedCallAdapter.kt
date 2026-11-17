package com.tk.callblocker.ui.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tk.callblocker.databinding.ItemBlockedCallBinding

class BlockedCallAdapter : ListAdapter<BlockedCallItem, BlockedCallAdapter.ViewHolder>(ItemDiffCallback) {
    class ViewHolder(
        private val binding: ItemBlockedCallBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BlockedCallItem) {
            binding.blockedCallTextNumber.text = item.number
            binding.blockedCallTextTimestamp.text = item.formattedTimestamp
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val binding = ItemBlockedCallBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    private object ItemDiffCallback : DiffUtil.ItemCallback<BlockedCallItem>() {
        override fun areItemsTheSame(
            oldItem: BlockedCallItem,
            newItem: BlockedCallItem,
        ) = oldItem == newItem

        override fun areContentsTheSame(
            oldItem: BlockedCallItem,
            newItem: BlockedCallItem,
        ) = oldItem == newItem
    }
}
