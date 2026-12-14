package com.oxygen.experience

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF10131B)
private val Muted = Color(0xFF9AA4B5)
private val Accent = Color(0xFFEA5B43)
private val Glass = Color(0xD9232B39)
private val GlassLine = Color(0x44FFFFFF)

data class LaunchApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 19, 27)
        window.navigationBarColor = android.graphics.Color.rgb(16, 19, 27)
        setContent { OxygenApp() }
    }
}

@Composable
private fun OxygenApp() {
    val context = LocalContext.current
    val pm = context.packageManager
    var apps by remember { mutableStateOf(emptyList<LaunchApp>()) }
    var selected by remember { mutableStateOf<LaunchApp?>(null) }
    var page by remember { mutableStateOf("home") }
    var drawerOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = drawerOpen || page != "home" || selected != null) {
        when {
            selected != null -> selected = null
            drawerOpen -> drawerOpen = false
            else -> page = "home"
        }
    }

    LaunchedEffect(Unit) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(intent, 0)
            .mapNotNull { ri ->
                val ai = ri.activityInfo.applicationInfo
                if (ai.packageName == context.packageName) null
                else LaunchApp(ri.loadLabel(pm).toString(), ai.packageName, ri.loadIcon(pm))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Glass, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().pointerInput(drawerOpen, page) {
            if (page == "home" && !drawerOpen) {
                var drag = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { change, amount -> drag += amount; change.consume() },
                    onDragEnd = { if (!drawerOpen && drag < -55f) drawerOpen = true else if (drawerOpen && drag > 55f) drawerOpen = false; drag = 0f },
                    onDragCancel = { drag = 0f }
                )
            }
        }.background(
            Brush.linearGradient(listOf(Color(0xFF111827), Color(0xFF252C3D), Color(0xFF11131C)))
        )) {
            AnimatedContent(targetState = page, label = "pages") { target ->
                when (target) {
                    "settings" -> SettingsPage(onBack = { page = "home" }, onAppLock = { page = "applock" })
                    "applock" -> AppLockPage(onBack = { page = "settings" })
                    "info" -> selected?.let { AppInfoPage(it, onBack = { page = "home" }) }
                    else -> HomePage(
                        apps = apps,
                        onLongPress = { selected = it },
                        onSettings = { page = "settings" },
                        onOpenDrawer = { drawerOpen = true },
                        onOpen = { app ->
                            val launch = pm.getLaunchIntentForPackage(app.packageName)
                            if (launch != null) context.startActivity(launch)
                        }
                    )
                }
            }
            AnimatedVisibility(
                visible = drawerOpen && page == "home",
                enter = fadeIn(tween(140)) + slideInVertically(initialOffsetY = { it / 5 }, animationSpec = tween(220)),
                exit = fadeOut(tween(120)) + slideOutVertically(targetOffsetY = { it / 5 }, animationSpec = tween(180))
            ) {
                AppDrawer(
                    apps = apps,
                    onClose = { drawerOpen = false },
                    onOpen = { app ->
                        drawerOpen = false
                        pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                    },
                    onLongPress = { selected = it; drawerOpen = false }
                )
            }
            selected?.let { app ->
                if (page == "home") {
                    GlassAppMenu(
                        app = app,
                        onDismiss = { selected = null },
                        onInfo = { page = "info" },
                        onLock = { page = "applock"; selected = null },
                        onLaunch = {
                            selected = null
                            pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePage(
    apps: List<LaunchApp>,
    onLongPress: (LaunchApp) -> Unit,
    onSettings: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpen: (LaunchApp) -> Unit
) {
    var currentTime by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(30_000)
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, null, tint = Color.White) }
        }
        Spacer(Modifier.weight(1f))
        Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime), fontSize = 66.sp, fontWeight = FontWeight.Light, color = Color.White)
        Text(SimpleDateFormat("EEEE  •  dd MMMM", Locale.getDefault()).format(currentTime).uppercase(Locale.getDefault()), fontSize = 11.sp, letterSpacing = 2.sp, color = Muted)
        Spacer(Modifier.height(32.dp))
        Text("Oxygen Experience", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text("A calmer space for your apps", fontSize = 12.sp, color = Muted)
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.horizontalGradient(listOf(Color(0x883E485B), Color(0x66434D62), Color(0x883E485B))))
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Phone, "Phone", tint = Color.White, modifier = Modifier.size(25.dp).clickable {
                apps.firstOrNull { it.label.contains("phone", true) || it.label.contains("dialer", true) }?.let(onOpen)
            })
            Icon(Icons.Default.Message, "Messages", tint = Color.White, modifier = Modifier.size(25.dp).clickable {
                apps.firstOrNull { it.label.contains("message", true) || it.label.contains("sms", true) }?.let(onOpen)
            })
            Icon(Icons.Default.CameraAlt, "Camera", tint = Color.White, modifier = Modifier.size(25.dp).clickable {
                apps.firstOrNull { it.label.contains("camera", true) }?.let(onOpen)
            })
            Icon(Icons.Default.GridView, "Apps", tint = Color.White, modifier = Modifier.size(25.dp).clickable { onOpenDrawer() })
        }
        Row(Modifier.fillMaxWidth().clickable { onOpenDrawer() }.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.KeyboardArrowUp, null, tint = Muted)
            Spacer(Modifier.width(6.dp))
            Text("Swipe up to open apps", color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AppDrawer(
    apps: List<LaunchApp>,
    onClose: () -> Unit,
    onOpen: (LaunchApp) -> Unit,
    onLongPress: (LaunchApp) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }.sortedBy { it.label.lowercase(Locale.getDefault()) }
    Column(Modifier.fillMaxSize().background(Color(0xF2131722)).statusBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth().pointerInput(Unit) {
            var drag = 0f
            detectVerticalDragGestures(
                onVerticalDrag = { change, amount -> drag += amount; change.consume() },
                onDragEnd = { if (drag > 35f) onClose(); drag = 0f },
                onDragCancel = { drag = 0f }
            )
        }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("App drawer", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                Text("\${filtered.size} apps", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = Color.White) }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search all apps", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
            singleLine = true, shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0x55343D50), focusedContainerColor = Color(0x77343D50),
                unfocusedBorderColor = GlassLine, focusedBorderColor = Accent,
                focusedTextColor = Color.White, unfocusedTextColor = Color.White
            )
        )
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                AppIcon(app, onClick = { onOpen(app) }, onLongPress = { onLongPress(app) })
            }
        }
        Row(Modifier.fillMaxWidth().clickable { onClose() }.padding(8.dp), horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Default.KeyboardArrowDown, null, tint = Muted)
            Spacer(Modifier.width(5.dp))
            Text("Swipe down to close", color = Muted, fontSize = 11.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIcon(app: LaunchApp, onClick: () -> Unit, onLongPress: () -> Unit) {
    Column(
        Modifier.combinedClickable(onClick = onClick, onLongClick = onLongPress).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DrawableIcon(app.icon, Modifier.size(48.dp))
        Spacer(Modifier.height(6.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DrawableIcon(drawable: Drawable, modifier: Modifier = Modifier) {
    val bitmap = remember(drawable) {
        val w = 128; val h = 128
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        bmp
    }
    androidx.compose.foundation.Image(bitmap.asImageBitmap(), null, modifier)
}

@Composable
private fun GlassAppMenu(
    app: LaunchApp, onDismiss: () -> Unit, onInfo: () -> Unit,
    onLock: () -> Unit, onLaunch: () -> Unit
) {
    Box(
        Modifier.fillMaxSize().background(Color(0x99070A10)).clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 34.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xF0444D60), Color(0xEE202735))))
                .padding(22.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DrawableIcon(app.icon, Modifier.size(54.dp))
            Spacer(Modifier.height(10.dp))
            Text(app.label, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text(app.packageName, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(18.dp))
            GlassAction("Open", Icons.Default.OpenInNew, onLaunch)
            GlassAction("App info", Icons.Default.Info, onInfo)
            GlassAction("App Lock", Icons.Default.Lock, onLock)
            GlassAction("Cancel", Icons.Default.Close, onDismiss)
        }
    }
}

@Composable
private fun GlassAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0x553FFFFF)).clickable { action() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White)
        Spacer(Modifier.width(14.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun AppInfoPage(app: LaunchApp, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp)) {
        TopLine("App info", onBack)
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DrawableIcon(app.icon, Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(app.label, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Text(app.packageName, color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(26.dp))
        GlassSettingRow("Open app", Icons.Default.OpenInNew) {
            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
        }
        GlassSettingRow("Android app settings", Icons.Default.Settings) {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")))
        }
        GlassSettingRow("Uninstall", Icons.Default.Delete) {
            context.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}")))
        }
        Spacer(Modifier.height(18.dp))
        Text("System-managed permissions and storage controls are available in Android App info.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsPage(onBack: () -> Unit, onAppLock: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp)) {
        TopLine("Settings", onBack)
        Spacer(Modifier.height(22.dp))
        GlassSettingRow("Home screen", Icons.Default.Home) {}
        GlassSettingRow("Wallpaper & style", Icons.Default.Wallpaper) {}
        GlassSettingRow("Icon appearance", Icons.Default.Apps) {}
        GlassSettingRow("Gestures", Icons.Default.Swipe) {}
        GlassSettingRow("Notifications", Icons.Default.Notifications) {}
        GlassSettingRow("App Lock", Icons.Default.Lock, onAppLock)
        GlassSettingRow("About Oxygen Experience", Icons.Default.Info) {}
    }
}

@Composable
private fun AppLockPage(onBack: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("Create a 4-digit PIN") }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        TopLine("App Lock", onBack)
        Spacer(Modifier.height(48.dp))
        Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(18.dp))
        Text(message, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        Text("Glass PIN setup preview", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = if (stage == 0) pin else confirm,
            onValueChange = { v -> if (v.length <= 4 && v.all(Char::isDigit)) { if (stage == 0) pin = v else confirm = v } },
            label = { Text("4-digit PIN") },
            singleLine = true,
            shape = RoundedCornerShape(20.dp)
        )
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            if (stage == 0 && pin.length == 4) { stage = 1; message = "Confirm your PIN" }
            else if (stage == 1 && confirm == pin && confirm.length == 4) message = "PIN setup UI complete — app interception is not enabled"
            else message = "PINs do not match"
        }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
            Text(if (stage == 0) "Continue" else "Confirm")
        }
        Spacer(Modifier.height(20.dp))
        Text("This starter build does not yet enforce locks when other apps launch. Android 10 requires an explicitly enabled, carefully scoped accessibility service or another supported device-management approach.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun TopLine(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
        Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GlassSettingRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(18.dp))
            .background(Glass).clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White)
        Spacer(Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 15.sp)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}
