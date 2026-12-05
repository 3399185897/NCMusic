package com.buddy.ncmusic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 排版系统。
 *
 * 改动集中在两件事：**拉开字重反差**、**数字等宽**。
 * 其余槽位沿用 Material 默认，不做无意义的全面改写。
 */
private val Base = Typography()

/**
 * 等宽数字（tabular figures）。
 *
 * 只影响数字的字形宽度，对中文、拉丁字母没有副作用，
 * 因此可以放心铺到所有可能显示数字的层级。
 *
 * 解决的问题很具体：播放时间每秒刷新、倒计时递减时，
 * 比例字体的 `1` 比 `8` 窄，整行会左右微抖；`tnum` 让所有数字占同样宽度。
 */
private const val TNUM = "tnum"

val Typography = Base.copy(
    // 页面大标题（推荐 / 发现 / 我的）：第一眼的视觉锚点。
    // ExtraBold + 负字距，在同样字号下更"实"，与下方内容形成明确层级。
    headlineLarge = Base.headlineLarge.copy(
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = Base.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = Base.headlineSmall.copy(
        fontWeight = FontWeight.Bold,
    ),
    // 小节标题比歌名重一档，避免"标题和列表项一样粗"导致结构糊在一起
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Medium),
    // 以下层级是播放时间、歌词时间戳、榜单排名、听歌统计的主要载体
    labelLarge = Base.labelLarge.copy(fontFeatureSettings = TNUM),
    labelMedium = Base.labelMedium.copy(fontFeatureSettings = TNUM),
    labelSmall = Base.labelSmall.copy(fontFeatureSettings = TNUM),
    bodySmall = Base.bodySmall.copy(fontFeatureSettings = TNUM),
)
