package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.InvestRepository
import com.example.data.model.InvestmentPlan
import com.example.data.model.InvestmentPosition
import com.example.data.model.InvestmentTransaction
import com.example.data.model.PlanType
import com.example.data.model.TransactionStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfile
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

class AdminViewModel(
    private val repository: InvestRepository,
    val currentUserId: String
) : ViewModel() {

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers().toUiStateFlow("Failed to load users")

    val allInvestmentsState: StateFlow<UiState<List<InvestmentPosition>>> =
        repository.observeAllInvestments().toUiStateFlow("Failed to load all investments")

    val allTransactionsState: StateFlow<UiState<List<InvestmentTransaction>>> =
        repository.observeAllTransactions().toUiStateFlow("Failed to load all transactions")

    val plansState: StateFlow<UiState<List<InvestmentPlan>>> =
        repository.observePlans().toUiStateFlow("Failed to load plans")

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _adminFeedback = MutableStateFlow<String?>(null)
    val adminFeedback: StateFlow<String?> = _adminFeedback.asStateFlow()

    fun seedDefaultPlans() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedDefaultPlansToCloud()
            _isBusy.value = false
            _adminFeedback.value = if (res.isSuccess) {
                "Synced Starter, Weekly, Growth & Premium demo plans to Firestore"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to sync default plans"
            }
        }
    }

    fun upsertPlan(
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
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertPlan(
                planId = planId,
                name = name,
                subtitle = subtitle,
                minAmountInr = minAmountInr,
                monthlyRatePct = monthlyRatePct,
                weeklyRatePct = weeklyRatePct,
                durationMonths = durationMonths,
                planType = planType,
                tierBadge = tierBadge,
                weeklyOptionSupported = weeklyOptionSupported,
                active = active
            )
            _isBusy.value = false
            _adminFeedback.value = if (res.isSuccess) {
                "Saved plan \"$name\""
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save plan"
            }
        }
    }

    fun updateTransactionStatus(txId: String, status: TransactionStatus, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateTransactionStatus(txId, status, note)
            _isBusy.value = false
            _adminFeedback.value = if (res.isSuccess) {
                "Transaction marked ${status.label}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update transaction"
            }
        }
    }

    fun clearFeedback() {
        _adminFeedback.value = null
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> =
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
                initialValue = UiState.Loading
            )

    private companion object {
        const val TAG = "AdminVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
