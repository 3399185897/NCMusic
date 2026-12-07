package com.buddy.ncmusic.ui.util

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer


/**
 * 「减少动态效果」偏好。
 *
 * ## 依据的系统信号
 *
 * Android 通过三个独立设置表达"用户希望少动效"，且它们作用于不同层级：
 *
 * | 设置项 | 取值 | 语义 |
 * |---|---|---|
 * | `ANIMATOR_DURATION_SCALE` | 0 | **完全关闭**动画（无障碍"移除动画"） |
 * | `TRANSITION_ANIMATION_SCALE` | 0 | 同上，作用于窗口转场 |
 * | `WINDOW_ANIMATION_SCALE` | 0 | 同上，作用于 Activity 窗口切换 |
 *
 * 系统设置页里的「移除动画」会把三者都置 0。
 * 只要**任一为 0**，就应当按"不要动画"处理 ——
 * 这是无障碍要求，不是可选优化。
 *
 * ## 用法
 *
 * ```kotlin
 * val reduceMotion = rememberReduceMotion()
 * val spec = if (reduceMotion) snap() else tween(350)
 * ```
 *
 * ## 为什么要有这个统一入口
 *
 * 原先只有 [ExpressiveLoadingIndicator] 内部自己读了一次系统设置，
 * 其余所有动画（转场、淡入淡出、歌词切换、颜色扩散、转场缩放）
 * 都**完全无视**该偏好 —— 用户开了"移除动画"却依然满屏动效，
 * 属于明显的无障碍缺陷。这里把它抽成可复用能力，逐处接入。
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    var reduceMotion by remember(context) {
        mutableStateOf(isReduceMotionEnabled(context))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion = isReduceMotionEnabled(context)
            }
        }
        REDUCE_MOTION_SETTINGS.forEach { key ->
            resolver.registerContentObserver(
                Settings.Global.getUriFor(key),
                false,
                observer,
            )
        }
        onDispose {
            resolver.unregisterContentObserver(observer)
        }
    }

    return reduceMotion
}

/** 非组合环境下的等价判断（供 Service / 后台逻辑使用） */
fun isReduceMotionEnabled(context: Context): Boolean {
    val resolver = context.contentResolver
    fun isDisabled(key: String): Boolean =
        Settings.Global.getFloat(resolver, key, 1f) <= 0f

    return REDUCE_MOTION_SETTINGS.any(::isDisabled)
}

private val REDUCE_MOTION_SETTINGS = listOf(
    Settings.Global.ANIMATOR_DURATION_SCALE,
    Settings.Global.TRANSITION_ANIMATION_SCALE,
    Settings.Global.WINDOW_ANIMATION_SCALE,
)

/**
 * Material 3 官方运动令牌（material3 1.4.0，MotionTokens）。
 *
 * 项目原先大量使用 [androidx.compose.animation.core.FastOutSlowInEasing]。
 * 它属于旧版 Material 的 legacy 曲线，并非 MD3 的 standard/emphasized
 * 令牌。这里集中声明官方数值，避免每个组件各自写一套“近似动画”。
 */
/**
 * 一组弹簧参数。
 *
 * 单独抽出来是为了让调用点写 `Md3Spring.Gentle` 而不是 `0.65f, 380f` ——
 * 后者读代码时完全看不出意图，也没法判断"两处用同一个参数是不是巧合"。
 */
data class SpringPair(val dampingRatio: Float, val stiffness: Float)

/**
 * 弹簧预设。
 *
 * 这里**只给已存在的参数组合命名，不改变任何数值** ——
 * 手感是此前逐个调出来的，统一数值等于凭空调参。
 * 命名解决的是"可读性"：看到 `Bouncy` 就知道这是刻意要回弹，
 * 而不是随手写的 0.42。
 */
object Md3Spring {
    /** 强调反馈（底栏胶囊弹起）：阻尼低，回弹明显 */
    val Bouncy = SpringPair(0.42f, 620f)

    /** 空间展开（底栏文字横向展开）：快，几乎不回弹 */
    val Snappy = SpringPair(0.62f, 620f)

    /** 尺寸/淡入（封面呼吸、阴影联动）：中等回弹 */
    val Gentle = SpringPair(0.65f, 380f)

    /** 内容尺寸变化（歌词行字号）：接近临界阻尼，只在末尾轻微回弹 */
    val Soft = SpringPair(0.82f, 420f)

    /** 无回弹（主题色整屏洇开）：阻尼 1.0 */
    val CriticallyDamped = SpringPair(1.0f, 400f)
}

object Md3Motion {
    // ---- Easing（数值与 Compose Material3 MotionTokens 1.4.0 一致）----
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardAccelerate = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val StandardDecelerate = CubicBezierEasing(0f, 0f, 0f, 1f)
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    // ---- Duration ----
    const val Short2 = 100
    const val Short3 = 150
    const val Short4 = 200
    const val Medium1 = 250
    const val Medium2 = 300
    const val Medium3 = 350
    const val Long1 = 450
    const val Long4 = 600

    /** 空间属性（位移/尺寸）默认使用 medium2。 */
    fun <T> spatial(
        reduceMotion: Boolean,
        durationMillis: Int = Medium2,
        easing: CubicBezierEasing = EmphasizedDecelerate,
        delayMillis: Int = 0,
    ): FiniteAnimationSpec<T> = if (reduceMotion) {
        snap()
    } else {
        tween(durationMillis, delayMillis = delayMillis, easing = easing)
    }

    /**
     * 弹簧动画（统一入口）。
     *
     * 为什么需要它：项目里有 14 处 `spring(...)`，参数组合多达 6 种，
     * 而**每一处**都要手写一遍 `if (reduceMotion) snap() else spring(...)` ——
     * 这正是「减弱动画」被漏掉的根本原因（审查发现 22 处遗漏）。
     *
     * 统一走这里后，调用点只需关心手感参数，无障碍分支由函数内部兜住。
     */
    fun <T> spring(
        reduceMotion: Boolean,
        dampingRatio: Float,
        stiffness: Float,
    ): FiniteAnimationSpec<T> = spring(reduceMotion, SpringPair(dampingRatio, stiffness))

    /** 预设版：优先用这个，让调用点表达意图而不是裸参数 */
    fun <T> spring(reduceMotion: Boolean, pair: SpringPair): FiniteAnimationSpec<T> =
        if (reduceMotion) {
            snap()
        } else {
            androidx.compose.animation.core.spring(
                dampingRatio = pair.dampingRatio,
                stiffness = pair.stiffness,
            )
        }

    /** 非空间属性（淡入淡出/颜色）默认使用 short4。 */
    fun <T> effects(
        reduceMotion: Boolean,
        durationMillis: Int = Short4,
        easing: CubicBezierEasing = Standard,
        delayMillis: Int = 0,
    ): FiniteAnimationSpec<T> = if (reduceMotion) {
        snap()
    } else {
        tween(durationMillis, delayMillis = delayMillis, easing = easing)
    }
}

/**
 * 按压缩放反馈。
 *
 * 触摸类卡片在 Material 3 里的标准做法是「按下时轻微缩小 + 松手回弹」，
 * 让"点到了"这件事**在视觉上先于导航发生**。它比涟漪更克制，
 * 在卡片这种大目标上尤其有效 —— 涟漪在大圆角卡上往往只露出边角。
 *
 * 用法：
 * ```kotlin
 * Column(Modifier.pressScale(interactionSource).clickable(interactionSource, indication = null) { ... })
 * ```
 * 注意 `indication = null`：缩放本身已经是反馈，再叠涟漪会显得吵。
 * 若希望保留涟漪，直接 `clickable {}` 即可，[pressScale] 仍独立生效。
 */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    reduceMotion: Boolean = rememberReduceMotion(),
    pressedScale: Float = 0.97f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            // 按下要"立刻跟手"，松手要有回弹余韵，因此两者用不同刚度
            spring(dampingRatio = 0.62f, stiffness = if (pressed) 1400f else 520f)
        },
        label = "press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
