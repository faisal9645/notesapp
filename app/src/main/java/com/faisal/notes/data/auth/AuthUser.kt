package com.faisal.notes.data.auth

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
) {
    val firstName: String
        get() = displayName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore('@')?.takeIf { it.isNotBlank() }
            ?: "Account"

    val initials: String
        get() {
            val parts = displayName?.trim()?.split("\\s+".toRegex())?.filter { it.isNotBlank() }.orEmpty()
            return when {
                parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
                parts.size == 1 -> parts[0].take(2).uppercase()
                !email.isNullOrBlank() -> email.take(1).uppercase()
                else -> "N"
            }
        }
}

sealed interface SignInResult {
    data class Success(val user: AuthUser) : SignInResult
    data object Cancelled : SignInResult
    data class Error(val message: String) : SignInResult
}

sealed interface DeleteAccountResult {
    data object Success : DeleteAccountResult
    data object RequiresRecentLogin : DeleteAccountResult
    data class Error(val message: String) : DeleteAccountResult
}
