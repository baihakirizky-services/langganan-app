package com.baihaki.langganan

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

// Tempat data langganan disimpan di Firestore.
// Setiap pengguna punya foldernya sendiri:  users / {id pengguna} / langganan
object Database {

    fun koleksiLangganan(): CollectionReference {
        val idPengguna = FirebaseAuth.getInstance().currentUser!!.uid
        return FirebaseFirestore.getInstance()
            .collection("users")
            .document(idPengguna)
            .collection("langganan")
    }
}
