package com.cyberdetective.app.data.repository

import com.cyberdetective.app.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object UserRepository {
    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /**
     * Attaches a real-time listener on a user document.
     *
     * When it fires:
     *   • doc exists  → deserialize and emit the real User
     *   • doc missing → emit placeholder built from Firebase Auth so the UI is never blank
     *   • error       → log and emit placeholder (previously the error was swallowed silently)
     */
    fun listenUser(uid: String, onUpdate: (User) -> Unit): ListenerRegistration {
        return db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("UserRepository",
                        "listenUser($uid) failed: ${error.code} – ${error.message}")
                    // Still show a sensible placeholder so the home screen isn't stuck
                    emitAuthPlaceholder(uid, onUpdate)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)
                    if (user != null) {
                        onUpdate(user)
                    } else {
                        android.util.Log.w("UserRepository", "toObject returned null for $uid")
                        emitAuthPlaceholder(uid, onUpdate)
                    }
                } else {
                    // Document not yet written (race between Auth and Firestore write at signup)
                    android.util.Log.d("UserRepository", "Document missing for $uid, using Auth placeholder")
                    emitAuthPlaceholder(uid, onUpdate)
                }
            }
    }

    /** Build a minimal User from Firebase Auth data — never returns "Detective" if name was set. */
    private fun emitAuthPlaceholder(uid: String, onUpdate: (User) -> Unit) {
        val authUser = auth.currentUser ?: return
        // displayName is set by SignupActivity via updateProfile() before Firestore write
        val name = authUser.displayName?.takeIf { it.isNotBlank() }
            ?: authUser.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Detective"
        onUpdate(User(uid = uid, name = name, email = authUser.email ?: ""))
    }

    /** Updates the display name in Firestore (and optionally Firebase Auth). */
    fun updateName(uid: String, newName: String, onDone: (Boolean) -> Unit) {
        db.collection("users").document(uid)
            .update("name", newName)
            .addOnSuccessListener {
                // Keep Auth displayName in sync too
                auth.currentUser?.updateProfile(
                    com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(newName).build()
                )
                onDone(true)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("UserRepository", "updateName failed: ${e.message}")
                onDone(false)
            }
    }
}
