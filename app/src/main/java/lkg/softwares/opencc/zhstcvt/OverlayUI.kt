package lkg.softwares.opencc.zhstcvt

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.toArgb

@Composable
fun CustomToastUI(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .padding(bottom = 64.dp)
                .padding(horizontal = 32.dp),
            color = Color.Black.copy(alpha = 0.8f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                text = text,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingBallUI(
    isEdge: Boolean,
    onDrag: (Float, Float) -> Unit,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val appIcon = remember {
        val drawable = ContextCompat.getDrawable(context, context.applicationInfo.icon)
        drawable?.toBitmap(100, 100)?.asImageBitmap()
    }

    val normalAlpha = PreferenceHelper.getBallNormalAlpha(context)
    val edgeAlpha = PreferenceHelper.getBallEdgeAlpha(context)
    val currentAlpha = if (isEdge) edgeAlpha else normalAlpha

    Box(
        modifier = Modifier
            .size(56.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDragStart() // 通知 Service 恢復常規狀態
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    },
                    onDragEnd = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDragEnd()
                    }
                )
            }
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = onLongPress
            )
            .alpha(currentAlpha),
        contentAlignment = Alignment.Center
    ) {
        if (appIcon != null) {
            Image(bitmap = appIcon, contentDescription = stringResource(R.string.app_name), modifier = Modifier.size(56.dp))
        } else {
            Box(Modifier.size(56.dp).background(Color.Gray, RoundedCornerShape(28.dp)))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverlayPanelUI(onClose: () -> Unit) {
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val haptic = LocalHapticFeedback.current

    val panelAlpha = PreferenceHelper.getPanelAlpha(context)
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF2A2A2A) else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val borderColor = if (isDark) Color(0xFF444444) else Color(0xFFE0E0E0)

    val initialText = clipboard.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
    val initialResult = remember { OpenCCConverter.autoDetectAndConvert(initialText, context) }

    var inputText by remember { mutableStateOf(initialText) }
    var outputText by remember { mutableStateOf(initialResult.first) }
    var currentScheme by remember { mutableStateOf(initialResult.second) }
    var isS2T by remember { mutableStateOf(currentScheme != OpenCCConverter.ConversionScheme.T2S) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor.copy(alpha = panelAlpha), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.panel_title), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor)
            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClose()
            }) {
                Icon(Icons.Default.Close, contentDescription = null, tint = textColor)
            }
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = {
                inputText = it
                val res = OpenCCConverter.autoDetectAndConvert(it, context, if (isS2T) PreferenceHelper.loadScheme(context) else OpenCCConverter.ConversionScheme.T2S)
                outputText = res.first
            },
            label = { Text(stringResource(R.string.input_text), color = textColor) },
            textStyle = LocalTextStyle.current.copy(color = textColor),
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = textColor, unfocusedBorderColor = borderColor)
        )

        OutlinedTextField(
            value = outputText,
            onValueChange = {},
            label = { Text(stringResource(R.string.output_text), color = textColor) },
            textStyle = LocalTextStyle.current.copy(color = textColor),
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = textColor, unfocusedBorderColor = borderColor)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ✅ 第 3 點：用 clip 讓點擊波紋變成圓角，不再出現方角陰影
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp)) // 裁剪出圓角
                    .border(
                        width = 1.5.dp, // 邊框粗細，1.5dp 視覺上比較精緻
                        color = if (isSystemInDarkTheme()) Color.White else Color.Black,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(if (isDark) Color(0xFF444444) else Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isS2T = !isS2T
                        val scheme = if (isS2T) PreferenceHelper.loadScheme(context) else OpenCCConverter.ConversionScheme.T2S
                        outputText = OpenCCConverter.convert(inputText, scheme)
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isS2T) stringResource(R.string.simplified).take(1) else stringResource(R.string.traditional).take(1), color = textColor, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp).size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = if (isDark) Color.White else Color.Black)
                }
                Text(if (isS2T) stringResource(R.string.traditional).take(1) else stringResource(R.string.simplified).take(1), color = textColor, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    clipboard.setPrimaryClip(ClipData.newPlainText("Converted", outputText))

                    if (PreferenceHelper.isShowToast(context)) {
                        showToast(context, context.getString(R.string.toast_copied))
                    }
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color.White else Color.Black,
                    contentColor = if (isDark) Color.Black else Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.copy_and_close))
            }
        }
    }
}

fun android.graphics.drawable.Drawable.toBitmap(width: Int, height: Int): android.graphics.Bitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bitmap
}

fun showToast(context: Context, text: String) {
    if (PreferenceHelper.isUseCustomToast(context) && android.provider.Settings.canDrawOverlays(context)) {
        val intent = Intent(context, OverlayService::class.java).apply {
            action = OverlayService.ACTION_SHOW_TOAST
            putExtra(OverlayService.EXTRA_TEXT, text)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    } else {
        Toast.makeText(context.applicationContext, text, Toast.LENGTH_SHORT).show()
    }
}
