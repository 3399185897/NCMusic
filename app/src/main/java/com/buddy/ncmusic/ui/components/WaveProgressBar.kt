package com.buddy.ncmusic.ui.components

import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buddy.ncmusic.ui.util.Md3Motion
import com.buddy.ncmusic.ui.util.rememberReduceMotion
import com.buddy.ncmusic.ui.theme.contrastOn
import kotlin.math.PI
import kotlin.math.sin

/** 相位推进周期：约 1.5 秒滚动一个完整波形 */
private const val PHASE_PERIOD_SECONDS = 1.5f
private const val TWO_PI = (2 * PI).toFloat()

/**
 * 波浪形播放进度条。
 *
 * 视觉构成：
 * - **已播放段**：正弦波形
 * - **未播放段**：等粗细直线（4dp 圆头），与波浪形成明确质感对比
 * - **末端**：MD3 竖直药丸滑块（4×20dp，拖动时增高到 26dp）
 * - **断口**：滑块两侧各留 5dp，让滑块"浮"在轨道之上而不是黏在末端
 *
 * 播放状态联动：
 * - **播放中**：波形相位持续滚动（流动感），波幅为设定值
 * - **暂停时**：相位冻结在当前位置，波幅平滑衰减为 0，波形摊平成直线
 *
 * 交互：点击任意位置跳转；横向拖动精确 seek，拖动期间通过 [onScrub] 上报实时进度。
 *
 * @param progress    当前进度 0f..1f
 * @param onSeek      跳转回调（0f..1f）
 * @param isPlaying   是否正在播放（决定波浪是否流动 / 是否摊平）
 * @param onScrub     拖动中的实时进度回调（松手时传 -1f）
 * @param amplitude   波幅；越小越平缓
 * @param wavelength  波长；越大波峰间距越宽
 */
@Composable
fun WaveProgressBar(
    progress: Float,
    onSeek: (Float) -> Unit,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    playedColor: Color,
    trackColor: Color,
    onScrub: ((Float) -> Unit)? = null,
    amplitude: Dp = 3.5.dp,
    wavelength: Dp = 36.dp,
    strokeWidth: Dp = 3.5.dp,
    dotRadius: Dp = 5.5.dp,
    /** 滑块宽度（竖直药丸的窄边） */
    thumbWidth: Dp = 4.dp,
    /** 常态滑块高度 */
    thumbHeight: Dp = 20.dp,
    /** 拖动时滑块高度（变高 = 被"捏住"的反馈） */
    thumbHeightDragging: Dp = 26.dp,
    /** 滑块与两侧轨道之间的断口 */
    thumbGap: Dp = 5.dp,
    /** 未播放轨道的粗细 */
    trackThickness: Dp = 4.dp,
    /** 总时长（毫秒）。为 0 时不显示拖动气泡 */
    durationMs: Long = 0L,
) {
    val reduceMotion = rememberReduceMotion()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val ampTargetPx = with(density) { amplitude.toPx() }
    val wavePx = with(density) { wavelength.toPx() }
    val strokePx = with(density) { strokeWidth.toPx() }
    val thumbWPx = with(density) { thumbWidth.toPx() }
    val thumbHPx = with(density) { thumbHeight.toPx() }
    val thumbHDragPx = with(density) { thumbHeightDragging.toPx() }
    val thumbGapPx = with(density) { thumbGap.toPx() }
    val trackPx = with(density) { trackThickness.toPx() }
    val latestOnSeek by rememberUpdatedState(onSeek)
    val latestOnScrub by rememberUpdatedState(onScrub)

    // ---------- 相位：播放时持续累加，暂停时冻结在当前位置 ----------
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, reduceMotion) {
        if (!isPlaying || reduceMotion) return@LaunchedEffect
        var lastFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dt = (now - lastFrame) / 1_000_000_000f
                lastFrame = now
                // 累加（而非重置），保证暂停后恢复时相位连续
                phase = (phase + dt * (TWO_PI / PHASE_PERIOD_SECONDS)) % TWO_PI
            }
        }
    }

    // ---------- 波幅：暂停时衰减为 0，波形自然摊平成直线 ----------
    val waveAmp by animateFloatAsState(
        targetValue = if (isPlaying && !reduceMotion) ampTargetPx else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            tween(
                durationMillis = Md3Motion.Medium3,
                easing = Md3Motion.Standard,
            )
        },
        label = "waveAmp",
    )

    // 拖动中的临时进度（非空表示正在拖动）
    var scrubbing by remember { mutableStateOf<Float?>(null) }
    val shown = (scrubbing ?: progress).coerceIn(0f, 1f)
    val thumbHeightAnimated by animateFloatAsState(
        targetValue = if (scrubbing != null) thumbHDragPx else thumbHPx,
        animationSpec = Md3Motion.spring(
            reduceMotion,
            dampingRatio = 0.78f,
            stiffness = 760f,
        ),
        label = "wave_thumb_height",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            // 48dp 是 Android / Material 的最小触控高度。波形本身仍保持紧凑，
            // 额外高度只用于扩大点击与拖动热区。
            .height(48.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    latestOnSeek(
                        (offset.x / size.width.toFloat()).coerceIn(0f, 1f),
                    )
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        scrubbing = ratio
                        latestOnScrub?.invoke(ratio)
                    },
                    onDragEnd = {
                        scrubbing?.let(latestOnSeek)
                        scrubbing = null
                        latestOnScrub?.invoke(-1f)
                    },
                    onDragCancel = {
                        scrubbing = null
                        latestOnScrub?.invoke(-1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        scrubbing = ratio
                        latestOnScrub?.invoke(ratio)
                    },
                )
            },
    ) {
        val width = size.width
        val centerY = size.height / 2f
        val playedWidth = width * shown

        // 滑块半宽 + 断口：轨道与波浪都从这两处让开，滑块才"浮"得起来
        val edge = thumbWPx / 2f + thumbGapPx
        val waveEnd = (playedWidth - edge).coerceAtLeast(0f)
        val trackStart = (playedWidth + edge).coerceAtMost(width)

        // ---------- 未播放段：4dp 圆头直线 ----------
        // 与波浪同粗，靠"直 vs 波"区分状态，而不是靠粗细。
        if (trackStart < width - 1f) {
            drawLine(
                color = trackColor,
                start = Offset(trackStart, centerY),
                end = Offset(width, centerY),
                strokeWidth = trackPx,
                cap = StrokeCap.Round,
            )
        }

        // ---------- 已播放段：正弦波（暂停时 waveAmp = 0，即为直线）----------
        if (waveEnd > thumbWPx) {
            val path = Path()
            val step = 1.2f
            var x = 0f
            while (x <= waveEnd) {
                val y = centerY + waveAmp * sin((x / wavePx) * TWO_PI + phase)
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += step
            }
            drawPath(
                path = path,
                color = playedColor,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // ---------- 竖直药丸滑块 ----------
        //
        // 必须**在波形条件之外**绘制：播放刚开始时 `waveEnd` 被夹到 0，
        // 若滑块跟着那个 if 一起跳过，进度条前十几秒会完全没有滑块
        // （实测 00:06 时整条轨道光秃秃的，用户找不到可拖拽的位置）。
        //
        // 滑块**不跟随波形起伏**：它是"手可以捏住的东西"，位置要稳定，
        // 跟着波浪上下抖动会让拖动时的视觉参考不停变化。
        val h = thumbHeightAnimated
        val thumbX = (playedWidth - thumbWPx / 2f).coerceIn(0f, width - thumbWPx)
        drawRoundRect(
            color = playedColor,
            topLeft = Offset(thumbX, centerY - h / 2f),
            size = Size(thumbWPx, h),
            cornerRadius = CornerRadius(thumbWPx / 2f, thumbWPx / 2f),
        )

        // ---------- 拖动气泡 ----------
        //
        // 只在拖动时出现：手指按住滑块时，滑块本身正被指腹遮住，
        // 用户读不到精确位置 —— 把时间浮到上方才是唯一可读的位置。
        if (scrubbing != null && durationMs > 0L) {
            val ms = (shown * durationMs).toLong()
            val label = "%02d:%02d".format(ms / 60000, (ms / 1000) % 60)
            val layout = textMeasurer.measure(
                text = label,
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            )
            val padH = 10.dp.toPx()
            val padV = 4.dp.toPx()
            val bubbleW = layout.size.width + padH * 2
            val bubbleH = layout.size.height + padV * 2
            // 贴边时把气泡推回可见范围，避免跑出屏幕
            val cx = (thumbX + thumbWPx / 2f).coerceIn(bubbleW / 2f, width - bubbleW / 2f)
            val top = centerY - thumbHDragPx / 2f - bubbleH - 4.dp.toPx()
            drawRoundRect(
                color = playedColor,
                topLeft = Offset(cx - bubbleW / 2f, top),
                size = Size(bubbleW, bubbleH),
                cornerRadius = CornerRadius(bubbleH / 2f, bubbleH / 2f),
            )
            drawText(
                textLayoutResult = layout,
                color = playedColor.contrastOn(),
                topLeft = Offset(
                    cx - layout.size.width / 2f,
                    top + (bubbleH - layout.size.height) / 2f,
                ),
            )
        }
    }
}
