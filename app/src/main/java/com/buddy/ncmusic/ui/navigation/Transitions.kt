package com.buddy.ncmusic.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import com.buddy.ncmusic.ui.util.Md3Motion

/**
 * Material 3 页面转场。
 *
 * 采用 MD3 shared-axis X：
 * - 新页自右侧轻推入、旧页向左侧退让，形成方向一致的层级关系；
 * - 位移取 1/12 屏，淡入承担主要转场，长列表不需要整屏高速平移；
 * - 系统开启「移除动态效果」时统一退化为瞬时切换。
 */

fun enterTransition(reduceMotion: Boolean = false): EnterTransition =
    slideInHorizontally(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.EmphasizedDecelerate,
        ),
        initialOffsetX = { it / 12 },
    ) + fadeIn(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.StandardDecelerate,
        ),
    )

fun exitTransition(reduceMotion: Boolean = false): ExitTransition =
    slideOutHorizontally(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Short4,
            Md3Motion.EmphasizedAccelerate,
        ),
        targetOffsetX = { -it / 24 },
    ) + fadeOut(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Short3,
            Md3Motion.StandardAccelerate,
        ),
    )

fun popEnterTransition(reduceMotion: Boolean = false): EnterTransition =
    slideInHorizontally(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.EmphasizedDecelerate,
        ),
        initialOffsetX = { -it / 12 },
    ) + fadeIn(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.StandardDecelerate,
        ),
    )

fun popExitTransition(reduceMotion: Boolean = false): ExitTransition =
    slideOutHorizontally(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Short4,
            Md3Motion.EmphasizedAccelerate,
        ),
        targetOffsetX = { it / 24 },
    ) + fadeOut(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Short3,
            Md3Motion.StandardAccelerate,
        ),
    )

// ---------------- 播放页：自底部升起 ----------------

fun playerEnterTransition(reduceMotion: Boolean = false): EnterTransition =
    slideInVertically(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Medium3,
            Md3Motion.EmphasizedDecelerate,
        ),
        initialOffsetY = { it / 6 },
    ) + fadeIn(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.StandardDecelerate,
        ),
    )

fun playerExitTransition(reduceMotion: Boolean = false): ExitTransition =
    fadeOut(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Short4,
            Md3Motion.StandardAccelerate,
        ),
    ) + slideOutVertically(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Short4,
            Md3Motion.EmphasizedAccelerate,
        ),
        targetOffsetY = { it / 8 },
    )

fun playerPopExitTransition(reduceMotion: Boolean = false): ExitTransition =
    slideOutVertically(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Medium2,
            Md3Motion.EmphasizedAccelerate,
        ),
        targetOffsetY = { it / 8 },
    ) + fadeOut(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.StandardAccelerate,
        ),
    )

fun playerPopEnterTransition(reduceMotion: Boolean = false): EnterTransition =
    slideInVertically(
        animationSpec = Md3Motion.spatial(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.EmphasizedDecelerate,
        ),
        initialOffsetY = { it / 10 },
    ) + fadeIn(
        animationSpec = Md3Motion.effects(
            reduceMotion,
            Md3Motion.Medium1,
            Md3Motion.StandardDecelerate,
        ),
    )
