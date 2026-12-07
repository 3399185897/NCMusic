package com.buddy.ncmusic.ui.screens.settings

import androidx.compose.material3.Surface
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.graphics.Brush
import com.buddy.ncmusic.ui.theme.rememberMonetSeed
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.buddy.ncmusic.data.local.UserState
import com.buddy.ncmusic.ui.theme.AppShapes
import com.buddy.ncmusic.ui.theme.ColorMode
import com.buddy.ncmusic.ui.theme.ColorStandard
import com.buddy.ncmusic.ui.theme.PaletteStyle
import com.buddy.ncmusic.ui.theme.previewScheme
import com.buddy.ncmusic.ui.theme.contrastOn
import androidx.compose.runtime.collectAsState

/**
 * 主题设置页（对齐 SukiSU 的结构）。
 *
 * 页面自上而下：
 * ```
 * 预览卡片        用当前配色渲染的迷你界面 + 标准名
 * 颜色            色彩风格预览 / 风格 / 标准 / 自选主题色
 * 背景            系统壁纸取色（Monet）、播放器封面取色
 * ```
 *
 * 与 SukiSU 一致的地方：
 * - 顶部是「预览 + 说明」而不是直接堆选项，用户先看到结果再决定
 * - 「颜色」是**可折叠**的卡片，展开后是风格预览带 + 三个入口行
 * - 每个入口行右侧显示**当前值**（TonalSpot / SPEC_2025），点开才选
 */
@Composable
fun ThemeSettingsScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = viewModel(),
) {
    val state by vm.userState.collectAsState(initial = UserState())
    val dark = when (state.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val style = remember(state.paletteStyle) { PaletteStyle.of(state.paletteStyle) }
    val spec = remember(state.colorSpec) { ColorStandard.of(state.colorSpec) }
    // 种子色：自选色 > 壁纸主色 > 品牌红。
    // 与 NCMusicTheme 的取色顺序保持一致，预览才会等于实际结果。
    val monetSeed = rememberMonetSeed(dark)
    val seed = when {
        state.customColor != 0L -> state.customColor
        state.dynamicColor && monetSeed != null -> monetSeed
        else -> 0xFFD13030
    }

    var colorExpanded by remember { mutableStateOf(true) }

    // ============================================================
    // 颜色设置的三组控件
    //
    // 旧结构把「明暗 × 壁纸取色 × 纯黑」三个**正交**维度塞进一个 7 项单选
    // （ColorMode 枚举），带来两个问题：
    //
    //  1. 组合不完整：3×2×2 = 12 种组合只暴露了 7 个，
    //     其中 DARK_AMOLED 还强制 monet=true，
    //     于是「深色 + 纯黑 + 不取色」根本选不到；
    //  2. 取色来源优先级不可见：NCMusicTheme 里是
    //     自选色 > 壁纸取色 > 内置，可「自选主题色」不在那个单选里，
    //     界面会出现「颜色模式：跟随系统」与「自选主题色：蓝色」并存，
    //     用户不知道哪一行说了算。
    //
    // 现在拆成三组独立控件。存储层本来就已经是三个正交字段
    // （themeMode / dynamicColor / amoled），所以不需要迁移数据。
    // ============================================================
    val themeModeLabel = when (state.themeMode) {
        "light" -> "浅色"
        "dark" -> "深色"
        else -> "跟随系统"
    }
    // 配色来源三态互斥：自选色 > 壁纸取色 > 应用默认（与 NCMusicTheme 的优先级一致）
    val colorSource = when {
        state.customColor != 0L -> 2
        state.dynamicColor -> 1
        else -> 0
    }
    val colorSourceLabel = when (colorSource) {
        2 -> "自选 · " + (themeSeedColors.firstOrNull { it.first == state.customColor }?.second ?: "自定义")
        1 -> "壁纸取色"
        else -> "应用默认"
    }

    var showThemeModeDialog by remember { mutableStateOf(false) }
    var showColorSourceDialog by remember { mutableStateOf(false) }
    var showSpecDialog by remember { mutableStateOf(false) }
    var showSeedDialog by remember { mutableStateOf(false) }
    var showBackgroundDialog by remember { mutableStateOf(false) }

    // 相册选图（Photo Picker：不需要存储权限）
    val pickBackground = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) vm.setCustomBackgroundFromUri(uri)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ---------- 顶栏 ----------
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
            }
            Text(
                text = "主题设置",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }

        // ---------- 预览 ----------
        ThemePreviewCard(
            style = style,
            spec = spec,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Text(
            text = "预览 · ${if (spec == ColorStandard.SPEC_2025) "Material 3 Expressive" else "Material 3"}",
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        // ---------- 颜色 ----------
        ThemeSectionCard(
            icon = Icons.Rounded.Palette,
            title = "颜色",
            subtitle = "Monet、强调色与配色",
            expanded = colorExpanded,
            onToggle = { colorExpanded = !colorExpanded },
        ) {
            if (colorExpanded) {
                // 当前模式写进副标题，而不是右侧 value：
                // 模式名最长可到「跟随系统 · 壁纸取色」，与副标题挤在同一行会换行错位。
                SettingRow(
                    icon = Icons.Rounded.DarkMode,
                    title = "明暗",
                    subtitle = "跟随系统 / 浅色 / 深色",
                    value = themeModeLabel,
                    onClick = { showThemeModeDialog = true },
                )
                SettingRow(
                    icon = Icons.Rounded.Palette,
                    title = "配色来源",
                    subtitle = "三者互斥",
                    value = colorSourceLabel,
                    onClick = { showColorSourceDialog = true },
                )
                SwitchSettingRow(
                    icon = Icons.Rounded.Contrast,
                    title = "纯黑背景",
                    subtitle = "仅在深色下生效，省电且纯粹",
                    checked = state.amoled,
                    onCheckedChange = { vm.setAmoled(it) },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )
                // 风格预览带：每颗圆用该风格**真实生成**的配色，
                // 选中项打勾 —— 与 SukiSU 的色系预览一致。
                val darkForPreview = dark
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(PaletteStyle.entries, key = { it.key }) { item ->
                        StyleSwatch(
                            scheme = remember(seed, darkForPreview, item, spec) {
                                previewScheme(seed, darkForPreview, item, spec)
                            },
                            selected = item == style,
                            onClick = { vm.setPaletteStyle(item.key) },
                        )
                    }
                }

                // 「色彩风格」行已删除：上方色板就是它的选择入口，
                // 再放一行等于同一个设置给两个入口，用户会以为它们是两件事。
                //
                // 同时修掉一个显示 bug：value 之前写的是 `style.key` / `spec.key`
                // （"Vibrant" / "SPEC_2021"），而枚举里明明有中文 label
                // —— 界面上出现内部标识符，是"看着乱"的直接来源。
                SettingRow(
                    icon = Icons.Rounded.Tune,
                    title = "色彩标准",
                    subtitle = "影响主色明度与整体色度",
                    value = spec.label,
                    onClick = { showSpecDialog = true },
                )
                // 「自选主题色」不再单列：它现在是「配色来源」三态之一，
                // 单独留一行会重新制造"两处都在管配色来源"的困惑。
                HorizontalDivider(
                    modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                )
                SettingRow(
                    icon = Icons.Rounded.Image,
                    title = "自定义背景",
                    subtitle = "铺在全应用内容之下",
                    value = if (state.customBackground.isNotBlank()) "已设置" else "未设置",
                    onClick = { showBackgroundDialog = true },
                )
            }
        }

        // 背景不再单独成卡：
        //  · 「使用系统桌面壁纸 / Monet」已并入上面的「颜色模式」单选（两者本就同一件事）；
        //  · 「播放器封面取色」在 设置 → 外观 已有同一开关，这里保留会形成两处入口。
        // 只剩「自定义背景」一项，作为「颜色」卡的最后一行。
        Spacer(Modifier.height(24.dp))
    }

    // ---------- 弹窗 ----------
    if (showThemeModeDialog) {
        PickerDialog(
            title = "明暗",
            subtitle = "只决定界面深浅，与配色来源互不干扰",
            onDismiss = { showThemeModeDialog = false },
        ) {
            listOf(
                Triple("system", "跟随系统", "跟随系统设置自动切换"),
                Triple("light", "浅色", "始终使用浅色"),
                Triple("dark", "深色", "始终使用深色"),
            ).forEach { (mode, title, sub) ->
                PickerRow(
                    selected = state.themeMode == mode,
                    title = title,
                    subtitle = sub,
                    trailing = null,
                    swatch = null,
                    onClick = {
                        vm.setThemeMode(mode)
                        showThemeModeDialog = false
                    },
                )
            }
        }
    }

    if (showColorSourceDialog) {
        PickerDialog(
            title = "配色来源",
            subtitle = "三者互斥；整套配色只由选中的这一项决定",
            onDismiss = { showColorSourceDialog = false },
        ) {
            PickerRow(
                selected = colorSource == 1,
                title = "壁纸取色",
                subtitle = "跟随系统壁纸的 Monet 动态取色",
                trailing = null,
                swatch = null,
                onClick = {
                    vm.applyColorSource(monet = true)
                    showColorSourceDialog = false
                },
            )
            PickerRow(
                selected = colorSource == 2,
                title = "自选主题色",
                subtitle = "挑一个颜色，用它生成整套配色",
                trailing = null,
                swatch = if (state.customColor != 0L) Color(state.customColor) else null,
                onClick = {
                    // 不在这里改状态：具体颜色由色板对话框决定
                    showColorSourceDialog = false
                    showSeedDialog = true
                },
            )
            PickerRow(
                selected = colorSource == 0,
                title = "应用默认",
                subtitle = "不取色，用应用内置的配色",
                trailing = null,
                swatch = null,
                onClick = {
                    vm.applyColorSource(monet = false)
                    showColorSourceDialog = false
                },
            )
        }
    }

    if (showSpecDialog) {
        PickerDialog(
            title = "色彩标准",
            subtitle = "影响主色明度与整体色度",
            onDismiss = { showSpecDialog = false },
        ) {
            ColorStandard.entries.forEach { item ->
                PickerRow(
                    selected = item == spec,
                    title = item.label,
                    subtitle = item.subtitle,
                    trailing = null,
                    swatch = null,
                    onClick = {
                        vm.setColorSpec(item.key)
                        showSpecDialog = false
                    },
                )
            }
        }
    }

    if (showBackgroundDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundDialog = false },
            title = { Text("自定义背景") },
            text = {
                Text(
                    "选择一张图片作为全应用背景。图片会复制到应用私有目录，" +
                        "并叠加主题色渐变遮罩以保证文字可读。",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBackgroundDialog = false
                        pickBackground.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly,
                            ),
                        )
                    },
                ) { Text("选择图片") }
            },
            dismissButton = {
                if (state.customBackground.isNotBlank()) {
                    TextButton(
                        onClick = {
                            vm.clearCustomBackground()
                            showBackgroundDialog = false
                        },
                    ) { Text("移除背景") }
                } else {
                    TextButton(onClick = { showBackgroundDialog = false }) { Text("取消") }
                }
            },
        )
    }

    if (showSeedDialog) {
        PickerDialog(
            title = "自选主题色",
            // 重构前 Monet 与自选色是"谁覆盖谁"的关系，所以这里写"自动关闭 Monet"；
            // 现在配色来源是三态互斥，选了自选色自然是第三态，不存在"关掉谁"。
            subtitle = "用它生成整套配色；再次点击已选颜色可取消自选",
            onDismiss = { showSeedDialog = false },
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                // 用 FlowRow 而不是固定 6 列：
                // 固定列宽下每行 6×40dp + 5×10dp = 290dp，超过 AlertDialog
                // 的内容宽度，最右侧两个色块会被裁成竖条。
                // FlowRow 按可用宽度自动换行，不同屏宽都不会溢出。
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    themeSeedColors.forEach { (argb, _) ->
                        val selected = state.customColor == argb
                        val seedColor = Color(argb)
                        Box(
                            modifier = Modifier
                                // 48dp 是无障碍触控目标，40dp 保留原有色块视觉。
                                .size(48.dp)
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        vm.setCustomColor(if (selected) 0L else argb)
                                        showSeedDialog = false
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(seedColor)
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                3.dp,
                                                MaterialTheme.colorScheme.onSurface,
                                                CircleShape,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = seedColor.contrastOn(),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                TextButton(
                    onClick = {
                        // 只清自选色、不动 Monet：现在两者是并列的三态，
                        // 用户此前若在用壁纸取色，清掉自选色应当回到壁纸取色，
                        // 而不是被强行切到"应用默认"。
                        vm.setCustomColor(0L)
                        showSeedDialog = false
                    },
                ) { Text("取消自选色") }
            }
        }
    }
}

/** 预设种子色 —— 与 SukiSU 的色板密度接近，覆盖常见色相 */
internal val themeSeedColors = listOf(
    0xFFE53935 to "红色",
    0xFFFB8C00 to "琥珀",
    0xFFFDD835 to "黄色",
    0xFF43A047 to "绿色",
    0xFF00897B to "蓝绿",
    0xFF00ACC1 to "青色",
    0xFF1E88E5 to "蓝色",
    0xFF5E35B1 to "靛蓝",
    0xFF8E24AA to "紫色",
    0xFFEC407A to "粉色",
    0xFF6D4C41 to "棕色",
    0xFF546E7A to "蓝灰",
)

/**
 * 顶部预览卡片：用**当前配色**渲染本应用的首页缩略图。
 *
 * 这里刻意不套用参考项目的界面结构 —— 用户要看的是「我自己的 App
 * 换成这套配色后长什么样」。因此按首页真实的层次来画：
 * 顶栏问候 → 雷达歌单（大卡）→ 推荐歌单（双列）→ 悬浮底栏药丸。
 *
 * 所有颜色都取自 `MaterialTheme.colorScheme`，与真实界面 100% 同源。
 */
@Composable
private fun ThemePreviewCard(
    style: PaletteStyle,
    spec: ColorStandard,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    // 预览按**真实 360dp 宽度**排版，再整体缩小到 0.55 倍。
    //
    // 早先的预览是在 200dp 的框里手工画一套示意色块（封面块、文字线、圆点），
    // 字号与间距都得跟着猜，缩放比例也不等于真实界面 ——
    // 结果预览和实际主页只是"神似"，主题色一变就对不上。
    //
    // 现在注入一个缩小后的 Density，内部可以**照真实尺寸写**：
    // titleLarge 就是 titleLarge，20dp 内边距就是 20dp，
    // 渲染时由 Density 统一换算，比例与真实主页严格一致。
    val scale = 0.55f
    Box(modifier, contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.width(360.dp * scale).height(700.dp * scale),
            shape = RoundedCornerShape(30.dp * scale),
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            CompositionLocalProvider(
                LocalDensity provides Density(density.density * scale, density.fontScale),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(cs.surface),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .padding(top = 14.dp),
                    ) {
                        // ---------- 页头：大标题 + 日期徽章 ----------
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "推荐",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                            )
                            Spacer(Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cs.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "5",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.primary,
                                    )
                                    Text(
                                        text = "周六",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // ---------- 每日推荐：整块一张卡 ----------
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cs.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(cs.primaryContainer, cs.tertiaryContainer),
                                            ),
                                        ),
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "每日推荐",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "根据你的听歌口味生成",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                // 播放键：实心 primary 圆角方，与真实首页一致
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                        tint = cs.onPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        // ---------- 雷达歌单：主卡 + 两侧邻卡 ----------
                        Text(
                            text = "雷达歌单",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                Modifier
                                    .width(26.dp)
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(cs.surfaceContainerHighest),
                            )
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = cs.surfaceContainer,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        Modifier
                                            .size(96.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(cs.secondaryContainer, cs.primaryContainer),
                                                ),
                                            ),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth(0.7f)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(cs.onSurface.copy(alpha = 0.7f)),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth(0.42f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(cs.onSurfaceVariant.copy(alpha = 0.45f)),
                                    )
                                }
                            }
                            Box(
                                Modifier
                                    .width(26.dp)
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(cs.surfaceContainerHighest),
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        // ---------- 推荐歌单：三列网格 ----------
                        //
                        // 真实主页在雷达下面是歌单网格；不加的话预览下半部
                        // 是一整块空白，看起来像页面没加载完。
                        Text(
                            text = "推荐歌单",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf(
                                cs.primaryContainer,
                                cs.secondaryContainer,
                                cs.tertiaryContainer,
                            ).forEach { cover ->
                                Column(Modifier.weight(1f)) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(cover),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth(0.8f)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(cs.onSurface.copy(alpha = 0.6f)),
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        // ---------- 底栏：药丸悬浮 ----------
                        Surface(
                            shape = CircleShape,
                            color = cs.surfaceContainerHigh,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // 选中项：primary 胶囊 + 文字
                                Row(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(CircleShape)
                                        .background(cs.primary)
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Home,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                        tint = cs.onPrimary,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "推荐",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.onPrimary,
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Rounded.Explore,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = cs.onSurfaceVariant,
                                )
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Rounded.LibraryMusic,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 可折叠分组卡片（标题行带图标 + 副标题 + 展开箭头） */
@Composable
private fun ThemeSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (onToggle != null) Modifier.clickable(onClick = onToggle) else Modifier)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ThemeIconTile(icon)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (onToggle != null) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "收起" else "展开",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (expanded) {
                Spacer(Modifier.height(4.dp))
                content()
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** 左侧图标方块（SukiSU 设置行的视觉锚点） */
@Composable
private fun ThemeIconTile(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(AppShapes.of(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** 带图标的「进入选择」行 */
@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    value: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemeIconTile(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 带图标的开关行 */
@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemeIconTile(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** 风格预览圆：外圈容器色、中圈次色、内圈主色；选中打勾 */
@Composable
private fun StyleSwatch(
    scheme: androidx.compose.material3.ColorScheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(scheme.primaryContainer)
            .then(
                if (selected) {
                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                } else {
                    Modifier
                },
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(scheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(22.dp).clip(CircleShape).background(scheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

/** 通用选择弹窗 */
@Composable
private fun PickerDialog(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                content()
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

/** 弹窗里的单行选项 */
@Composable
private fun PickerRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    trailing: String?,
    swatch: Color?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.of(16.dp))
            .background(
                // 选中态用 primaryContainer：本页所有行首图标块都是 primaryContainer，
                // 用 secondaryContainer 会出现「蓝图标 + 粉选中条」的两套强调色。
                if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (swatch != null) {
            Box(Modifier.size(24.dp).clip(CircleShape).background(swatch))
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
        }
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

