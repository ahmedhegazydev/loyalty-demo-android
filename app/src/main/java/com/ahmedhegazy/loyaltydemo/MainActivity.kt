package com.ahmedhegazy.loyaltydemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedhegazy.loyaltydemo.ui.CashierScreen
import com.ahmedhegazy.loyaltydemo.ui.HomeScreen
import com.ahmedhegazy.loyaltydemo.ui.LoginScreen
import com.ahmedhegazy.loyaltydemo.ui.LoyaltyViewModel
import com.ahmedhegazy.loyaltydemo.ui.Screen
import com.ahmedhegazy.loyaltydemo.ui.Teal

class MainActivity : ComponentActivity() {

    private val vm: LoyaltyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Teal)) {
                // Arabic first: the whole app lays out right to left
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface {
                        val state by vm.state.collectAsStateWithLifecycle()
                        when (state.screen) {
                            Screen.Login -> LoginScreen(state, vm)
                            Screen.Home -> HomeScreen(state, vm)
                            Screen.Cashier -> CashierScreen(state, vm)
                        }
                    }
                }
            }
        }
    }
}
