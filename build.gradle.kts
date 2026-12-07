plugins {
    alias(libs.plugins.android.application) apply false
    // 添加 Compose 编译器插件，版本与 Kotlin 保持一致
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    // 注意：如果 AGP 是 9.0+，官方建议可以移除 org.jetbrains.kotlin.android[reference:3]
    // id("org.jetbrains.kotlin.android") version "2.4.21" apply false
}