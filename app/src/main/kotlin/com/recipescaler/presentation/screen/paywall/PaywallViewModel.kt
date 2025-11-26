package com.recipescaler.presentation.screen.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.data.repository.BillingRepository
import com.recipescaler.util.AnalyticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingRepository: BillingRepository,
    private val analyticsManager: AnalyticsManager
) : ViewModel() {

    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    private val _purchaseSuccess = MutableStateFlow(false)
    val purchaseSuccess: StateFlow<Boolean> = _purchaseSuccess.asStateFlow()

    private val _purchaseError = MutableStateFlow<String?>(null)
    val purchaseError: StateFlow<String?> = _purchaseError.asStateFlow()

    fun launchPurchase(activity: Activity) {
        viewModelScope.launch {
            try {
                _isPurchasing.value = true
                val success = billingRepository.launchBillingFlow(activity)
                if (success) {
                    _purchaseSuccess.value = true
                    analyticsManager.logEvent("purchase_initiated", emptyMap())
                }
            } catch (e: Exception) {
                _purchaseError.value = e.message ?: "Purchase failed"
                analyticsManager.logEvent("purchase_error", mapOf("error" to (e.message ?: "unknown")))
            } finally {
                _isPurchasing.value = false
            }
        }
    }

    fun dismissError() {
        _purchaseError.value = null
    }
}