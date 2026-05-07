package com.cyberdetective.app.data.repository

import com.cyberdetective.app.data.model.Case
import com.cyberdetective.app.data.model.SampleCases
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object CaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("cases")

    /**
     * Attaches a real-time listener on the cases collection ordered by orderIndex.
     * Teacher-created cases appear automatically to students.
     * Returns the ListenerRegistration so the caller (ViewModel) can remove it in onCleared().
     */
    fun listenCases(onUpdate: (List<Case>) -> Unit): ListenerRegistration {
        return collection.orderBy("orderIndex")
            .addSnapshotListener { snapshot, error ->
                // Silently ignore permission / network errors — just deliver what we have
                if (error != null) return@addSnapshotListener
                val cases = snapshot?.toObjects(Case::class.java) ?: emptyList()
                onUpdate(cases)   // always notify, even if empty
            }
    }

    /**
     * Checks if the cases collection is empty. If so, seeds all SampleCases.
     * Called once at app startup from SplashActivity.
     */
    fun seedIfEmpty(onDone: () -> Unit) {
        collection.limit(1).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    seedCases(onDone)
                } else {
                    onDone()
                }
            }
            .addOnFailureListener { onDone() }
    }

    private fun seedCases(onDone: () -> Unit) {
        val cases = SampleCases.getCases()
        val batch = db.batch()
        cases.forEachIndexed { index, case ->
            // Ensure proper orderIndex for consistent ordering
            val seededCase = case.copy(orderIndex = index)
            batch.set(collection.document(case.id), seededCase)
        }
        batch.commit()
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }
}
