package com.example.hackathonfitmakers.repository

import com.example.hackathonfitmakers.R
import com.example.hackathonfitmakers.model.Event
import com.example.hackathonfitmakers.utils.FirestoreHelper

class CommunityRepository {

    fun getEvents(userDni: String, onSuccess: (List<Event>) -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.getCommunityEvents(onSuccess = { eventsData ->
            FirestoreHelper.getUserCommunityRelations(userDni, onSuccess = { joinedIds ->
                val eventList = mutableListOf<Event>()
                for (data in eventsData) {
                    val id = data["id"] as? String ?: ""
                    val title = data["titulo"] as? String ?: "Sin Título"
                    val date = data["fecha"] as? String ?: "Sin Fecha"
                    val desc = data["mensaje"] as? String ?: "Sin Descripción"
                    val location = "Comunidad FitMakers"
                    
                    val isJoined = joinedIds.contains(id)
                    val imageResId = R.drawable.gente_corriendo

                    eventList.add(Event(id, title, date, location, desc, imageResId, isJoined))
                }
                onSuccess(eventList)
            }, onFailure = onFailure)
        }, onFailure = onFailure)
    }

    fun joinEvent(dni: String, eventId: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.joinEvent(dni, eventId, onSuccess, onFailure)
    }

    fun leaveEvent(dni: String, eventId: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.leaveEvent(dni, eventId, onSuccess, onFailure)
    }

    fun getEventParticipants(eventId: String, onSuccess: (List<String>) -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.getEventParticipants(eventId, onSuccess, onFailure)
    }
}
