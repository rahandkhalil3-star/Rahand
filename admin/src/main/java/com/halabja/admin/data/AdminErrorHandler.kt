package com.halabja.admin.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleAdminFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String
) {
    if (error is CancellationException) throw error
    val user = Firebase.auth.currentUser
    val payload = buildString {
        append("AdminFirestore Error [")
        append(operationType.name)
        append("] on ")
        append(path)
        append(" | uid=")
        append(user?.uid ?: "none")
        append(" | email=")
        append(user?.email ?: "none")
        append(" | verified=")
        append(user?.isEmailVerified ?: false)
        append(" | error=")
        append(error.localizedMessage ?: error.message ?: "unknown")
    }
    Log.e("HalabjaAdminFirestore", payload, error)
}
