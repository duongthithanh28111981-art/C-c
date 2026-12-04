package com.ducthang.shop

import android.annotation.SuppressLint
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    
    private val projectionManager by lazy { getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Settings.System.canWrite(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
        }

        setContent {
            DucThangTheme {
                MainScreen(this, projectionManager)
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun MainScreen(context: Context, projectionManager: MediaProjectionManager) {
    var isTouchOptimize by remember { mutableStateOf(false) }
    var isScreenSensitive by remember { mutableStateOf(false) }
    var isCenterTouch by remember { mutableStateOf(false) }
    var isSmoothScreen by remember { mutableStateOf(false) }
    var isSmooth50 by remember { mutableStateOf(false) }
    var isTouchStabilizer by remember { mutableStateOf(false) }
    var isDrag60 by remember { mutableStateOf(false) }
    var isHeadLock by remember { mutableStateOf(false) }
    var isAimLockEnabled by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A))
            .verticalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = listOf(Color(0xFFC62828), Color(0xFFB71C1C))))
                .padding(24.dp)
        ) {
            Column {
                Text("DUC THANG SHOP", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Tối ưu Touch & AimLock FF", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader("Tối ưu cảm ứng")
        CustomToggleItem("Tối ưu Touch", "Giảm độ trễ chạm", isTouchOptimize) { isTouchOptimize = it }
        CustomToggleItem("Tối ưu nhạy màn", "Tối ưu thao tác cảm ứng", isScreenSensitive) { isScreenSensitive = it }
        CustomToggleItem("Căn giữa cảm ứng", "Hiệu chỉnh offset màn hình", isCenterTouch) { isCenterTouch = it }
        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader("Làm mượt màn hình")
        CustomToggleItem("Smooth Screen", "Tùy chọn hiển thị giao diện", isSmoothScreen) { isSmoothScreen = it }
        CustomToggleItem("Smooth 50%", "Tùy chọn tinh chỉnh cảm ứng", isSmooth50) { isSmooth50 = it }
        CustomToggleItem("Touch Stabilizer", "Ổn định thao tác chạm", isTouchStabilizer) { isTouchStabilizer = it }
        Spacer(modifier = Modifier.height(16.dp))

        SectionHeader("Tối ưu Game (Free Fire)")
        var touchName by remember { mutableStateOf("") }
        OutlinedTextField(
            value = touchName,
            onValueChange = { touchName = it },
            label = { Text("Đặt tên Touch Game", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFC62828),
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
        CustomToggleItem("Drag 60%", "Tăng tỉ lệ vào đầu 60% (Overlay)", isDrag60) { isDrag60 = it }
        CustomToggleItem("HeadLock", "Hỗ trợ vào đầu kẻ địch dễ hơn", isHeadLock) { isHeadLock = it }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "AIMBOT FREE FIRE VN",
            color = Color(0xFF00FF00),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        var isAccessibilityOn by remember { mutableStateOf(false) }
        var isOverlayOn by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(Color(0xFF2D2D2D), RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Row { Text("Accessibility:", color = Color.White, fontSize = 16.sp, modifier = Modifier.width(120.dp)); Text(if(isAccessibilityOn) "✔" else "✘", color = if(isAccessibilityOn) Color.GREEN else Color.RED, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Row { Text("Màn hình:", color = Color.White, fontSize = 16.sp, modifier = Modifier.width(120.dp)); Text("✘", color = Color.RED, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Row { Text("Overlay:", color = Color.White, fontSize = 16.sp, modifier = Modifier.width(120.dp)); Text(if(isOverlayOn) "✔" else "✘", color = if(isOverlayOn) Color.GREEN else Color.RED, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }

        Button(
            onClick = {
                val intent = projectionManager.createScreenCaptureIntent()
                (context as ComponentActivity).startActivity(intent)
                Toast.makeText(context, "Cần cấp quyền chụp màn hình", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
            shape = RoundedCornerShape(4.dp)
        ) { Text("1. CẤP QUYỀN CHỤP MÀN HÌNH", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

        Button(
            onClick = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                isAccessibilityOn = true
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
            shape = RoundedCornerShape(4.dp)
        ) { Text("2. BẬT ACCESSIBILITY (VUỐT)", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

        Button(
            onClick = {
                if (!Settings.canDrawOverlays(context)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    context.startActivity(intent)
                } else {
                    context.startService(Intent(context, FloatingService::class.java))
                    isOverlayOn = true
                    Toast.makeText(context, "Đã bật nút nổi Overlay", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
            shape = RoundedCornerShape(4.dp)
        ) { Text("3. BẬT OVERLAY (NÚT NỔI)", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
            shape = RoundedCornerShape(4.dp)
        ) { Text("4. CẤP QUYỀN USAGE ACCESS", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("KÍCH HOẠT AIMBOT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            CustomSwitch(isAimLockEnabled) {
                isAimLockEnabled = it
                AimbotService.isAimbotActive = it
                if (it && !isAccessibilityOn) {
                    Toast.makeText(context, "Hãy bật quyền Accessibility trước!", Toast.LENGTH_LONG).show()
                    isAimLockEnabled = false
                    AimbotService.isAimbotActive = false
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
}

@Composable
fun CustomToggleItem(title: String, subtitle: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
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
