package com.example.helloworld

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReminderRepository
    val activeReminders: LiveData<List<Reminder>>
    val completedReminders: LiveData<List<Reminder>>

    init {
        val reminderDao = ReminderDatabase.getDatabase(application).reminderDao()
        repository = ReminderRepository(reminderDao)
        activeReminders = repository.activeReminders
        completedReminders = repository.completedReminders
    }

    fun insert(reminder: Reminder, onInserted: ((Long) -> Unit)? = null) = viewModelScope.launch {
        val id = repository.insert(reminder)
        onInserted?.invoke(id)
    }

    fun update(reminder: Reminder) = viewModelScope.launch {
        repository.update(reminder)
    }

    fun delete(reminder: Reminder) = viewModelScope.launch {
        repository.delete(reminder)
    }

    fun toggleComplete(reminder: Reminder) = viewModelScope.launch {
        repository.update(reminder.copy(isCompleted = !reminder.isCompleted))
    }
}
