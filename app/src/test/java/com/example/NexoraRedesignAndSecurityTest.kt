package com.example

import androidx.compose.ui.unit.dp
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AuthRepository
import com.example.ui.components.FUTURISTIC_STUDIO_CARDS
import com.example.ui.components.QUANTUM_PRIMARY_DESTINATIONS
import com.example.ui.components.QuantumWindowSize
import com.example.ui.components.quantumWindowSizeForWidth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.MessageDigest

class NexoraRedesignAndSecurityTest {

    private lateinit var fakeUserDao: InMemoryUserDao
    private lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        fakeUserDao = InMemoryUserDao()
        authRepository = AuthRepository(fakeUserDao, context = null)
    }

    @Test
    fun signUp_usesSaltedPbkdf2_andEnforcesLeastPrivilegeUserRole() = runBlocking {
        val result1 = authRepository.signUp(
            name = "Aarav Patel",
            email = "aarav@example.com",
            phone = "9876543210",
            password = "StrongPassword@2026",
            role = "admin" // Client-supplied elevated role must be downgraded to "user"
        )
        assertTrue(result1.isSuccess)
        val user1 = result1.getOrThrow()

        val result2 = authRepository.signUp(
            name = "Nadia Roy",
            email = "nadia@example.com",
            phone = "",
            password = "StrongPassword@2026"
        )
        assertTrue(result2.isSuccess)
        val user2 = result2.getOrThrow()

        assertEquals("user", user1.role)
        assertFalse(user1.isUnlimited)
        assertEquals(AuthRepository.DEFAULT_USER_CREDITS, user1.credits)
        assertTrue(user1.passwordHash.startsWith("pbkdf2_sha256$120000$"))
        assertNotEquals("StrongPassword@2026", user1.passwordHash)
        // Unique random salts produce different hashes for identical passwords
        assertNotEquals(user1.passwordHash, user2.passwordHash)
    }

    @Test
    fun login_rejectsWrongPassword_andAutoUpgradesLegacySha256Hash() = runBlocking {
        val legacyPassword = "LegacyUser#2025"
        val legacyHash = MessageDigest.getInstance("SHA-256")
            .digest(legacyPassword.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        fakeUserDao.insertUser(
            UserEntity(
                name = "Legacy Account",
                email = "legacy@example.com",
                passwordHash = legacyHash,
                role = "user",
                credits = 150
            )
        )

        // Wrong password rejected
        assertTrue(authRepository.login("legacy@example.com", "WrongPass#2025").isFailure)

        // Correct legacy password succeeds and transparently upgrades hash to PBKDF2
        val loginRes = authRepository.login("legacy@example.com", legacyPassword)
        assertTrue(loginRes.isSuccess)
        val upgradedUser = fakeUserDao.getUserByEmail("legacy@example.com")
        assertNotNull(upgradedUser)
        assertTrue(upgradedUser!!.passwordHash.startsWith("pbkdf2_sha256$120000$"))
    }

    @Test
    fun creditDeduction_trialStatus_andLogout_behaveCorrectly() = runBlocking {
        val signUpRes = authRepository.signUp(
            name = "Maya Lin",
            email = "maya@example.com",
            phone = "",
            password = "QuantumPass#99"
        )
        assertTrue(signUpRes.isSuccess)
        assertTrue(authRepository.hasAvailableCredits())

        assertTrue(authRepository.deductCredit(8))
        assertEquals(142, authRepository.currentUser.value?.credits)

        val trialStatus = authRepository.getTrialStatus(authRepository.currentUser.value)
        assertEquals(142, trialStatus.remainingCredits)
        assertFalse(trialStatus.isUnlimited)
        assertFalse(trialStatus.isSecretVip)
        assertFalse(trialStatus.isTrialExpired)

        authRepository.logout()
        assertNull(authRepository.currentUser.value)
        assertFalse(authRepository.hasAvailableCredits())
    }

    @Test
    fun passwordReset_enforcesStrongPolicy_andSecretBypassIsDisabled() = runBlocking {
        authRepository.signUp(
            name = "Liam Chen",
            email = "liam@example.com",
            phone = "",
            password = "InitialPass#1"
        )

        // Weak 6-char reset must fail
        val weakReset = authRepository.resetPassword("liam@example.com", "123456")
        assertTrue(weakReset.isFailure)

        // Strong reset succeeds and allows login
        val strongReset = authRepository.resetPassword("liam@example.com", "UpdatedPass@2026")
        assertTrue(strongReset.isSuccess)
        assertTrue(authRepository.login("liam@example.com", "UpdatedPass@2026").isSuccess)

        // Hardcoded secret email bypass disabled; short transaction references rejected
        assertFalse(AuthRepository.isSecretEmail("vip-test@example.com"))
        assertTrue(authRepository.upgradeUserToUnlimited("1 Month Pro", "123").isFailure)
        assertTrue(authRepository.upgradeUserToUnlimited("1 Month Pro", "UTR987654321").isSuccess)
        assertTrue(authRepository.currentUser.value?.isUnlimited == true)
    }

    @Test
    fun configuredVipSecret_grantsLifetimeVipAndInfinityCredits_onlyWithExactMatch() = runBlocking {
        // Placeholders must never authenticate
        val placeholderRepo = AuthRepository(
            userDao = InMemoryUserDao(),
            context = null,
            vipCredentialsProvider = {
                AuthRepository.VIP_EMAIL_PLACEHOLDER to AuthRepository.VIP_PASSWORD_PLACEHOLDER
            }
        )
        assertTrue(
            placeholderRepo.login(
                AuthRepository.VIP_EMAIL_PLACEHOLDER,
                AuthRepository.VIP_PASSWORD_PLACEHOLDER
            ).isFailure
        )

        // Configured secret credentials grant lifetime VIP & infinity credits
        val configuredRepo = AuthRepository(
            userDao = InMemoryUserDao(),
            context = null,
            vipCredentialsProvider = { "vip.owner@example.com" to "SyntheticVip#2026!" }
        )

        // Wrong password for configured VIP email must fail
        assertTrue(configuredRepo.login("vip.owner@example.com", "WrongPass#2026!").isFailure)

        // Exact match succeeds with lifetime VIP and non-depleting infinity credits
        val vipLogin = configuredRepo.login("VIP.Owner@example.com", "SyntheticVip#2026!")
        assertTrue(vipLogin.isSuccess)
        val vipUser = vipLogin.getOrThrow()
        assertTrue(vipUser.isUnlimited)
        assertEquals("vip", vipUser.role)
        assertEquals(AuthRepository.UNLIMITED_CREDITS_VALUE, vipUser.credits)
        assertTrue(vipUser.passwordHash.startsWith("pbkdf2_sha256$120000$"))

        // Credits never deplete and trial never expires
        assertTrue(configuredRepo.deductCredit(500))
        val (allowed, deducted, _) = configuredRepo.recordChatMessageAndDeductCredit()
        assertTrue(allowed)
        assertFalse(deducted)
        assertEquals(AuthRepository.UNLIMITED_CREDITS_VALUE, configuredRepo.currentUser.value?.credits)

        val status = configuredRepo.getTrialStatus(configuredRepo.currentUser.value)
        assertTrue(status.isUnlimited)
        assertTrue(status.isSecretVip)
        assertFalse(status.isTrialExpired)
    }

    @Test
    fun responsiveBreakpoints_classifySmallStandardLargeMobileAndTabletCorrectly() {
        assertEquals(QuantumWindowSize.COMPACT, quantumWindowSizeForWidth(320.dp))  // Small mobile
        assertEquals(QuantumWindowSize.COMPACT, quantumWindowSizeForWidth(390.dp))  // Standard mobile
        assertEquals(QuantumWindowSize.COMPACT, quantumWindowSizeForWidth(480.dp))  // Large mobile
        assertEquals(QuantumWindowSize.MEDIUM, quantumWindowSizeForWidth(700.dp))   // Foldable / small tablet
        assertEquals(QuantumWindowSize.EXPANDED, quantumWindowSizeForWidth(960.dp)) // Tablet / desktop
    }

    @Test
    fun primaryDestinations_andStudioCards_preserveAllKeyRoutesIncludingFlashcards() {
        val primaryRoutes = QUANTUM_PRIMARY_DESTINATIONS.map { it.route }
        assertEquals(listOf("dashboard", "nexarvis", "chat", "nexora_academy", "profile"), primaryRoutes)

        val divisionRoutes = com.example.ui.components.NEXORA_DIVISION_DESTINATIONS.map { it.route }
        assertEquals(
            listOf("nexora_prism", "nexora_tools", "nexora_solutions", "nexora_labs", "nexora_academy"),
            divisionRoutes
        )

        val studioRoutes = FUTURISTIC_STUDIO_CARDS.map { it.route }
        assertTrue(studioRoutes.contains("chat"))
        assertTrue(studioRoutes.contains("flashcards"))
        assertTrue(studioRoutes.contains("office_tools"))
        assertTrue(studioRoutes.contains("code_studio"))
        assertTrue(studioRoutes.contains("device_control"))
        assertTrue(studioRoutes.contains("automation_studio"))
    }
}

private class InMemoryUserDao : UserDao {
    private val users = MutableStateFlow<List<UserEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun getUserByEmail(email: String): UserEntity? =
        users.value.firstOrNull { it.email.equals(email, ignoreCase = true) }

    override fun getUserById(id: Long): Flow<UserEntity?> =
        users.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getUserByIdSync(id: Long): UserEntity? =
        users.value.firstOrNull { it.id == id }

    override fun getAllUsers(): Flow<List<UserEntity>> = users

    override suspend fun getAllUsersSync(): List<UserEntity> = users.value

    override suspend fun getLatestUser(): UserEntity? =
        users.value.maxByOrNull { it.createdAt }

    override suspend fun insertUser(user: UserEntity): Long {
        val id = if (user.id > 0L) user.id else nextId++
        val saved = user.copy(id = id)
        users.value = users.value.filterNot { it.id == id } + saved
        return id
    }

    override suspend fun updateUser(user: UserEntity) {
        users.value = users.value.map { if (it.id == user.id) user else it }
    }

    override suspend fun updateUserStatus(userId: Long, isActive: Boolean) {
        users.value = users.value.map { if (it.id == userId) it.copy(isActive = isActive) else it }
    }

    override suspend fun updateUserRole(userId: Long, role: String) {
        users.value = users.value.map { if (it.id == userId) it.copy(role = role) else it }
    }

    override suspend fun updateUserCredits(userId: Long, credits: Int) {
        users.value = users.value.map { if (it.id == userId) it.copy(credits = credits) else it }
    }

    override suspend fun updateUserUnlimited(userId: Long, isUnlimited: Boolean) {
        users.value = users.value.map { if (it.id == userId) it.copy(isUnlimited = isUnlimited) else it }
    }

    override fun getUserCount(): Flow<Int> = users.map { it.size }
}
