package com.trozovka.pocketmobalert.core.entitlement

/**
 * Free/Pro boundary: the core alarm loop is never gated -- only paired-crew capacity, alert
 * history/export, and the OpenCPN bonus integration differ.
 * [FreeEntitlementManager] implements the permanent free features. The Google Play build
 * (:play) supplies PlayEntitlementManager, which unlocks Pro after a one-time purchase through
 * Google Play and falls back to these same values until then.
 */
interface EntitlementManager {
    /** Null means unlimited. */
    suspend fun maxPairedCrewDevices(): Int?

    suspend fun isHistoryAndExportUnlocked(): Boolean

    suspend fun isOpenCpnIntegrationUnlocked(): Boolean

    /** Null means this build has no Pro unlock at all (the direct-download build) -- the UI
     * hides the section entirely rather than showing an empty one. */
    suspend fun licenseStatusMessage(): String?

    /** Text typed into the key field, if a build uses one (for prefilling the UI field). */
    fun getLicenseKeyInput(): String = ""

    /** Called when the button in the section is tapped. The Google Play build opens Google's
     * purchase sheet and ignores [key]. No-op for a build with no Pro unlock. */
    suspend fun setLicenseKeyAndVerify(key: String) {}

    /** False for stores that sell through their own purchase sheet (Google Play): the UI then
     * shows only a buy button and no key box. */
    fun usesLicenseKeyField(): Boolean = true

    /** Label of the button in the license section. */
    fun activateButtonLabel(): String = "Activate"

    /** Short result of the last Activate/Buy tap, shown under the button so a tap is never silent. */
    fun lastActionMessage(): String? = null
}

class FreeEntitlementManager : EntitlementManager {
    override suspend fun maxPairedCrewDevices(): Int? = FREE_CREW_DEVICE_CAP

    override suspend fun isHistoryAndExportUnlocked(): Boolean = false

    override suspend fun isOpenCpnIntegrationUnlocked(): Boolean = false

    override suspend fun licenseStatusMessage(): String? = null

    companion object {
        const val FREE_CREW_DEVICE_CAP = 2
    }
}
