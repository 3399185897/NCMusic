package com.buddy.ncmusic.ui.screens.playlist

import androidx.compose.foundation.layout.PaddingValues
import com.buddy.ncmusic.ui.components.rememberBottomSafeSpace
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.foundation.lazy.rememberLazyListState
import com.buddy.ncmusic.ui.components.ListWithScrollIndicator
import com.buddy.ncmusic.ui.theme.AppShapes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.buddy.ncmusic.NCMusicApp
import com.buddy.ncmusic.util.ApiResult
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.buddy.ncmusic.data.model.Song
import com.buddy.ncmusic.ui.components.CoverImage
import com.buddy.ncmusic.ui.components.ErrorView
import com.buddy.ncmusic.ui.components.LoadingView
import com.buddy.ncmusic.ui.components.SongListItem

@Composable
fun PlaylistScreen(
    playlistId: Long,
    onPlay: (List<Song>, Int) -> Unit,
    onBack: () -> Unit,
    onOpenArtist: (Long) -> Unit = {},
    vm: PlaylistViewModel = viewModel(),
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    /*
     * 判断"正在播放的是不是本歌单"：
     * 只要当前播放歌曲存在于本歌单中即认为是。
     * （无需比较完整队列，语义上更宽松也更实用）
     */
    val playState by com.buddy.ncmusic.playback.PlaybackManager.state.collectAsState()
    val currentSongId = playState.song?.id
    val playlist by vm.playlist.collectAsState()
    val songs by vm.songs.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    // 用于判断歌单是否自建（只有自建歌单可增删歌曲）
    val myUid by NCMusicApp.instance.userPreferences.userStateFlow
        .map { it.userId }
        .collectAsState(initial = 0L)

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
            }
            Text(
                text = playlist?.name ?: "歌单",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            val scope = rememberCoroutineScope()
            var subscribed by remember(playlist?.id) { mutableStateOf(playlist?.subscribed == true) }
            // 「我喜欢的音乐」本身即收藏集合，不存在"取消收藏"语义 —— 不显示该按钮
            val isLikedPlaylist = playlist?.specialType == 5
            if (!isLikedPlaylist) {
                IconButton(onClick = {
                    val p = playlist ?: return@IconButton
                    val next = !subscribed
                    subscribed = next
                    scope.launch {
                        when (NCMusicApp.instance.musicRepository.subscribePlaylist(p.id, next)) {
                            is ApiResult.Error -> subscribed = !next
                            else -> Unit
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (subscribed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (subscribed) "取消收藏" else "收藏歌单",
                        tint = if (subscribed) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        when {
            loading -> LoadingView()
            error != null -> ErrorView(message = error.orEmpty(), onRetry = vm::load)
            else -> {
                var searchOpen by remember { mutableStateOf(false) }
                var searchQuery by remember { mutableStateOf("") }
                val filtered = remember(songs, searchQuery) {
                    if (searchQuery.isBlank()) {
                        songs
                    } else {
                        songs.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                                it.artistNames.contains(searchQuery, ignoreCase = true)
                        }
                    }
                }
                ListWithScrollIndicator(listState = listState) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = rememberBottomSafeSpace()),
                    ) {
                    item {
                        PlaylistHeader(
                            playlist = playlist,
                            onLocateCurrent = if (
                                currentSongId != null &&
                                songs.any { it.id == currentSongId }
                            ) {
                                {
                                    val idx = songs.indexOfFirst { it.id == currentSongId }
                                    if (idx >= 0) {
                                        scope.launch {
                                            // +1：列表第 0 项是头部
                                            listState.animateScrollToItem(idx + 1)
                                        }
                                    }
                                }
                            } else {
                                null
                            },
                            songCount = songs.size,
                            onPlayAll = { onPlay(songs, 0) },
                            searchOpen = searchOpen,
                            onToggleSearch = {
                                searchOpen = !searchOpen
                                if (!searchOpen) searchQuery = ""
                            },
                        )
                    }
                    if (searchOpen) {
                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                placeholder = { Text("搜索本歌单（歌名 / 歌手）") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                shape = AppShapes.of(24.dp),
                            )
                        }
                    }
                    if (searchOpen && filtered.isEmpty()) {
                        item {
                            Text(
                                text = "未找到匹配的歌曲",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    itemsIndexed(filtered, key = { _, song -> song.id }) { index, song ->
                        SongListItem(
                            song = song,
                            // 直接用循环下标：`indexOf` 在列表里是 O(n)，
                            // 100 首的歌单每行都算一次，滚动时会累积成明显的卡顿
                            onClick = { onPlay(filtered, index) },
                            onArtistClick = onOpenArtist,
                            showDivider = index > 0,
                            // 从歌单移除：只有自建歌单可写，收藏来的歌单不显示
                            // 判定"可写"用 subscribed 而不是 creator.userId：
                            // `/playlist/detail` 的返回里 creator 常常为空或只带 nickname，
                            // 用 uid 比对会一律判为"别人的歌单"，导致入口消失。
                            // subscribed=false 就是自己创建的（官方语义）。
                            // 「我喜欢的音乐」不允许移除单曲。
                            onRemoveFromPlaylist = playlist
                                ?.takeIf { !it.subscribed && it.specialType != 5 }
                                ?.let { own ->
                                    {
                                        scope.launch {
                                            NCMusicApp.instance.musicRepository
                                                .manipulatePlaylistTracks(
                                                    playlistId = own.id,
                                                    songId = song.id,
                                                    add = false,
                                                )
                                            vm.load()
                                        }
                                    }
                                },
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeader(
    playlist: com.buddy.ncmusic.data.model.Playlist?,
    songCount: Int,
    onPlayAll: () -> Unit,
    searchOpen: Boolean = false,
    onToggleSearch: () -> Unit = {},
    /** 非空时显示「定位到正在播放」按钮 */
    onLocateCurrent: (() -> Unit)? = null,
) {
    // 整体改为 Column：上半为「封面 + 信息」，下半为按钮行（独占整行，宽度充足）
    Column(Modifier.padding(16.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CoverImage(
            url = playlist?.coverImgUrl,
            modifier = Modifier.size(126.dp).clip(AppShapes.of(14.dp)),
            contentDescription = playlist?.name,
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = playlist?.name.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            playlist?.creator?.nickname?.let { creator ->
                Text(
                    text = creator,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "$songCount 首",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onPlayAll, enabled = songCount > 0) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("播放全部")
                }

            // 与「播放全部」保持间距，两个控件不再贴在一起
            Spacer(Modifier.width(16.dp))

            // 搜索本页：与「播放全部」一同左对齐，配色一致
            FilledIconButton(
                onClick = onToggleSearch,
                modifier = Modifier.size(40.dp),
                // 次要操作改 tonal：三个按钮此前都是 primary 实心蓝，
                // 并排时看不出「播放全部」才是主操作。
                // 色阶分级后层级自明：filled > tonal。
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "关闭搜索" else "搜索本页",
                    modifier = Modifier.size(20.dp),
                )
            }

            // 撑开剩余空间，使定位按钮靠右
            Spacer(Modifier.weight(1f))

            // 定位到正在播放：右对齐；仅当本歌单包含当前播放歌曲时渲染
            if (onLocateCurrent != null) {
                FilledIconButton(
                    onClick = onLocateCurrent,
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                ) {
                    Icon(
                        // 向下箭头，避免与「播放全部」的三角图标重复
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "定位到正在播放",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
