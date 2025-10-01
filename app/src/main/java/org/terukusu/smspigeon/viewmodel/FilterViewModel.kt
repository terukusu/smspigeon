package org.terukusu.smspigeon.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.terukusu.smspigeon.data.AppDatabase
import org.terukusu.smspigeon.data.model.SmsFilter

class FilterViewModel(application: Application) : AndroidViewModel(application) {
    private val filterDao = AppDatabase.getDatabase(application).smsFilterDao()

    val allFilters: LiveData<List<SmsFilter>> = filterDao.getAllFilters()

    fun insert(filter: SmsFilter) = viewModelScope.launch {
        filterDao.insert(filter)
    }

    fun update(filter: SmsFilter) = viewModelScope.launch {
        filterDao.update(filter.copy(updatedAt = System.currentTimeMillis()))
    }

    fun delete(filter: SmsFilter) = viewModelScope.launch {
        filterDao.delete(filter)
    }

    fun setEnabled(id: Long, enabled: Boolean) = viewModelScope.launch {
        filterDao.setEnabled(id, enabled)
    }

    fun updatePriority(id: Long, priority: Int) = viewModelScope.launch {
        filterDao.updatePriority(id, priority)
    }
}