package com.example.hackathonfitmakers.repository

import com.example.hackathonfitmakers.model.User
import com.example.hackathonfitmakers.utils.FirestoreHelper

class LoginRepository {

    fun login(dni: String, pass: String, onSuccess: (User) -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.getUser(dni, onSuccess = { user ->
            if (user.contrasena == pass) {
                onSuccess(user)
            } else {
                onFailure("Contraseña incorrecta")
            }
        }, onFailure = onFailure)
    }

    fun getUser(dni: String, onSuccess: (User) -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.getUser(dni, onSuccess, onFailure)
    }
}
