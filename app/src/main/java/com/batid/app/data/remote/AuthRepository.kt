package com.batid.app.data.remote

import com.batid.app.data.model.UserProfile
import com.batid.app.data.model.UserRole
import com.batid.app.data.repository.AnnouncementStore
import com.batid.app.data.model.roleEnum
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source

/**
 * The file that talks sa Firebase Auth (login) at Firestore (users/{uid}).
 * Pinapalitan nito ang pansamantalang AccountStore.
 * Ang onDone ay tinatawag kapag tapos na: error message kung may mali, null kung okay.
 */
object AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    var currentProfile: UserProfile? = null
        private set

    val isSignedIn: Boolean get() = auth.currentUser != null

    /** Email of the signed-in account ("" if nobody). */
    val currentEmail: String get() = auth.currentUser?.email.orEmpty()

    /** Name from the Google account, used to fill "Complete your profile". */
    val currentDisplayName: String get() = auth.currentUser?.displayName.orEmpty()

    /**
     * Task 12: signs in to Firebase with the Google ID token.
     * onDone(profile, needsProfile, error):
     *  - profile != null           -> existing BATid account, go to the app
     *  - needsProfile == true      -> first time with Google: show "Complete your profile"
     *  - error != null             -> show the message (non-school accounts are rejected here)
     */
    fun signInWithGoogle(
        idToken: String,
        onDone: (profile: UserProfile?, needsProfile: Boolean, error: String?) -> Unit
    ) {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    onDone(null, false, "Something went wrong. Please try again.")
                    return@addOnSuccessListener
                }
                val email = user.email.orEmpty().lowercase()
                if (!email.endsWith("@g.batstate-u.edu.ph")) {
                    // Not a school account: remove it if it was just created, then sign out.
                    val finish = {
                        auth.signOut()
                        onDone(null, false, "Please use your @g.batstate-u.edu.ph school account.")
                    }
                    if (result.additionalUserInfo?.isNewUser == true) {
                        user.delete().addOnCompleteListener { finish() }
                    } else {
                        finish()
                    }
                    return@addOnSuccessListener
                }
                db.collection("users").document(user.uid).get()
                    .addOnSuccessListener { snap ->
                        val profile = snap.toObject(UserProfile::class.java)
                        currentProfile = profile
                        onDone(profile, profile == null, null)
                    }
                    .addOnFailureListener { e ->
                        auth.signOut()
                        onDone(null, false, friendlyError(e))
                    }
            }
            .addOnFailureListener { e ->
                onDone(
                    null,
                    false,
                    if (e is FirebaseAuthUserCollisionException)
                        "This email already has a BATid password. Log in with your email and password."
                    else friendlyError(e)
                )
            }
    }

    /** Task 12: saves users/{uid} for a Google account that has no BATid profile yet. */
    fun createProfile(profile: UserProfile, onDone: (error: String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onDone("Please log in again.")
            return
        }
        val saved = profile.copy(uid = user.uid, email = user.email.orEmpty().lowercase())
        db.collection("users").document(user.uid).set(saved)
            .addOnSuccessListener {
                currentProfile = saved
                onDone(null)
            }
            .addOnFailureListener { e ->
                onDone(
                    if (e is FirebaseFirestoreException &&
                        e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                    ) {
                        if (profile.role == UserRole.STUDENT.name) "Could not create your profile. Please try again."
                        else "Invalid code. Please check it and try again."
                    } else {
                        friendlyError(e)
                    }
                )
            }
    }

    /**
     * Google sign-up: also gives this account an email + password, so the normal Log in works too.
     * If the password is already linked (the user retried after a wrong code), it just updates it.
     */
    fun linkPassword(password: String, onDone: (error: String?) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            onDone("Please log in again.")
            return
        }
        user.linkWithCredential(EmailAuthProvider.getCredential(email, password))
            .addOnSuccessListener { onDone(null) }
            .addOnFailureListener { e ->
                if (e is FirebaseAuthException && e.errorCode == "ERROR_PROVIDER_ALREADY_LINKED") {
                    user.updatePassword(password)
                        .addOnSuccessListener { onDone(null) }
                        .addOnFailureListener { e2 -> onDone(friendlyError(e2)) }
                } else {
                    onDone(friendlyError(e))
                }
            }
    }

    /**
     * True when this account must still verify its school email before entering the app.
     * ADMIN and presentation accounts (skipEmailVerification = true, set in the console) are exempt.
     */
    fun needsEmailVerification(profile: UserProfile): Boolean {
        val user = auth.currentUser ?: return false
        if (profile.roleEnum == UserRole.ADMIN || profile.skipEmailVerification) return false
        // Google already verified this school email, so accounts that use Google never need the link.
        if (user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) return false
        return !user.isEmailVerified
    }

    /** Asks Firebase again whether the email is verified (after the user clicked the link). */
    fun reloadUser(onDone: (verified: Boolean) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onDone(false)
            return
        }
        user.reload().addOnCompleteListener {
            onDone(auth.currentUser?.isEmailVerified == true)
        }
    }

    /** Sends the verification link again. */
    fun resendVerification(onDone: (error: String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onDone("Please log in again.")
            return
        }
        user.sendEmailVerification()
            .addOnSuccessListener { onDone(null) }
            .addOnFailureListener { e ->
                onDone(
                    if (e is FirebaseTooManyRequestsException) "Too many emails sent. Please wait a few minutes."
                    else friendlyError(e)
                )
            }
    }

    fun signUp(
        email: String,
        password: String,
        profile: UserProfile,
        onDone: (error: String?) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    onDone("Something went wrong. Please try again.")
                    return@addOnSuccessListener
                }
                val saved = profile.copy(uid = user.uid, email = cleanEmail)
                db.collection("users").document(user.uid).set(saved)
                    .addOnSuccessListener {
                        // Stay signed in: the app goes straight to the "Verify your email" screen.
                        currentProfile = saved
                        user.sendEmailVerification()
                        onDone(null)
                    }
                    .addOnFailureListener { e ->
                        val message =
                            if (e is FirebaseFirestoreException &&
                                e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                            ) {
                                if (profile.role == UserRole.STUDENT.name) {
                                    "Could not create your profile. Please try again."
                                } else {
                                    "Invalid code. Please check it and try again."
                                }
                            } else {
                                friendlyError(e)
                            }
                        // Tanggalin ang bagong Auth account para makapag-try ulit gamit ang parehong email.
                        user.delete().addOnCompleteListener { onDone(message) }
                    }
            }
            .addOnFailureListener { e -> onDone(friendlyError(e)) }
    }

    fun signIn(
        email: String,
        password: String,
        onDone: (profile: UserProfile?, error: String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim().lowercase(), password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    onDone(null, "Something went wrong. Please try again.")
                    return@addOnSuccessListener
                }
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { snap ->
                        val profile = snap.toObject(UserProfile::class.java)
                        if (profile == null) {
                            auth.signOut()
                            onDone(null, "No profile found for this account.")
                        } else {
                            currentProfile = profile
                            onDone(profile, null)
                        }
                    }
                    .addOnFailureListener { e ->
                        // Slow or no internet while loading the profile: try the copy saved on the phone first.
                        db.collection("users").document(uid).get(Source.CACHE)
                            .addOnSuccessListener { cached ->
                                val profile = cached.toObject(UserProfile::class.java)
                                if (profile == null) {
                                    auth.signOut()
                                    onDone(null, friendlyError(e))
                                } else {
                                    currentProfile = profile
                                    onDone(profile, null)
                                }
                            }
                            .addOnFailureListener {
                                auth.signOut()
                                onDone(null, friendlyError(e))
                            }
                    }
            }
            .addOnFailureListener { e -> onDone(null, friendlyError(e)) }
    }

    fun loadCurrentProfile(onDone: (UserProfile?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onDone(null)
            return
        }
        db.collection("users").document(uid).get()
            .addOnSuccessListener { snap ->
                val profile = snap.toObject(UserProfile::class.java)
                currentProfile = profile
                onDone(profile)
            }
            .addOnFailureListener {
                // Offline at app start: use the copy of the profile saved on the phone.
                db.collection("users").document(uid).get(Source.CACHE)
                    .addOnSuccessListener { cached ->
                        val profile = cached.toObject(UserProfile::class.java)
                        currentProfile = profile
                        onDone(profile)
                    }
                    .addOnFailureListener { onDone(null) }
            }
    }

    fun updateProgramAndYear(program: String, yearLevel: String) {
        val uid = auth.currentUser?.uid ?: return
        currentProfile = currentProfile?.copy(program = program, yearLevel = yearLevel)
        db.collection("users").document(uid)
            .update(mapOf("program" to program, "yearLevel" to yearLevel))
    }

    fun signOut() {
        AnnouncementStore.stop()
        currentProfile = null
        auth.signOut()
    }

    fun sendPasswordReset(email: String, onDone: (error: String?) -> Unit) {
        auth.sendPasswordResetEmail(email.trim().lowercase())
            .addOnSuccessListener { onDone(null) }
            .addOnFailureListener { e -> onDone(friendlyError(e)) }
    }

    private fun friendlyError(e: Exception): String = when {
        e is FirebaseAuthUserCollisionException ->
            "An account with this email already exists. Please log in."
        e is FirebaseAuthInvalidUserException && e.errorCode == "ERROR_USER_DISABLED" ->
            "This account has been disabled. Please contact your CICS admin."
        e is FirebaseAuthInvalidUserException ||
                e is FirebaseAuthInvalidCredentialsException -> "Wrong email or password."
        e is FirebaseTooManyRequestsException ->
            "Too many attempts. Please wait a few minutes, or use Forgot password."
        e is FirebaseNetworkException ->
            "No internet connection. Please try again."
        e is FirebaseFirestoreException &&
                (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                        e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED) ->
            "Can't reach the server. Check your internet and try again."
        // Shows the Firebase error code so a failed login on another phone can be diagnosed.
        e is FirebaseAuthException ->
            "${e.localizedMessage ?: "Something went wrong."} (${e.errorCode})"
        else -> e.localizedMessage ?: "Something went wrong. Please try again."
    }
}