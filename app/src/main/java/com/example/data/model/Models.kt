package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class RiskProfile(val label: String, val summary: String) {
    CONSERVATIVE("Conservative", "Steady illustrative pacing with lower volatility"),
    BALANCED("Balanced", "Mix of weekly discipline and moderate demo growth"),
    GROWTH("Growth", "Higher illustrative compounding target over longer terms");

    companion object {
        fun fromRaw(raw: String?): RiskProfile =
            entries.firstOrNull { it.name == raw } ?: BALANCED
    }
}

enum class PlanType(val label: String) {
    STARTER("Starter"),
    WEEKLY("Weekly"),
    GROWTH("Growth"),
    PREMIUM("Premium"),
    CUSTOM("Custom");

    companion object {
        fun fromRaw(raw: String?): PlanType =
            entries.firstOrNull { it.name == raw } ?: STARTER
    }
}

enum class InvestmentFrequency(val label: String) {
    ONE_TIME("One-Time"),
    WEEKLY("Weekly SIP"),
    MONTHLY("Monthly");

    companion object {
        fun fromRaw(raw: String?): InvestmentFrequency =
            entries.firstOrNull { it.name == raw } ?: ONE_TIME
    }
}

enum class InvestmentStatus(val label: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    CLOSED("Closed");

    companion object {
        fun fromRaw(raw: String?): InvestmentStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class TransactionType(val label: String) {
    PLAN_START("Plan Start"),
    WEEKLY_DEPOSIT("Weekly Deposit"),
    DEMO_RETURN("Illustrative Gain"),
    WITHDRAWAL("Demo Withdrawal");

    companion object {
        fun fromRaw(raw: String?): TransactionType =
            entries.firstOrNull { it.name == raw } ?: PLAN_START
    }
}

enum class TransactionStatus(val label: String) {
    COMPLETED("Completed"),
    PENDING("Pending"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): TransactionStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val riskProfile: String = RiskProfile.BALANCED.name,
    val weeklyTargetInr: Long = 1000L,
    val weeklyReminderEnabled: Boolean = true,
    val role: String = "USER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun riskEnum(): RiskProfile = RiskProfile.fromRaw(riskProfile)
    fun isAdminRole(): Boolean = role == "ADMIN" || email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class InvestmentPlan(
    @DocumentId val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val minAmountInr: Long = 500L,
    val illustrativeMonthlyRatePct: Double = 6.5,
    val illustrativeWeeklyRatePct: Double = 1.5,
    val durationMonths: Long = 3L,
    val planType: String = PlanType.STARTER.name,
    val tierBadge: String = "Entry",
    val weeklyOptionSupported: Boolean = true,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): PlanType = PlanType.fromRaw(planType)
}

@Keep
@IgnoreExtraProperties
data class InvestmentPosition(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val planId: String = "",
    val planName: String = "",
    val planType: String = PlanType.STARTER.name,
    val principalInr: Double = 0.0,
    val weeklyContributionInr: Double = 0.0,
    val illustrativeMonthlyRatePct: Double = 6.5,
    val durationMonths: Long = 3L,
    val cyclesCompleted: Long = 0L,
    val illustrativeCurrentValueInr: Double = 0.0,
    val frequency: String = InvestmentFrequency.ONE_TIME.name,
    val status: String = InvestmentStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): InvestmentStatus = InvestmentStatus.fromRaw(status)
    fun frequencyEnum(): InvestmentFrequency = InvestmentFrequency.fromRaw(frequency)
    fun typeEnum(): PlanType = PlanType.fromRaw(planType)
    val illustrativeProfitInr: Double get() = illustrativeCurrentValueInr - principalInr
    val illustrativeProfitPct: Double
        get() = if (principalInr > 0.0) ((illustrativeCurrentValueInr - principalInr) / principalInr) * 100.0 else 0.0
}

@Keep
@IgnoreExtraProperties
data class InvestmentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val investmentId: String = "",
    val planName: String = "",
    val type: String = TransactionType.PLAN_START.name,
    val amountInr: Double = 0.0,
    val status: String = TransactionStatus.COMPLETED.name,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): TransactionType = TransactionType.fromRaw(type)
    fun statusEnum(): TransactionStatus = TransactionStatus.fromRaw(status)
}

const val ADMIN_BOOTSTRAP_EMAIL = "babarkishan276@gmail.com"

fun defaultDemoPlans(): List<InvestmentPlan> = listOf(
    InvestmentPlan(
        id = "starter_plan",
        name = "Starter Plan",
        subtitle = "Begin smart wealth tracking with a compact ₹500 illustrative tier.",
        minAmountInr = 500L,
        illustrativeMonthlyRatePct = 6.5,
        illustrativeWeeklyRatePct = 1.5,
        durationMonths = 3L,
        planType = PlanType.STARTER.name,
        tierBadge = "Entry • ₹500",
        weeklyOptionSupported = true,
        active = true
    ),
    InvestmentPlan(
        id = "weekly_plan",
        name = "Weekly Plan",
        subtitle = "Build weekly compounding habits starting at ₹1,000 per cycle.",
        minAmountInr = 1000L,
        illustrativeMonthlyRatePct = 7.5,
        illustrativeWeeklyRatePct = 1.8,
        durationMonths = 6L,
        planType = PlanType.WEEKLY.name,
        tierBadge = "Weekly • ₹1,000",
        weeklyOptionSupported = true,
        active = true
    ),
    InvestmentPlan(
        id = "growth_plan",
        name = "Growth Plan",
        subtitle = "Balanced illustrative portfolio planner tailored for mid-term milestones.",
        minAmountInr = 5000L,
        illustrativeMonthlyRatePct = 10.0,
        illustrativeWeeklyRatePct = 2.3,
        durationMonths = 12L,
        planType = PlanType.GROWTH.name,
        tierBadge = "Growth • ₹5,000",
        weeklyOptionSupported = true,
        active = true
    ),
    InvestmentPlan(
        id = "premium_plan",
        name = "Premium Plan",
        subtitle = "Flagship Gold wealth simulation model for high-discipline planning.",
        minAmountInr = 10000L,
        illustrativeMonthlyRatePct = 12.5,
        illustrativeWeeklyRatePct = 2.8,
        durationMonths = 24L,
        planType = PlanType.PREMIUM.name,
        tierBadge = "Gold • ₹10,000",
        weeklyOptionSupported = true,
        active = true
    )
)
