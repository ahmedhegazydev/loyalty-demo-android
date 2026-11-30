package com.ahmedhegazy.loyaltydemo.ui

import androidx.lifecycle.ViewModel
import com.ahmedhegazy.loyaltydemo.data.ClaimResult
import com.ahmedhegazy.loyaltydemo.data.Coupon
import com.ahmedhegazy.loyaltydemo.data.FakeLoyaltyRepository
import com.ahmedhegazy.loyaltydemo.data.LoyaltyRepository
import com.ahmedhegazy.loyaltydemo.data.LoyaltyRules
import com.ahmedhegazy.loyaltydemo.data.Receipt
import com.ahmedhegazy.loyaltydemo.data.RedeemResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Screen { Login, Home, Cashier }

data class UiState(
    val screen: Screen = Screen.Login,
    val phone: String = "",
    val otpSent: Boolean = false,
    val loginError: String? = null,
    val points: Int = 0,
    val rules: LoyaltyRules = LoyaltyRules(),
    val history: List<Pair<Receipt, Int>> = emptyList(),
    val coupons: List<Coupon> = emptyList(),
    val message: String? = null,
    val messageIsError: Boolean = false,
    val cashierMessage: String? = null,
    val cashierOk: Boolean = false,
)

class LoyaltyViewModel(
    private val repository: LoyaltyRepository = FakeLoyaltyRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(UiState(rules = repository.rules))
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun onPhoneChange(phone: String) = _state.update { it.copy(phone = phone, loginError = null) }

    fun sendOtp() {
        if (repository.sendOtp(_state.value.phone)) {
            _state.update { it.copy(otpSent = true, loginError = null) }
        } else {
            _state.update { it.copy(loginError = "اكتب رقم موبايل صحيح") }
        }
    }

    fun verifyOtp(code: String) {
        if (repository.verifyOtp(_state.value.phone, code)) {
            _state.update { it.copy(screen = Screen.Home, loginError = null) }
            refresh()
        } else {
            _state.update { it.copy(loginError = "الكود غير صحيح") }
        }
    }

    fun claimReceipt(receiptNumber: String) {
        val message = when (val result = repository.claimReceipt(receiptNumber)) {
            is ClaimResult.Added -> {
                val base = "تمت إضافة ${result.pointsEarned} نقطة من إيصال ${result.receipt.receiptNumber}"
                if (result.newCoupon != null) "$base 🎉 وحصلت على كوبون خصم ${result.newCoupon.discountPercent}%" else base
            }
            ClaimResult.AlreadyClaimed -> "الإيصال ده اتسجل قبل كده"
            ClaimResult.NotFound -> "الإيصال ده مش موجود في سيستم المحل"
        }
        val isError = message.startsWith("الإيصال")
        _state.update { it.copy(message = message, messageIsError = isError) }
        refresh()
    }

    fun onBarcodeNotFound() =
        _state.update { it.copy(message = "مقدرناش نقرا الباركود، جرّب صورة أوضح", messageIsError = true) }

    fun dismissMessage() = _state.update { it.copy(message = null) }

    fun openCashier() = _state.update { it.copy(screen = Screen.Cashier, cashierMessage = null) }

    fun openHome() {
        _state.update { it.copy(screen = Screen.Home) }
        refresh()
    }

    fun redeem(code: String) {
        val (text, ok) = when (val result = repository.redeemCoupon(code)) {
            is RedeemResult.Redeemed -> "كوبون صالح ✅ طبّق خصم ${result.coupon.discountPercent}% على الفاتورة" to true
            RedeemResult.AlreadyUsed -> "الكوبون ده اتستخدم قبل كده" to false
            RedeemResult.Invalid -> "الكوبون غير صحيح" to false
        }
        _state.update { it.copy(cashierMessage = text, cashierOk = ok) }
    }

    private fun refresh() = _state.update {
        it.copy(
            points = repository.points(),
            history = repository.history(),
            coupons = repository.coupons(),
        )
    }
}
