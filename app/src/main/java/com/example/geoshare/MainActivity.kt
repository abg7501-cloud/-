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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.android.gms.maps.model.MapType
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { GeoShareApp() } }
    }
}

@Composable
private fun GeoShareApp() {
    val nav = rememberNavController()
    val auth = remember { FirebaseAuth.getInstance() }
    NavHost(navController = nav, startDestination = if (auth.currentUser == null) "login" else "home") {
        composable("login") {
            LoginScreen(
                onSignedIn = { nav.navigate("home") { popUpTo("login") { inclusive = true } } }
            )
        }
        composable("home") {
            HomeScreen(
                onOrganization = { nav.navigate("organization") },
                onMap = { nav.navigate("map") },
                onSignOut = {
                    auth.signOut()
                    nav.navigate("login") { popUpTo(0) }
                }
            )
        }
        composable("organization") { OrganizationScreen(onBack = { nav.popBackStack() }) }
        composable("map") { SatelliteMapScreen(onBack = { nav.popBackStack() }) }
    }
}

@Composable
private fun LoginScreen(onSignedIn: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val auth = remember { FirebaseAuth.getInstance() }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("GeoShare", style = MaterialTheme.typography.headlineLarge)
        Text("ورود با ایمیل")
        OutlinedTextField(email, { email = it }, label = { Text("ایمیل") }, singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("رمز عبور") }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        Button(enabled = !busy, onClick = {
            busy = true
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    busy = false
                    if (task.isSuccessful) onSignedIn()
                    else message = task.exception?.localizedMessage ?: "ورود انجام نشد"
                }
        }) { Text(if (busy) "لطفاً صبر کنید..." else "ورود") }
        TextButton(onClick = {
            if (email.isBlank() || password.length < 6) {
                message = "برای ساخت حساب، ایمیل معتبر و رمز حداقل ۶ حرفی وارد کنید."
            } else {
                busy = true
                auth.createUserWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { task ->
                        busy = false
                        if (task.isSuccessful) {
                            auth.currentUser?.sendEmailVerification()
                            message = "حساب ساخته شد. ایمیل تأیید را بررسی کنید و سپس وارد شوید."
                            auth.signOut()
                        } else message = task.exception?.localizedMessage ?: "ثبت‌نام انجام نشد"
                    }
            }
        }) { Text("ساخت حساب جدید") }
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
        Text("تأیید شماره موبایل و تکمیل پروفایل هنوز در این نسخه متصل نشده است.",
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun HomeScreen(
    onOrganization: () -> Unit,
    onMap: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("GeoShare", style = MaterialTheme.typography.headlineLarge)
        Text("موقعیت فقط با اجازه روشن و قابل لغو هر شخص به اشتراک گذاشته می‌شود.")
        Button(onClick = onMap, modifier = Modifier.fillMaxWidth()) { Text("نقشه ماهواره‌ای") }
        Button(onClick = onOrganization, modifier = Modifier.fillMaxWidth()) { Text("مدیریت سازمان") }
        OutlinedButton(onClick = onSignOut) { Text("خروج از حساب") }
    }
}

@Composable
private fun OrganizationScreen(onBack: () -> Unit) {
    var orgName by remember { mutableStateOf("") }
    var inviteEmail by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("برای استفاده، توابع سازمانی را در Firebase منتشر کنید.") }
    var busy by remember { mutableStateOf(false) }
    val functions = remember { FirebaseFunctions.getInstance() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("مدیریت سازمان", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(orgName, { orgName = it }, label = { Text("نام سازمان") })
        Button(enabled = !busy, onClick = {
            busy = true
            functions.getHttpsCallable("createOrganization")
                .call(mapOf("name" to orgName.trim()))
                .addOnCompleteListener {
                    busy = false
                    status = if (it.isSuccessful) "سازمان ایجاد شد." else "خطا: ${it.exception?.localizedMessage}"
                }
        }) { Text("ایجاد سازمان") }

        Divider()
        OutlinedTextField(inviteEmail, { inviteEmail = it }, label = { Text("ایمیل عضو برای دعوت") })
        Text("برای دعوت، شناسه سازمان لازم است؛ اتصال انتخاب سازمان و ارسال دعوت در مرحله بعد تکمیل می‌شود.")
        Text(status)
        Text("عضویت در سازمان به‌تنهایی دسترسی به موقعیت افراد نمی‌دهد.")
        OutlinedButton(onClick = onBack) { Text("بازگشت") }
    }
}

@Composable
private fun SatelliteMapScreen(onBack: () -> Unit) {
    var mapType by remember { mutableStateOf(MapType.SATELLITE) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("نقشه ماهواره‌ای", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        GoogleMap(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            properties = MapProperties(mapType = mapType),
            uiSettings = MapUiSettings(zoomControlsEnabled = true)
        )
        Text(
            "هنوز موقعیت اعضا دریافت نمی‌شود. ابتدا باید رضایت، مجوز GPS و مجوز مشاهده سمت سرور پیاده‌سازی شود.",
            Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
