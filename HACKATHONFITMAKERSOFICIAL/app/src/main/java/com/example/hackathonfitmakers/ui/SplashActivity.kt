package com.example.hackathonfitmakers.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.example.hackathonfitmakers.R
import androidx.appcompat.app.AppCompatDelegate

/**
 * SPLASH (animacion)
 * ----------------------------
 * Gestiona la primera impresión de la app.
 * Configura el tema global y reproduce la intro antes de dar paso al Login.
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. CONFIGURACIÓN DE TEMA
        // Fuerzo el modo claro para asegurar consistencia en los colores de la marca,
        // independientemente de la configuración del dispositivo del usuario.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        setContentView(R.layout.activity_splash)

        val videoView = findViewById<VideoView>(R.id.videoViewSplash)

        // 2. CARGA DE RECURSOS
        // URI para acceder al video almacenado en la carpeta 'res/raw'.
        // Uso 'packageName' para que la ruta sea dinámica y no falle si cambiamos el nombre del paquete.
        val videoPath = "android.resource://${packageName}/${R.raw.logo_animado}"
        // android.resource:// dentro de los archivos instalados de este proyecto
        //${...} es para meter variables "package name" es de este proyecto x defecto
        // y R.raw.logo_animado la ruta del video en raw
        val uri = Uri.parse(videoPath)
        videoView.setVideoURI(uri)

        // 3. GESTIÓN DE EVENTOS

        // Listener de éxito: Cuando el video termina normalmente, vamos al Login.
        videoView.setOnCompletionListener {
            goToLogin()
        }

        // Listener de error (Defensive Programming):
        // Si el video falla (formato no soportado, memoria, etc.), no bloqueamos al usuario.
        // Saltamos directamente al Login para asegurar la usabilidad.
        videoView.setOnErrorListener { _, _, _ ->
            goToLogin()
            true // Retornamos true para indicar que hemos manejado el error.
        }

        // Iniciamos la reproducción
        videoView.start()
    }

    /**
     * Función auxiliar para navegar al Login.
     * Encapsula la lógica de transición y limpieza de la actividad.
     */
    private fun goToLogin() {
        // 'isFinishing' evita intentar cambiar de pantalla si la actividad ya se está cerrando.
        if (!isFinishing) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // 4. UX / UI POLISH
            // Aplico una transición de desvanecimiento (Fade In / Fade Out)
            // para que el cambio de pantalla sea suave y estético.
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            // Importante: Cierro esta actividad para sacarla de la "pila" (Back Stack).
            // Así, si el usuario pulsa "Atrás" en el Login, saldrá de la app en vez de volver al video.
            finish()
        }
    }
}