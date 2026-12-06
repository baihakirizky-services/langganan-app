package com.baihaki.langganan

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Mengubah error dari Firebase menjadi pesan bahasa Indonesia yang mudah dipahami.
object PesanError {

    fun dariFirebase(error: Exception): Int {
        return when (error) {
            is FirebaseNetworkException -> R.string.error_network
            is FirebaseAuthUserCollisionException -> R.string.error_email_used
            is FirebaseAuthWeakPasswordException -> R.string.error_weak_password
            is FirebaseAuthInvalidUserException -> R.string.error_wrong_credentials
            is FirebaseAuthInvalidCredentialsException -> R.string.error_wrong_credentials
            is FirebaseTooManyRequestsException -> R.string.error_too_many
            else -> R.string.error_unknown
        }
    }
}
