package com.example.billing

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class BillingConnectionStatus {
    CONNECTING,
    READY,
    PRODUCT_UNAVAILABLE,
    STORE_UNAVAILABLE,
    ERROR
}

data class BillingUiState(
    val status: BillingConnectionStatus = BillingConnectionStatus.CONNECTING,
    val formattedPrice: String = DEFAULT_PRICE_DISPLAY,
    val isSubscribed: Boolean = false,
    val isPending: Boolean = false,
    val lastErrorMessage: String? = null
) {
    companion object {
        const val DEFAULT_PRICE_DISPLAY = "$8.99"
    }
}

/**
 * Real Google Play Billing integration for the optional Yawmi Pro monthly subscription ($8.99/mo).
 * Core daily features stay free; Pro unlocks Yawmi AI and removes ads.
 */
class BillingManager(
    context: Context,
    private val onSubscriptionStatusChanged: (Boolean) -> Unit
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private var productDetails: ProductDetails? = null

    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .build()

    fun startConnection() {
        runCatching {
            if (billingClient.isReady) {
                queryProductDetails()
                queryActivePurchases()
                return
            }
            _uiState.value = _uiState.value.copy(
                status = BillingConnectionStatus.CONNECTING,
                lastErrorMessage = null
            )
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        queryProductDetails()
                        queryActivePurchases()
                    } else {
                        Log.d(TAG, "Billing unavailable: ${result.debugMessage}")
                        _uiState.value = _uiState.value.copy(
                            status = BillingConnectionStatus.STORE_UNAVAILABLE,
                            lastErrorMessage = result.debugMessage.ifBlank { null }
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _uiState.value = _uiState.value.copy(
                        status = BillingConnectionStatus.STORE_UNAVAILABLE
                    )
                }
            })
        }.onFailure { error ->
            Log.w(TAG, "Billing initialization skipped: ${error.message}")
            _uiState.value = _uiState.value.copy(
                status = BillingConnectionStatus.STORE_UNAVAILABLE,
                lastErrorMessage = error.message
            )
        }
    }

    private fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID_PRO_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        runCatching {
            billingClient.queryProductDetailsAsync(params) { result, queryResult ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val details = queryResult.productDetailsList.firstOrNull()
                    if (details != null) {
                        productDetails = details
                        val price = details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.lastOrNull()
                            ?.formattedPrice
                            ?: BillingUiState.DEFAULT_PRICE_DISPLAY
                        _uiState.value = _uiState.value.copy(
                            status = BillingConnectionStatus.READY,
                            formattedPrice = price,
                            lastErrorMessage = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            status = BillingConnectionStatus.PRODUCT_UNAVAILABLE
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        status = BillingConnectionStatus.ERROR,
                        lastErrorMessage = result.debugMessage.ifBlank { null }
                    )
                }
            }
        }.onFailure { error ->
            Log.w(TAG, "queryProductDetails failed: ${error.message}")
        }
    }

    fun queryActivePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        runCatching {
            billingClient.queryPurchasesAsync(params) { result, purchases ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    handlePurchases(purchases)
                }
            }
        }.onFailure { error ->
            Log.w(TAG, "queryPurchases failed: ${error.message}")
        }
    }

    /** Launches the Google Play subscription sheet. Returns false if Play product is not yet live. */
    fun launchSubscriptionFlow(activity: Activity): Boolean {
        val details = productDetails ?: return false
        val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return false
        if (!billingClient.isReady) return false

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .setOfferToken(offerToken)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _uiState.value = _uiState.value.copy(
                lastErrorMessage = result.debugMessage.ifBlank { null }
            )
            return false
        }
        return true
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d(TAG, "Subscription flow canceled by user")
            }
            else -> {
                _uiState.value = _uiState.value.copy(
                    status = BillingConnectionStatus.ERROR,
                    lastErrorMessage = result.debugMessage.ifBlank { null }
                )
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var activeSub = false
        var pendingSub = false
        for (purchase in purchases) {
            if (PRODUCT_ID_PRO_MONTHLY in purchase.products) {
                when (purchase.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> {
                        activeSub = true
                        if (!purchase.isAcknowledged) {
                            acknowledgePurchase(purchase.purchaseToken)
                        }
                    }
                    Purchase.PurchaseState.PENDING -> {
                        pendingSub = true
                    }
                    else -> Unit
                }
            }
        }
        _uiState.value = _uiState.value.copy(
            isSubscribed = activeSub,
            isPending = pendingSub,
            lastErrorMessage = null
        )
        onSubscriptionStatusChanged(activeSub)
    }

    private fun acknowledgePurchase(token: String) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(token)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            Log.d(TAG, "acknowledgePurchase code=${result.responseCode}")
        }
    }

    fun openManageSubscriptions(context: Context) {
        val pkg = context.packageName
        val url = "https://play.google.com/store/account/subscriptions?sku=$PRODUCT_ID_PRO_MONTHLY&package=$pkg"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun endConnection() {
        runCatching {
            if (billingClient.isReady) {
                billingClient.endConnection()
            }
        }
    }

    companion object {
        private const val TAG = "YawmiBilling"
        const val PRODUCT_ID_PRO_MONTHLY = "yawmi_pro_monthly"
    }
}
