package com.example.hackathonfitmakers.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hackathonfitmakers.R
import com.example.hackathonfitmakers.adapter.EventAdapter
import com.example.hackathonfitmakers.model.Event
import com.example.hackathonfitmakers.repository.CommunityRepository

/**
 * Pantalla de Comunidad.
 * Aquí mostramos eventos sociales (carreras, quedadas...) y el usuario puede apuntarse.
 */
class CommunityActivity : AppCompatActivity() {

    private lateinit var rvEvents: RecyclerView
    private lateinit var eventAdapter: EventAdapter
    private var eventList = mutableListOf<Event>()
    
    // Inyectamos el repositorio
    private val repository = CommunityRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_community)

        // Botón Volver
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        // Configuramos la lista
        rvEvents = findViewById(R.id.rvEvents)
        rvEvents.layoutManager = LinearLayoutManager(this)

        // Empezamos a cargar datos
        loadEventsFromFirestore()
    }

    /**
     * Carga la lista de eventos desde el Repositorio.
     */
    private fun loadEventsFromFirestore() {
        // Obtenemos el usuario actual
        val prefs = getSharedPreferences("BiometricPrefs", MODE_PRIVATE)
        val currentUserDni = prefs.getString("current_user_dni", "") ?: ""

        if (currentUserDni.isEmpty()) {
            Toast.makeText(this, "Error de sesión: Por favor inicia sesión de nuevo", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        repository.getEvents(currentUserDni, onSuccess = { events ->
            eventList.clear()
            eventList.addAll(events)

            // Creamos el adaptador y definimos qué pasa al pulsar un evento
            eventAdapter = EventAdapter(eventList) { event, position ->
                showEventDialog(event, position, currentUserDni)
            }
            rvEvents.adapter = eventAdapter
        }, onFailure = { e ->
            Toast.makeText(this, "Error cargando eventos: $e", Toast.LENGTH_SHORT).show()
        })
    }

    /**
     * Muestra una ventana con los detalles del evento y la opción de Apuntarse/Desapuntarse.
     */
    private fun showEventDialog(event: Event, position: Int, userDni: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_event_details, null)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val tvList = dialogView.findViewById<TextView>(R.id.tvParticipantsList)
        val btnAction = dialogView.findViewById<Button>(R.id.btnDialogAction)
        val btnClose = dialogView.findViewById<Button>(R.id.btnCloseDialog)

        tvTitle.text = event.title
        // Actualizamos el color y texto del botón según si ya estás apuntado o no
        updateDialogButton(btnAction, event.isJoined)
        
        // Estado inicial de carga de participantes
        tvList.text = "Cargando participantes..."

        // Consultamos quiénes van a ir
        repository.getEventParticipants(event.id, onSuccess = { names ->
            if (names.isEmpty()) {
                tvList.text = "Participantes:\nNadie se ha apuntado aún."
            } else {
                val formattedList = names.joinToString(separator = "\n") { "- $it" }
                tvList.text = "Participantes:\n$formattedList"
            }
        }, onFailure = {
            tvList.text = "Participantes:\nError al cargar."
        })

        // Acción al pulsar el botón principal (Apuntarse/Salir)
        btnAction.setOnClickListener {
             if (event.isJoined) {
                 // Si ya estoy apuntado, me salgo
                 repository.leaveEvent(userDni, event.id, onSuccess = {
                     event.isJoined = false
                     Toast.makeText(this, "Te has desapuntado.", Toast.LENGTH_SHORT).show()
                     eventAdapter.notifyItemChanged(position) // Actualizamos la lista visual
                     dialog.dismiss()
                 }, onFailure = { e ->
                     Toast.makeText(this, "Error al salir: $e", Toast.LENGTH_SHORT).show()
                 })
             } else {
                 // Si no estoy, me apunto
                 repository.joinEvent(userDni, event.id, onSuccess = {
                     event.isJoined = true
                     Toast.makeText(this, "¡Te has apuntado!", Toast.LENGTH_SHORT).show()
                     eventAdapter.notifyItemChanged(position)
                     dialog.dismiss()
                 }, onFailure = { e ->
                     Toast.makeText(this, "Error al unirse: $e", Toast.LENGTH_SHORT).show()
                 })
             }
        }

        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    /**
     * Cambia el aspecto del botón dependiendo de si el usuario participa o no.
     */
    private fun updateDialogButton(btn: Button, isJoined: Boolean) {
        val orange = androidx.core.content.ContextCompat.getColor(this, R.color.orange)
        val green = androidx.core.content.ContextCompat.getColor(this, R.color.custom_green)

        if (isJoined) {
            btn.text = "Desapuntarse"
            btn.setBackgroundColor(orange)
        } else {
            btn.text = "Apuntarse"
            btn.setBackgroundColor(green)
        }
    }
}