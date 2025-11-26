package com.recipescaler.data.repository

import android.app.Activity
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.recipescaler.util.BillingManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillingRepository @Inject constructor(
    private val billingManager: BillingManager
) {

    fun isPremium(): Flow<Boolean> {
        return billingManager.userPreferences.map { it.isPremium }
    }

    fun getProductDetails(): Flow<ProductDetails?> {
        return billingManager.productDetailsFlow
    }

    suspend fun launchBillingFlow(activity: Activity): Boolean {
        return billingManager.launchBillingFlow(activity)
    }

    fun observePurchases(): Flow<List<Purchase>> {
        return billingManager.purchasesFlow
    }
}