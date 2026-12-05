package com.buddy.ncmusic.ui.screens.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 设置分类。
 *
 * 把原先「一页 11 个分组的长列表」按用途归类：
 * - 总览页只呈现分类项（`/settings`）
 * - 点击进入各分类子页（`/settings_group/{id}`），子页只渲染该分类的分组
 *
 * 图标取自 `material-icons-extended`（已在 app/build.gradle.kts 中引入）。
 * R8 会裁掉未引用的图标，实际体积增量远小于库本身。
 */
enum class SettingsGroup(
    val id: String,
    val label: String,
    val icon: ImageVector,
) {
    ALL("all", "全部", Icons.Rounded.Settings),
    APPEARANCE("appearance", "外观", Icons.Rounded.Palette),
    PLAYBACK("playback", "播放", Icons.Rounded.PlayCircle),
    LYRIC("lyric", "歌词", Icons.Rounded.Subtitles),
    AUDIO("audio", "音质", Icons.Rounded.GraphicEq),
    STORAGE("storage", "存储", Icons.Rounded.Storage),
    ACCOUNT("account", "账号", Icons.Rounded.Person),
    ABOUT("about", "关于", Icons.Rounded.Info),
    ;

    companion object {
        /** 默认选中的分类 */
        val DEFAULT = ALL

        /** 由路由参数还原分类（未知 id 返回 null） */
        fun fromId(id: String): SettingsGroup? = entries.find { it.id == id }
    }
}
