package com.buddy.ncmusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 统一的空状态。
 *
 * ## 为什么值得单独做一个组件
 *
 * 原先三处空状态各写各的：「暂无歌词（点击返回）」「没有找到相关歌曲」
 * 「暂无歌单」—— 都是一行灰字，没有任何视觉分量。用户在一个空白屏幕前
 * 分不清是"加载中""真的没有"还是"出错了"。
 *
 * 现在统一成「云朵 + 声波柱」的品牌标记 + 主副两行说明：
 * 同一套图形语言在启动动画、应用图标、空状态页重复出现，
 * 用户即使第一次见到也知道这是云音在说话，而不是系统弹了个错误。
 */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    markSize: Dp = 76.dp,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CloudMark(
            size = markSize,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f),
            accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (!hint.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * 云音标记：圆润云朵 + 三根声波柱。
 *
 * 用几何图元拼出来（两个圆 + 一个胶囊底 + 三条竖线），
 * 不依赖矢量资源文件 —— 这样它在任何尺寸、任何主题色下都能直接复用，
 * 也不会因为 drawable 缩放出现毛边。
 */
@Composable
private fun CloudMark(
    size: Dp,
    color: Color,
    accent: Color,
) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // 云朵主体只占下方 78% 高度，上方留给两个凸起的圆
        val bodyTop = h * 0.30f
        val bodyH = h * 0.46f
        val radius = bodyH * 0.5f

        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, bodyTop),
            size = Size(w * 0.84f, bodyH),
            cornerRadius = CornerRadius(radius, radius),
        )
        // 左肩圆（略小）
        drawCircle(
            color = color,
            radius = w * 0.19f,
            center = Offset(w * 0.33f, bodyTop + bodyH * 0.18f),
        )
        // 右肩圆（略大），形成不对称的"云"轮廓
        drawCircle(
            color = color,
            radius = w * 0.24f,
            center = Offset(w * 0.63f, bodyTop + bodyH * 0.06f),
        )

        // 三根声波柱：长度错落，暗示波形而不是等长的"暂停键"
        val barW = w * 0.075f
        val centerY = bodyTop + bodyH * 0.62f
        val heights = floatArrayOf(0.30f, 0.46f, 0.26f)
        heights.forEachIndexed { i, ratio ->
            val barH = h * ratio
            val x = w * (0.36f + i * 0.16f)
            drawRoundRect(
                color = accent,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }
    }
}
