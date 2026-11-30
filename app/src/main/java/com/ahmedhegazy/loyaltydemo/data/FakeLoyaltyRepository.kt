package com.ahmedhegazy.loyaltydemo.data

import kotlin.math.floor

/**
 * Demo data until the store's Business Central is connected.
 * The first receipt matches the real sample receipt (T0401000000004, 12.73 LYD).
 */
class FakeLoyaltyRepository : LoyaltyRepository {

    override val rules = LoyaltyRules()

    private val posSales = listOf(
        Receipt("T0401000000004", "الفرع الرئيسي", "24/11/2026", 12.73),
        Receipt("T0401000000005", "الفرع الرئيسي", "25/11/2026", 25.50),
        Receipt("T0401000000006", "الفرع الرئيسي", "27/11/2026", 18.00),
        Receipt("T0401000000007", "الفرع الرئيسي", "28/11/2026", 40.00),
    ).associateBy { it.receiptNumber }

    private val claimed = mutableListOf<Pair<Receipt, Int>>()
    private val issuedCoupons = mutableListOf<Coupon>()
    private var balance = 0
    private var couponSequence = 1

    override fun sendOtp(phone: String): Boolean = phone.filter(Char::isDigit).length >= 9

    // Demo code; the real app sends it through the store's SMS service
    override fun verifyOtp(phone: String, code: String): Boolean = code == DEMO_OTP

    override fun points(): Int = balance

    override fun history(): List<Pair<Receipt, Int>> = claimed.reversed()

    override fun coupons(): List<Coupon> = issuedCoupons.reversed()

    override fun claimReceipt(receiptNumber: String): ClaimResult {
        val number = receiptNumber.trim().uppercase()
        if (claimed.any { it.first.receiptNumber == number }) return ClaimResult.AlreadyClaimed
        val receipt = posSales[number] ?: return ClaimResult.NotFound

        val earned = floor(receipt.amount).toInt() * rules.pointsPerCurrencyUnit
        claimed += receipt to earned
        balance += earned

        var coupon: Coupon? = null
        if (balance >= rules.pointsForCoupon) {
            balance -= rules.pointsForCoupon
            coupon = Coupon(
                code = "WL-%02d-%04d".format(rules.discountPercent, couponSequence++),
                discountPercent = rules.discountPercent,
            )
            issuedCoupons += coupon
        }
        return ClaimResult.Added(receipt, earned, coupon)
    }

    override fun redeemCoupon(code: String): RedeemResult {
        val index = issuedCoupons.indexOfFirst { it.code == code.trim().uppercase() }
        if (index == -1) return RedeemResult.Invalid
        val coupon = issuedCoupons[index]
        if (coupon.used) return RedeemResult.AlreadyUsed
        issuedCoupons[index] = coupon.copy(used = true)
        return RedeemResult.Redeemed(coupon)
    }

    companion object {
        const val DEMO_OTP = "1234"
    }
}
