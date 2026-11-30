package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ADMIN_BOOTSTRAP_EMAIL
import com.example.data.model.FinancialCalculators
import com.example.data.model.InvestmentFrequency
import com.example.data.model.InvestmentPlan
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentStatus
import com.example.data.model.InvestmentTransaction
import com.example.data.model.PlanType
import com.example.data.model.RiskProfile
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.model.defaultDemoPlans
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class InvestRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                    ?: "Investor").take(60)
                val safeEmail = (user.email ?: "").take(120)
                val roleValue = if (user.isEmailVerified && safeEmail.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
                    "ADMIN"
                } else {
                    "USER"
                }
                val payload = buildMap<String, Any?> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("email", safeEmail)
                    put("photoUrl", user.photoUrl?.toString()?.take(500))
                    put("riskProfile", RiskProfile.BALANCED.name)
                    put("weeklyTargetInr", 1000L)
                    put("weeklyReminderEnabled", true)
                    put("role", roleValue)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }.filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        riskProfile: RiskProfile,
        weeklyTargetInr: Long,
        weeklyReminderEnabled: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId || isCurrentUserAdmin()) { "Cannot update another user's profile." }
            val trimmedName = displayName.trim().take(60)
            require(trimmedName.isNotEmpty()) { "Display name cannot be empty." }
            val safeTarget = weeklyTargetInr.coerceIn(0L, 10_000_000L)
            db.collection("users").document(userId).update(
                mapOf(
                    "displayName" to trimmedName,
                    "riskProfile" to riskProfile.name,
                    "weeklyTargetInr" to safeTarget,
                    "weeklyReminderEnabled" to weeklyReminderEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observePlans(): Flow<List<InvestmentPlan>> = flow {
        val path = "plans"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    val remote = snapshot.toObjects(
                        InvestmentPlan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.active }
                    if (remote.isNotEmpty()) {
                        remote.sortedBy { it.minAmountInr }
                    } else {
                        defaultDemoPlans()
                    }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserInvestments(userId: String): Flow<List<InvestmentPosition>> = flow {
        val path = "investments"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        InvestmentPosition::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserTransactions(userId: String): Flow<List<InvestmentTransaction>> = flow {
        val path = "transactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        InvestmentTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun startInvestmentPlan(
        plan: InvestmentPlan,
        principalInr: Double,
        weeklyContributionInr: Double,
        durationMonths: Long,
        frequency: InvestmentFrequency
    ): Result<Unit> {
        val path = "investments"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before investing.")
            val uid = user.uid
            val safePrincipal = FinancialCalculators.roundTwoDecimals(principalInr.coerceIn(100.0, 100_000_000.0))
            val safeWeekly = FinancialCalculators.roundTwoDecimals(weeklyContributionInr.coerceIn(0.0, 10_000_000.0))
            val safeDuration = durationMonths.coerceIn(1L, 120L)
            val safePlanName = plan.name.trim().take(60).ifEmpty { "Demo Plan" }
            val safePlanId = plan.id.ifBlank { safePlanName.lowercase().replace(" ", "_") }.take(64)
            val safeEmail = (user.email ?: "").take(120)

            val invRef = db.collection("investments").document()
            val txRef = db.collection("transactions").document()
            val batch = db.batch()

            val invPayload = mapOf(
                "userId" to uid,
                "userEmail" to safeEmail,
                "planId" to safePlanId,
                "planName" to safePlanName,
                "planType" to plan.planType,
                "principalInr" to safePrincipal,
                "weeklyContributionInr" to safeWeekly,
                "illustrativeMonthlyRatePct" to plan.illustrativeMonthlyRatePct.coerceIn(0.1, 100.0),
                "durationMonths" to safeDuration,
                "cyclesCompleted" to 0L,
                "illustrativeCurrentValueInr" to safePrincipal,
                "frequency" to frequency.name,
                "status" to InvestmentStatus.ACTIVE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val noteText = if (frequency == InvestmentFrequency.WEEKLY && safeWeekly > 0.0) {
                "Illustrative ${frequency.label} plan started (${FinancialCalculators.formatInr(safeWeekly)}/wk)"
            } else {
                "Illustrative ${safePlanName} demo position started"
            }.take(200)

            val txPayload = mapOf(
                "userId" to uid,
                "investmentId" to invRef.id,
                "planName" to safePlanName,
                "type" to TransactionType.PLAN_START.name,
                "amountInr" to safePrincipal,
                "status" to TransactionStatus.COMPLETED.name,
                "note" to noteText,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            batch.set(invRef, invPayload)
            batch.set(txRef, txPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordWeeklyDeposit(
        position: InvestmentPosition,
        depositAmountInr: Double
    ): Result<Unit> {
        val path = "investments/${position.id}"
        return try {
            val uid = requireUserId()
            require(position.id.isNotBlank()) { "Investment ID is missing." }
            check(position.userId == uid) { "Cannot modify another user's investment." }
            val safeDeposit = FinancialCalculators.roundTwoDecimals(depositAmountInr.coerceIn(100.0, 10_000_000.0))
            val weeklyRate = (position.illustrativeMonthlyRatePct / 4.33) / 100.0
            val newPrincipal = FinancialCalculators.roundTwoDecimals(position.principalInr + safeDeposit)
            val newCurrentValue = FinancialCalculators.roundTwoDecimals(
                (position.illustrativeCurrentValueInr + safeDeposit) * (1.0 + weeklyRate)
            )
            val newCycles = (position.cyclesCompleted + 1L).coerceAtMost(520L)

            val invRef = db.collection("investments").document(position.id)
            val txRef = db.collection("transactions").document()
            val batch = db.batch()
            batch.update(
                invRef,
                mapOf(
                    "principalInr" to newPrincipal,
                    "cyclesCompleted" to newCycles,
                    "illustrativeCurrentValueInr" to newCurrentValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "investmentId" to position.id,
                    "planName" to position.planName.take(60),
                    "type" to TransactionType.WEEKLY_DEPOSIT.name,
                    "amountInr" to safeDeposit,
                    "status" to TransactionStatus.COMPLETED.name,
                    "note" to "Weekly illustrative deposit (Cycle #$newCycles)".take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun simulateReturnCycle(position: InvestmentPosition): Result<Unit> {
        val path = "investments/${position.id}"
        return try {
            val uid = requireUserId()
            require(position.id.isNotBlank()) { "Investment ID is missing." }
            check(position.userId == uid) { "Cannot simulate another user's investment." }
            val ratePct = if (position.frequencyEnum() == InvestmentFrequency.WEEKLY) {
                position.illustrativeMonthlyRatePct / 4.33
            } else {
                position.illustrativeMonthlyRatePct
            }
            val gain = FinancialCalculators.roundTwoDecimals(
                (position.illustrativeCurrentValueInr * (ratePct / 100.0)).coerceAtLeast(1.0)
            )
            val newCurrentValue = FinancialCalculators.roundTwoDecimals(position.illustrativeCurrentValueInr + gain)
            val newCycles = (position.cyclesCompleted + 1L).coerceAtMost(520L)

            val invRef = db.collection("investments").document(position.id)
            val txRef = db.collection("transactions").document()
            val batch = db.batch()
            batch.update(
                invRef,
                mapOf(
                    "cyclesCompleted" to newCycles,
                    "illustrativeCurrentValueInr" to newCurrentValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "investmentId" to position.id,
                    "planName" to position.planName.take(60),
                    "type" to TransactionType.DEMO_RETURN.name,
                    "amountInr" to gain,
                    "status" to TransactionStatus.COMPLETED.name,
                    "note" to "Illustrative cycle #$newCycles return simulation".take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun closeInvestment(position: InvestmentPosition): Result<Unit> {
        val path = "investments/${position.id}"
        return try {
            val uid = requireUserId()
            require(position.id.isNotBlank()) { "Investment ID is missing." }
            check(position.userId == uid) { "Cannot close another user's investment." }

            val invRef = db.collection("investments").document(position.id)
            val txRef = db.collection("transactions").document()
            val batch = db.batch()
            batch.update(
                invRef,
                mapOf(
                    "status" to InvestmentStatus.CLOSED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "investmentId" to position.id,
                    "planName" to position.planName.take(60),
                    "type" to TransactionType.WITHDRAWAL.name,
                    "amountInr" to FinancialCalculators.roundTwoDecimals(position.illustrativeCurrentValueInr.coerceAtLeast(1.0)),
                    "status" to TransactionStatus.COMPLETED.name,
                    "note" to "Demo position closed (${position.cyclesCompleted} cycles)".take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Operations (Enforced by isAdmin() in firestore.rules) ---

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllInvestments(): Flow<List<InvestmentPosition>> = flow {
        val path = "investments"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(InvestmentPosition::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllTransactions(): Flow<List<InvestmentTransaction>> = flow {
        val path = "transactions"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(InvestmentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun seedDefaultPlansToCloud(): Result<Unit> {
        val path = "plans"
        return try {
            requireUserId()
            val batch = db.batch()
            defaultDemoPlans().forEach { plan ->
                val ref = db.collection("plans").document(plan.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to plan.name,
                        "subtitle" to plan.subtitle,
                        "minAmountInr" to plan.minAmountInr,
                        "illustrativeMonthlyRatePct" to plan.illustrativeMonthlyRatePct,
                        "illustrativeWeeklyRatePct" to plan.illustrativeWeeklyRatePct,
                        "durationMonths" to plan.durationMonths,
                        "planType" to plan.planType,
                        "tierBadge" to plan.tierBadge,
                        "weeklyOptionSupported" to plan.weeklyOptionSupported,
                        "active" to plan.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertPlan(
        planId: String?,
        name: String,
        subtitle: String,
        minAmountInr: Long,
        monthlyRatePct: Double,
        weeklyRatePct: Double,
        durationMonths: Long,
        planType: PlanType,
        tierBadge: String,
        weeklyOptionSupported: Boolean,
        active: Boolean
    ): Result<Unit> {
        val cleanId = planId?.takeIf { it.isNotBlank() }
            ?: "custom_${System.currentTimeMillis()}"
        val path = "plans/$cleanId"
        return try {
            requireUserId()
            val safeName = name.trim().take(60)
            require(safeName.length >= 2) { "Plan name must be at least 2 characters." }
            val docRef = db.collection("plans").document(cleanId)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "name" to safeName,
                        "subtitle" to subtitle.trim().take(160),
                        "minAmountInr" to minAmountInr.coerceIn(100L, 10_000_000L),
                        "illustrativeMonthlyRatePct" to monthlyRatePct.coerceIn(0.1, 100.0),
                        "illustrativeWeeklyRatePct" to weeklyRatePct.coerceIn(0.05, 50.0),
                        "durationMonths" to durationMonths.coerceIn(1L, 120L),
                        "planType" to planType.name,
                        "tierBadge" to tierBadge.trim().take(30).ifEmpty { "Demo" },
                        "weeklyOptionSupported" to weeklyOptionSupported,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "name" to safeName,
                        "subtitle" to subtitle.trim().take(160),
                        "minAmountInr" to minAmountInr.coerceIn(100L, 10_000_000L),
                        "illustrativeMonthlyRatePct" to monthlyRatePct.coerceIn(0.1, 100.0),
                        "illustrativeWeeklyRatePct" to weeklyRatePct.coerceIn(0.05, 50.0),
                        "durationMonths" to durationMonths.coerceIn(1L, 120L),
                        "planType" to planType.name,
                        "tierBadge" to tierBadge.trim().take(30).ifEmpty { "Demo" },
                        "weeklyOptionSupported" to weeklyOptionSupported,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTransactionStatus(
        txId: String,
        newStatus: TransactionStatus,
        note: String
    ): Result<Unit> {
        val path = "transactions/$txId"
        return try {
            requireUserId()
            require(txId.isNotBlank()) { "Transaction ID is blank." }
            db.collection("transactions").document(txId).update(
                mapOf(
                    "status" to newStatus.name,
                    "note" to note.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
