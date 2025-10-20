package com.example.helloworld

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val viewModel: ReminderViewModel by viewModels()
    private lateinit var activeAdapter: ReminderAdapter
    private lateinit var completedAdapter: ReminderAdapter
    private lateinit var notificationHelper: NotificationHelper

    private lateinit var activeRecyclerView: RecyclerView
    private lateinit var completedRecyclerView: RecyclerView
    private lateinit var emptyActiveView: TextView
    private lateinit var emptyCompletedView: TextView

    private var selectedDateTime: Calendar? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "Notification permission is required for reminders", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        notificationHelper = NotificationHelper(this)
        requestNotificationPermission()

        setupRecyclerViews()
        setupFab()
        observeReminders()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun setupRecyclerViews() {
        activeRecyclerView = findViewById(R.id.activeRemindersRecyclerView)
        completedRecyclerView = findViewById(R.id.completedRemindersRecyclerView)
        emptyActiveView = findViewById(R.id.emptyActiveView)
        emptyCompletedView = findViewById(R.id.emptyCompletedView)

        activeAdapter = ReminderAdapter(
            onCheckboxClicked = { reminder ->
                viewModel.toggleComplete(reminder)
                if (!reminder.isCompleted && reminder.reminderTime != null) {
                    // Cancel notification when marking as complete
                    notificationHelper.cancelNotification(reminder.id)
                }
            },
            onDeleteClicked = { reminder ->
                viewModel.delete(reminder)
                if (reminder.reminderTime != null) {
                    notificationHelper.cancelNotification(reminder.id)
                }
                Toast.makeText(this, "Reminder deleted", Toast.LENGTH_SHORT).show()
            }
        )

        completedAdapter = ReminderAdapter(
            onCheckboxClicked = { reminder ->
                viewModel.toggleComplete(reminder)
            },
            onDeleteClicked = { reminder ->
                viewModel.delete(reminder)
                Toast.makeText(this, "Reminder deleted", Toast.LENGTH_SHORT).show()
            }
        )

        activeRecyclerView.apply {
            adapter = activeAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        completedRecyclerView.apply {
            adapter = completedAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupFab() {
        val fab = findViewById<FloatingActionButton>(R.id.fabAddReminder)
        fab.setOnClickListener {
            showAddReminderDialog()
        }
    }

    private fun observeReminders() {
        viewModel.activeReminders.observe(this) { reminders ->
            activeAdapter.submitList(reminders)
            if (reminders.isEmpty()) {
                emptyActiveView.visibility = View.VISIBLE
                activeRecyclerView.visibility = View.GONE
            } else {
                emptyActiveView.visibility = View.GONE
                activeRecyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.completedReminders.observe(this) { reminders ->
            completedAdapter.submitList(reminders)
            if (reminders.isEmpty()) {
                emptyCompletedView.visibility = View.VISIBLE
                completedRecyclerView.visibility = View.GONE
            } else {
                emptyCompletedView.visibility = View.GONE
                completedRecyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun showAddReminderDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_reminder, null)
        val editTitle = dialogView.findViewById<TextInputEditText>(R.id.editTitle)
        val editDescription = dialogView.findViewById<TextInputEditText>(R.id.editDescription)
        val buttonSelectDate = dialogView.findViewById<MaterialButton>(R.id.buttonSelectDate)
        val buttonSelectTime = dialogView.findViewById<MaterialButton>(R.id.buttonSelectTime)
        val textSelectedDateTime = dialogView.findViewById<TextView>(R.id.textSelectedDateTime)
        val buttonSave = dialogView.findViewById<MaterialButton>(R.id.buttonSave)
        val buttonCancel = dialogView.findViewById<MaterialButton>(R.id.buttonCancel)

        selectedDateTime = null

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        buttonSelectDate.setOnClickListener {
            showDatePicker { calendar ->
                selectedDateTime = calendar
                showTimePicker { updatedCalendar ->
                    selectedDateTime = updatedCalendar
                    updateDateTimeDisplay(textSelectedDateTime, updatedCalendar)
                }
            }
        }

        buttonSelectTime.setOnClickListener {
            if (selectedDateTime == null) {
                selectedDateTime = Calendar.getInstance()
            }
            showTimePicker { calendar ->
                selectedDateTime = calendar
                updateDateTimeDisplay(textSelectedDateTime, calendar)
            }
        }

        buttonSave.setOnClickListener {
            val title = editTitle.text.toString().trim()
            val description = editDescription.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val reminder = Reminder(
                title = title,
                description = description,
                reminderTime = selectedDateTime?.timeInMillis
            )

            viewModel.insert(reminder) { reminderId ->
                if (selectedDateTime != null && selectedDateTime!!.timeInMillis > System.currentTimeMillis()) {
                    notificationHelper.scheduleNotification(
                        reminderId,
                        title,
                        description,
                        selectedDateTime!!.timeInMillis
                    )
                    Toast.makeText(this, "Reminder added with notification", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Reminder added", Toast.LENGTH_SHORT).show()
                }
            }

            dialog.dismiss()
        }

        buttonCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDatePicker(onDateSelected: (Calendar) -> Unit) {
        val calendar = selectedDateTime ?: Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                onDateSelected(calendar)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(onTimeSelected: (Calendar) -> Unit) {
        val calendar = selectedDateTime ?: Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                onTimeSelected(calendar)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeDisplay(textView: TextView, calendar: Calendar) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        textView.text = "Reminder: ${dateFormat.format(calendar.time)}"
        textView.visibility = View.VISIBLE
    }
}
