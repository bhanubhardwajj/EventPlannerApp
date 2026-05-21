package com.deakin.eventplanner.data

import androidx.lifecycle.LiveData

class EventRepository(private val dao: EventDao) {

    val allEvents: LiveData<List<Event>> = dao.getAllEvents()

    suspend fun getById(id: Long): Event? = dao.getEventById(id)

    suspend fun add(event: Event): Long = dao.insert(event)

    suspend fun update(event: Event) = dao.update(event)

    suspend fun delete(event: Event) = dao.delete(event)
}
