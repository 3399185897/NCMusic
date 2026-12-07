package com.buddy.ncmusic.ui.components

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItem
import com.buddy.ncmusic.ui.theme.asShape
import com.buddy.ncmusic.ui.theme.ExpressiveShapes
import com.buddy.ncmusic.ui.theme.AppShapes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import com.buddy.ncmusic.util.AudioQuality
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.aspectRatio
import com.buddy.ncmusic.ui.theme.contrastOn
import com.buddy.ncmusic.ui.theme.ColorStandard
import com.buddy.ncmusic.ui.theme.PaletteStyle
import com.buddy.ncmusic.ui.theme.rememberAlbumColorScheme
import com.buddy.ncmusic.ui.util.IslandGapPreview
import androidx.compose.foundation.isSystemInDarkTheme
import com.buddy.ncmusic.ui.util.Md3Motion
import com.buddy.ncmusic.ui.util.rememberReduceMotion
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.buddy.ncmusic.NCMusicApp
import com.buddy.ncmusic.data.local.UserState
import com.buddy.ncmusic.data.model.Playlist
import com.buddy.ncmusic.data.model.Song
import com.buddy.ncmusic.playback.PlaybackManager
import com.buddy.ncmusic.util.ApiResult
import kotlinx.coroutines.launch

/** 通用封面图 */
@Composable
fun CoverImage(url: String?, modifier: Modifier = Modifier, contentDescription: String? = null) {
    AsyncImage(
        model = url?.fixNeteaseImage(),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Crop,
    )
}

/**
 * 内容底部安全区高度。
 *
 * ## 两种底栏模式的区别
 *
 * - **圆角 / 直角平铺**：`NavHost` 已用 `innerPadding.bottom` 为导航栏预留高度，
 *   这里只补悬浮岛（有歌时 84dp），否则留一点收尾间距。
 * - **药丸悬浮**：`NavHost` 的底部内边距为 0（内容必须延伸到药丸之下，
 *   否则会在底栏上方被硬切一刀，看起来像"贴底的条"而不是悬浮）。
 *   因此这里要**自己补**：系统导航栏 inset + 药丸 64dp + 上下留白 24dp，
 *   有歌时再加悬浮岛 84dp。
 *
 * 用法：`contentPadding = PaddingValues(bottom = rememberBottomSafeSpace())`
 */
@Composable
fun rememberBottomSafeSpace(): androidx.compose.ui.unit.Dp {
    // ⚠️ 只订阅 `hasSongFlow` 而非完整 state。
    //
    // 该函数在各列表页被用作 contentPadding，若订阅完整 PlaybackState，
    // **播放进度每动一次都会让整个列表页重组** ——
    // 而它实际只关心「有没有当前歌曲」这一个布尔量。
    val hasSong by com.buddy.ncmusic.playback.PlaybackManager.hasSongFlow.collectAsState()

    val prefs = com.buddy.ncmusic.NCMusicApp.instance.userPreferences
    val state by prefs.userStateFlow.collectAsState(initial = null)
    val floating = state?.bottomBarStyle == "floating"
    val miniPlayerGap = (IslandGapPreview.live ?: state?.miniPlayerGap ?: 0)
        .coerceIn(0, 40).dp

    if (!floating) {
        return if (hasSong) 84.dp + miniPlayerGap else 8.dp
    }

    // 药丸：64dp 高 + 上下各 12dp 外边距；再加系统导航栏高度
    val navInset = androidx.compose.foundation.layout.WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    // 只留「药丸自身高度 + 一点收尾间距」。
    //
    // 之前是 64 + 24 + navInset + 84(悬浮岛) + 8 ≈ 180dp：
    // 列表被推得高高的，末端一大片只有页面底色，药丸圆角外侧全是空的，
    // 看起来像"底栏周围糊了一圈白色遮罩，把内容挡住了"。
    //
    // 现在只保证**最后一项能滚到药丸上方**，滚动过程中内容会从药丸下面穿过 ——
    // 这才是悬浮底栏该有的观感。悬浮岛是浮层，允许压住末尾一点。
    // = 药丸自身高度 + 悬浮岛高度 + 系统导航栏。
    //
    // 这两项留白都由浮层本身占据（药丸 64dp、悬浮岛 72dp + 12dp 间距），
    // 所以**不会**重现"底栏圆角外侧大片空白"的问题 —— 那次的空白来自
    // 多出来的 24dp 外边距与 8dp 收尾间距，它们不被任何东西占据。
    //
    // 但悬浮岛那 84dp 不能省：省掉之后列表最后一项会被 MiniPlayer 压住，
    // 用户怎么滑都看不到完整内容（"无法滑到最底部"）。
    //
    // 数值推导：
    //  · 留白 < 药丸高度（比如 0）：列表末项会被药丸压住一截，滚到底也看不全；
    //  · 留白 = 药丸高度：末项正好停在药丸顶边，下方那 64dp 由药丸本身填满，
    //    视觉上既没有空白，末项也完整可见；
    //  · 留白 > 药丸高度（此前是 180dp：药丸 64 + 上下留白 24 + 悬浮岛 84 + 8）：
    //    多出来的部分直接是一块纯背景色，就是用户说的
    //    "圆角外侧糊了一圈白色遮罩，把内容挡住了"。
    //
    // 悬浮岛是浮层，不该参与留白计算 —— 它本来就该压住内容。
    return 64.dp + navInset + (if (hasSong) 84.dp + miniPlayerGap else 0.dp)
}

/** 带轻量按压缩放动效的 IconButton（Material 3 交互节奏，不使用弹跳过冲）。 */
@Composable
fun BouncyIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
        animationSpec = tween(Md3Motion.Short2, easing = Md3Motion.Standard),
        label = "bouncy",
    )
    IconButton(
        onClick = onClick,
        modifier = modifier.scale(scale),
        interactionSource = interaction,
    ) {
        content()
    }
}

/** 网易云图片需带 param 尺寸参数，否则可能加载失败/过大 */
private fun String.fixNeteaseImage(): String =
    if (contains("music.126.net") && !contains("param=")) "$this?param=300y300" else this

/** 歌曲列表项（独立卡片区块，带间隔；长按查看详情） */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongListItem(
    song: Song,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onArtistClick: ((Long) -> Unit)? = null,
    /**
     * 是否画顶部分隔线。
     *
     * 列表从「每行一张独立圆角卡」改为「一整片 + 行间细线」后，
     * 首行不需要那条线（否则卡片顶边会多出一条悬空横线），
     * 因此调用方在 `itemsIndexed` 里传 `index > 0`。
     */
    showDivider: Boolean = true,
    /**
     * 从当前歌单移除这首歌。
     *
     * 只有「歌单详情」会传：其它列表（搜索、历史、每日推荐）没有所属歌单，
     * 传 null 时详情弹窗不显示该入口。
     */
    onRemoveFromPlaylist: (() -> Unit)? = null,
    /**
     * 排名序号（从 0 起）。传 null 则不显示序号。
     *
     * 「热门作品」「飙升榜」这类**本身带排序语义**的列表需要它；
     * 搜索结果、历史记录这类无序列表不传。
     */
    rank: Int? = null,
) {
    var showDetail by remember { mutableStateOf(false) }
    if (showDetail) {
        SongDetailDialog(
            song = song,
            onDismiss = { showDetail = false },
            onRemoveFromPlaylist = onRemoveFromPlaylist,
        )
    }

    // ⚠️ 拆成两条细粒度流，而不是订阅完整 state。
    //
    // SongItem 会在**长列表里被实例化几十上百次**，
    // 若每个实例都订阅含 `position` 的完整状态，
    // 播放中就等于每秒把整个列表重组数遍 —— 这是列表页最贵的一处开销。
    //
    // 它实际只依赖两个低频值：当前歌曲 id 与是否正在播放。
    val currentSongId by PlaybackManager.currentSongIdFlow.collectAsState()
    val playing by PlaybackManager.isPlayingFlow.collectAsState()
    // 仅在「当前歌曲且正在播放」时显示跳动动效
    // 拆成两层，语义不同：
    //  · isCurrentSong —— 这首是当前曲目（暂停时也成立）
    //  · isPlayingNow  —— 正在播它
    //
    // 此前只有 `currentSongId == song.id && playing` 一个条件，
    // 后果是「暂停后当前歌曲在长列表里彻底失去标识」，
    // 用户切走再回来找不到自己听到哪了。
    val isCurrentSong = currentSongId == song.id
    val isPlayingNow = isCurrentSong && playing

    // 当前曲目的行底色与文字色在绘制阶段取，避免每帧重组
    val currentRowBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
    val nameColor = if (isCurrentSong) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    // drawBehind 是绘制阶段读取，颜色必须先在这里取好
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)

    // 视觉语言与首页「每日推荐」卡一致：**整片列表 + 行间细线**，
    // 而不是每行各自一张圆角卡（后者在 100 首的歌单里会显得零散）。
    // 底色交给调用方所在的容器，这里只画线。
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .drawBehind {
                if (showDivider) {
                    val stroke = 1.dp.toPx()
                    drawLine(
                        color = dividerColor,
                        start = Offset(62.dp.toPx(), 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = stroke,
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.of(16.dp))
                // 当前曲目整行染色：在 300 首的列表里一眼定位"我听到哪了"，
                // 而不是靠左侧那个 3 条竖线的指示器去逐行找
                .background(if (isCurrentSong) currentRowBg else Color.Transparent)
                .combinedClickable(onClick = onClick, onLongClick = { showDetail = true })
                .heightIn(min = 64.dp)
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (rank != null) {
                RankBadge(index = rank)
                Spacer(Modifier.width(4.dp))
            }
            CoverImage(
                url = song.coverUrl,
                modifier = Modifier.size(50.dp).clip(MaterialTheme.shapes.medium),
                contentDescription = song.name,
            )
            Spacer(Modifier.width(12.dp))
            if (isPlayingNow) {
                PlayingIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = song.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = nameColor,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song.artistNames,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (onArtistClick != null) {
                        Modifier.clickable { song.artists.firstOrNull()?.id?.let(onArtistClick) }
                    } else {
                        Modifier
                    },
                )
            }
            // 触控目标必须至少 48×48dp；原先的 21×37dp 视觉条既难点击，
            // 也不符合 Material 3 / Android 无障碍要求。
            IconButton(
                onClick = { showDetail = true },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "歌曲信息",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 歌曲详情对话框（长按列表项或点击右侧三点触发） */
@Composable
fun SongDetailDialog(
    song: Song,
    onDismiss: () -> Unit,
    /** 非空时显示「从歌单移除」，仅歌单详情页传入 */
    onRemoveFromPlaylist: (() -> Unit)? = null,
) {
    val shareIntentContext = LocalContext.current
    var showQualityPicker by remember { mutableStateOf(false) }

    if (showQualityPicker) {
        AlertDialog(
            onDismissRequest = { showQualityPicker = false },
            title = { Text("选择下载音质") },
            text = {
                Column {
                    // 与播放器音质面板同一口径：全量列出官方档位、按高低排序。
                    // 是否真能拿到由服务端按账号权限裁决，失败会提示。
                    AudioQuality.visibleDescending.forEach { q ->
                        val sizeText = estimateSizeMb(song.duration, q.kbps)
                            .let { if (it > 0) "约 %.1f MB".format(it) else "大小未知" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    showQualityPicker = false
                                    // 交给全局控制器：进度在对话框与播放器面板间共享
                                    DownloadController.download(song, q.level)
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = q.label,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = sizeText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "下载音质由当前账号的会员权益决定；应用不会绕过平台版权限制。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityPicker = false }) { Text("取消") }
            },
        )
    }

    // 音质选择是歌曲详情之上的模态任务。同一时刻只保留最上层弹窗，
    // 避免两层遮罩、返回键和焦点顺序互相干扰。
    if (!showQualityPicker) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("歌曲详情") },
            text = {
                Column {
                // ---------- 头部：封面 + 歌名/歌手 ----------
                //
                // 原来歌名与歌手是表格里的两行（"歌名 | Stay Alive"），
                // 标题已经叫「歌曲详情」，下面又来一行"歌名"是重复信息；
                // 换成图形头部后，信息卡里只留真正需要逐项查阅的字段。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoverImage(
                        url = song.coverUrl,
                        modifier = Modifier.size(56.dp).clip(AppShapes.of(14.dp)),
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = song.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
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

                Spacer(Modifier.height(16.dp))

                // ---------- 信息卡：MD3 ListItem ----------
                //
                // 原来是「标签(固定宽) + 值」的两列纯文本，五行连成一张表，
                // 没有任何图形层次。ListItem 是 MD3 官方的列表项控件：
                // 自带 leadingContent 图标位、headline/supporting 两级文字
                // 与标准的 56dp 行高，规格化后不需要自己量间距。
                Surface(
                    shape = AppShapes.of(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column {
                        ListItem(
                            headlineContent = { Text("专辑") },
                            supportingContent = { Text(song.album?.name ?: "未知") },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Rounded.Album,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            ),
                        )
                        ListItem(
                            headlineContent = { Text("时长") },
                            supportingContent = { Text(formatDuration(song.duration)) },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            ),
                        )
                        ListItem(
                            headlineContent = { Text("歌曲 ID") },
                            supportingContent = {
                                Text(
                                    text = song.id.toString(),
                                    fontFamily = FontFamily.Monospace,
                                )
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            ),
                        )
                    }
                }

                if (onRemoveFromPlaylist != null) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = {
                            onRemoveFromPlaylist()
                            onDismiss()
                        },
                        modifier = Modifier.padding(start = 12.dp),
                    ) {
                        Text(
                            text = "从歌单移除",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                // 下载进度：进行中显示进度条，结束后显示结果
                val dl by DownloadController.state.collectAsState()
                if (dl.songId == song.id && (dl.running || dl.finished)) {
                    Spacer(Modifier.height(10.dp))
                    if (dl.running) {
                        Text(
                            text = "下载中…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(6.dp))
                        if (dl.ratio >= 0f) {
                            LinearProgressIndicator(
                                progress = { dl.ratio },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${(dl.ratio * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            // 服务端未返回总长：用不确定进度，不显示假百分比
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }
                    } else {
                        Text(
                            text = dl.message.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (dl.success) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error,
                        )
                    }
                }
                }
            },
            confirmButton = {
            // 主动作（下载）用 FilledTonalButton，次要动作（分享）用 TextButton。
            //
            // 原来是三个并排的文字按钮，视觉权重完全相同 ——
            // 用户每次都要读完三个字才知道该点哪个。
            // MD3 的按钮层级：Filled > FilledTonal > Outlined > Text，
            // 这里两个动作 + 一个退出，层级刚好拉开。
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${song.name} - ${song.artistNames}\nhttps://music.163.com/song?id=${song.id}",
                        )
                    }
                    runCatching {
                        shareIntentContext.startActivity(
                            Intent.createChooser(share, "分享歌曲")
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }) { Text("分享") }

                // 有下载任务在跑时禁用入口，避免重复发起
                val dlBusy by DownloadController.state.collectAsState()
                FilledTonalButton(
                    enabled = !dlBusy.running,
                    onClick = { showQualityPicker = true },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("下载")
                }
            }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("关闭") }
            },
        )
    }
}

/** 可选下载音质：code / 名称 / 近似码率(kbps) */
/** 按码率与歌曲时长估算文件大小 */
private fun estimateSizeMb(durationMs: Long, kbps: Int): Double {
    if (durationMs <= 0) return 0.0
    return durationMs / 1000.0 * kbps / 8.0 / 1024.0
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            modifier = Modifier.width(64.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

/** 歌单卡片 */
@Composable
fun PlaylistCard(playlist: Playlist, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // 封面与文字合成一个独立卡片块（有底色与圆角，而非漂浮在页面背景上）
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.width(142.dp),
    ) {
        Column(Modifier.padding(8.dp)) {
            CoverImage(
                url = playlist.coverImgUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.medium),
                contentDescription = playlist.name,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = playlist.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** 小节标题 */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        // 左 20dp 与推荐页 / 我的页的页头基准线对齐（原来是 16dp，
        // 三页的标题左沿各差 4dp，横向滑动时能看到明显跳动）
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 12.dp),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        // 全站统一：标题回归 onSurface，强调色只留给"可交互的主动作"。
        // 之前每个小节标题都是 primary 粗体，一页里会重复出现 3~5 次同色大字，
        // 反而把真正需要强调的按钮压下去了。
        color = MaterialTheme.colorScheme.onSurface,
    )
}

/** 正在播放动效：三条跳动的竖线 */
@Composable
fun PlayingIndicator(color: Color, modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val barHeights: List<Float> = if (reduceMotion) {
        listOf(0.48f, 0.72f, 0.58f)
    } else {
        val transition = rememberInfiniteTransition(label = "playing")
        List(3) { i ->
            transition.animateFloat(
                initialValue = 0.28f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 520 + i * 140,
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bar$i",
            ).value
        }
    }
    Row(
        modifier = modifier.height(16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        barHeights.forEach { height ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(height)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(color),
            )
        }
    }
}

/** 加载中 */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // M3 Expressive Loading indicator：
        // 官方 7 种 MaterialShapes 在弹簧驱动下依次变形，
        // 同时整体以 4666ms 匀速旋转 —— 两条通道刻意不同步。
        // 几何取自 AOSP，运动参数取自官方常量（详见该组件 KDoc）。
        ExpressiveLoadingIndicator(modifier = Modifier.size(48.dp))
    }
}

/** 错误提示 + 重试 */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        // MD3 推荐：恢复类动作用 Filled tonal（中等强调），
        // 比 Outlined 更有"可点击"的实感，又不至于像 Filled 那样抢焦点
        FilledTonalButton(onClick = onRetry) { Text("重试") }
    }
}

/**
 * 底部悬浮岛播放条（胶囊造型）。
 *
 * 参考主流音乐 App 的迷你播放器：
 * - **胶囊外形**：大圆角 + 投影，四周留边悬浮于列表之上
 * - **专辑取色**：背景取自当前封面主色的淡化版本
 * - **圆形封面**（非圆角方形）
 * - **三个圆角控件**：上一首 / 下一首为 tonal icon button，
 *   播放暂停为实心专辑色按钮，并按背景亮度自动选择高对比前景
 * - 左右滑动切歌
 *
 * @param visible 是否可见。
 *   为 false 时**仅做淡出 + 下移动画，组件本身保留在组合树中**。
 *   这样做是为了避免「移除再重建」带来的开销：
 *   本组件内含 [rememberCoverColor]（Palette 解码位图取色）与 Coil 图片加载，
 *   若随路由切换反复销毁重建，回到 Tab 时会重新取色，
 *   异步结果返回的瞬间颜色发生跳变 —— 即用户感知的「卡一帧」。
 *   常驻组合后这些内部状态只初始化一次，显隐只是 alpha / 位移的动画，无重建成本。
 */
@Composable
fun MiniPlayer(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    // 歌曲对象用细粒度流：它只在切歌时变化，与播放进度无关
    val song = PlaybackManager.currentSongFlow.collectAsState().value ?: return
    // 播放 / 加载这类低频开关同样用细粒度流，
    // 避免因订阅完整 state 而跟着 position 一起重组
    val playing by PlaybackManager.isPlayingFlow.collectAsState()
    val loading by PlaybackManager.isLoadingFlow.collectAsState()
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    val prefs = NCMusicApp.instance.userPreferences
    val playerColorOn by prefs.userStateFlow.collectAsState(initial = UserState())
    // 与播放页共用同一套色板算法：封面主色当种子走一遍 md3Scheme，
    // 悬浮岛才不会出现"和播放器不是同一个绿"的偏差。
    val darkTheme = when (playerColorOn.themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val miniStyle = remember(playerColorOn.paletteStyle) { PaletteStyle.of(playerColorOn.paletteStyle) }
    val miniSpec = remember(playerColorOn.colorSpec, miniStyle) {
        ColorStandard.of(playerColorOn.colorSpec).effectiveFor(miniStyle)
    }
    val albumScheme = if (playerColorOn.playerColorEnabled) {
        rememberAlbumColorScheme(song.coverUrl, darkTheme, miniStyle, miniSpec, playerColorOn.amoled)
    } else {
        null
    }
    val accent = albumScheme?.primary ?: MaterialTheme.colorScheme.primary
    // 专辑色淡染表面：用 secondaryContainer 半透明叠底，
    // 比"主色刷 18% alpha"更接近 MD3 的容器语言，也不会盖过封面本身。
    val containerColor = (albumScheme?.secondaryContainer ?: MaterialTheme.colorScheme.secondaryContainer)
        .copy(alpha = 0.55f)
        .compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh)
    val onContainer = MaterialTheme.colorScheme.onSurface

    // 播放进度：供环绕封面的圆环使用。
    //
    // ⚠️ 这里**不在组合作用域解包** position ——
    // 那是每秒数次的组合期重组。改为在绘制 lambda 内读取
    // `PlaybackManager.state.value`，重组被替换为**仅重绘**，
    // 成本低一个数量级（与下面显隐动画的处理思路一致）。
    val progressProvider: () -> Float = {
        val snap = PlaybackManager.state.value
        if (snap.duration > 0) {
            (snap.position.toFloat() / snap.duration).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    // 显隐动画：不可见时淡出并微微下移（呼应它悬浮在底部的位置）
    //
    // ⚠️ 这里刻意**不用 `by` 委托**读取动画值。
    // `val v by animateFloatAsState(...)` 会在**组合作用域**解包 State，
    // 导致动画每推进一帧就触发一次**重组**（recompose）——
    // 悬浮岛内含封面、环形进度、多个控件，每帧重组会明显掉帧。
    // 保留 State 对象并在 `graphicsLayer { }` 的 lambda 内读取（见下方），
    // 动画就只驱动**绘制阶段**，每帧只重绘、不重组 —— 这是 Compose 动画的关键性能惯例。
    // 减弱动画模式下直接切换：这条显隐动画在切 Tab 时会跑，
    // 对开启"移除动画"的用户来说是多余的位移与淡入。
    val reduceMotion = rememberReduceMotion()
    val visibilityState = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reduceMotion) {
            androidx.compose.animation.core.snap()
        } else {
            tween(
                durationMillis = if (visible) Md3Motion.Medium1 else Md3Motion.Short4,
                easing = if (visible) Md3Motion.EmphasizedDecelerate else Md3Motion.EmphasizedAccelerate,
            )
        },
        label = "miniPlayerVisibility",
    )
    val hideOffsetPx = with(LocalDensity.current) { 28.dp.toPx() }
    val swipeThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }

    Surface(
        // 与下方药丸底栏同为 CircleShape：两者垂直相邻，曲率不一致时
        // 视觉上会形成"上面一个圆角矩形、下面一个胶囊"的割裂
        shape = CircleShape,
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            .graphicsLayer {
                // 在绘制阶段读取动画值：每帧只重绘，不触发重组
                val v = visibilityState.value
                translationX = dragOffset
                alpha = v
                translationY = (1f - v) * hideOffsetPx
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(visible) {
                        // 不可见时不接收任何手势 —— 否则这个透明的悬浮岛会拦截下层点击
                        if (!visible) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    dragAccum < -swipeThresholdPx -> PlaybackManager.next()
                                    dragAccum > swipeThresholdPx -> PlaybackManager.previous()
                                }
                                dragAccum = 0f
                                dragOffset = 0f
                            },
                            onDragCancel = {
                                dragAccum = 0f
                                dragOffset = 0f
                            },
                            onHorizontalDrag = { _, amount ->
                                dragAccum += amount
                                dragOffset = (dragOffset + amount * 0.5f)
                                    .coerceIn(-280f, 280f)
                            },
                        )
                    }
                    .clickable(enabled = visible, onClick = onOpen)
                    .padding(start = 8.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 圆形封面 + 外圈环形播放进度
                Box(
                    modifier = Modifier.size(50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CoverImage(
                        url = song.coverUrl,
                        modifier = Modifier.size(40.dp).clip(CircleShape),
                        contentDescription = song.name,
                    )
                    CircularProgressIndicator(
                        // 直接传入"读快照"的 lambda：
                        // 进度在**绘制阶段**求值，不触发组合期重组
                        progress = progressProvider,
                        modifier = Modifier.size(50.dp),
                        strokeWidth = 2.5.dp,
                        color = accent,
                        trackColor = onContainer.copy(alpha = 0.13f),
                    )
                }
                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = onContainer,
                    )
                    Text(
                        text = song.artistNames,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // 上一首：**必须有实体按钮**。
                //
                // 之前按"滑动切歌已覆盖"的判断把它删掉了，实际用起来不成立 ——
                // 左右滑动是个隐藏手势，没有任何视觉提示，用户第一反应仍是找按钮。
                FilledTonalIconButton(
                    onClick = { PlaybackManager.previous() },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "上一首",
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(2.dp))

                // 播放 / 暂停：实心专辑色圆底，前景按亮度自动选择黑白。
                FilledIconButton(
                    onClick = { PlaybackManager.togglePlayPause() },
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = accent,
                        contentColor = accent.contrastOn(),
                    ),
                ) {
                    if (loading) {
                        // 加载态改用 Expressive 多边形指示器，
                        // 与下拉刷新、首页加载、搜索加载保持同一套视觉语言。
                        //
                        // 尺寸说明：多边形只占容器的 0.79（官方 ActiveIndicatorScale），
                        // 因此容器取 28dp 才能得到与原来 22dp 圆环相当的分量。
                        ExpressiveLoadingIndicator(
                            modifier = Modifier.size(28.dp),
                            color = accent.contrastOn(),
                        )
                    } else {
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause
                            else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "暂停" else "播放",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))

                FilledTonalIconButton(
                    onClick = { PlaybackManager.next() },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "下一首",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

    }
}

/**
 * 从封面提取用于 UI 强调的主色。
 *
 * 候选优先级：vibrant → lightVibrant → darkVibrant → muted → dominant。
 * **关键**：逐级过滤饱和度 / 明度过低的颜色 —— 专辑封面偏白或偏灰时，
 * `dominantSwatch` 常返回接近白色的色，直接使用会导致"取色看起来没生效"。
 */
@Composable
fun rememberCoverColor(url: String?): Color? {
    val context = LocalContext.current
    var color by remember(url) { mutableStateOf<Color?>(null) }
    LaunchedEffect(url) {
        color = if (url.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val bitmap = context.imageLoader.execute(
                        ImageRequest.Builder(context)
                            .data(url)
                            // 关键：Coil 默认返回 HARDWARE 位图，而 Palette 无法读取，
                            // 会导致所有 swatch 为 null（取色静默失败）
                            .allowHardware(false)
                            .build(),
                    ).drawable?.toBitmap() ?: return@runCatching null

                    val palette = Palette.from(bitmap).generate()
                    val candidates = listOfNotNull(
                        palette.vibrantSwatch,
                        palette.lightVibrantSwatch,
                        palette.darkVibrantSwatch,
                        palette.mutedSwatch,
                        palette.lightMutedSwatch,
                        palette.darkMutedSwatch,
                        palette.dominantSwatch,
                    )

                    val hsv = FloatArray(3)
                    // 优先选饱和度足够的色；全都偏灰时再退回首个候选
                    val picked = candidates.firstOrNull { swatch ->
                        android.graphics.Color.colorToHSV(swatch.rgb, hsv)
                        hsv[1] > 0.18f && hsv[2] > 0.15f
                    } ?: candidates.firstOrNull()

                    picked?.rgb
                }.getOrNull()?.let { Color(it) }
            }
        }
    }
    return color
}

/**
 * 排名序号：前三名用多边形徽章，其余为等宽数字。
 *
 * 抽成组件的原因：榜单卡与歌手页「热门作品」都需要它，
 * 两处各写一份必然漂移（此前榜单是内联实现，歌手页干脆没有序号）。
 *
 * 固定 28dp 宽并左对齐 —— 带序号与不带序号的列表，封面起始 x 坐标一致，
 * 切换时不会整体横移。
 */
@Composable
fun RankBadge(
    index: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.width(28.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (index < 3) {
            // 名次是情绪焦点，按「静则超椭圆、动则多边形」用 ExpressiveShapes
            val badgeContainer = when (index) {
                0 -> MaterialTheme.colorScheme.primaryContainer
                1 -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.tertiaryContainer
            }
            val badgeContent = when (index) {
                0 -> MaterialTheme.colorScheme.onPrimaryContainer
                1 -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.onTertiaryContainer
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(ExpressiveShapes.Cookie9Sided.asShape())
                    .background(badgeContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeContent,
                )
            }
        } else {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
