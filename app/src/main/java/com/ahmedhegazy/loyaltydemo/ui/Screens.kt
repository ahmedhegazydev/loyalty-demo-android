package com.ahmedhegazy.loyaltydemo.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedhegazy.loyaltydemo.data.Coupon
import com.ahmedhegazy.loyaltydemo.data.FakeLoyaltyRepository
import com.ahmedhegazy.loyaltydemo.util.Barcodes
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

val Teal = Color(0xFF0F766E)

@Composable
fun LoginScreen(state: UiState, vm: LoyaltyViewModel) {
    var code by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Stars, null, tint = Teal, modifier = Modifier.height(64.dp).fillMaxWidth())
        Text("برنامج الولاء", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        Text("اجمع نقاط مع كل شراء، واكسب كوبونات خصم", color = Color.Gray)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = state.phone,
            onValueChange = vm::onPhoneChange,
            label = { Text("رقم الموبايل") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().testTag("phone"),
            singleLine = true,
        )
        if (state.otpSent) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("كود التحقق (SMS)") },
                supportingText = { Text("ديمو: الكود ${FakeLoyaltyRepository.DEMO_OTP}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth().testTag("otp"),
                singleLine = true,
            )
        }
        state.loginError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { if (state.otpSent) vm.verifyOtp(code) else vm.sendOtp() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(if (state.otpSent) "تسجيل الدخول" else "إرسال كود التحقق") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: UiState, vm: LoyaltyViewModel) {
    val context = LocalContext.current
    var manualOpen by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bitmap = context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
        if (bitmap == null) {
            vm.onBarcodeNotFound()
            return@rememberLauncherForActivityResult
        }
        // ML Kit reads real receipt photos well (offline); ZXing is the fallback
        BarcodeScanning.getClient().process(InputImage.fromBitmap(bitmap, 0))
            .addOnCompleteListener { task ->
                val text = task.result?.firstOrNull()?.rawValue ?: Barcodes.decode(bitmap)
                if (text != null) vm.claimReceipt(text) else vm.onBarcodeNotFound()
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نقاطي") },
                actions = {
                    IconButton(onClick = vm::openCashier) { Icon(Icons.Filled.PointOfSale, "وضع الكاشير") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal, titleContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item { PointsCard(state) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) {
                        Icon(Icons.Filled.PhotoCamera, null)
                        Text(" امسح الإيصال")
                    }
                    OutlinedButton(onClick = { manualOpen = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                        Text("إدخال رقم الإيصال")
                    }
                }
            }
            if (state.coupons.isNotEmpty()) {
                item { Text("كوبوناتي", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                items(state.coupons, key = { it.code }) { CouponCard(it) }
            }
            if (state.history.isNotEmpty()) {
                item { Text("إيصالاتي", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                items(state.history, key = { it.first.receiptNumber }) { (receipt, earned) ->
                    Card {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(receipt.receiptNumber, fontWeight = FontWeight.Medium)
                                Text("${receipt.store} • ${receipt.date}", color = Color.Gray, fontSize = 13.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("%.2f %s".format(receipt.amount, receipt.currency))
                                Text("+$earned نقطة", color = Teal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (manualOpen) ManualReceiptDialog(onDismiss = { manualOpen = false }, onSubmit = { manualOpen = false; vm.claimReceipt(it) })
    state.message?.let { text ->
        AlertDialog(
            onDismissRequest = vm::dismissMessage,
            confirmButton = { TextButton(onClick = vm::dismissMessage) { Text("تمام") } },
            title = { Text(if (state.messageIsError) "تنبيه" else "تم بنجاح") },
            text = { Text(text) },
        )
    }
}

@Composable
private fun PointsCard(state: UiState) {
    val goal = state.rules.pointsForCoupon
    Card(colors = CardDefaults.cardColors(containerColor = Teal), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("رصيد نقاطك", color = Color.White.copy(alpha = 0.85f))
            Text("${state.points} نقطة", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (state.points.toFloat() / goal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "باقي ${(goal - state.points).coerceAtLeast(0)} نقطة على كوبون خصم ${state.rules.discountPercent}% • كل 1 دينار = ${state.rules.pointsPerCurrencyUnit} نقطة",
                color = Color.White, fontSize = 13.sp,
            )
        }
    }
}

@Composable
fun CouponCard(coupon: Coupon) {
    val barcode = remember(coupon.code) { Barcodes.code128(coupon.code).asImageBitmap() }
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("خصم ${coupon.discountPercent}%", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (coupon.used) Color.Gray else Teal)
            Text(if (coupon.used) "اتستخدم" else "اعرض الباركود ده للكاشير", color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.background(Color.White).padding(8.dp)) {
                Image(barcode, "باركود الكوبون", modifier = Modifier.fillMaxWidth().height(90.dp))
            }
            Text(coupon.code, fontWeight = FontWeight.Medium, modifier = Modifier.testTag("couponCode"))
        }
    }
}

@Composable
private fun ManualReceiptDialog(onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var number by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("رقم الإيصال") },
        text = {
            OutlinedTextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("الرقم المكتوب تحت الباركود") },
                singleLine = true,
                modifier = Modifier.testTag("receiptInput"),
            )
        },
        confirmButton = { TextButton(onClick = { onSubmit(number) }) { Text("إضافة") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(state: UiState, vm: LoyaltyViewModel) {
    var code by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("وضع الكاشير") },
                navigationIcon = { TextButton(onClick = vm::openHome) { Text("رجوع", color = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E293B), titleContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("امسح باركود الكوبون أو اكتب الكود", fontSize = 18.sp)
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("كود الكوبون") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cashierCode"),
            )
            Button(onClick = { vm.redeem(code) }, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("تحقق من الكوبون") }
            state.cashierMessage?.let {
                Card(colors = CardDefaults.cardColors(containerColor = if (state.cashierOk) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))) {
                    Text(it, Modifier.fillMaxWidth().padding(16.dp), fontSize = 17.sp)
                }
            }
        }
    }
}
