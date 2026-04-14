package com.niraj.helpnetai.data.repository

import com.niraj.helpnetai.data.model.EmergencyContact
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ContactsRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private fun getContactsCollection() =
        auth.currentUser?.let { user ->
            firestore.collection("users").document(user.uid).collection("emergency_contacts")
        }

    fun addContact(
        contact: EmergencyContact,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val collection = getContactsCollection() ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        val docRef = collection.document()
        val contactWithId = contact.copy(id = docRef.id)
        docRef.set(contactWithId.toMap())
            .addOnSuccessListener { onSuccess(docRef.id) }
            .addOnFailureListener { onFailure(it) }
    }

    fun getContacts(
        onSuccess: (List<EmergencyContact>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val collection = getContactsCollection() ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        collection.orderBy("addedAt", Query.Direction.DESCENDING).get()
            .addOnSuccessListener { snapshot ->
                val contacts = snapshot.documents.mapNotNull { doc ->
                    doc.data?.let { data ->
                        EmergencyContact.fromMap(data, doc.id)
                    }
                }
                onSuccess(contacts)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun listenToContacts(
        onUpdate: (List<EmergencyContact>) -> Unit,
        onError: (Exception) -> Unit
    ) = getContactsCollection()?.orderBy("addedAt", Query.Direction.DESCENDING)
        ?.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }
            val contacts = snapshot?.documents?.mapNotNull { doc ->
                doc.data?.let { data ->
                    EmergencyContact.fromMap(data, doc.id)
                }
            } ?: emptyList()
            onUpdate(contacts)
        }

    fun deleteContact(
        contactId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val collection = getContactsCollection() ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        collection.document(contactId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun updateContact(
        contact: EmergencyContact,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val collection = getContactsCollection() ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        collection.document(contact.id).set(contact.toMap())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
