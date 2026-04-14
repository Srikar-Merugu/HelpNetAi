package com.niraj.helpnetai.data.repository

import com.niraj.helpnetai.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    fun loginWithEmail(
        email: String,
        password: String,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                result.user?.let { onSuccess(it) }
                    ?: onFailure(Exception("Login failed: No user returned"))
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun registerWithEmail(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    val profile = UserProfile(
                        uid = user.uid,
                        fullName = fullName,
                        email = email,
                        phone = phone
                    )
                    firestore.collection("users").document(user.uid)
                        .set(profile.toMap())
                        .addOnSuccessListener { onSuccess(user) }
                        .addOnFailureListener { onFailure(it) }
                } else {
                    onFailure(Exception("Registration failed: No user returned"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun signInWithGoogleCredential(
        idToken: String,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    // Check if user profile exists, create if not
                    firestore.collection("users").document(user.uid).get()
                        .addOnSuccessListener { doc ->
                            if (!doc.exists()) {
                                val profile = UserProfile(
                                    uid = user.uid,
                                    fullName = user.displayName ?: "",
                                    email = user.email ?: "",
                                    phone = user.phoneNumber ?: "",
                                    photoUrl = user.photoUrl?.toString()
                                )
                                firestore.collection("users").document(user.uid)
                                    .set(profile.toMap())
                            }
                            onSuccess(user)
                        }
                        .addOnFailureListener { onSuccess(user) } // Still succeed even if profile creation fails
                } else {
                    onFailure(Exception("Google sign-in failed: No user returned"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun sendPasswordResetEmail(
        email: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun getUserProfile(
        onSuccess: (UserProfile) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val user = currentUser ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        firestore.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val data = doc.data
                    if (data != null) {
                        onSuccess(UserProfile.fromMap(data))
                    } else {
                        onFailure(Exception("Profile data is null"))
                    }
                } else {
                    // Create default profile from auth
                    val profile = UserProfile(
                        uid = user.uid,
                        fullName = user.displayName ?: "",
                        email = user.email ?: "",
                        phone = user.phoneNumber ?: "",
                        photoUrl = user.photoUrl?.toString()
                    )
                    firestore.collection("users").document(user.uid)
                        .set(profile.toMap())
                        .addOnSuccessListener { onSuccess(profile) }
                        .addOnFailureListener { onFailure(it) }
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun updateUserProfile(
        profile: UserProfile,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val user = currentUser ?: run {
            onFailure(Exception("Not logged in"))
            return
        }
        firestore.collection("users").document(user.uid)
            .set(profile.toMap())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun signOut() {
        auth.signOut()
    }
}
