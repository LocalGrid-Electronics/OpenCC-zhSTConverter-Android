package lkg.softwares.opencc.zhstcvt

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import lkg.softwares.opencc.zhstcvt.OpenCCConverter.ConversionScheme
import java.util.Locale
import kotlin.math.roundToInt

private val LightColors = lightColorScheme(
    background = Color.White, onBackground = Color.Black, surface = Color.White, onSurface = Color.Black,
    primary = Color.Black, onPrimary = Color.White
)
private val DarkColors = darkColorScheme(
    background = Color(0xFF1E1E1E), onBackground = Color.White, surface = Color(0xFF1E1E1E), onSurface = Color.White,
    primary = Color.White, onPrimary = Color.Black
)

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentLang by remember { mutableStateOf(PreferenceHelper.getLanguage(this@MainActivity)) }

            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors) {
                MainScreen(
                    currentLang = currentLang,
                    onLanguageChange = { newLang ->
                        currentLang = newLang
                        PreferenceHelper.setLanguage(this@MainActivity, newLang)
                        
                        // ✅ 解決 Launcher 名稱問題：同步語言偏好到系統
                        val appLocale: LocaleListCompat = if (newLang == "auto") {
                            LocaleListCompat.getEmptyLocaleList()
                        } else {
                            LocaleListCompat.forLanguageTags(newLang)
                        }
                        AppCompatDelegate.setApplicationLocales(appLocale)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentLang: String,
    onLanguageChange: (String) -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("") }
    var isS2T by remember { mutableStateOf(true) }

    var selectedScheme by remember { mutableStateOf(PreferenceHelper.loadScheme(context)) }
    var schemeExpanded by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(PreferenceHelper.isShowToast(context)) }
    var useCustomToast by remember { mutableStateOf(PreferenceHelper.isUseCustomToast(context)) }

    var tempBallAlpha by remember { mutableStateOf((PreferenceHelper.getBallNormalAlpha(context) * 100).roundToInt().toString()) }
    var actualBallAlpha by remember { mutableStateOf(PreferenceHelper.getBallNormalAlpha(context)) }

    var tempPanelAlpha by remember { mutableStateOf((PreferenceHelper.getPanelAlpha(context) * 100).roundToInt().toString()) }
    var actualPanelAlpha by remember { mutableStateOf(PreferenceHelper.getPanelAlpha(context)) }

    var langExpanded by remember { mutableStateOf(false) }

    val langOptions = listOf(
        "auto" to stringResource(R.string.lang_auto),
        "zh-CN" to stringResource(R.string.lang_zh_cn),
        "zh-TW" to stringResource(R.string.lang_zh_tw),
        "zh-HK" to stringResource(R.string.lang_zh_hk)
    )

    val largeTextStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.manual_conversion), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        OutlinedTextField(value = inputText, onValueChange = { inputText = it }, label = { Text(stringResource(R.string.input_text), fontSize = 16.sp) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        OutlinedTextField(value = outputText, onValueChange = {}, label = { Text(stringResource(R.string.output_text), fontSize = 16.sp) }, modifier = Modifier.fillMaxWidth(), readOnly = true, minLines = 3)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左側：簡繁互換按鈕
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (isSystemInDarkTheme()) Color.White else Color.Black,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .clickable { isS2T = !isS2T },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isS2T) stringResource(R.string.simplified) else stringResource(R.string.traditional),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Default.SwapHoriz,
                    contentDescription = stringResource(R.string.swap),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isS2T) stringResource(R.string.traditional) else stringResource(R.string.simplified),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 右側：轉換按鈕
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        outputText = OpenCCConverter.convert(inputText, if (isS2T) selectedScheme else ConversionScheme.T2S)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.convert_btn),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))

        Text(stringResource(R.string.settings), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        // 簡繁方案
        Column {
            Text(stringResource(R.string.s2t_scheme), fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            ExposedDropdownMenuBox(expanded = schemeExpanded, onExpandedChange = { schemeExpanded = !schemeExpanded }) {
                OutlinedTextField(
                    value = stringResource(selectedScheme.labelResId), onValueChange = {}, readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = schemeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp)
                )
                ExposedDropdownMenu(expanded = schemeExpanded, onDismissRequest = { schemeExpanded = false }) {
                    listOf(ConversionScheme.S2T, ConversionScheme.S2TW, ConversionScheme.S2Hk).forEach { scheme ->
                        DropdownMenuItem(text = { Text(stringResource(scheme.labelResId), fontSize = 16.sp) }, onClick = {
                            selectedScheme = scheme; PreferenceHelper.saveScheme(context, scheme); schemeExpanded = false
                        })
                    }
                }
            }
        }

        // 語言方案
        Column {
            Text(stringResource(R.string.app_language), fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            ExposedDropdownMenuBox(expanded = langExpanded, onExpandedChange = { langExpanded = !langExpanded }) {
                OutlinedTextField(
                    value = langOptions.find { it.first == currentLang }?.second ?: stringResource(R.string.lang_auto),
                    onValueChange = {}, readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = langExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp)
                )
                ExposedDropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }) {
                    langOptions.forEach { (code, name) ->
                        DropdownMenuItem(text = { Text(name, fontSize = 16.sp) }, onClick = {
                            PreferenceHelper.setLanguage(context, code)
                            onLanguageChange(code) // 通知 Activity 更新 Compose 界面
                            langExpanded = false

                            // ✅ 通知系統更新 App 名稱（桌面、系統設定等）
                            val localeList = if (code == "auto") {
                                androidx.core.os.LocaleListCompat.getEmptyLocaleList()
                            } else {
                                androidx.core.os.LocaleListCompat.forLanguageTags(code)
                            }
                            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(localeList)
                        })
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))

        Text(stringResource(R.string.overlay_settings), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        Button(
            onClick = {
                if (!Settings.canDrawOverlays(context)) {
                    showToast(context, context.getString(R.string.toast_no_permission))
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                } else {
                    val serviceIntent = Intent(context, OverlayService::class.java)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) context.startForegroundService(serviceIntent) else context.startService(serviceIntent)
                    showToast(context, context.getString(R.string.toast_ball_enabled))
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text(stringResource(R.string.enable_overlay_ball), fontSize = 16.sp) }

        @Composable
        fun AlphaSetting(label: String, tempValue: String, onValueChange: (String) -> Unit, onConfirm: () -> Unit, isChanged: Boolean) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
                OutlinedTextField(
                    value = tempValue, onValueChange = onValueChange,
                    modifier = Modifier.weight(1f).height(56.dp),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp)
                )
                Button(
                    onClick = onConfirm, enabled = isChanged,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(0.5f).height(56.dp)
                ) { Text(stringResource(R.string.confirm), fontSize = 16.sp) }
            }
        }

        AlphaSetting(
            label = stringResource(R.string.ball_alpha), tempValue = tempBallAlpha,
            onValueChange = { if (it.length <= 3) tempBallAlpha = it },
            onConfirm = {
                val v = tempBallAlpha.toIntOrNull()?.coerceIn(1, 100) ?: 100
                tempBallAlpha = v.toString(); actualBallAlpha = v / 100f
                PreferenceHelper.setBallNormalAlpha(context, actualBallAlpha)
            },
            isChanged = (tempBallAlpha.toIntOrNull()?.coerceIn(1, 100) ?: 100) / 100f != actualBallAlpha
        )

        AlphaSetting(
            label = stringResource(R.string.panel_alpha), tempValue = tempPanelAlpha,
            onValueChange = { if (it.length <= 3) tempPanelAlpha = it },
            onConfirm = {
                val v = tempPanelAlpha.toIntOrNull()?.coerceIn(1, 100) ?: 100
                tempPanelAlpha = v.toString(); actualPanelAlpha = v / 100f
                PreferenceHelper.setPanelAlpha(context, actualPanelAlpha)
            },
            isChanged = (tempPanelAlpha.toIntOrNull()?.coerceIn(1, 100) ?: 100) / 100f != actualPanelAlpha
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.show_toast), fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Switch(checked = showToast, onCheckedChange = { showToast = it; PreferenceHelper.setShowToast(context, it) })
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.use_custom_toast), fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Switch(checked = useCustomToast, onCheckedChange = { useCustomToast = it; PreferenceHelper.setUseCustomToast(context, it) })
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = stringResource(R.string.project_address), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
    }
}