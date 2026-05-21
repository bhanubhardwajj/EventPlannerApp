package com.deakin.eventplanner.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.deakin.eventplanner.data.Event
import com.deakin.eventplanner.databinding.ItemEventBinding
import com.deakin.eventplanner.util.DateUtils

class EventListAdapter(
    private val onClick: (Event) -> Unit,
    private val onDelete: (Event) -> Unit
) : ListAdapter<Event, EventListAdapter.EventViewHolder>(DiffCallback()) {

    inner class EventViewHolder(private val binding: ItemEventBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(event: Event) {
            binding.txtTitle.text = event.title
            binding.txtCategory.text = event.category
            binding.txtLocation.text = if (event.location.isBlank()) "—" else event.location
            binding.txtDateTime.text = DateUtils.formatFull(event.dateTimeMillis)

            binding.root.setOnClickListener { onClick(event) }
            binding.btnDelete.setOnClickListener { onDelete(event) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class DiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Event, newItem: Event) = oldItem == newItem
    }
}
