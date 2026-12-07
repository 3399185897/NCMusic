package com.buddy.ncmusic.ui.screens.daily

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.buddy.ncmusic.NCMusicApp
import com.buddy.ncmusic.data.local.DailyRecommendStore
import com.buddy.ncmusic.data.local.toSong
import com.buddy.ncmusic.data.model.Song
import com.buddy.ncmusic.ui.components.CoverImage
import com.buddy.ncmusic.ui.components.EmptyState
import com.buddy.ncmusic.ui.components.LoadingView
import com.buddy.ncmusic.ui.components.rememberBottomSafeSpace
import com.buddy.ncmusic.ui.theme.AppShapes
import com.buddy.ncmusic.ui.util.Md3Motion
import com.buddy.ncmusic.ui.util.rememberReduceMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 历史每日推荐。
 *
 * 服务端不提供按日期回溯的接口，所以这一页读的是客户端每天落盘的存档
 * （见 [DailyRecommendStore]）。日期轴固定展示最近 30 个推荐批次，
 * 没有存档的日期仍可选择，并在内容区明确说明当天没有记录。
 *
 * 交互：顶部横向日期 chip 切换，列表随选中日期重算；点任一行从该首播起，
 * 整份列表成为播放队列（与每日推荐卡「播放全部」的语义一致）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyHistoryScreen(
    onBack: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
) {
    val store = remember { DailyRecommendStore(NCMusicApp.instance) }
    val reduceMotion = rememberReduceMotion()
    val userState by NCMusicApp.instance.userPreferences.userStateFlow
        .collectAsState(initial = null)
    val userId = userState?.userId
    val dates = remember { DailyRecommendStore.recentDates() }
    var savedDates by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var selectedContent by remember { mutableStateOf<SelectedDayContent?>(null) }
    var loading by remember { mutableStateOf(true) }
    val dateListState = rememberLazyListState()

    // 目录枚举与 JSON 解码都放到 IO 线程；账号切换时重新读取该账号的历史。
    LaunchedEffect(userId) {
        if (userId == null) {
            loading = true
            return@LaunchedEffect
        }
        if (userId <= 0L) {
            savedDates = emptySet()
            selected = null
            songs = emptyList()
            selectedContent = null
            loading = false
            return@LaunchedEffect
        }
        loading = true
        val list = withContext(Dispatchers.IO) {
            store.migrateLegacy(userId)
            store.listDates(userId)
        }
        savedDates = list.toSet()
        selected = DailyRecommendStore.today()
        loading = false
    }
    LaunchedEffect(userId, selected) {
        val date = selected
        val loadedUserId = userId
        if (userId == null || userId <= 0L || date == null) {
            songs = emptyList()
            selectedContent = null
            return@LaunchedEffect
        }
        selectedContent = null
        val entry = withContext(Dispatchers.IO) {
            store.load(loadedUserId, date)
        }
        // 快速连点日期时，旧请求可能在取消后仍已完成 IO。只接受当前账号、
        // 当前选中日期的结果，避免旧内容短暂覆盖新日期。
        if (userId == loadedUserId && selected == date) {
            val loadedSongs = entry?.songs?.map { it.toSong() }.orEmpty()
            songs = loadedSongs
            selectedContent = SelectedDayContent(date, entry != null)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        // ---------- 顶栏 ----------
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
            }
            Text(
                text = "历史每日推荐",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (loading) {
            LoadingView(Modifier.fillMaxSize())
            return@Column
        }

        if (userState?.isLoggedIn != true) {
            EmptyState(
                title = "登录后查看每日推荐",
                hint = "每日推荐会按账号保存，最多保留最近 30 天",
                modifier = Modifier.fillMaxSize(),
            )
            return@Column
        }

        // ---------- 日期选择 ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 4.dp, bottom = 8.dp),
        ) {
            Text(
                text = "最近 30 天",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "每天 06:00 更新",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LazyRow(
            state = dateListState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(dates, key = { _, date -> date }) { index, date ->
                val hasRecord = date in savedDates
                val isToday = index == 0
                FilterChip(
                    selected = date == selected,
                    onClick = { selected = date },
                    label = {
                        Text(
                            if (isToday) "今天 · ${DailyRecommendStore.displayDate(date)}"
                            else DailyRecommendStore.displayDate(date),
                        )
                    },
                    leadingIcon = if (hasRecord) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "有历史记录",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    shape = CircleShape,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        AnimatedContent(
            targetState = selected,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val enter = fadeIn(
                    Md3Motion.effects(reduceMotion, Md3Motion.Medium1, Md3Motion.StandardDecelerate),
                ) + androidx.compose.animation.slideInVertically(
                    Md3Motion.spatial(reduceMotion, Md3Motion.Medium1, Md3Motion.EmphasizedDecelerate),
                ) { it / 18 }
                val exit = fadeOut(
                    Md3Motion.effects(reduceMotion, Md3Motion.Short3, Md3Motion.StandardAccelerate),
                )
                enter togetherWith exit
            },
            label = "daily_date_content",
        ) {
            val content = selectedContent
            when {
                content == null || content.date != it -> LoadingView(Modifier.fillMaxSize())
                !content.hasRecord -> EmptyState(
                    title = if (content.date == DailyRecommendStore.today()) "今天的推荐还在路上" else "这天没有历史记录",
                    hint = if (content.date == DailyRecommendStore.today()) {
                        "打开推荐页刷新后，今天的歌曲会自动保存到这里"
                    } else {
                        "当天没有打开应用或刷新每日推荐，因此没有可回看的内容"
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = rememberBottomSafeSpace()),
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 16.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${songs.size} 首",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { onPlay(songs, 0) },
                                contentPadding = PaddingValues(horizontal = 16.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("播放全部")
                            }
                        }
                    }

                    itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .clip(AppShapes.of(18.dp))
                                .clickable { onPlay(songs, index) }
                                .heightIn(min = 64.dp)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CoverImage(
                                url = song.coverUrl,
                                modifier = Modifier.size(48.dp).clip(AppShapes.of(12.dp)),
                                contentDescription = song.name,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = song.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = song.artistNames,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            shape = AppShapes.of(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Text(
                                text = "推荐记录仅保存在当前设备，最多保留最近 30 天",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SelectedDayContent(
    val date: String,
    val hasRecord: Boolean,
)
