package com.buddy.ncmusic.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.buddy.ncmusic.ui.components.rememberCoverColor

/**
 * 由专辑封面派生**完整**的局部色板。
 *
 * ## 为什么不是"提一个主色再手动叠 alpha"
 *
 * 之前播放页只取封面主色，然后在背景顶部刷一层 `alpha = 0.30f` 的渐变。
 * 结果上半屏偏专辑色、下半屏仍是冷灰的 `surfaceContainerHigh` ——
 * 上一曲/下一曲的圆底、音质胶囊、底部操作栏全部游离在外，色温割裂明显。
 *
 * 正确做法是把封面主色当成**种子**，走一遍和全局主题完全相同的
 * `md3Scheme()`，得到一整套自洽的 `primaryContainer` / `secondaryContainer` /
 * `surfaceContainer*`。这样任何容器只要引用色板里的槽位，
 * 就自动站在同一色温上，不需要逐个组件调颜色。
 *
 * ## 为什么可能返回 null
 *
 * 封面是黑白人像、老唱片、纯色块时，取色器给出的色饱和度极低。
 * 这种色当种子会派出一整套"灰调色板"，反而比用主题色更脏
 * （播放键变成一颗灰按钮的既视感）。所以：
 *
 * - 饱和度低于 [MIN_SEED_SATURATION] → 返回 null，调用方回落到 `MaterialTheme.colorScheme`
 * - 没有封面 / 取色失败 → 同样返回 null
 *
 * 调用方拿 null 时**不要**自己再造一个色板，直接用当前主题色即可。
 */
@Composable
fun rememberAlbumColorScheme(
    coverUrl: String?,
    darkTheme: Boolean,
    style: PaletteStyle,
    spec: ColorStandard,
    amoled: Boolean,
): ColorScheme? {
    val seed = rememberCoverColor(coverUrl) ?: return null

    // 饱和度门槛：低于此值的种子派出来的色板会整体发灰
    val hsv = remember(seed) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(seed.toArgb(), it) }
    }
    if (hsv[1] < MIN_SEED_SATURATION) return null

    return remember(seed, darkTheme, style, spec, amoled) {
        md3Scheme(seed, darkTheme, style, spec, amoled)
    }
}

/** 种子色饱和度下限（HSV 的 S，0..1） */
private const val MIN_SEED_SATURATION = 0.12f
