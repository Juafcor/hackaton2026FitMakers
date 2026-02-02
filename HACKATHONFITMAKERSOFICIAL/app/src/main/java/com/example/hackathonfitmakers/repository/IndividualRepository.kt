package com.example.hackathonfitmakers.repository

import com.example.hackathonfitmakers.R
import com.example.hackathonfitmakers.model.Exercise
import com.example.hackathonfitmakers.utils.FirestoreHelper

class IndividualRepository {

    fun getExercisesForDay(day: String, onSuccess: (List<Exercise>) -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.getExercisesForDay(day, onSuccess = { exercisesData ->
            val listaEjercicios = mutableListOf<Exercise>()
            
            // Listas de recursos locales estáticos
            val availableVideos = listOf(
                R.raw.ejercicio02,
                R.raw.ejercicio01
            )
            val availableImages = listOf(
                R.drawable.capturavideo,
                R.drawable.capturavideo2,
                R.drawable.capturavideo3,
                R.drawable.capturavideo4,
                R.drawable.capturavideo5,
                R.drawable.capturavideo6
            )

            for ((index, data) in exercisesData.withIndex()) {
                 val title = data["titulo"] as? String ?: "Ejercicio"
                 val desc = data["descripcion"] as? String ?: ""
                 
                 val videoResId = availableVideos[index % availableVideos.size]
                 val imageResId = availableImages[index % availableImages.size]
                 
                 listaEjercicios.add(Exercise(title, desc, videoResId, imageResId))
            }
            onSuccess(listaEjercicios)

        }, onFailure = onFailure)
    }

    fun seedExercises(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.seedExercises(onSuccess, onFailure)
    }
}
