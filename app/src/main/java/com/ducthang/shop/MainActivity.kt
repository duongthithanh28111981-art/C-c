package com.ducthang.shop

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private lateinit var projectionManager: MediaProjectionManager

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val intent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra("resultCode", result.resultCode)
                putExtra("data", result.data)
            }
            startForegroundService(intent)
            Toast.makeText(this, "Đã cấp quyền chụp màn hình!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Bạn chưa cấp quyền chụp màn hình!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        setContent {
            AimTheme {
                AimScreen(this, projectionManager, screenCaptureLauncher)
            }
        }
    }
}

@Composable
fun AimScreen(context: Context, projectionManager: MediaProjectionManager, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    var isAimOn by remember { mutableStateOf(false) }
    var accessOn by remember { mutableStateOf(false) }
    var overlayOn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF121212)).verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("AIMBOT FREE FIRE VN", color = Color.GREEN, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF2A2A2A), RoundedCornerShape(4.dp)).padding(16.dp)) {
            Row { Text("Accessibility:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (accessOn) "✔" else "✘", color = if (accessOn) Color.GREEN else Color.RED) }
            Row { Text("Màn hình:", color = Color.White, modifier = Modifier.width(120.dp)); Text("✔", color = Color.GREEN) }
            Row { Text("Overlay:", color = Color.White, modifier = Modifier.width(120.dp)); Text(if (overlayOn) "✔" else "✘", color = if (overlayOn) Color.GREEN else Color.RED) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AimButton("1. CẤP QUYỀN CHỤP MÀN HÌNH") {
            launcher.launch(projectionManager.createScreenCaptureIntent())
        }
        AimButton("2. BẬT ACCESSIBILITY (VUỐT)") {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            accessOn = true
        }
        AimButton("3. BẬT OVERLAY (NÚT NỔI)") {
            if (!Settings.canDrawOverlays(context)) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
            } else {
                overlayOn = true
            }
        }
        AimButton("4. CẤP QUYỀN USAGE ACCESS") {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Switch(
                checked = isAimOn,
                onCheckedChange = { 
                    isAimOn = it
                    AimEngine.enabled = it
                },
                colors = SwitchDefaults.colors(checkedTrackColor = Color.GREEN)
            )
        }
    }
}

@Composable
fun AimButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(4.dp)
    ) { Text(text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun AimTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color.GREEN, background = Color(0xFF121212), surface = Color(0xFF2A2A2A)),
        content = content
    )
}cked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).background(Color(0xFF2D2D2D), RoundedCornerShape(16.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        CustomSwitch(isChecked, onToggle)
    }
}

@Composable
fun CustomSwitch(isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    val thumbOffset by animateFloatAsState(targetValue = if (isChecked) 24f else 0f, label = "thumb")
    Box(
        modifier = Modifier.width(52.dp).height(28.dp).clip(CircleShape).background(if (isChecked) Color(0xFFC62828) else Color(0xFF555555)).clickable { onToggle(!isChecked) }.padding(4.dp)
    ) {
        Box(modifier = Modifier.offset(x = thumbOffset.dp).size(20.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
fun DucThangTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFFC62828), background = Color(0xFF1A1A1A), surface = Color(0xFF2D2D2D)),
        content = content
    )
}
