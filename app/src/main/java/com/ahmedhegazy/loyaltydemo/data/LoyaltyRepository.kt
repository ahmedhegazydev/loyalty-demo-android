package com.ahmedhegazy.loyaltydemo.data

/** A sale read from the POS (LS Central / Business Central) by its receipt number. */
data class Receipt(
    val receiptNumber: String,
    val store: String,
    val date: String,
    val amount: Double,
    val currency: String = "LYD",
)

data class Coupon(
    val code: String,
    val discountPercent: Int,
    val used: Boolean = false,
)

/** Loyalty rules the store owner sets from the admin panel. */
data class LoyaltyRules(
    val pointsPerCurrencyUnit: Int = 1,
    val pointsForCoupon: Int = 50,
    val discountPercent: Int = 10,
)

sealed interface ClaimResult {
    data class Added(val receipt: Receipt, val pointsEarned: Int, val newCoupon: Coupon?) : ClaimResult
    data object AlreadyClaimed : ClaimResult
    data object NotFound : ClaimResult
}

sealed interface RedeemResult {
    data class Redeemed(val coupon: Coupon) : RedeemResult
    data object AlreadyUsed : RedeemResult
    data object Invalid : RedeemResult
}

/**
 * The app only talks to this interface. The demo uses [FakeLoyaltyRepository];
 * the real app swaps in an implementation that calls our backend, which reads
 * the sale from Business Central (OData web service) on the store's server.
 */
interface LoyaltyRepository {
    val rules: LoyaltyRules
    fun sendOtp(phone: String): Boolean
    fun verifyOtp(phone: String, code: String): Boolean
    fun points(): Int
    fun history(): List<Pair<Receipt, Int>>
    fun coupons(): List<Coupon>
    fun claimReceipt(receiptNumber: String): ClaimResult
    fun redeemCoupon(code: String): RedeemResult
}
