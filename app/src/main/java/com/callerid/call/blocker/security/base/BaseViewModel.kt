package com.callerid.call.blocker.security.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job

open class BaseViewModel : ViewModel() {
    private var job: Job = Job()
    protected var scope = CoroutineScope(Dispatchers.IO + job)

    private val _loading: MutableLiveData<Boolean> = MutableLiveData()
    val loading: LiveData<Boolean> get() = _loading

    private val _title: MutableLiveData<String> = MutableLiveData()
    val title: LiveData<String> get() = _title

    fun setTitle(title: String) {
        this._title.value = title
    }

    fun showLoading(isShow: Boolean) {
        _loading.value = isShow
    }

    fun cancel() {
        job.cancel()
    }
}