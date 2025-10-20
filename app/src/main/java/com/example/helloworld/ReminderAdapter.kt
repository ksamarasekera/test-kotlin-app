package com.example.helloworld

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import java.text.SimpleDateFormat
import java.util.*

class ReminderAdapter(
    private val onCheckboxClicked: (Reminder) -> Unit,
    private val onDeleteClicked: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ReminderViewHolder>(ReminderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkboxComplete: MaterialCheckBox = itemView.findViewById(R.id.checkboxComplete)
        private val textTitle: TextView = itemView.findViewById(R.id.textTitle)
        private val textDescription: TextView = itemView.findViewById(R.id.textDescription)
        private val textReminderTime: TextView = itemView.findViewById(R.id.textReminderTime)
        private val buttonDelete: MaterialButton = itemView.findViewById(R.id.buttonDelete)

        fun bind(reminder: Reminder) {
            textTitle.text = reminder.title
            textDescription.text = reminder.description
            checkboxComplete.isChecked = reminder.isCompleted

            // Format and display reminder time
            if (reminder.reminderTime != null) {
                val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
                textReminderTime.text = dateFormat.format(Date(reminder.reminderTime))
                textReminderTime.visibility = View.VISIBLE
            } else {
                textReminderTime.visibility = View.GONE
            }

            // Hide description if empty
            if (reminder.description.isEmpty()) {
                textDescription.visibility = View.GONE
            } else {
                textDescription.visibility = View.VISIBLE
            }

            // Apply strike-through effect for completed reminders
            if (reminder.isCompleted) {
                textTitle.paintFlags = textTitle.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                textTitle.paintFlags = textTitle.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            checkboxComplete.setOnClickListener {
                onCheckboxClicked(reminder)
            }

            buttonDelete.setOnClickListener {
                onDeleteClicked(reminder)
            }
        }
    }

    class ReminderDiffCallback : DiffUtil.ItemCallback<Reminder>() {
        override fun areItemsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem == newItem
        }
    }
}
