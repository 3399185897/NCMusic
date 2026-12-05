package com.buddy.ncmusic.ui.screens.library

import com.buddy.ncmusic.ui.components.rememberBottomSafeSpace
import androidx.compose.foundation.lazy.rememberLazyListState
import com.buddy.ncmusic.ui.components.ListWithScrollIndicator
import com.buddy.ncmusic.ui.theme.AppShapes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.buddy.ncmusic.data.local.UserState
import com.buddy.ncmusic.data.model.Playlist
import com.buddy.ncmusic.data.model.Song
import com.buddy.ncmusic.ui.components.CoverImage
import com.buddy.ncmusic.ui.components.LoadingView
import com.buddy.ncmusic.ui.components.SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    onPlay: (List<Song>, Int) -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLocal: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenStats: () -> Unit,
    vm: LibraryViewModel = viewModel(),
) {
    val listState = rememberLazyListState()
    val userState by vm.userState.collectAsState(initial = UserState())
    val playlists by vm.playlists.collectAsState()
    val history by vm.history.collectAsState()
    val loading by vm.loading.collectAsState()

    LaunchedEffect(Unit) { vm.refreshHistory() }

    var showAccountSheet by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }

    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            sheetState = rememberModalBottomSheetState(),
        ) {
            AccountPanel(
                userState = userState,
                onLogout = {
                    vm.logout()
                    showAccountSheet = false
                },
            )
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("新建歌单") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("歌单名称") },
                        singleLine = true,
                    )
                    createError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newName.trim()
                    if (name.isEmpty()) {
                        createError = "请输入歌单名称"
                    } else {
                        vm.createPlaylist(name) { err ->
                            if (err == null) {
                                showCreateDialog = false
                                newName = ""
                                createError = null
                            } else {
                                createError = err
                            }
                        }
                    }
                }) { Text("创建") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("取消") }
            },
        )
    }

    val likedPlaylist = playlists.firstOrNull { it.specialType == 5 }
    val createdPlaylists = playlists.filter { it.specialType != 5 && !it.subscribed }
    val subscribedPlaylists = playlists.filter { it.specialType != 5 && it.subscribed }

    ListWithScrollIndicator(listState = listState, showIndicator = false) {
        LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = rememberBottomSafeSpace()),
    ) {
        // 页头（与推荐页同一套：headlineLarge 大标题 + 圆形静默动作）
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "我的",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "设置",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 头像（顶部留白后整体下移）
        item {
            if (userState.isLoggedIn) {
                LoggedInHeader(
                    userState = userState,
                    onOpenAccount = { showAccountSheet = true },
                )
            } else {
                NotLoggedInHeader(onLogin = onOpenLogin)
            }
        }

        // 听歌统计
        item {
            // 统计卡不再用 primaryContainer：整页只有它是饱和色块，
            // 与周围的中性卡片放在一起会把"我喜欢的音乐""最近播放"压下去。
            // 改为中性容器 + 数字用 primary 强调，层级靠字号与颜色区分。
            Surface(
                onClick = onOpenStats,
                shape = AppShapes.of(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "累计听歌时长",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        // 时长变化时用交叉淡入代替硬切：
                        // 这个数字会在听歌过程中增长，"跳变"比"淡入"更刺眼
                        AnimatedContent(
                            targetState = formatListenTime(userState.totalListenSeconds),
                            transitionSpec = {
                                fadeIn(tween(260)) togetherWith fadeOut(tween(180))
                            },
                            label = "listen_time",
                        ) { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Text(
                        text = "查看近七日 ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // 块一：我喜欢的音乐（独立成块）
        likedPlaylist?.let { liked ->
            item {
                SectionTitle("我喜欢的音乐")
            }
            item {
                BlockCard {
                    PlaylistRow(playlist = liked, onClick = { onOpenPlaylist(liked.id) })
                }
            }
        }

        // 块二：最近播放（独立成块）
        if (userState.isLoggedIn && history.isNotEmpty()) {
            item {
                SectionTitle("最近播放")
            }
            item {
                BlockCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenHistory)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CoverImage(
                            url = history.firstOrNull()?.coverUrl,
                            modifier = Modifier.size(48.dp).clip(AppShapes.of(8.dp)),
                            contentDescription = "最近播放",
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("最近播放", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${history.size} 首",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            "\u203a",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // 块二：创建的歌单
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionTitle("创建的歌单", modifier = Modifier.weight(1f))
                if (userState.isLoggedIn) {
                    IconButton(onClick = {
                        newName = ""
                        createError = null
                        showCreateDialog = true
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "新建歌单")
                    }
                }
            }
        }
        if (loading) {
            item { LoadingView(Modifier.fillMaxWidth().height(120.dp)) }
        } else if (createdPlaylists.isEmpty()) {
            item {
                Text(
                    text = if (userState.isLoggedIn) "暂无歌单" else "登录后同步你的歌单",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                BlockCard {
                    createdPlaylists.forEach { playlist ->
                        PlaylistRow(playlist = playlist, onClick = { onOpenPlaylist(playlist.id) })
                    }
                }
            }
        }

        // 块三：收藏的歌单
        if (subscribedPlaylists.isNotEmpty()) {
            item {
                SectionTitle("收藏的歌单")
            }
            item {
                BlockCard {
                    subscribedPlaylists.forEach { playlist ->
                        PlaylistRow(playlist = playlist, onClick = { onOpenPlaylist(playlist.id) })
                    }
                }
            }
        }

        // 块四：本地歌单（置于底部）
        item {
            SectionTitle("本地")
        }
        item {
            BlockCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLocal)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("本地歌单", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "播放设备中的本地音乐",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        "\u203a",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
    }

}

/**
 * 账号信息面板。
 *
 * 只放"看一眼"和"退出"两类操作：更细的编辑（头像/昵称）属于官方账号体系，
 * 第三方客户端不应代劳，所以这里保持只读。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountPanel(userState: UserState, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (userState.avatarUrl.isNotBlank()) {
                CoverImage(
                    url = userState.avatarUrl,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                    contentDescription = userState.nickname,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = userState.nickname.ifBlank { "网易云用户" },
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (userState.level > 0) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "Lv.${userState.level}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = "UID ${userState.userId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        Spacer(Modifier.height(8.dp))

        // 退出登录：放在最下方、用 error 色，避免与普通操作混淆
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.of(14.dp))
                .clickable(onClick = onLogout)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = "退出登录",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun LoggedInHeader(userState: UserState, onOpenAccount: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // 点头像/昵称即可查看账号信息与退出登录 ——
            // 这两个动作原来只能从「设置 → 账号」绕进去，
            // 而"我的"页本来就是账号的门面，入口应该在这里。
            .clickable(onClick = onOpenAccount)
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (userState.avatarUrl.isNotBlank()) {
            CoverImage(
                url = userState.avatarUrl,
                modifier = Modifier.size(56.dp).clip(CircleShape),
                contentDescription = userState.nickname,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                modifier = Modifier.size(56.dp).clip(CircleShape),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = userState.nickname,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NotLoggedInHeader(onLogin: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = "未登录",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
        )
        Button(onClick = onLogin) { Text("登录") }
    }
}

@Composable
private fun PlaylistRow(playlist: Playlist, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverImage(
            url = playlist.coverImgUrl,
            modifier = Modifier.size(48.dp).clip(AppShapes.of(8.dp)),
            contentDescription = playlist.name,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "${playlist.trackCount} 首",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatListenTime(sec: Long): String {
    val hours = sec / 3600
    val minutes = (sec % 3600) / 60
    return if (hours > 0) "$hours 小时 $minutes 分钟" else "$minutes 分钟"
}

@Composable
private fun ListenStatsDialog(state: UserState, onDismiss: () -> Unit) {
    val days = remember(state.listenByDay) { buildLast7Days(state.listenByDay) }
    val maxSec = remember(days) { days.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("近七日听歌时长") },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    days.forEach { (label, sec) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text(formatShortDuration(sec), style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(((sec.toFloat() / maxSec) * 110f).dp.coerceAtLeast(4.dp))
                                    .clip(AppShapes.of(6.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "累计：${formatListenTime(state.totalListenSeconds)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}

private fun buildLast7Days(map: Map<String, Long>): List<Pair<String, Long>> {
    val keyFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val labelFmt = java.text.SimpleDateFormat("M/d", java.util.Locale.US)
    return (6 downTo 0).map { offset ->
        val c = java.util.Calendar.getInstance()
        c.add(java.util.Calendar.DAY_OF_YEAR, -offset)
        labelFmt.format(c.time) to (map[keyFmt.format(c.time)] ?: 0L)
    }
}

private fun formatShortDuration(sec: Long): String = when {
    sec >= 3600 -> "%.1fh".format(sec / 3600.0)
    sec >= 60 -> "${sec / 60}m"
    sec > 0 -> "${sec}s"
    else -> "—"
}


/** 我的页面中的分组卡片块 */
@Composable
private fun BlockCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(AppShapes.of(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 6.dp),
    ) {
        content()
    }
}
