# Liquid Glass Compose

为 Android Jetpack Compose 打造的 **Liquid Glass（液态玻璃）** UI 组件库。真实捕捉页面背景，通过 AGSL 运行时着色器实现折射、色散、磨砂与边缘高光，并配合可中断的弹簧动效，让界面拥有接近原生系统的玻璃质感。

## 特性

- **真实背景折射**：`GlassBackdrop` 将背景录制为图形层，玻璃面板直接对背景做折射采样，而非简单半透明叠加。
- **三种材质预设**：`GlassMaterial.Clear` / `Tinted` / `Frosted`，覆盖透明、着色、磨砂三种常用质感。
- **完整组件集**：按钮、卡片、徽标、分段控制器、开关、复选框、滑条、输入框、对话框、Toast、滑动确认等。
- **自然动效**：统一的 `GlassSprings` 弹簧参数；拖拽 1:1 跟手、松手可中断地回弹。
- **无障碍支持**：组件内置 `Role`、`setProgress`、`CustomAccessibilityAction` 等语义。
- **多版本降级**：API 33+ 使用 AGSL 运行时着色器；API 31–32 使用 `RenderEffect` 模糊；更低版本回退为半透明渐变。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Gradle | 9.6.0（随 Wrapper 提供） |
| Android Gradle Plugin | 9.5.1 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.09.00 |
| JDK | 25（Gradle daemon toolchain） |
| minSdk / compileSdk / targetSdk | 24 / 37 / 37 |

## 项目结构

```
liquid-glass-compose/
├── liquid-glass/                 # 组件库，namespace: dev.liquidglass.compose
│   └── src/main/java/dev/liquidglass/compose/
│       ├── GlassEngine.kt         # GlassTheme / GlassBackdrop / GlassPanel / 材质与光学参数
│       ├── GlassButton.kt
│       ├── GlassActionButton.kt
│       ├── GlassCard.kt
│       ├── GlassBadge.kt
│       ├── GlassTabs.kt
│       ├── GlassSwitch.kt
│       ├── GlassCheckbox.kt
│       ├── GlassSlider.kt
│       ├── GlassInput.kt
│       ├── GlassDialog.kt
│       ├── GlassToast.kt
│       └── GlassSlideToConfirm.kt
├── app/                          # 演示 App，namespace: dev.liquidglass.demo
└── gradle/libs.versions.toml     # 版本目录
```

## 快速开始

### 1. 引入模块

将 `liquid-glass` 模块复制进你的工程，或直接把本仓库作为复合构建引入，然后在业务模块中添加依赖：

```kotlin
dependencies {
    implementation(project(":liquid-glass"))
}
```

### 2. 搭建玻璃画布

`GlassBackdrop` 负责录制背景，`content` 中的玻璃组件即可折射该背景：

```kotlin
setContent {
    GlassTheme {                               // 默认跟随系统深浅色
        GlassBackdrop(
            modifier = Modifier.fillMaxSize(),
            backdrop = { Wallpaper() },        // 会被玻璃折射的背景
        ) {
            GlassCard {
                Text("Liquid Glass")
            }
        }
    }
}
```

> 每个页面只需要一个 `GlassBackdrop`；只有 `backdrop` 会被录制成折射源，`content` 悬浮其上。

### 3. 浅色与深色模式

`GlassTheme` 默认跟随系统深浅色，也可以手动指定：

```kotlin
GlassTheme(dark = false) {
    App()
}
```

玻璃是“页面上的一层材料”，浅色模式必须和整个页面一起切换，不能只改玻璃：

- 页面背景用浅色（如 `#F3F6F5`），`MaterialTheme` 用 `lightColorScheme`；
- 文字、分隔线、阴影改用深色，玻璃的 `Tinted` / `Frosted` 材质会自动变成白色磨砂；
- 深色页面上再叠加浅色玻璃，会得到发白的“白板”，那是材质的物理结果，不是正确用法。

组件内部已通过 `glassIsDark()` 同步调整文字、边框与阴影：

```kotlin
val dark = isSystemInDarkTheme()
LiquidGlassTheme(dark = dark) {              // 你的 App 主题
    GlassTheme(dark = dark) {                // 玻璃材质
        GlassShowcase()
    }
}
```

## 组件用法

### GlassButton / GlassActionButton

```kotlin
GlassButton(onClick = { /* ... */ }, text = "Continue")

GlassButton(
    onClick = { /* ... */ },
    size = GlassButtonSize.Lg,
    material = GlassMaterial.Frosted,
) {
    Text("Send")
}
```

`GlassActionButton` 内置异步状态（Idle / Working / Success），适合提交类操作：

```kotlin
GlassActionButton(
    text = "Publish",
    onClick = {
        delay(1200) // suspend 业务逻辑
    },
)
```

### GlassCard

```kotlin
GlassCard(modifier = Modifier.fillMaxWidth()) {
    Text("Glass card", fontSize = 17.sp)
}
```

### GlassTabs

```kotlin
var tab by remember { mutableIntStateOf(0) }
GlassTabs(
    items = listOf("Overview", "Details", "Activity"),
    selectedIndex = tab,
    onSelected = { tab = it },
)
```

### GlassSwitch / GlassCheckbox / GlassSlider

```kotlin
var checked by remember { mutableStateOf(false) }
GlassSwitch(checked = checked, onCheckedChange = { checked = it })

var agreed by remember { mutableStateOf(false) }
GlassCheckbox(checked = agreed, onCheckedChange = { agreed = it })

var value by remember { mutableFloatStateOf(0.35f) }
GlassSlider(value = value, onValueChange = { value = it })
```

### GlassInput

```kotlin
var text by remember { mutableStateOf("") }
GlassInput(
    value = text,
    onValueChange = { text = it },
    placeholder = "Search",
)
```

### GlassDialog

```kotlin
var open by remember { mutableStateOf(false) }

GlassDialog(
    visible = open,
    onDismissRequest = { open = false },
    title = "Delete project?",
    buttons = {
        GlassButton(onClick = { open = false }, text = "Cancel")
        GlassButton(onClick = { open = false }, text = "Delete")
    },
) {
    Text("This action cannot be undone.")
}
```

### GlassSlideToConfirm

```kotlin
GlassSlideToConfirm(
    text = "Slide to confirm",
    confirmText = "Confirmed",
    onConfirm = { /* ... */ },
)
```

### GlassBadge

```kotlin
GlassBadge(text = "NEW")
```

### GlassToast / GlassToaster

```kotlin
val toastState = rememberGlassToastState()

Box(Modifier.fillMaxSize()) {
    // 页面内容
    GlassToaster(state = toastState)
}

// 任意位置触发
toastState.show("Saved")
```

### GlassPanel（自定义玻璃表面）

所有组件的底层都是 `GlassPanel`，可直接用它组合自定义玻璃容器：

```kotlin
GlassPanel(
    cornerRadius = 28.dp,
    material = GlassMaterial.Frosted,
    contentPadding = PaddingValues(20.dp),
) {
    Text("Custom surface")
}
```

## 材质与光学参数

### GlassMaterial

| 值 | 说明 |
| --- | --- |
| `Clear` | 最透明，主要依赖背后页面提供颜色 |
| `Tinted` | 实色着色 + 柔和磨砂，适合卡片 |
| `Frosted` | 更强的模糊、更弱的着色 |

### GlassOptics

需要精细控制时可传入自定义 `GlassOptics`：

```kotlin
GlassPanel(
    optics = GlassOptics(
        tint = Color.White,
        tintAlpha = 0.08f,
        blurRadius = 18.dp,
        refraction = 24.dp,
        dispersion = 0.35f,
        saturation = 1.25f,
        light = 0.9f,
        bevel = 18.dp,
        shadowElevation = 10.dp,
        borderAlpha = 0.55f,
    ),
) { /* ... */ }
```

### GlassSprings

内置弹簧参数，供自定义动效复用：

| 名称 | 用途 |
| --- | --- |
| `press` | 按压回弹 |
| `slide` | 滑块/镜头位移 |
| `flip` | 开关翻转 |
| `settle` | 柔和落定 |
| `rise` | 上浮入场 |

## 渲染兼容性

| 系统版本 | 渲染方式 |
| --- | --- |
| Android 13+（API 33+） | AGSL `RuntimeShader`：折射、色散、磨砂、边缘高光 |
| Android 12（API 31–32） | 背景裁切 + `RenderEffect` 模糊 + 着色 |
| Android 11 及以下（API 24–30） | 半透明渐变回退 |

## 构建与测试

```bash
# 构建演示 APK
./gradlew :app:assembleDebug

# 运行单元测试
./gradlew :liquid-glass:testDebugUnitTest
```

Windows 下使用 `gradlew.bat`。首次构建需要 Android SDK 37 与 JDK 25。

## License

[MIT](LICENSE) © 2026 xiao1iang
