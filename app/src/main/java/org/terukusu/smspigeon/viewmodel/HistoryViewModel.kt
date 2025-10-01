package org.terukusu.smspigeon.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import org.terukusu.smspigeon.data.AppDatabase
import org.terukusu.smspigeon.data.model.SmsLog

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val smsLogDao = AppDatabase.getDatabase(application).smsLogDao()

    val forwardedLogs: LiveData<List<SmsLog>> = smsLogDao.getForwardedLogs()
}
