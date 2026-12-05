package com.example.geoshare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.google.maps.android.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GeoShareApp()
            }
        }
    }
}

@Composable
private fun GeoShareApp() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onOrganization = { nav.navigate("organization") },
                onMap = { nav.navigate("map") }
            )
        }
        composable("organization") {
            OrganizationScreen(onBack = { nav.popBackStack() })
        }
        composable("map") {
            SatelliteMapScreen(onBack = { nav.popBackStack() })
        }
    }
}

@Composable
private fun HomeScreen(
    onOrganization: () -> Unit,
    onMap: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("GeoShare", style = MaterialTheme.typography.headlineLarge)
        Text("نسخه آزمایشی برنامه")
        Text("اشتراک موقعیت فقط با رضایت روشن و قابل لغو هر شخص انجام خواهد شد.")
        Button(
            onClick = onMap,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("نقشه ماهواره‌ای (موقتاً غیرفعال)")
        }
        Button(
            onClick = onOrganization,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("مدیریت سازمان")
        }
        Text(
            "ورود کاربران، ساخت حساب و اشتراک‌گذاری زنده موقعیت هنوز فعال نیست.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun OrganizationScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("مدیریت سازمان", style = MaterialTheme.typography.headlineMedium)
        Text("این بخش در نسخه آزمایشی فقط نمایشی است.")
        Text("دعوت اعضا و مدیریت دسترسی‌ها در مرحله بعد پیاده‌سازی می‌شوند.")
        Text("عضویت در سازمان به‌تنهایی نباید دسترسی به موقعیت افراد ایجاد کند.")
        OutlinedButton(onClick = onBack) {
            Text("بازگشت")
        }
    }
}

@Composable
private fun SatelliteMapScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("نقشه ماهواره‌ای", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onBack) {
                Text("بازگشت")
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "نقشه در این نسخه موقتاً غیرفعال است.",
            Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            "برای فعال‌سازی دوبارهٔ نقشه، ابتدا سرویس نقشه و تنظیمات لازم را آماده می‌کنیم. تا آن زمان سایر بخش‌های برنامه قابل استفاده‌اند.",
            Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.weight(1f))
        )
    }
}
