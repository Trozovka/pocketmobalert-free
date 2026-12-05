package com.trozovka.pocketmobalert.play

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.trozovka.pocketmobalert.core.entitlement.EntitlementManager
import com.trozovka.pocketmobalert.core.entitlement.FreeEntitlementManager
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Google Play build's entitlement manager: Pro is unlocked by a real one-time Google Play
 * purchase of [PRODUCT_ID].
 *
 * No trial period: Play Store review expects a purchase to mean exactly what it says, and
 * Play's own refund window covers "try before you're sure" instead.
 * Never a hard lock either way -- falls back to exactly [FreeEntitlementManager] until purchased.
 *
 * [activityProvider] supplies the current resumed Activity for launchBillingFlow, which needs a
 * real Activity, not just the Application context this class is otherwise constructed with --
 * see PlayApplication for how that's tracked without touching shared :core code.
 */
class PlayEntitlementManager(
    context: Context,
    private val activityProvider: () -> Activity?,
) : EntitlementManager {
    private val appContext = context.applicationContext
    private val fallback = FreeEntitlementManager()

    @Volatile private var lastMessage: String? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, _ ->
        // Acknowledgment happens in isPurchased(); here we only keep a plain result line for the UI.
        lastMessage = when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> "Thank you! Pro is being unlocked."
            BillingClient.BillingResponseCode.USER_CANCELED -> "Purchase cancelled. The free version keeps working."
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> "You already own Pro. It is unlocked."
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "Pro is not available for your Google account or country yet."
            else -> "Google Play could not finish the purchase (code ${result.responseCode}). Please try again later."
        }
    }

    override fun lastActionMessage(): String? = lastMessage

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    private var connectionReady = false

    private suspend fun ensureConnected() {
        if (connectionReady && billingClient.isReady) return
        suspendCoroutine<Unit> { cont ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    connectionReady = result.responseCode == com.android.billingclient.api.BillingClient.BillingResponseCode.OK
                    cont.resume(Unit)
                }

                override fun onBillingServiceDisconnected() {
                    connectionReady = false
                }
            })
        }
    }

    /** Real Google Play purchase check -- queried fresh each call rather than cached. */
    private suspend fun isPurchased(): Boolean {
        ensureConnected()
        if (!billingClient.isReady) return false
        val result = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
        )
        val purchase = result.purchasesList.find {
            it.products.contains(PRODUCT_ID) && it.purchaseState == Purchase.PurchaseState.PURCHASED
        } ?: return false

        if (!purchase.isAcknowledged) {
            // Non-consumable purchases Google doesn't see acknowledged within 3 days are
            // auto-refunded -- acknowledge as soon as we observe it, not just at first purchase.
            billingClient.acknowledgePurchase(
                com.android.billingclient.api.AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build(),
            )
        }
        return true
    }

    override suspend fun maxPairedCrewDevices(): Int? =
        if (isPurchased()) null else fallback.maxPairedCrewDevices()

    override suspend fun isHistoryAndExportUnlocked(): Boolean =
        if (isPurchased()) true else fallback.isHistoryAndExportUnlocked()

    override suspend fun isOpenCpnIntegrationUnlocked(): Boolean =
        if (isPurchased()) true else fallback.isOpenCpnIntegrationUnlocked()

    override suspend fun licenseStatusMessage(): String =
        if (isPurchased()) {
            "Pro unlocked. Thank you for your support!"
        } else {
            "Free version: the full alarm works, up to 2 crew. Pro (one payment) adds unlimited crew, " +
                "full alert history and the OpenCPN waypoint."
        }

    /** No text-entry concept for Play Billing -- the shared LicenseSection UI's text field is
     * simply unused for this tier, left blank rather than prefilled with anything misleading. */
    override fun getLicenseKeyInput(): String = ""

    // Google Play sells through its own purchase sheet: no key box, no mention of other stores.
    override fun usesLicenseKeyField(): Boolean = false

    override fun activateButtonLabel(): String = "Buy Pro"

    /** [key] is ignored -- Play Billing has no license-key concept. Tapping "Activate" in the
     * shared UI launches Google's own purchase sheet instead of verifying typed text. */
    override suspend fun setLicenseKeyAndVerify(key: String) {
        if (isPurchased()) { lastMessage = "You already own Pro. It is unlocked."; return }
        val activity = activityProvider() ?: run { lastMessage = "Please try again."; return }
        ensureConnected()
        if (!billingClient.isReady) {
            lastMessage = "Could not reach Google Play. Check that the Play Store app is signed in, then try again."
            return
        }

        val productDetailsResult = billingClient.queryProductDetails(
            QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(PRODUCT_ID)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build(),
                    ),
                )
                .build(),
        )
        val productDetails = productDetailsResult.productDetailsList?.firstOrNull() ?: run {
            lastMessage = "Pro is not available to buy right now. Please try again later."
            return
        }
        lastMessage = null

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build(),
                ),
            )
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
        // launchBillingFlow only opens Google's purchase sheet; the actual result arrives later
        // via purchasesUpdatedListener/a fresh isPurchased() check, not synchronously here --
        // the caller's immediate re-check of licenseStatusMessage() may still show "not
        // purchased" until the user backs out of the Play sheet and the screen recomposes.
    }

    companion object {
        /** Must exactly match the one-time in-app product ID created in Play Console. Verify
         * this string against the real Play Console listing before a release. */
        const val PRODUCT_ID = "pro_unlock"
    }
}
