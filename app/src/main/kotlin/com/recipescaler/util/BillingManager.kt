package com.recipescaler.util

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.recipescaler.data.datastore.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BillingManager @Inject constructor(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    private lateinit var billingClient: BillingClient
    private val productIds = listOf("recipe_scaler_premium")

    private val _purchasesFlow = MutableStateFlow<List<Purchase>>(emptyList())
    val purchasesFlow: Flow<List<Purchase>> = _purchasesFlow.asStateFlow()

    private val _productDetailsFlow = MutableStateFlow<ProductDetails?>(null)
    val productDetailsFlow: Flow<ProductDetails?> = _productDetailsFlow.asStateFlow()

    val userPreferences = settingsDataStore.userPreferences

    init {
        setupBillingClient()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(context)
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    _purchasesFlow.value = purchases
                    for (purchase in purchases) {
                        handlePurchase(purchase)
                    }
                }
            }
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                    queryPurchases()
                }
            }

            override fun onBillingServiceDisconnected() {
                setupBillingClient()
            }
        })
    }

    private fun queryProductDetails() {
        val queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map { productId ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                }
            )
            .build()

        billingClient.queryProductDetailsAsync(queryProductDetailsParams) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _productDetailsFlow.value = productDetailsList.firstOrNull()
            }
        }
    }

    private fun queryPurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _purchasesFlow.value = purchases
            }
        }
    }

    suspend fun launchBillingFlow(activity: Activity): Boolean = suspendCancellableCoroutine { continuation ->
        val productDetails = _productDetailsFlow.value ?: run {
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
            )
            .build()

        val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)
        continuation.resume(billingResult.responseCode == BillingClient.BillingResponseCode.OK)
    }

    private fun handlePurchase(purchase: Purchase) {
        // Acknowledge purchase
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        CoroutineScope(Dispatchers.IO).launch {
                            settingsDataStore.setPremium(true)
                        }
                    }
                }
            }
        }
    }
}