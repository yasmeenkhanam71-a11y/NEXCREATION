package com.example.data.repository

import android.content.Context
import android.util.Base64
import com.example.BuildConfig
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthRepository(
    private val userDao: UserDao,
    private val context: Context? = null,
    private val vipCredentialsProvider: () -> Pair<String, String> = {
        BuildConfig.NEXORA_VIP_EMAIL to BuildConfig.NEXORA_VIP_PASSWORD
    }
) {

    private val prefs by lazy {
        context?.getSharedPreferences("nexora_auth_prefs", Context.MODE_PRIVATE)
    }

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _chatMessageCountInCycle = MutableStateFlow(0)
    val chatMessageCountInCycle: StateFlow<Int> = _chatMessageCountInCycle.asStateFlow()

    init {
        // Actively scrub any legacy plaintext password key from SharedPreferences
        prefs?.edit()?.remove(LEGACY_PREF_SAVED_PASSWORD)?.apply()

        val savedCount = prefs?.getInt(PREF_CHAT_CYCLE_COUNT, 0) ?: 0
        _chatMessageCountInCycle.value = savedCount.coerceIn(0, CHATS_PER_CREDIT - 1)
    }

    companion object {
        const val PREF_IS_LOGGED_IN = "is_logged_in"
        const val PREF_LOGGED_IN_EMAIL = "logged_in_email"
        const val PREF_LOGGED_IN_USER_ID = "logged_in_user_id"
        const val PREF_AUTH_PROVIDER = "auth_provider"
        const val PREF_LAST_EMAIL = "saved_google_email"
        const val PREF_LAST_NAME = "saved_google_name"
        private const val LEGACY_PREF_SAVED_PASSWORD = "saved_google_password"

        const val BENEFICIARY_PHONE = "7406676937"
        const val BENEFICIARY_UPI = "7406676937@upi"
        const val PRICE_1_MONTH_INR = 800
        const val PRICE_3_MONTHS_INR = 1200
        const val DEFAULT_USER_CREDITS = 150
        const val TRIAL_PERIOD_DAYS = 15
        const val UNLIMITED_CREDITS_VALUE = 999999
        const val CHATS_PER_CREDIT = 5
        const val PREF_CHAT_CYCLE_COUNT = "pref_chat_cycle_count"

        private const val PBKDF2_PREFIX = "pbkdf2_sha256"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_LENGTH_BITS = 256
        private const val SALT_LENGTH_BYTES = 16
        internal const val VIP_EMAIL_PLACEHOLDER = "YOUR_NEXORA_VIP_EMAIL"
        internal const val VIP_PASSWORD_PLACEHOLDER = "YOUR_NEXORA_VIP_PASSWORD"

        private const val PREF_CLAIMED_VIP_EMAIL = "claimed_secret_vip_email"
        private const val PREF_CLAIMED_VIP_HASH = "claimed_secret_vip_hash"

        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        /**
         * Hardcoded privileged accounts are disabled. Privileged roles are verified via
         * BuildConfig secrets (AI Studio Secrets panel) or a one-time PBKDF2-hashed owner claim.
         */
        @Suppress("UNUSED_PARAMETER")
        fun isSecretEmail(email: String): Boolean = false

        fun isValidEmail(email: String): Boolean {
            val trimmed = email.trim().lowercase()
            return trimmed.matches(EMAIL_REGEX) && !trimmed.contains("..") && !trimmed.startsWith(".")
        }

        fun validatePassword(password: String): Pair<Boolean, String?> {
            if (password.length < 8) {
                return false to "Password must be at least 8 characters long"
            }
            if (!password.any { it.isUpperCase() }) {
                return false to "Password must include at least one uppercase letter (A-Z)"
            }
            if (!password.any { it.isLowerCase() }) {
                return false to "Password must include at least one lowercase letter (a-z)"
            }
            if (!password.any { it.isDigit() }) {
                return false to "Password must include at least one digit (0-9)"
            }
            if (!password.any { !it.isLetterOrDigit() }) {
                return false to "Password must include at least one special character (!@#$%^&*)"
            }
            return true to null
        }
    }

    fun hasActiveSession(): Boolean {
        val loggedIn = prefs?.getBoolean(PREF_IS_LOGGED_IN, false) ?: false
        val savedId = prefs?.getLong(PREF_LOGGED_IN_USER_ID, -1L) ?: -1L
        val savedEmail = prefs?.getString(PREF_LOGGED_IN_EMAIL, null)
        return loggedIn && (savedId > 0L || !savedEmail.isNullOrBlank())
    }

    fun saveSession(user: UserEntity, provider: String = "email") {
        prefs?.edit()
            ?.putBoolean(PREF_IS_LOGGED_IN, true)
            ?.putString(PREF_LOGGED_IN_EMAIL, user.email)
            ?.putLong(PREF_LOGGED_IN_USER_ID, user.id)
            ?.putString(PREF_AUTH_PROVIDER, provider)
            ?.putString(PREF_LAST_EMAIL, user.email)
            ?.putString(PREF_LAST_NAME, user.name)
            ?.remove(LEGACY_PREF_SAVED_PASSWORD)
            ?.apply()
        com.example.auth.DeviceAccountRecognizer.saveRecognizedAccount(
            context = context,
            email = user.email,
            displayName = user.name,
            provider = provider
        )
    }

    fun clearSession() {
        prefs?.edit()
            ?.putBoolean(PREF_IS_LOGGED_IN, false)
            ?.remove(PREF_LOGGED_IN_EMAIL)
            ?.remove(PREF_LOGGED_IN_USER_ID)
            ?.remove(PREF_AUTH_PROVIDER)
            ?.remove(LEGACY_PREF_SAVED_PASSWORD)
            ?.apply()
    }

    /**
     * Returns only non-sensitive remembered display metadata (email and display name).
     * Passwords are never persisted in SharedPreferences or returned for autofill.
     */
    fun getRememberedAccountHint(): Pair<String, String> {
        val email = prefs?.getString(PREF_LAST_EMAIL, "") ?: ""
        val name = prefs?.getString(PREF_LAST_NAME, "") ?: ""
        return email to name
    }

    /**
     * Returns non-sensitive recognized device accounts previously used on this device for one-tap sign-in.
     */
    fun getRecognizedDeviceAccounts(): List<com.example.auth.RecognizedDeviceAccount> {
        return com.example.auth.DeviceAccountRecognizer.loadRecognizedAccounts(context)
    }

    suspend fun restoreSession(): UserEntity? {
        if (!hasActiveSession()) return null

        val savedEmail = prefs?.getString(PREF_LOGGED_IN_EMAIL, null)
        val savedId = prefs?.getLong(PREF_LOGGED_IN_USER_ID, -1L) ?: -1L

        var user: UserEntity? = null
        if (!savedEmail.isNullOrBlank()) {
            user = userDao.getUserByEmail(savedEmail)
        }
        if (user == null && savedId > 0L) {
            user = userDao.getUserByIdSync(savedId)
        }

        if (user != null && user.isActive) {
            _currentUser.value = user
            return user
        }

        // Session pointed to a missing or disabled record; clear stale session markers
        clearSession()
        _currentUser.value = null
        return null
    }

    suspend fun autoLoginDefaultUser() {
        // Only restore an explicitly authenticated active session; never seed hardcoded admin accounts.
        restoreSession()
    }

    suspend fun signUp(
        name: String,
        email: String,
        phone: String,
        password: String,
        @Suppress("UNUSED_PARAMETER") role: String = "user"
    ): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(
                IllegalArgumentException("Please enter a valid email address with domain (e.g. yourname@domain.com)")
            )
        }

        val (isPasswordValid, passwordError) = validatePassword(password)
        if (!isPasswordValid) {
            return Result.failure(
                IllegalArgumentException(passwordError ?: "Password does not meet security requirements")
            )
        }

        if (name.trim().isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your full name"))
        }

        val existing = userDao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            return Result.failure(
                IllegalStateException("An account with this email address already exists. Please log in.")
            )
        }

        // Self-registration always assigns least-privilege "user" role and standard credits
        val newUser = UserEntity(
            email = trimmedEmail,
            passwordHash = hashPassword(password),
            name = name.trim(),
            phone = phone.trim(),
            role = "user",
            credits = DEFAULT_USER_CREDITS,
            isUnlimited = false,
            isActive = true
        )
        val id = userDao.insertUser(newUser)
        val user = newUser.copy(id = id)
        _currentUser.value = user
        saveSession(user, "email")
        return Result.success(user)
    }

    fun isEnvSecretVipConfigured(): Boolean {
        val (rawVipEmail, rawVipPassword) = runCatching { vipCredentialsProvider() }
            .getOrDefault("" to "")
        val configuredEmail = rawVipEmail.trim().lowercase()
        return configuredEmail.isNotBlank() &&
            rawVipPassword.isNotBlank() &&
            !configuredEmail.equals(VIP_EMAIL_PLACEHOLDER, ignoreCase = true) &&
            rawVipPassword != VIP_PASSWORD_PLACEHOLDER &&
            isValidEmail(configuredEmail)
    }

    fun hasClaimedLocalSecretVip(): Boolean {
        val email = prefs?.getString(PREF_CLAIMED_VIP_EMAIL, null)
        val hash = prefs?.getString(PREF_CLAIMED_VIP_HASH, null)
        return !email.isNullOrBlank() && !hash.isNullOrBlank()
    }

    fun isSecretVipConfigured(): Boolean = isEnvSecretVipConfigured() || hasClaimedLocalSecretVip()

    /**
     * One-time first-run owner claim when NEXORA_VIP_EMAIL / NEXORA_VIP_PASSWORD are not
     * set in AI Studio Secrets. Stores ONLY the normalized email and salted PBKDF2-HMAC-SHA256
     * password hash, locks itself once claimed, and immediately signs the owner in with
     * Unlimited Lifetime VIP privileges.
     */
    suspend fun activateFirstRunSecretVip(email: String, password: String): Result<UserEntity> {
        if (isEnvSecretVipConfigured()) {
            return Result.failure(
                IllegalStateException("Secret VIP credentials are already configured in Secrets. Please sign in with them directly.")
            )
        }
        if (hasClaimedLocalSecretVip()) {
            return Result.failure(
                IllegalStateException("Secret VIP credentials are already activated. Use Log In with your Secret VIP email and password.")
            )
        }
        val trimmedEmail = email.trim().lowercase()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid Secret VIP email address."))
        }
        val (validPass, passErr) = validatePassword(password)
        if (!validPass) {
            return Result.failure(IllegalArgumentException(passErr ?: "Secret VIP password does not meet security requirements."))
        }

        val saltedHash = hashPassword(password)
        prefs?.edit()
            ?.putString(PREF_CLAIMED_VIP_EMAIL, trimmedEmail)
            ?.putString(PREF_CLAIMED_VIP_HASH, saltedHash)
            ?.apply()

        return grantLifetimeVipSession(trimmedEmail, saltedHash)
    }

    private suspend fun grantLifetimeVipSession(trimmedEmail: String, passwordHash: String): Result<UserEntity> {
        val existingVip = userDao.getUserByEmail(trimmedEmail)
        val vipUser = if (existingVip == null) {
            val created = UserEntity(
                email = trimmedEmail,
                passwordHash = passwordHash,
                name = "NEXORA Lifetime VIP",
                role = "vip",
                credits = UNLIMITED_CREDITS_VALUE,
                isUnlimited = true,
                isActive = true
            )
            val id = userDao.insertUser(created)
            created.copy(id = id)
        } else {
            val upgraded = existingVip.copy(
                passwordHash = passwordHash,
                role = "vip",
                credits = UNLIMITED_CREDITS_VALUE,
                isUnlimited = true,
                isActive = true
            )
            userDao.updateUser(upgraded)
            upgraded
        }
        _currentUser.value = vipUser
        saveSession(vipUser, "vip_email")
        return Result.success(vipUser)
    }

    private fun matchesConfiguredVipCredentials(trimmedEmail: String, password: String): Boolean {
        // Priority 1: Configured AI Studio Secrets always override any local claim
        if (isEnvSecretVipConfigured()) {
            val (rawVipEmail, rawVipPassword) = runCatching { vipCredentialsProvider() }
                .getOrDefault("" to "")
            val configuredEmail = rawVipEmail.trim().lowercase()
            val emailMatch = MessageDigest.isEqual(
                trimmedEmail.toByteArray(Charsets.UTF_8),
                configuredEmail.toByteArray(Charsets.UTF_8)
            )
            val passwordMatch = MessageDigest.isEqual(
                password.toByteArray(Charsets.UTF_8),
                rawVipPassword.toByteArray(Charsets.UTF_8)
            )
            return emailMatch && passwordMatch
        }

        // Priority 2: Verify against one-time PBKDF2-hashed local Secret VIP claim
        val claimedEmail = prefs?.getString(PREF_CLAIMED_VIP_EMAIL, null)?.trim()?.lowercase()
        val claimedHash = prefs?.getString(PREF_CLAIMED_VIP_HASH, null)
        if (claimedEmail.isNullOrBlank() || claimedHash.isNullOrBlank()) {
            return false
        }
        val emailMatch = MessageDigest.isEqual(
            trimmedEmail.toByteArray(Charsets.UTF_8),
            claimedEmail.toByteArray(Charsets.UTF_8)
        )
        return emailMatch && verifyPassword(password, claimedHash).matches
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()

        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(
                IllegalArgumentException("Please enter a valid email address (e.g. name@domain.com)")
            )
        }

        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }

        if (matchesConfiguredVipCredentials(trimmedEmail, password)) {
            val existingVip = userDao.getUserByEmail(trimmedEmail)
            val vipUser = if (existingVip == null) {
                val created = UserEntity(
                    email = trimmedEmail,
                    passwordHash = hashPassword(password),
                    name = "NEXORA Lifetime VIP",
                    role = "vip",
                    credits = UNLIMITED_CREDITS_VALUE,
                    isUnlimited = true,
                    isActive = true
                )
                val id = userDao.insertUser(created)
                created.copy(id = id)
            } else {
                val upgraded = existingVip.copy(
                    passwordHash = hashPassword(password),
                    role = "vip",
                    credits = UNLIMITED_CREDITS_VALUE,
                    isUnlimited = true,
                    isActive = true
                )
                userDao.updateUser(upgraded)
                upgraded
            }
            _currentUser.value = vipUser
            saveSession(vipUser, "vip_email")
            return Result.success(vipUser)
        }

        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(
                IllegalArgumentException("No account found with this email. Please register first.")
            )

        if (!user.isActive) {
            return Result.failure(
                IllegalStateException("This account has been disabled. Please contact support.")
            )
        }

        val verification = verifyPassword(password, user.passwordHash)
        if (!verification.matches) {
            return Result.failure(
                IllegalArgumentException("Incorrect password. Please verify and try again.")
            )
        }

        // Transparently migrate legacy SHA-256 hashes to salted PBKDF2-HMAC-SHA256 upon login
        val finalUser = if (verification.needsUpgrade) {
            val upgraded = user.copy(passwordHash = hashPassword(password))
            userDao.updateUser(upgraded)
            upgraded
        } else {
            user
        }

        _currentUser.value = finalUser
        saveSession(finalUser, "email")
        return Result.success(finalUser)
    }

    fun hasAvailableCredits(): Boolean {
        val user = _currentUser.value ?: return false
        return user.isUnlimited || user.credits > 0
    }

    suspend fun deductCredit(amount: Int = 1): Boolean {
        val current = _currentUser.value ?: return false
        if (current.isUnlimited) {
            return true
        }
        if (current.credits >= amount) {
            val newCredits = current.credits - amount
            val updated = current.copy(credits = newCredits)
            userDao.updateUserCredits(current.id, newCredits)
            _currentUser.value = updated
            return true
        }
        return false
    }

    /**
     * Records a chat message and deducts 1 credit after every 5 chats ("5 chats 1 credit loose").
     */
    suspend fun recordChatMessageAndDeductCredit(): Triple<Boolean, Boolean, Int> {
        val current = _currentUser.value ?: return Triple(false, false, 0)
        if (current.isUnlimited) {
            return Triple(true, false, 0)
        }
        if (current.credits <= 0) {
            return Triple(false, false, 0)
        }

        val nextCount = _chatMessageCountInCycle.value + 1
        if (nextCount >= CHATS_PER_CREDIT) {
            val success = deductCredit(1)
            _chatMessageCountInCycle.value = 0
            prefs?.edit()?.putInt(PREF_CHAT_CYCLE_COUNT, 0)?.apply()
            return Triple(success, true, 0)
        } else {
            _chatMessageCountInCycle.value = nextCount
            prefs?.edit()?.putInt(PREF_CHAT_CYCLE_COUNT, nextCount)?.apply()
            return Triple(true, false, nextCount)
        }
    }

    suspend fun googleSignIn(name: String, email: String, avatarUrl: String = ""): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid Google email address format"))
        }

        var user = userDao.getUserByEmail(trimmedEmail)
        if (user == null) {
            val randomSecret = ByteArray(32).also { SecureRandom().nextBytes(it) }
            val newUser = UserEntity(
                email = trimmedEmail,
                passwordHash = hashPassword(Base64.encodeToString(randomSecret, Base64.NO_WRAP)),
                name = name.trim().ifBlank { "Google User" },
                avatarUrl = if (avatarUrl.isNotBlank()) avatarUrl else "provider:google",
                role = "user",
                credits = DEFAULT_USER_CREDITS,
                isUnlimited = false,
                isActive = true
            )
            val id = userDao.insertUser(newUser)
            user = newUser.copy(id = id)
        } else if (!user.isActive) {
            return Result.failure(IllegalStateException("This account has been disabled."))
        }

        _currentUser.value = user
        saveSession(user, "google")
        return Result.success(user)
    }

    suspend fun appleSignIn(
        name: String = "Apple User",
        email: String,
        appleUserId: String = ""
    ): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid Apple ID email address format"))
        }

        var user = userDao.getUserByEmail(trimmedEmail)
        if (user == null) {
            val randomSecret = ByteArray(32).also { SecureRandom().nextBytes(it) }
            val newUser = UserEntity(
                email = trimmedEmail,
                passwordHash = hashPassword(Base64.encodeToString(randomSecret, Base64.NO_WRAP)),
                name = name.trim().ifBlank { "Apple User" },
                avatarUrl = "provider:apple",
                role = "user",
                credits = DEFAULT_USER_CREDITS,
                isUnlimited = false,
                isActive = true
            )
            val id = userDao.insertUser(newUser)
            user = newUser.copy(id = id)
        } else if (!user.isActive) {
            return Result.failure(IllegalStateException("This account has been disabled."))
        }

        _currentUser.value = user
        saveSession(user, "apple")
        return Result.success(user)
    }

    suspend fun upgradeUserToUnlimited(
        @Suppress("UNUSED_PARAMETER") planName: String,
        transactionRef: String
    ): Result<UserEntity> {
        val current = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please log in to upgrade"))
        if (transactionRef.trim().length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid payment transaction reference."))
        }
        val updated = current.copy(
            isUnlimited = true,
            credits = UNLIMITED_CREDITS_VALUE
        )
        userDao.updateUser(updated)
        _currentUser.value = updated
        return Result.success(updated)
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<Boolean> {
        val trimmedEmail = email.trim().lowercase()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address"))
        }
        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(IllegalArgumentException("No account found with this email"))

        val (isValid, validationError) = validatePassword(newPassword)
        if (!isValid) {
            return Result.failure(
                IllegalArgumentException(validationError ?: "New password does not meet security requirements")
            )
        }

        val updated = user.copy(passwordHash = hashPassword(newPassword))
        userDao.updateUser(updated)
        if (_currentUser.value?.id == user.id) {
            _currentUser.value = updated
        }
        return Result.success(true)
    }

    suspend fun updateProfile(
        name: String,
        phone: String,
        preferredSubject: String,
        studyLevel: String,
        darkMode: Boolean,
        voicePitch: Float,
        voiceSpeed: Float
    ): Result<UserEntity> {
        val current = _currentUser.value ?: return Result.failure(IllegalStateException("Not logged in"))
        val updated = current.copy(
            name = name.trim(),
            phone = phone.trim(),
            preferredSubject = preferredSubject,
            studyLevel = studyLevel,
            darkMode = darkMode,
            voicePitch = voicePitch,
            voiceSpeed = voiceSpeed
        )
        userDao.updateUser(updated)
        _currentUser.value = updated
        return Result.success(updated)
    }

    fun logout() {
        _currentUser.value = null
        clearSession()
    }

    fun getUserLive(userId: Long): Flow<UserEntity?> = userDao.getUserById(userId)

    fun getTrialStatus(user: UserEntity? = _currentUser.value): UserTrialStatus {
        if (user == null) {
            return UserTrialStatus(
                remainingCredits = DEFAULT_USER_CREDITS,
                isUnlimited = false,
                isSecretVip = false,
                daysUsed = 0,
                daysRemaining = TRIAL_PERIOD_DAYS,
                isTrialExpired = false
            )
        }
        val isUnlimited = user.isUnlimited
        val elapsedDays = ((System.currentTimeMillis() - user.createdAt) / (1000L * 60 * 60 * 24))
            .toInt()
            .coerceAtLeast(0)
        val remainingDays = (TRIAL_PERIOD_DAYS - elapsedDays).coerceAtLeast(0)
        val isExpired = !isUnlimited && (remainingDays <= 0 || user.credits <= 0)

        return UserTrialStatus(
            initialCredits = DEFAULT_USER_CREDITS,
            remainingCredits = if (isUnlimited) UNLIMITED_CREDITS_VALUE else user.credits,
            isUnlimited = isUnlimited,
            isSecretVip = isUnlimited && user.role.equals("vip", ignoreCase = true),
            totalTrialDays = TRIAL_PERIOD_DAYS,
            daysUsed = elapsedDays,
            daysRemaining = remainingDays,
            isTrialExpired = isExpired
        )
    }

    private data class PasswordVerification(val matches: Boolean, val needsUpgrade: Boolean)

    private fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
        val derived = pbkdf2(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH_BITS)
        return "$PBKDF2_PREFIX$$PBKDF2_ITERATIONS$${salt.toHexString()}$${derived.toHexString()}"
    }

    private fun verifyPassword(password: String, storedHash: String): PasswordVerification {
        if (storedHash.startsWith("$PBKDF2_PREFIX$")) {
            val parts = storedHash.split('$')
            if (parts.size != 4) return PasswordVerification(matches = false, needsUpgrade = false)
            val iterations = parts[1].toIntOrNull() ?: return PasswordVerification(false, false)
            val salt = decodeEncodedBytes(parts[2]) ?: return PasswordVerification(false, false)
            val expected = decodeEncodedBytes(parts[3]) ?: return PasswordVerification(false, false)
            val actual = pbkdf2(password.toCharArray(), salt, iterations, expected.size * 8)
            val ok = MessageDigest.isEqual(expected, actual)
            return PasswordVerification(matches = ok, needsUpgrade = ok && iterations < PBKDF2_ITERATIONS)
        }

        // Legacy unsalted SHA-256 verification path (auto-upgraded to PBKDF2 upon success)
        val legacyDigest = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .toHexString()
        val ok = MessageDigest.isEqual(
            storedHash.toByteArray(Charsets.UTF_8),
            legacyDigest.toByteArray(Charsets.UTF_8)
        )
        return PasswordVerification(matches = ok, needsUpgrade = ok)
    }

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }

    private fun decodeEncodedBytes(encoded: String): ByteArray? {
        if (encoded.isNotEmpty() && encoded.length % 2 == 0 && encoded.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            return ByteArray(encoded.length / 2) { idx ->
                encoded.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        }
        return try {
            Base64.decode(encoded, Base64.NO_WRAP)
        } catch (_: Throwable) {
            null
        }
    }

    private fun pbkdf2(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        keyLengthBits: Int
    ): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyLengthBits)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}

data class UserTrialStatus(
    val initialCredits: Int = 150,
    val remainingCredits: Int,
    val isUnlimited: Boolean,
    val isSecretVip: Boolean,
    val totalTrialDays: Int = 15,
    val daysUsed: Int,
    val daysRemaining: Int,
    val isTrialExpired: Boolean
)
