package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.InvestRepository
import com.example.data.model.InvestmentFrequency
import com.example.data.model.InvestmentPlan
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentTransaction
import com.example.data.model.RiskProfile
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.defaultDemoPlans
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvestViewModel(
    private val repository: InvestRepository,
    val currentUserId: String
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Failed to load profile", initial = UiState.Loading)

    val plansState: StateFlow<UiState<List<InvestmentPlan>>> =
        repository.observePlans()
            .toUiStateFlow("Failed to load plans", initial = UiState.Success(defaultDemoPlans()))

    val investmentsState: StateFlow<UiState<List<InvestmentPosition>>> =
        repository.observeUserInvestments(currentUserId)
            .toUiStateFlow("Failed to load investments", initial = UiState.Loading)

    val transactionsState: StateFlow<UiState<List<InvestmentTransaction>>> =
        repository.observeUserTransactions(currentUserId)
            .toUiStateFlow("Failed to load transactions", initial = UiState.Loading)

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun ensureProfileExists(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureUserProfile(user).onFailure { err ->
                Log.w(TAG, "Profile bootstrap failed", err)
            }
        }
    }

    fun startPlan(
        plan: InvestmentPlan,
        principalInr: Double,
        weeklyContributionInr: Double,
        durationMonths: Long,
        frequency: InvestmentFrequency
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.startInvestmentPlan(
                plan = plan,
                principalInr = principalInr,
                weeklyContributionInr = weeklyContributionInr,
                durationMonths = durationMonths,
                frequency = frequency
            )
            _isMutating.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "${plan.name} demo position started!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to start demo plan"
            }
        }
    }

    fun recordWeeklyDeposit(position: InvestmentPosition, depositAmountInr: Double) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.recordWeeklyDeposit(position, depositAmountInr)
            _isMutating.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Recorded weekly demo deposit for ${position.planName}"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to record deposit"
            }
        }
    }

    fun simulateCycle(position: InvestmentPosition) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.simulateReturnCycle(position)
            _isMutating.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Simulated illustrative return cycle for ${position.planName}"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to simulate cycle"
            }
        }
    }

    fun closePosition(position: InvestmentPosition) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.closeInvestment(position)
            _isMutating.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Closed ${position.planName} demo position"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to close position"
            }
        }
    }

    fun updateProfile(
        displayName: String,
        riskProfile: RiskProfile,
        weeklyTargetInr: Long,
        weeklyReminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateUserProfile(
                userId = currentUserId,
                displayName = displayName,
                riskProfile = riskProfile,
                weeklyTargetInr = weeklyTargetInr,
                weeklyReminderEnabled = weeklyReminderEnabled
            )
            _isMutating.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Profile preferences saved"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Unable to save profile"
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun <T> Flow<T>.toUiStateFlow(
        fallbackMessage: String,
        initial: UiState<T>
    ): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = initial
            )

    private companion object {
        const val TAG = "InvestVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
