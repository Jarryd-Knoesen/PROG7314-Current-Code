package com.example.prog7314_mobile_app_v2.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.prog7314_mobile_app_v2.RoomDB.BaseRepository
import kotlinx.coroutines.launch

abstract class BaseViewModel<T>(
    application: Application
) : AndroidViewModel(application) {

    protected abstract val repository: BaseRepository<T>

    private val _items = MutableLiveData<List<T>>()
    val items: LiveData<List<T>> get() = _items

    fun loadAll() {
        viewModelScope.launch {
            val data = repository.getAll()
            _items.postValue(data)
        }
    }

    fun refresh(newData: List<T>) {
        viewModelScope.launch {
            repository.refreshData(newData)
            loadAll()
        }
    }
}