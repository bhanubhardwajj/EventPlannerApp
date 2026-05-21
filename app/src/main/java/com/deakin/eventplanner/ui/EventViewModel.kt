package com.deakin.eventplanner.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.deakin.eventplanner.data.AppDatabase
import com.deakin.eventplanner.data.Event
import com.deakin.eventplanner.data.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository
    val events: LiveData<List<Event>>

    init {
        val dao = AppDatabase.getInstance(application).eventDao()
        repository = EventRepository(dao)
        events = repository.allEvents
    }

    fun saveEvent(event: Event, onComplete: (Long) -> Unit) {
        viewModelScope.launch(Dispatchers.Main) {
            val newId = withContext(Dispatchers.IO) { repository.add(event) }
            onComplete(newId)
        }
    }

    fun updateEvent(event: Event, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.Main) {
            withContext(Dispatchers.IO) { repository.update(event) }
            onComplete()
        }
    }

    fun deleteEvent(event: Event, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.Main) {
            withContext(Dispatchers.IO) { repository.delete(event) }
            onComplete()
        }
    }

    fun loadEvent(id: Long, onLoaded: (Event?) -> Unit) {
        viewModelScope.launch(Dispatchers.Main) {
            val event = withContext(Dispatchers.IO) { repository.getById(id) }
            onLoaded(event)
        }
    }
}
