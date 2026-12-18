package com.faisal.notes.data.auth

import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.CancellationException

internal suspend fun withGoogleIdToken(
    clientId: String,
    getCredential: suspend (GetCredentialRequest) -> Credential,
    authenticate: suspend (String) -> SignInResult
): SignInResult {
    if (clientId.isBlank()) return SignInResult.Error("Google Web Client ID is missing.")

    return try {
        // A button tap should open Google's chooser, even when the automatic sheet has
        // no eligible credentials or the user needs to add an account.
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        val credential = getCredential(request)
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return SignInResult.Error("Unexpected sign-in credential type.")
        }

        val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
        authenticate(googleToken.idToken)
    } catch (e: CancellationException) {
        throw e
    } catch (_: GetCredentialCancellationException) {
        SignInResult.Cancelled
    } catch (_: NoCredentialException) {
        SignInResult.Error("Google Sign-In is unavailable. Check Google Play services and try again.")
    } catch (e: GetCredentialException) {
        SignInResult.Error(
            e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                ?: "Couldn't sign in with Google. Please try again."
        )
    } catch (_: GoogleIdTokenParsingException) {
        SignInResult.Error("Invalid Google sign-in token received.")
    } catch (e: Exception) {
        SignInResult.Error(e.message ?: "Google Sign-In failed.")
    }
}
