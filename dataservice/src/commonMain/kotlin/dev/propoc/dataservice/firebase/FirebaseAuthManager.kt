package dev.propoc.dataservice.firebase

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.*
import dev.propoc.dataservice.util.Result
import dev.propoc.dataservice.util.safeCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Firebase Authentication manager providing common auth operations
 *
 * Wraps Firebase Auth SDK with platform-agnostic interface
 */
class FirebaseAuthManager(
    private val auth: FirebaseAuth = Firebase.auth
) {
    /**
     * Flow of current authentication state
     */
    val authStateFlow: Flow<FirebaseUser?> = auth.authStateChanged

    /**
     * Flow indicating whether user is authenticated
     */
    val isAuthenticatedFlow: Flow<Boolean> = authStateFlow.map { it != null }

    /**
     * Current user ID, or null if not authenticated
     */
    val currentUserId: String?
        get() = auth.currentUser?.uid

    /**
     * Current user, or null if not authenticated
     */
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /**
     * Check if user is currently authenticated
     */
    val isAuthenticated: Boolean
        get() = auth.currentUser != null

    /**
     * Sign in with email and password
     *
     * @param email User's email address
     * @param password User's password
     * @return Result containing AuthResult on success
     */
    suspend fun signInWithEmail(email: String, password: String): Result<AuthResult> = safeCall {
        auth.signInWithEmailAndPassword(email, password)
    }

    /**
     * Create a new user account with email and password
     *
     * @param email User's email address
     * @param password User's password
     * @return Result containing AuthResult on success
     */
    suspend fun signUpWithEmail(email: String, password: String): Result<AuthResult> = safeCall {
        auth.createUserWithEmailAndPassword(email, password)
    }

    /**
     * Sign in anonymously
     *
     * @return Result containing AuthResult on success
     */
    suspend fun signInAnonymously(): Result<AuthResult> = safeCall {
        auth.signInAnonymously()
    }

    /**
     * Sign out current user
     *
     * @return Result indicating success or failure
     */
    suspend fun signOut(): Result<Unit> = safeCall {
        auth.signOut()
    }

    /**
     * Send password reset email
     *
     * @param email User's email address
     * @return Result indicating success or failure
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = safeCall {
        auth.sendPasswordResetEmail(email)
    }

    /**
     * Update user's email
     *
     * @param newEmail New email address
     * @return Result indicating success or failure
     */
    suspend fun updateEmail(newEmail: String): Result<Unit> = safeCall {
        auth.currentUser?.updateEmail(newEmail)
            ?: throw IllegalStateException("No user signed in")
    }

    /**
     * Update user's password
     *
     * @param newPassword New password
     * @return Result indicating success or failure
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> = safeCall {
        auth.currentUser?.updatePassword(newPassword)
            ?: throw IllegalStateException("No user signed in")
    }

    /**
     * Delete current user account
     *
     * @return Result indicating success or failure
     */
    suspend fun deleteAccount(): Result<Unit> = safeCall {
        auth.currentUser?.delete()
            ?: throw IllegalStateException("No user signed in")
    }

    /**
     * Get current user's ID token
     *
     * @param forceRefresh Whether to force refresh the token
     * @return Result containing the ID token
     */
    suspend fun getIdToken(forceRefresh: Boolean = false): Result<String> = safeCall {
        auth.currentUser?.getIdToken(forceRefresh)
            ?: throw IllegalStateException("No user signed in")
    }
}
