package com.example.hackathonfitmakers.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide // Importamos la librería para gestionar imágenes/GIFs
import com.example.hackathonfitmakers.R

/**
 * PÁGINA PRINCIPAL
 * ------------------------------
 * Esta clase actúa como el menú central de la aplicación.
 * Mi trabajo aquí consiste en gestionar la navegación hacia los distintos módulos
 * y la integración de elementos visuales dinámicos.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. VINCULACIÓN DE VISTAS
        // Localizo los elementos visuales (CardViews) del XML para darles funcionalidad.
        val btnIndividual = findViewById<View>(R.id.btnIndividual)
        val btnCommunity = findViewById<View>(R.id.btnCommunity)
        val btnAI = findViewById<View>(R.id.btnAI)
        val btnWeb = findViewById<View>(R.id.btnWeb)
        val ivAiLogo = findViewById<ImageView>(R.id.ivAiLogo)

        // 2. NAVEGACIÓN INTERNA (Intents Explícitos)
        // Configuro los botones que llevan a otras pantallas dentro de nuestra propia app.

        // Plan Individual
        btnIndividual.setOnClickListener {
            val intent = Intent(this, IndividualActivity::class.java)
            startActivity(intent)
        }

        // Comunidad
        btnCommunity.setOnClickListener {
            val intent = Intent(this, CommunityActivity::class.java)
            startActivity(intent)
        }

        // Chatbot IA
        btnAI.setOnClickListener {
            val intent = Intent(this, IaActivity::class.java)
            startActivity(intent)
        }

        // 3. INTEGRACIÓN DE LIBRERÍA EXTERNA (UI)
        // Utilizo la librería Glide para cargar el GIF animado del robot.
        Glide.with(this)
            .load(R.drawable.robot_animacion)
            .into(ivAiLogo)

        // 4. NAVEGACIÓN EXTERNA
        // Configuro este botón para abrir el navegador web del móvil
        btnWeb.setOnClickListener {
            val url = "https://web.mmolinero.cloud/" //url hardcodeada

            // Uso ACTION_VIEW para decirle al sistema operativo que queremos "ver" la URL.
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        }
    }
}