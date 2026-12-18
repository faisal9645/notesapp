package com.faisal.notes.data.auth

import android.app.Application
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [28])
class GoogleSignInTest {
    private val clientId = "test.apps.googleusercontent.com"

    @Test
    fun buttonUsesInteractiveGoogleChooserAndPassesIdTokenToFirebase() = runBlocking {
        val user = AuthUser("uid", "user@example.com", null, null)
        val result = withGoogleIdToken(clientId, getCredential = { request ->
            val option = request.credentialOptions.single()
            assertTrue(option is GetSignInWithGoogleOption)
            assertEquals(clientId, (option as GetSignInWithGoogleOption).serverClientId)
            GoogleIdTokenCredential.Builder()
                .setId("user@example.com")
                .setIdToken("test-id-token")
                .build()
        }) { token ->
            assertEquals("test-id-token", token)
            SignInResult.Success(user)
        }

        assertEquals(SignInResult.Success(user), result)
    }

    @Test
    fun emptyProviderResponseDoesNotClaimThereIsNoAccount() = runBlocking {
        val result = withGoogleIdToken(clientId, getCredential = { throw NoCredentialException() }) {
            error("An empty response must not reach Firebase")
        }

        assertTrue(result is SignInResult.Error)
        val message = (result as SignInResult.Error).message
        assertFalse(message.contains("No Google account", ignoreCase = true))
        assertTrue(message.contains("Google Play services"))
    }

    @Test
    fun dismissingTheChooserCancelsSignIn() = runBlocking {
        val result = withGoogleIdToken(clientId, getCredential = {
            throw GetCredentialCancellationException()
        }) {
            error("Cancellation must not reach Firebase")
        }

        assertEquals(SignInResult.Cancelled, result)
    }
}
