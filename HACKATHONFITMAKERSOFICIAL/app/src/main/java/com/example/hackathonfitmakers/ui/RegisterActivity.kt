package com.example.hackathonfitmakers.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.hackathonfitmakers.R
import com.example.hackathonfitmakers.model.User
import com.example.hackathonfitmakers.repository.RegisterRepository
import com.example.hackathonfitmakers.utils.BiometricHelper
import org.json.JSONArray

/**
 * REGISTRO
 * --------------------
 * En esta clase gestiono:
 * 1. La lógica del formulario (recogida y limpieza de datos).
 * 2. La integración con el módulo de biometría (JUANFRAN).
 * 3. La creación del objeto 'User'.
 * 4. La subida de datos a Firebase Firestore.
 */
class RegisterActivity : AppCompatActivity() {

    // Helper para la biometría (Módulo externo integrado)
    private lateinit var biometricHelper: BiometricHelper

    // Variable para almacenar el resultado del módulo biométrico temporalmente
    private var capturedVector: String? = null
    private var isRecording = false // Boolean para comprobar si esta grabando la voz o no
    
    // Inyectamos el repositorio
    private val repository = RegisterRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // 1. INICIALIZACIÓN DE VISTAS
        // Localizo todos los inputs del formulario
        val etName = findViewById<EditText>(R.id.etName)
        val etDni = findViewById<EditText>(R.id.etDniRegister)
        val etPassword = findViewById<EditText>(R.id.etPasswordRegister)
        val btnFinish = findViewById<Button>(R.id.btnFinishRegister)
        val btnMic = findViewById<ImageButton>(R.id.btnMicRegister)

        //----------------------------------------------------------------------------------------------------------
        // Inicializo la clase de biometría (JUANFRAN)
        biometricHelper = BiometricHelper(this) { }
        biometricHelper.setup {
            runOnUiThread { Toast.makeText(this, "Sistema de voz listo", Toast.LENGTH_SHORT).show() }
        }

        // 2. GESTIÓN DE HARDWARE (MICRÓFONO) E INTEGRACIÓN
        btnMic.setOnClickListener {
            // Lógica de estado (Toggle): Si ya graba, paramos.
            if (isRecording) {
                biometricHelper.stopListening()
                isRecording = false
                btnMic.setColorFilter(ContextCompat.getColor(this, R.color.dark_blue))
                Toast.makeText(this, "Grabación detenida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // GESTIÓN DE PERMISOS: Compruebo si tengo permiso antes de iniciar
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
                return@setOnClickListener
            }

            // Inicio la grabación visualmente
            isRecording = true
            btnMic.setColorFilter(android.graphics.Color.RED)
            Toast.makeText(this, "Escuchando... Hable ahora.", Toast.LENGTH_SHORT).show()

            // LLAMADA AL MÓDULO BIOMÉTRICO (Callback)
            // Aquí delego el procesamiento de audio. Solo espero el resultado en 'onSpeakerVectorExtracted'.
            biometricHelper.startRecording(object : BiometricHelper.BiometricListener {
                override fun onSpeakerVectorExtracted(vector: String) {
                    // ¡Integración completada! Guardo el dato que me devuelve el módulo.
                    capturedVector = vector

                    // Actualizo la UI en el hilo principal
                    runOnUiThread {
                        isRecording = false
                        btnMic.setColorFilter(ContextCompat.getColor(this@RegisterActivity, R.color.dark_blue))
                        Toast.makeText(this@RegisterActivity, "¡Captura de voz exitosa!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onError(message: String) {
                    // Gestión de errores del módulo externo
                    runOnUiThread {
                        isRecording = false
                        btnMic.setColorFilter(ContextCompat.getColor(this@RegisterActivity, R.color.dark_blue))
                        Toast.makeText(this@RegisterActivity, "Error: $message", Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }

        //-------------------------------------------------------------------------------------------------------------

        // 3. BOTÓN DE REGISTRARSE Y RECOGIDA DE LOS DATOS
        btnFinish.setOnClickListener {
            // Extraigo y limpio los textos (trim para quitar espacios)
            val name = etName.text.toString().trim()
            val dni = etDni.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val weightStr = findViewById<EditText>(R.id.etWeight).text.toString().trim()
            val heightStr = findViewById<EditText>(R.id.etHeight).text.toString().trim()

            // RadioGroup Sexo (seleccionar solo 1)
            val rgSex = findViewById<RadioGroup>(R.id.rgSex)
            val genderStr = when (rgSex.checkedRadioButtonId) {
                R.id.rbMale -> "Hombre"
                R.id.rbFemale -> "Mujer"
                else -> ""
            }

            // Checkbox de patologías
            // Construyo una lista dinámica según lo que marque el usuario
            val cbUpper = findViewById<CheckBox>(R.id.cbUpperBody)
            val cbLower = findViewById<CheckBox>(R.id.cbLowerBody)
            val typePathologies = mutableListOf<String>() // Lista que puede cambiar
            if (cbUpper.isChecked) typePathologies.add("Superior") // Si esta check, se añade
            if (cbLower.isChecked) typePathologies.add("Inferior") // ''

            // Datos de dirección
            val street = findViewById<EditText>(R.id.etAddressStreet).text.toString().trim()
            val num = findViewById<EditText>(R.id.etAddressNum).text.toString().trim()
            val cp = findViewById<EditText>(R.id.etAddressCP).text.toString().trim()

            // VALIDACIÓN: Compruebo campos obligatorios y que la voz haya sido capturada
            if (name.isEmpty() || dni.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor complete Nombre, DNI y Contraseña", Toast.LENGTH_SHORT).show()
            } else if (capturedVector == null) {
                Toast.makeText(this, "Por favor registre su voz primero", Toast.LENGTH_SHORT).show()
            } else {
                // Los datos son correctos, empaqueto los datos en un objeto
                val userToRegister = prepareUserObject(name, dni, password, weightStr, heightStr, genderStr, typePathologies, street, num, cp)

                if (userToRegister != null) {
                    // Muestro los términos y condiciones antes de guardar
                    showTermsDialog(userToRegister)
                }
            }
        }
    }

    /**
     * ESTRUCTURACIÓN DE DATOS
     * Esta función toma todos los datos sueltos del formulario y los convierte
     * en un objeto 'User' válido para nuestra base de datos.
     */
    private fun prepareUserObject(name: String, dni: String, pass: String, weight: String, height: String, sex: String, pathologies: List<String>, street: String, num: String, cp: String): User? {
        val vozList = ArrayList<Float>()
        try {
            // JUANFRAN
            // Conversión de datos: El módulo biométrico devuelve un JSON String.
            // Aquí lo convierto a una lista numérica (Float) para la base de datos.
            val jsonArray = JSONArray(capturedVector)
            for (i in 0 until jsonArray.length()) {
                vozList.add(jsonArray.getDouble(i).toFloat())
            }
        } catch (e: Exception) {
            return null
        }

        // Conversión segura de String a Int
        val peso = weight.toIntOrNull() ?: 0
        val altura = height.toIntOrNull() ?: 0
        val sexoList = if (sex.isNotEmpty()) listOf(sex) else emptyList()

        // Estructura de mapa para dirección (requerimiento de Firebase)
        val residencia = hashMapOf<String, Any>(
            "calle" to street,
            "numero" to num,
            "cp" to cp
        )

        // Retorno el objeto final
        return User(
            dni = dni,
            nombre = name,
            contrasena = pass,
            peso = peso,
            altura = altura,
            sexo = sexoList,
            patologias = pathologies,
            residencia = residencia,
            voz = vozList
        )
    }

    /**
     * GESTIÓN DE DTERMINOS Y CONDICIONES
     * Muestra un popup personalizado obligando a aceptar términos.
     */
    private fun showTermsDialog(user: User) {   
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_terms, null)
        val builder = AlertDialog.Builder(this).setView(dialogView).setCancelable(false)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val cbAccept = dialogView.findViewById<CheckBox>(R.id.cbAcceptTerms)
        val btnAccept = dialogView.findViewById<Button>(R.id.btnAcceptTerms)

        cbAccept.setOnCheckedChangeListener { _, isChecked -> 
            btnAccept.isEnabled = isChecked
            btnAccept.alpha = if (isChecked) 1.0f else 0.4f
        }

        btnAccept.setOnClickListener {
            dialog.dismiss() 
            completeRegistration(user) 
        }
        dialog.show()
    }

    /**
     * CONEXIÓN CON FIREBASE (BACKEND)
     */
    private fun completeRegistration(user: User) {
        repository.registerUser(user,
            onSuccess = {
                Toast.makeText(this, "¡Registro completado!", Toast.LENGTH_LONG).show()

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            },
            onFailure = { errorMsg ->
                Toast.makeText(this, "Error en el registro: $errorMsg", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        biometricHelper.stop() 
    }
}