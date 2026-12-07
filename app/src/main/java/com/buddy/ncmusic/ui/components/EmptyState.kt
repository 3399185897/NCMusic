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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val CLOUD_OUTLINE =
    "M35,70 C28.8,70 24,65.2 24,59 C24,52.4 29,47.2 35.6,46.6 " +
        "C38,39.2 44.7,34 52.3,34 C60.6,34 67.7,40 69.5,48.2 " +
        "C76.4,48.7 82,54.2 82,61 C82,66.9 77.2,70 71.8,70 Z"

private const val SRC_LEFT = 24f
private const val SRC_TOP = 34f
private const val SRC_W = 58f
private const val SRC_H = 36f

private val cloudOutlineTemplate: Path by lazy {
    PathParser().parsePathString(CLOUD_OUTLINE).toPath()
}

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
 * 云朵轮廓与应用图标使用同一条贝塞尔路径。多个图元拼成的联合填充在部分
 * Android 渲染器上仍会显出内部边界，半透明颜色下尤其像三个叠在一起的气泡。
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
        val scale = w / SRC_W
        val cloudTop = (h - SRC_H * scale) / 2f
        val matrix = Matrix().apply {
            values[Matrix.ScaleX] = scale
            values[Matrix.ScaleY] = scale
            values[Matrix.TranslateX] = -SRC_LEFT * scale
            values[Matrix.TranslateY] = cloudTop - SRC_TOP * scale
        }
        val cloud = Path().apply {
            addPath(cloudOutlineTemplate)
            transform(matrix)
        }
        drawPath(path = cloud, color = color)

        val bars = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 42f,
                    top = 52f,
                    right = 46f,
                    bottom = 61f,
                    radiusX = 2f,
                    radiusY = 2f,
                ),
            )
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 51f,
                    top = 46f,
                    right = 55f,
                    bottom = 61f,
                    radiusX = 2f,
                    radiusY = 2f,
                ),
            )
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 60f,
                    top = 56f,
                    right = 64f,
                    bottom = 61f,
                    radiusX = 2f,
                    radiusY = 2f,
                ),
            )
            transform(matrix)
        }
        drawPath(path = bars, color = accent)
    }
}
