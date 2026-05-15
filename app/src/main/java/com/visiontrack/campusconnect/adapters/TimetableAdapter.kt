package com.visiontrack.campusconnect.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.visiontrack.campusconnect.databinding.ItemTimetableBinding
import com.visiontrack.campusconnect.models.Timetable

class TimetableAdapter(
    private val timetables: List<Timetable>,
    private val onEditClick: (Timetable) -> Unit,
    private val onDeleteClick: (Timetable) -> Unit
) : RecyclerView.Adapter<TimetableAdapter.TimetableViewHolder>() {

    inner class TimetableViewHolder(val binding: ItemTimetableBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimetableViewHolder {
        val binding = ItemTimetableBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TimetableViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimetableViewHolder, position: Int) {
        val timetable = timetables[position]
        with(holder.binding) {
            tvTitle.text = timetable.title
            tvDayOrDate.text = timetable.dayOrDate
            tvTime.text = timetable.time
            
            btnEdit.setOnClickListener { onEditClick(timetable) }
            btnDelete.setOnClickListener { onDeleteClick(timetable) }
        }
    }

    override fun getItemCount(): Int = timetables.size
}
