package com.example.hackathonfitmakers.repository

import com.example.hackathonfitmakers.model.User
import com.example.hackathonfitmakers.utils.FirestoreHelper

class RegisterRepository {
    fun registerUser(user: User, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirestoreHelper.addUser(user, onSuccess, onFailure)
    }
}
