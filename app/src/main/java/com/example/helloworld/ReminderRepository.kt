package com.example.helloworld

import androidx.lifecycle.LiveData

class ReminderRepository(private val reminderDao: ReminderDao) {

    val activeReminders: LiveData<List<Reminder>> = reminderDao.getActiveReminders()
    val completedReminders: LiveData<List<Reminder>> = reminderDao.getCompletedReminders()

    suspend fun insert(reminder: Reminder): Long {
        return reminderDao.insert(reminder)
    }

    suspend fun update(reminder: Reminder) {
        reminderDao.update(reminder)
    }

    suspend fun delete(reminder: Reminder) {
        reminderDao.delete(reminder)
    }

    suspend fun deleteById(id: Long) {
        reminderDao.deleteById(id)
    }

    suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getReminderById(id)
    }
}
