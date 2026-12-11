package com.example.auth

import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.data.repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume

data class RecognizedDeviceAccount(
    val email: String,
    val displayName: String,
    val provider: String, // "google", "apple", "email"
    val avatarUrl: String = ""
)

sealed class NativeSignInOutcome {
    data class Success(val account: RecognizedDeviceAccount) : NativeSignInOutcome()
    data object Cancelled : NativeSignInOutcome()
    data object NeedsAccountPicker : NativeSignInOutcome()
}

/**
 * ChatGPT-style on-device account recognition for Google and Apple Sign-In.
 *
 * 1. Tries native Jetpack Credential Manager (`GetSignInWithGoogleOption`) or Firebase Apple OAuth
 *    when configured in the project.
 * 2. Falls back to Android's zero-permission system Account Chooser (`AccountManager.newChooseAccountIntent`)
 *    which lists the device's real Google / email accounts so tapping an account immediately fills
 *    and signs the user in with zero manual typing.
 * 3. Persists non-sensitive recognized account metadata (email, displayName, provider) locally for
 *    instant one-tap re-entry across sessions.
 */
object DeviceAccountRecognizer {

    private const val PREF_KNOWN_ACCOUNTS_JSON = "nexora_known_device_accounts_json"
    private const val MAX_REMEMBERED_ACCOUNTS = 6

    tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    /**
     * Derives a clean human display name from an email address (e.g. "alex.kumar@gmail.com" -> "Alex Kumar").
     */
    fun deriveDisplayNameFromEmail(email: String, fallback: String = "Nexora User"): String {
        val localPart = email.trim().substringBefore("@").trim()
        if (localPart.isBlank()) return fallback
        val tokens = localPart
            .replace(Regex("[._+-]+"), " ")
            .replace(Regex("\\d+$"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        if (tokens.isEmpty()) return fallback
        return tokens.joinToString(" ") { part ->
            part.lowercase().replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase() else ch.toString()
            }
        }
    }

    /**
     * Looks up `R.string.default_web_client_id` dynamically so the app compiles and runs cleanly
     * whether or not `google-services.json` is present.
     */
    fun resolveGoogleWebClientId(context: Context): String? {
        return try {
            val resId = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName
            )
            if (resId == 0) return null
            context.getString(resId).trim().takeIf {
                it.isNotBlank() &&
                    !it.contains("remixed", ignoreCase = true) &&
                    !it.contains("placeholder", ignoreCase = true)
            }
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Attempts native Jetpack Credential Manager Google Sign-In (`GetSignInWithGoogleOption`).
     * Uses strictly one option per `GetCredentialRequest` for Android 16 / API 36 compliance.
     */
    suspend fun tryGoogleCredentialManagerSignIn(activity: Activity): NativeSignInOutcome {
        val webClientId = resolveGoogleWebClientId(activity) ?: return NativeSignInOutcome.NeedsAccountPicker
        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()
            val response = credentialManager.getCredential(
                context = activity,
                request = request
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleCred.id.trim()
                if (AuthRepository.isValidEmail(email)) {
                    val displayName = googleCred.displayName?.trim().takeIf { !it.isNullOrBlank() }
                        ?: deriveDisplayNameFromEmail(email, "Google User")
                    return NativeSignInOutcome.Success(
                        RecognizedDeviceAccount(
                            email = email,
                            displayName = displayName,
                            provider = "google",
                            avatarUrl = googleCred.profilePictureUri?.toString().orEmpty()
                        )
                    )
                }
            }
            NativeSignInOutcome.NeedsAccountPicker
        } catch (_: GetCredentialCancellationException) {
            NativeSignInOutcome.Cancelled
        } catch (_: Throwable) {
            NativeSignInOutcome.NeedsAccountPicker
        }
    }

    /**
     * Attempts Firebase Apple OAuth (`apple.com`) when a live Firebase project is configured.
     * Falls back cleanly to the Android device email picker if Apple OAuth is unavailable.
     */
    suspend fun tryFirebaseAppleSignIn(activity: Activity): NativeSignInOutcome {
        val hasFirebase = try {
            FirebaseApp.getApps(activity).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
        if (!hasFirebase) return NativeSignInOutcome.NeedsAccountPicker

        return try {
            val auth = FirebaseAuth.getInstance()
            val provider = OAuthProvider.newBuilder("apple.com")
                .setScopes(listOf("email", "name"))
                .build()
            suspendCancellableCoroutine { cont ->
                auth.startActivityForSignInWithProvider(activity, provider)
                    .addOnSuccessListener { result ->
                        val user = result.user
                        val email = user?.email?.trim().orEmpty()
                        if (AuthRepository.isValidEmail(email)) {
                            val name = user?.displayName?.trim().takeIf { !it.isNullOrBlank() }
                                ?: deriveDisplayNameFromEmail(email, "Apple User")
                            if (cont.isActive) {
                                cont.resume(
                                    NativeSignInOutcome.Success(
                                        RecognizedDeviceAccount(
                                            email = email,
                                            displayName = name,
                                            provider = "apple",
                                            avatarUrl = user?.photoUrl?.toString().orEmpty()
                                        )
                                    )
                                )
                            }
                        } else if (cont.isActive) {
                            cont.resume(NativeSignInOutcome.NeedsAccountPicker)
                        }
                    }
                    .addOnCanceledListener {
                        if (cont.isActive) cont.resume(NativeSignInOutcome.Cancelled)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(NativeSignInOutcome.NeedsAccountPicker)
                    }
            }
        } catch (_: Throwable) {
            NativeSignInOutcome.NeedsAccountPicker
        }
    }

    /**
     * Zero-permission Android system account chooser recognizing on-device Google / Gmail accounts.
     */
    fun createGoogleAccountPickerIntent(): Intent {
        return AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            "Choose a Google account to continue to Nexora AI",
            null,
            null,
            null
        )
    }

    /**
     * Zero-permission Android system account chooser recognizing any email/iCloud/device account
     * on the phone for one-tap Apple Sign-In.
     */
    fun createAppleAccountPickerIntent(): Intent {
        return AccountManager.newChooseAccountIntent(
            null,
            null,
            null,
            "Choose an email from this device to continue with Apple",
            null,
            null,
            null
        )
    }

    /**
     * Parses the email selected by the user from Android's system Account Chooser result.
     */
    fun parseAccountPickerResult(data: Intent?, provider: String): RecognizedDeviceAccount? {
        val rawEmail = data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)?.trim().orEmpty()
        if (!AuthRepository.isValidEmail(rawEmail)) return null
        val fallbackName = if (provider == "apple") "Apple User" else "Google User"
        return RecognizedDeviceAccount(
            email = rawEmail.lowercase(),
            displayName = deriveDisplayNameFromEmail(rawEmail, fallbackName),
            provider = provider
        )
    }

    fun saveRecognizedAccount(
        context: Context?,
        email: String,
        displayName: String,
        provider: String
    ) {
        val prefs = context?.getSharedPreferences("nexora_auth_prefs", Context.MODE_PRIVATE) ?: return
        val normalizedEmail = email.trim().lowercase()
        if (!AuthRepository.isValidEmail(normalizedEmail)) return

        val existing = loadRecognizedAccounts(context)
            .filterNot { it.email.equals(normalizedEmail, ignoreCase = true) }
        val updated = listOf(
            RecognizedDeviceAccount(
                email = normalizedEmail,
                displayName = displayName.trim().ifBlank { deriveDisplayNameFromEmail(normalizedEmail) },
                provider = provider.ifBlank { "email" }
            )
        ) + existing.take(MAX_REMEMBERED_ACCOUNTS - 1)

        val arr = JSONArray()
        updated.forEach { acc ->
            arr.put(
                JSONObject()
                    .put("email", acc.email)
                    .put("displayName", acc.displayName)
                    .put("provider", acc.provider)
            )
        }
        prefs.edit().putString(PREF_KNOWN_ACCOUNTS_JSON, arr.toString()).apply()
    }

    fun loadRecognizedAccounts(context: Context?): List<RecognizedDeviceAccount> {
        val prefs = context?.getSharedPreferences("nexora_auth_prefs", Context.MODE_PRIVATE) ?: return emptyList()
        val results = mutableListOf<RecognizedDeviceAccount>()
        val raw = prefs.getString(PREF_KNOWN_ACCOUNTS_JSON, null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val email = obj.optString("email").trim().lowercase()
                    if (!AuthRepository.isValidEmail(email)) continue
                    val name = obj.optString("displayName").trim()
                        .ifBlank { deriveDisplayNameFromEmail(email) }
                    val provider = obj.optString("provider").trim().ifBlank { "google" }
                    results.add(RecognizedDeviceAccount(email = email, displayName = name, provider = provider))
                }
            } catch (_: Throwable) {
                // Ignore malformed JSON cache
            }
        }
        val lastEmail = prefs.getString(AuthRepository.PREF_LAST_EMAIL, "").orEmpty().trim().lowercase()
        val lastName = prefs.getString(AuthRepository.PREF_LAST_NAME, "").orEmpty().trim()
        if (AuthRepository.isValidEmail(lastEmail) && results.none { it.email.equals(lastEmail, ignoreCase = true) }) {
            results.add(
                RecognizedDeviceAccount(
                    email = lastEmail,
                    displayName = lastName.ifBlank { deriveDisplayNameFromEmail(lastEmail) },
                    provider = if (lastEmail.endsWith("@gmail.com")) "google" else "email"
                )
            )
        }
        return results.distinctBy { it.email.lowercase() }
    }
}
