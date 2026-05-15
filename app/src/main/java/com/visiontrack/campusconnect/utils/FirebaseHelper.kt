package com.visiontrack.campusconnect.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.visiontrack.campusconnect.models.Assignment
import com.visiontrack.campusconnect.models.Company
import com.visiontrack.campusconnect.models.User

class FirebaseHelper {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun getCurrentUserUid(): String? {
        return auth.currentUser?.uid
    }

    fun logout() {
        auth.signOut()
    }

    // Assumes completion handlers for simplicity in activities
}
