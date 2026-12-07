package com.buddy.ncmusic.ui.screens.player

import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.buddy.ncmusic.data.model.Song
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material3.HorizontalDivider
import com.buddy.ncmusic.ui.util.Md3Spring
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.itemsIndexed
import com.buddy.ncmusic.ui.components.QualitySheetContent
import androidx.compose.material3.Switch
import com.buddy.ncmusic.ui.components.ExpressiveLoadingIndicator
import com.buddy.ncmusic.ui.components.DownloadController
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TextButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import com.buddy.ncmusic.util.AudioQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.AnimatedContent
import com.buddy.ncmusic.ui.theme.AppShapes
import androidx.compose.foundation.isSystemInDarkTheme
import com.buddy.ncmusic.ui.theme.ColorStandard
import com.buddy.ncmusic.ui.theme.PaletteStyle
import com.buddy.ncmusic.ui.theme.rememberAlbumColorScheme
import com.buddy.ncmusic.util.isMetaLyric
import com.buddy.ncmusic.ui.theme.contrastOn
import com.buddy.ncmusic.ui.theme.orAccent
import com.buddy.ncmusic.ui.util.Md3Motion
import com.buddy.ncmusic.ui.util.rememberReduceMotion
import com.buddy.ncmusic.ui.components.WaveProgressBar
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableFloatStateOf
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.ContextCompat
import com.buddy.ncmusic.NCMusicApp
import com.buddy.ncmusic.data.local.UserState
import com.buddy.ncmusic.playback.LyricWindowService
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import com.buddy.ncmusic.playback.PlaybackManager
import com.buddy.ncmusic.ui.components.rememberCoverColor
import com.buddy.ncmusic.playback.PlaybackManager.PlayMode
import com.buddy.ncmusic.ui.components.BouncyIconButton
import com.buddy.ncmusic.ui.components.CoverImage
import com.buddy.ncmusic.ui.components.QueueMusic
import com.buddy.ncmusic.ui.components.Pause
import com.buddy.ncmusic.ui.components.Repeat
import com.buddy.ncmusic.ui.components.RepeatOne
import com.buddy.ncmusic.ui.components.Shuffle
import com.buddy.ncmusic.ui.components.SkipNext
import com.buddy.ncmusic.ui.components.SkipPrevious
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    onOpenLyric: () -> Unit,
    onOpenArtist: (Long) -> Unit = {},
    /**
     * 是否展开。由宿主（NavGraph）控制：播放器**常驻组合树**，
     * 展开/收起只是整页位移动画，不涉及页面重建 ——
     * 借鉴 PixelPlayer「统一 Sheet」设计，避免 NavHost 转场期间
     * 「新页面首次组合 + 旧页面仍在组合」的双重开销。
     */
    expanded: Boolean = true,
) {
    val state by PlaybackManager.state.collectAsState()
    val reduceMotion = rememberReduceMotion()
    val song = state.song
    // 音质面板（ModalBottomSheet）——
    // 原先是 DropdownMenu，只能显示一行短标签；
    // 官方音质面板还包含英文名、描述、规格与会员标记，下拉菜单装不下。
    var qualitySheetOpen by remember { mutableStateOf(false) }
    // 歌曲详情面板（下载 / 分享 / 关于）
    var songDetailSheet by remember { mutableStateOf(false) }
    // 分享按钮需要 Context（startActivity 走系统选择器）
    val shareContext = LocalContext.current
    val uiScope = rememberCoroutineScope()
    val repoRef = NCMusicApp.instance.musicRepository
    // 「收藏到歌单」：歌单列表按需拉取，避免每次打开播放器都请求一次
    var myPlaylists by remember { mutableStateOf<List<com.buddy.ncmusic.data.model.Playlist>>(emptyList()) }
    var playlistPickerOpen by remember { mutableStateOf(false) }
    var playlistLoading by remember { mutableStateOf(false) }
    var playlistHint by remember { mutableStateOf<String?>(null) }
    // 组合作用域里不能调用 suspend 的 flow.first()，拉歌单时顺手记下 uid
    var myUid by remember { mutableLongStateOf(0L) }
    // 详情面板内的下载音质选择
    // 下载音质选择：独立居中弹窗。
    //
    // 之前是在详情面板里内联展开一张列表 —— 而详情面板本身就是 BottomSheet，
    // 在 Sheet 里再展开一层内容，视觉上像"面板里长出一块"，
    // 而且用户没法确定这一块是否还能滚动、是否会顶掉面板。
    // 独立弹窗的层级关系明确：它是一个需要做决定的模态任务。
    var downloadDialogOpen by remember { mutableStateOf(false) }
    // 「关于歌曲」信息弹窗
    var showSongInfo by remember { mutableStateOf(false) }

    // 本地 / 已下载曲目：不参与在线音质切换。
    //
    // 判据用 localPath —— 本地扫描与下载都会写入该字段，
    // 而在线歌曲的 localPath 恒为 null。
    val isLocalTrack = song?.localPath?.isNotBlank() == true

    // 音质标签的显示文本。
    //
    // 本地文件没有「音质档位」可言，展示**真实编码格式**（由扩展名推断），
    // 而不是沿用当前设置里的在线音质 —— 否则会出现
    // 「播着 MP3，顶上却写着超清母带」这种误导。
    val qualityText = if (isLocalTrack) {
        val ext = song.localPath.substringAfterLast('.', "").uppercase()
        if (ext.isNotBlank()) ext else "本地"
    } else {
        qualityLabel(state.quality)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = NCMusicApp.instance.userPreferences
    val userState by prefs.userStateFlow.collectAsState(initial = UserState())
    val overlayOn = userState.lyricOverlay

    /** 开关桌面歌词悬浮窗 */
    fun toggleOverlay() {
        val next = !overlayOn
        scope.launch { prefs.setLyricOverlay(next) }
        if (!next) {
            runCatching { context.stopService(Intent(context, LyricWindowService::class.java)) }
            Toast.makeText(context, "桌面歌词已关闭", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            Toast.makeText(context, "请授予「显示在其他应用上层」权限后再次开启", Toast.LENGTH_LONG).show()
        } else {
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, LyricWindowService::class.java),
                )
            }
            Toast.makeText(context, "桌面歌词已开启", Toast.LENGTH_SHORT).show()
        }
    }

    // ============================================================
    // 专辑色板
    //
    // 不再只取一个"封面主色"然后往背景刷 alpha —— 那样下半屏的
    // surfaceContainerHigh 控件（上一首/下一首圆底、音质胶囊、进度条灰轨）
    // 会留在全局冷灰色温里，和上半屏的专辑色割裂。
    //
    // 现在用封面主色当种子走一遍 md3Scheme，得到整套 ColorScheme，
    // 再用 MaterialTheme 包住整页内容：所有引用 colorScheme 的容器
    // 自动站在同一色温上，不需要逐个组件调色。
    // ============================================================
    val darkTheme = when (userState.themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val paletteStyle = remember(userState.paletteStyle) { PaletteStyle.of(userState.paletteStyle) }
    val colorSpec = remember(userState.colorSpec, paletteStyle) {
        ColorStandard.of(userState.colorSpec).effectiveFor(paletteStyle)
    }
    val albumScheme = if (userState.playerColorEnabled) {
        rememberAlbumColorScheme(
            coverUrl = song?.coverUrl,
            darkTheme = darkTheme,
            style = paletteStyle,
            spec = colorSpec,
            amoled = userState.amoled,
        )
    } else {
        null
    }
    // 强调色（播放键、进度条已播放段、歌词高亮）统一取自色板的 primary：
    // 灰封面时 albumScheme 为 null，各处 `?: theme.primary` 自动回落主题色，
    // 不会出现"一颗灰按钮"。
    val coverColor = albumScheme?.primary

    // 队列弹窗开关：声明必须早于顶栏（顶栏右侧有队列入口）
    var showQueue by remember { mutableStateOf(false) }
    // 跳过元信息行（作词/作曲/编曲）：否则歌曲开头几秒，
    // 预览区会把「作曲：银临」当成正在唱的歌词放大显示。
    val currentLyricIndex = remember(state.lyrics, state.position) {
        if (state.lyrics.isEmpty()) {
            0
        } else {
            var firstReal = state.lyrics.indexOfFirst { !isMetaLyric(it.text) }
            if (firstReal < 0) firstReal = 0
            var found = firstReal
            state.lyrics.forEachIndexed { i, line ->
                if (line.time <= state.position && !isMetaLyric(line.text)) found = i
            }
            found
        }
    }
    val currentLine = state.lyrics.getOrNull(currentLyricIndex)?.text.orEmpty()
    val currentTranslation = state.lyrics.getOrNull(currentLyricIndex)?.translation.orEmpty()
    val nextLine = state.lyrics.getOrNull(currentLyricIndex + 1)?.text.orEmpty()
    val nextTranslation = state.lyrics.getOrNull(currentLyricIndex + 1)?.translation.orEmpty()

    // 整页位移：展开时 translationY = 0，收起时下移出屏。
    //
    // ⚠️ 用 Animatable + 在 graphicsLayer 的 lambda 内读取（见下方），
    // 使动画只驱动**绘制阶段**，每帧只重绘、不重组 —— Compose 动画的性能惯例。
    // 若写成 `val v by animateFloatAsState(...)` 并在组合作用域使用，
    // 每帧都会重组这整个 500+ 行的播放页，必然掉帧。
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

        // ⚠️ maxWidth / maxHeight 是 BoxWithConstraints 的**作用域成员**，
        // 在嵌套的 Column/Row lambda 里无法隐式访问（编译器报
        // "cannot be called with an implicit receiver"）。
        // 因此在作用域内**先取出为普通局部变量**，供下层直接使用。
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight

        // 封面尺寸：0.34 倍可用高度，限制在 120~260dp。
        // 上限保证大屏上与原有视觉规格一致；下限保证极矮屏仍有可辨识的封面。
        // 0.34 → 0.32：360×640dp 的屏上，0.34 会让「歌名+歌手+规格+进度区」
        // 超出可用高度，末行被裁。降到 0.32 让出约 13dp。
        val coverSize = (boxMaxHeight * 0.32f).coerceIn(120.dp, 260.dp)

        // 封面"呼吸"：播放时满尺寸，暂停时微缩。
        // 用低频弹簧（dampingRatio 0.65 / stiffness 380），落地时有一次轻微回弹，
        // 传达"音乐在流动 / 静止"的重量感；只在绘制期读取，不触发重组。
        val coverBreathe by animateFloatAsState(
            targetValue = if (state.isPlaying) 1f else 0.94f,
            animationSpec = Md3Motion.spring(reduceMotion, Md3Spring.Gentle),
            label = "coverBreathe",
        )
        // 阴影同步收敛：暂停时不只是一颗小一点的封面，而是"落下去"了
        val coverShadow by animateDpAsState(
            targetValue = if (state.isPlaying) 24.dp else 10.dp,
            // 0.7/300 不在预设里：阴影收敛要更"稳"，回弹比 Gentle 少一档。
            // 保留原值，只统一走 Md3Motion.spring 以内建无障碍分支。
            animationSpec = Md3Motion.spring(reduceMotion, 0.7f, 300f),
            label = "coverShadow",
        )
        val offsetY = remember { Animatable(0f) }

        // ---------- 封面连续转场参数 ----------
        //
        // 目标：从迷你播放器点开时，全屏封面应**从悬浮岛封面的大小长出**，
        // 而不是凭空出现在最终尺寸上 —— 后者会让展开显得"跳"。
        //
        // 做法：按展开进度对封面做**等比缩放 + 淡入**。
        //  进度 0（完全收起）= 悬浮岛封面比例（40dp / coverSize）
        //  进度 1（完全展开）= 1.0
        //
        // 之所以用 graphicsLayer 在**绘制阶段**读取进度：
        // 缩放不参与布局（不影响占位），且每帧只重绘不重组 ——
        // 这是低成本做法，不需要引入 SharedTransitionLayout 那套机制
        // （后者要求两个界面同时存在于组合树中，与本项目的
        //  "播放器为同树覆盖层"架构不匹配）。
        val density = LocalDensity.current
        val coverSizePx = with(density) { coverSize.toPx() }
        val miniCoverPx = with(density) { 40.dp.toPx() }
        val coverStartScale =
            if (coverSizePx > 0f) (miniCoverPx / coverSizePx).coerceIn(0.1f, 1f) else 1f
        var offsetInitialized by remember { mutableStateOf(false) }

        LaunchedEffect(expanded, heightPx) {
            val target = if (expanded) 0f else heightPx
            if (!offsetInitialized) {
                // 首次测量后直接归位，避免「刚进页面就播一次收起动画」
                offsetY.snapTo(target)
                offsetInitialized = true
            } else if (reduceMotion) {
                // 系统「移除动画」时整页直接切换，不保留 450ms 的全屏位移。
                offsetY.snapTo(target)
            } else {
                offsetY.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = if (expanded) Md3Motion.Long1 else Md3Motion.Medium2,
                        easing = if (expanded) Md3Motion.EmphasizedDecelerate
                        else Md3Motion.EmphasizedAccelerate,
                    ),
                )
            }
        }

        // 展开时接管系统返回键 → 收起播放器
        BackHandler(enabled = expanded) { onBack() }

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = offsetY.value }
                // 不透明打底：下方渐变的首色是**半透明**的专辑色（alpha 0.30），
                // 若没有实色垫底，作为覆盖层时会透出下层页面内容（「背景透明化」）。
                //
                // ⚠️ 这个打底必须放在**位移层内部**（即 graphicsLayer 之后）。
                // 若放在外层（BoxWithConstraints 上），播放器收起时只有内层移出屏幕，
                // 外层实色仍铺满整屏 → 会盖住整个界面，表现为「打开应用白屏」。
                .background(MaterialTheme.colorScheme.surface)
                // 三段渐变：顶部主色 → 中段次色 → 底部表面。
                //
                // 单色的"主色→表面"两段渐变会让中下部迅速掉回中性色，
                // 在长屏上看起来像"上半张有颜色、下半张没有"。
                // 中间垫一层 tertiary 的低透明度，让色温在纵向延续得更远。
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to (coverColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.40f),
                            0.45f to MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
                            1f to MaterialTheme.colorScheme.surface,
                        ),
                    ),
                ),
    ) {
        // 整页内容裹在局部色板里：`MaterialTheme.colorScheme` 的每一处引用
        // （surfaceContainerHigh 的按钮底、outlineVariant 的进度轨…）
        // 都会自动落到专辑色温上，不必逐个组件改色。
        MaterialTheme(colorScheme = albumScheme ?: MaterialTheme.colorScheme) {
        // 内边距加在内容层而非背景层 —— 渐变背景得以延伸到状态栏下
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            // 顶栏用「Box 叠加」而非 Row，标题才能**严格水平居中**。
            //
            // 顶部拖拽条：MD3 底部抽屉的标准提示，告诉用户"可以往下拉收起"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                )
            }

            // 之前是 Row(返回 + Text(weight 1f, 居中) + 音质)：
            // 左侧固定 48dp、右侧宽度随音质文案变化（「标准」2 字 /「超清母带」4 字），
            // 于是标题会随音质档位左右漂移 —— 换个音质，标题位置就变一次。
            Box(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                    Spacer(Modifier.weight(1f))
                    // 辅助操作（队列 / 分享 / 详情）放在顶栏右侧。
                    //
                    // 之前它们在进度条上方单独占一行：详情在最左、队列与分享在最右，
                    // 中间大片空白，且与下方五键控制行的列位完全不对齐 ——
                    // 页面下半部因此出现两套横向节奏，这是"控件乱"的主要来源。
                    //
                    // 移上来之后下半部只剩「进度条 + 控制行」两行，
                    // 辅助操作与主控在层级上也分开了：一个是"关于这首歌"，
                    // 一个是"控制播放"。
                    IconButton(
                        onClick = { showQueue = true },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = "播放队列",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    // 「分享」不放在顶栏：详情面板里已经有同一入口，
                    // 顶栏三个 40dp 图标紧挨时实测会点串（想点队列弹出的是分享失败提示）。
                    // 留在顶栏的只有「队列」与「详情」两个。
                    IconButton(
                        onClick = { songDetailSheet = true },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "歌曲详情",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "正在播放",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }

            // ============================================================
            // 歌曲详情面板：下载 / 分享 / 关于
            //
            // 放在播放器内（而非另开页面）的原因：这是围绕"当前这首歌"的
            // 一次性操作，停留在播放器上更符合使用节奏，
            // 也避免为几个动作引入新的导航目的地。
            // ============================================================
            val sheetSong = state.song
            // 下载音质弹窗：独立窗口，自然叠在详情面板之上
            if (downloadDialogOpen && sheetSong != null) {
                DownloadQualityDialog(
                    song = sheetSong,
                    onDismiss = { downloadDialogOpen = false },
                )
            }

            if (songDetailSheet && sheetSong != null) {
                ModalBottomSheet(
                    onDismissRequest = { songDetailSheet = false },
                    // skipPartiallyExpanded：弹出即全展开。
                    //
                    // 默认状态是"先停在半屏"，用户得自己往上拖才知道下面还有
                    // 「桌面歌词」「关于歌曲」等入口 —— 这正是"弹出内容不全"。
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 28.dp),
                    ) {
                        // 头部带封面缩略图。
                        //
                        // 原来只有两行文字，面板打开的第一眼没有任何图形锚点，
                        // 与下面的操作列表连成一片"文字墙"。
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CoverImage(
                                url = sheetSong.coverUrl,
                                modifier = Modifier.size(56.dp).clip(AppShapes.of(14.dp)),
                                contentDescription = null,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = sheetSong.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = sheetSong.artistNames,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        )
                        Spacer(Modifier.height(6.dp))

                        // ---------- 收藏到歌单 ----------
                        DetailAction(
                            icon = Icons.Rounded.Add,
                            label = "收藏到歌单",
                            enabled = !isLocalTrack,
                        ) {
                            playlistPickerOpen = !playlistPickerOpen
                            if (playlistPickerOpen && myPlaylists.isEmpty()) {
                                playlistLoading = true
                                uiScope.launch {
                                    val uid = prefs.userStateFlow.first().userId
                                    myUid = uid
                                    when (val r = repoRef.userPlaylists(uid)) {
                                        is com.buddy.ncmusic.util.ApiResult.Success -> {
                                            myPlaylists = r.data
                                            playlistLoading = false
                                        }
                                        is com.buddy.ncmusic.util.ApiResult.Error -> {
                                            playlistLoading = false
                                            playlistHint = "歌单列表加载失败：${r.message}"
                                        }
                                    }
                                }
                            }
                        }

                        if (playlistPickerOpen) {
                            if (playlistLoading) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 40.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ExpressiveLoadingIndicator(modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "正在读取歌单…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            // 只能加到「我创建的歌单」：收藏来的歌单没有写权限
                            val mine = myPlaylists.filter { it.creator?.userId == myUid }
                                .ifEmpty { myPlaylists.filter { it.creator?.userId != 0L } }
                            mine.forEach { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            uiScope.launch {
                                                val r = repoRef.manipulatePlaylistTracks(
                                                    playlistId = pl.id,
                                                    songId = sheetSong.id,
                                                    add = true,
                                                )
                                                playlistHint = when (r) {
                                                    is com.buddy.ncmusic.util.ApiResult.Success ->
                                                        if (r.data) "已收藏到「${pl.name}」"
                                                        else "收藏失败：服务端拒绝了该操作"
                                                    is com.buddy.ncmusic.util.ApiResult.Error ->
                                                        "收藏失败：${r.message}"
                                                }
                                                playlistPickerOpen = false
                                            }
                                        }
                                        .padding(horizontal = 40.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = pl.name,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${pl.trackCount} 首",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (mine.isEmpty() && !playlistLoading) {
                                Text(
                                    text = "没有可写入的歌单（只能添加到自建歌单）",
                                    modifier = Modifier.padding(horizontal = 40.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        playlistHint?.let { hint ->
                            Text(
                                text = hint,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        // ---------- 下载 ----------
                        DetailAction(
                            icon = Icons.Rounded.Download,
                            label = "下载歌曲",
                            enabled = !isLocalTrack,
                        ) {
                            downloadDialogOpen = true
                        }

                        // ---------- 下载进度 ----------
                        val dl by DownloadController.state.collectAsState()
                        if (dl.songId == sheetSong.id) {
                            // 进度卡：状态图标 + 文案 + 百分比同行，下接加粗圆角进度条。
                            //
                            // 原来是一行灰字 + 默认 4dp 细进度条直接贴在面板背景上，
                            // 既没有边界、也没有状态图形，看起来像"面板上多了几行字"。
                            Surface(
                                shape = AppShapes.of(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 8.dp),
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    if (dl.running) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ExpressiveLoadingIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = "正在下载",
                                                style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.weight(1f),
                                            )
                                            // 百分比只在服务端给了长度时显示：
                                            // 没有 length 还画个数字就是假进度
                                            if (dl.ratio >= 0f) {
                                                Text(
                                                    text = "${(dl.ratio * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        if (dl.ratio >= 0f) {
                                            LinearProgressIndicator(
                                                progress = { dl.ratio },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(CircleShape),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                gapSize = 0.dp,
                                                drawStopIndicator = {},
                                            )
                                        } else {
                                            // 服务端未给长度：用不确定进度，不画假百分比
                                            LinearProgressIndicator(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(CircleShape),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            )
                                        }
                                    } else if (dl.finished) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (dl.success) {
                                                            MaterialTheme.colorScheme.primaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.errorContainer
                                                        },
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = if (dl.success) {
                                                        Icons.Rounded.Check
                                                    } else {
                                                        Icons.Rounded.Close
                                                    },
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = if (dl.success) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onErrorContainer
                                                    },
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = dl.message.orEmpty(),
                                                style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TextButton(onClick = { DownloadController.clear() }) {
                                                Text("知道了")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ---------- 分享 ----------
                        DetailAction(icon = Icons.Rounded.Share, label = "分享歌曲") {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${sheetSong.name} - ${sheetSong.artistNames}\n" +
                                        "https://music.163.com/song?id=${sheetSong.id}",
                                )
                            }
                            runCatching {
                                context.startActivity(
                                    Intent.createChooser(share, "分享歌曲"),
                                )
                            }
                            songDetailSheet = false
                        }

                        // ---------- 桌面歌词开关 ----------
                        //
                        // 从播放器主界面移到这里：它是对播放器的一次性设置，
                        // 放在详情面板里既能与其它操作并列，
                        // 也避免主界面进度条上方堆叠过多按钮。
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toggleOverlay() }
                                .padding(horizontal = 20.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // 与其它 DetailAction 同一套图标容器。
                            // 这一行没走 DetailAction（因为右侧要放 Switch），
                            // 结果它的图标是裸的，夹在四个带容器的操作项中间格外显眼。
                            //
                            // 容器色随开关状态变化：开启时用 secondaryContainer，
                            // 状态在图标上就能读出来，不必只靠右侧的 Switch。
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (overlayOn) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    // QueueMusic 是 Icons.Filled 的扩展属性，
                                    // 必须带接收者，不能单独引用
                                    imageVector = Icons.Rounded.QueueMusic,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (overlayOn) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Text(
                                text = "桌面歌词",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            // 用 Switch 而非"点击即切换"的整行：
                            // 开关类设置需要一眼看出当前状态
                            Switch(
                                checked = overlayOn,
                                onCheckedChange = { toggleOverlay() },
                            )
                        }

                        // ---------- 关于歌曲 ----------
                        DetailAction(icon = Icons.Rounded.Info, label = "关于歌曲") {
                            showSongInfo = true
                        }
                    }
                }
            }

            // ---------- 音质选择面板 ----------
            if (qualitySheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { qualitySheetOpen = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                ) {
                    QualitySheetContent(
                        song = state.song,
                        currentLevel = state.quality,
                        onPick = { q ->
                            PlaybackManager.changeQuality(q.level)
                            qualitySheetOpen = false
                        },
                        // 与播放器其余部分（进度条、标题、播放键）同源取色，
                        // 避免打开面板时颜色突变
                        accentColor = coverColor,
                    )
                }
            }

            // 「关于歌曲」信息弹窗
            val infoSong = state.song
            if (showSongInfo && infoSong != null) {
                AlertDialog(
                    onDismissRequest = { showSongInfo = false },
                    title = { Text("关于歌曲") },
                    text = {
                        Column {
                            // 头部：封面 + 歌名/歌手，与详情面板同一套语言
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CoverImage(
                                    url = infoSong.coverUrl,
                                    modifier = Modifier.size(56.dp).clip(AppShapes.of(14.dp)),
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = infoSong.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = infoSong.artistNames,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))

                            // 信息卡：每行「图标 + 标签 … 值」
                            //
                            // 原来是「标签(96dp) + 值」的两列纯文本，
                            // 六行连成一张表，没有任何图形层次。
                            Surface(
                                shape = AppShapes.of(18.dp),
                                // 不用 surfaceContainerHigh：AlertDialog 自身的背景就是它，
                                // 卡片会与弹窗糊成一片，看不出"这是一组信息"。
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Column(Modifier.padding(vertical = 4.dp)) {
                                    infoSong.album?.name?.takeIf { it.isNotBlank() }?.let {
                                        SongInfoRow(Icons.Rounded.Album, "专辑", it)
                                    }
                                    if (infoSong.duration > 0) {
                                        SongInfoRow(
                                            Icons.Rounded.Schedule,
                                            "时长",
                                            formatTime(infoSong.duration),
                                        )
                                    }
                                    // 不再显示「官方最高音质」：歌曲对象的码率字段
                                    // 在多数列表接口中缺失，推算结果不可靠
                                    AudioQuality.of(state.quality)?.specText?.let {
                                        SongInfoRow(Icons.Rounded.GraphicEq, "音质规格", it)
                                    }
                                    SongInfoRow(
                                        Icons.Rounded.Tag,
                                        "歌曲 ID",
                                        infoSong.id.toString(),
                                        mono = true,
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSongInfo = false }) { Text("关闭") }
                    },
                )
            }

            if (song == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无播放内容", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                return@Column
            }

            // 内容区：居中排列，紧凑不留大空白
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    // 窄屏（含横屏）收敛横向内边距，避免内容被压缩变形
                    .padding(horizontal = if (boxMaxWidth < 360.dp) 16.dp else 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(modifier = Modifier.size(coverSize)) {
                CoverImage(
                    url = song.coverUrl,
                    modifier = Modifier
                        // ⚠️ 封面不再固定 260dp。
                        //
                        // 固定值在三种场景下必然出问题：
                        //  · 矮屏（720×1280 老机型、分屏）—— 总高超屏，控件被挤压
                        //  · 横屏 —— 高度骤减，260dp 几乎占满屏高
                        //  · 大字体（无障碍 200%）—— 文字变高，纵向空间更紧张
                        //
                        // 现改为按**可用高度**自适应：常规竖屏约 250~270dp
                        // （与原先 260dp 基本一致，观感不变），
                        // 矮屏/横屏则相应收窄，为歌词与控制区让出空间。
                        .size(coverSize)
                        .shadow(coverShadow, AppShapes.of(24.dp))
                        .clip(AppShapes.of(24.dp))
                        // 连续转场：随展开进度由小放大并淡入。
                        // 在 graphicsLayer 的 lambda 内读取 offsetY，
                        // 属绘制阶段取值，不触发组合期重组。
                        .graphicsLayer {
                            val progress = if (heightPx > 0f) {
                                (1f - offsetY.value / heightPx).coerceIn(0f, 1f)
                            } else {
                                1f
                            }
                            val sc = coverStartScale +
                                (1f - coverStartScale) * progress
                            val breathe = sc * coverBreathe
                            scaleX = breathe
                            scaleY = breathe
                            alpha = progress
                        }
                        .clickable(onClick = onOpenLyric),
                    contentDescription = song.name,
                )

                // 音质角标：贴在封面右上角。
                //
                // 此前它在歌手名右侧同行 —— 胶囊偏右破坏了"歌名/歌手居中"的对称，
                // 而往下挪一行又会撞上此前踩过的坑（360×640dp 屏上新增 32dp 后
                // 文字被父约束压到 18px 高，直接裁成一条）。
                //
                // 放封面角上两个问题都不存在：不占垂直空间，
                // 语义上也更贴切 —— 它描述的是"这张封面的音质"。
                //
                // 底色用半透明黑而不是主题容器色：封面可能是任意明度，
                // 容器色在浅色封面上会糊成一片。
                // 外层保证 48dp 点击目标，内层保留紧凑的胶囊视觉。
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .graphicsLayer {
                            // 跟随封面的展开进度出现，不在转场第一帧就冒出来
                            val p = if (heightPx > 0f) {
                                (1f - offsetY.value / heightPx).coerceIn(0f, 1f)
                            } else {
                                1f
                            }
                            alpha = ((p - 0.55f) / 0.35f).coerceIn(0f, 1f)
                        }
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(enabled = !isLocalTrack) { qualitySheetOpen = true }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.46f))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = qualityText,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            softWrap = false,
                            color = androidx.compose.ui.graphics.Color.White,
                        )
                    }
                }
                }
                Spacer(Modifier.height(16.dp))
                // 歌词区固定高度，避免切换音质时布局抖动
                // 歌词区：当前行 + 翻译 / 下一行 + 翻译，四段完整显示不截断
                Column(
                    // 高度随屏高自适应：
                    // 固定 124dp 在矮屏上会与控制区争抢空间，把播放按钮挤到边缘。
                    // 下限 96dp 保证大字体下四行歌词仍能显示，上限 124dp 与原值一致。
                    modifier = Modifier
                        .height((boxMaxHeight * 0.16f).coerceIn(92.dp, 112.dp))
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (currentLine.isEmpty() && nextLine.isEmpty()) {
                        // 这块区域高度固定（避免切音质时抖动），没有歌词时它就是
                        // 封面与歌名之间的一块空洞。补一行轻量占位把空洞填上，
                        // 而不是让用户猜"是不是加载失败了"。
                        Text(
                            text = "纯音乐 · 暂无歌词",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    }
                    if (currentLine.isNotEmpty()) {
                        // ---- 当前行 ----
                        Text(
                            text = currentLine,
                            style = MaterialTheme.typography.titleSmall,
                            color = coverColor ?: MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (currentTranslation.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = currentTranslation,
                                style = MaterialTheme.typography.bodySmall,
                                color = (coverColor ?: MaterialTheme.colorScheme.primary)
                                    .copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(Modifier.height(9.dp))

                        // ---- 下一行（含翻译，整体弱化以区分主次）----
                        Text(
                            text = nextLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (nextTranslation.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = nextTranslation,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = 0.62f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                // 歌名：整行居中，不放任何按钮 —— 操作入口统一收到进度条上方那一行，
                // 标题区保持纯粹的"信息"语义。
                Text(
                    text = song.name,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                // 歌手与音频规格**同一行**。
                //
                // 原先规格另起一行，在 360×640dp 的屏上信息列总高超出可用高度，
                // 这一行会被下方的进度区裁掉半个字（截图可见"96kHz/24bit"只剩上半截）。
                // 合到一行后省 16dp，同时信息密度更高。
                //
                // 规格跟随**当前所选音质**：按歌曲对象最高码率推导会偏低
                // （列表接口常缺 hr / maxbr 字段），与实听不符。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = song.artistNames,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clickable {
                                song.artists.firstOrNull()?.id?.let(onOpenArtist)
                            },
                    )
                    // 音质已移到封面右上角角标（见上方），这里不再占位 ——
                    // 歌名/歌手恢复严格居中。
                }
            }

            // 播放队列弹窗
            if (showQueue) {
                QueueSheet(onDismiss = { showQueue = false })
            }

            // 进度与控制（紧凑贴近内容区）
            //
            // 展开时控件与封面**同步浮现**，而不是"第一帧就全亮、封面还在长"。
            // 实测原先的观感是控件先到位、封面慢半拍去追，像两段不同的动画。
            // 进度在绘制阶段读取，不触发重组。
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .graphicsLayer {
                        val p = if (heightPx > 0f) {
                            (1f - offsetY.value / heightPx).coerceIn(0f, 1f)
                        } else {
                            1f
                        }
                        // 封面在 0→1 全程缩放；控件取 0.30→0.85 这一段，
                        // 让它比封面稍晚起步、同时落定，形成一次连贯的"长出来"
                        alpha = ((p - 0.30f) / 0.55f).coerceIn(0f, 1f)
                    },
            ) {
                // 波浪进度条：时间与波形同行（拖动时左侧时间实时跟随）
                val durationMs = state.duration.coerceAtLeast(1L)
                var scrubRatio by remember { mutableFloatStateOf(-1f) }
                val shownMs = if (scrubRatio >= 0f) {
                    (scrubRatio * durationMs).toLong()
                } else {
                    state.position
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatTime(shownMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(12.dp))
                    WaveProgressBar(
                        progress = state.position.toFloat() / durationMs,
                        onSeek = { PlaybackManager.seekTo((it * durationMs).toLong()) },
                        isPlaying = state.isPlaying,
                        onScrub = { ratio -> scrubRatio = ratio },
                        playedColor = coverColor ?: MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f),
                        durationMs = durationMs,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = formatTime(state.duration),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 五个控件现在都有容器底色，只靠「尺寸 + 色阶」分主次：
                    // 播放(primary 66dp) > 切歌(secondaryContainer 56×54)
                    // > 循环/喜欢(surfaceContainerHigh 48dp)
                    //
                    // 此前循环与喜欢是**裸图标**，和带容器的切歌键混在一行，
                    // 看起来像"三个有底、两个没底"，是控件显得杂乱的直接原因。
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { PlaybackManager.cycleMode() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = modeIcon(state.mode),
                                contentDescription = playModeLabel(state.mode),
                                modifier = Modifier.size(22.dp),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        // 圆形底 + 主色图标，与播放键形成「主次分明的圆形控件组」
                        // 切歌键：secondaryContainer 填充的胶囊，比圆形更"有体积"，
                        // 与中央更重的主键形成明确的主次层级（MD3 Expressive 的连接式控制组）
                        Box(
                            modifier = Modifier
                                .size(width = 56.dp, height = 54.dp)
                                .clip(AppShapes.of(27.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .clickable { PlaybackManager.previous() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "上一首",
                                modifier = Modifier.size(26.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        // 播放/暂停键：尺寸与圆角随状态做 spring 变形，
                        // 播放时为"圆角方形"、暂停时为"正圆"，形成可辨识的形态切换
                        val playSize by animateDpAsState(
                            targetValue = if (state.isPlaying) 66.dp else 60.dp,
                            animationSpec = if (reduceMotion) snap() else tween(
                                Md3Motion.Short4,
                                easing = Md3Motion.EmphasizedDecelerate,
                            ),
                            label = "playSize",
                        )
                        val playCorner by animateDpAsState(
                            targetValue = if (state.isPlaying) 22.dp else 30.dp,
                            animationSpec = if (reduceMotion) snap() else tween(
                                Md3Motion.Short4,
                                easing = Md3Motion.EmphasizedDecelerate,
                            ),
                            label = "playCorner",
                        )
                        // 封面是灰调时（黑白人像、老唱片等）回落到主题色：
                        // 否则播放键会和背景糊成一片，主操作失去焦点。
                        val playAccent = coverColor
                            ?.orAccent(MaterialTheme.colorScheme.primary)
                            ?: MaterialTheme.colorScheme.primary

                        Box(
                            modifier = Modifier
                                .size(playSize)
                                .clip(AppShapes.of(playCorner))
                                .background(playAccent)
                                .clickable { PlaybackManager.togglePlayPause() },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (state.isLoading) {
                                // 同悬浮岛：加载态统一用多边形指示器。
                                // 容器 30dp ≈ 原 24dp 圆环的视觉分量（0.79 缩放）。
                                ExpressiveLoadingIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = playAccent.contrastOn(),
                                )
                            } else {
                                // 图标切换：缩放 + 淡入淡出，避免生硬跳变
                                AnimatedContent(
                                    targetState = state.isPlaying,
                                    transitionSpec = {
                                        if (reduceMotion) {
                                            // 减弱动画：图标直接替换，不缩放不淡入
                                            EnterTransition.None togetherWith ExitTransition.None
                                        } else {
                                            (scaleIn(initialScale = 0.55f) + fadeIn(
                                                tween(Md3Motion.Short4, easing = Md3Motion.StandardDecelerate),
                                            )) togetherWith (scaleOut(targetScale = 0.55f) + fadeOut(
                                                tween(Md3Motion.Short3, easing = Md3Motion.StandardAccelerate),
                                            ))
                                        }
                                    },
                                    label = "playIcon",
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.Pause
                                        else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playing) "暂停" else "播放",
                                        modifier = Modifier.size(34.dp),
                                        tint = playAccent.contrastOn(),
                                    )
                                }
                            }
                        }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        // 圆形底 + 主色图标，与播放键形成「主次分明的圆形控件组」
                        // 切歌键：secondaryContainer 填充的胶囊，比圆形更"有体积"，
                        // 与中央更重的主键形成明确的主次层级（MD3 Expressive 的连接式控制组）
                        Box(
                            modifier = Modifier
                                .size(width = 56.dp, height = 54.dp)
                                .clip(AppShapes.of(27.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .clickable { PlaybackManager.next() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "下一首",
                                modifier = Modifier.size(26.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        // 爱心：图标切换做缩放+淡入淡出，收藏态再叠一层弹性放大
                        val likeScale by animateFloatAsState(
                            targetValue = if (state.isLiked) 1.08f else 1f,
                            animationSpec = if (reduceMotion) snap() else tween(
                                Md3Motion.Short4,
                                easing = Md3Motion.Standard,
                            ),
                            label = "likeScale",
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { PlaybackManager.toggleLike() },
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = state.isLiked,
                                transitionSpec = {
                                    if (reduceMotion) {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    } else {
                                        (scaleIn(initialScale = 0.4f) + fadeIn(
                                            tween(Md3Motion.Short4, easing = Md3Motion.StandardDecelerate),
                                        )) togetherWith (scaleOut(targetScale = 0.4f) + fadeOut(
                                            tween(Md3Motion.Short3, easing = Md3Motion.StandardAccelerate),
                                        ))
                                    }
                                },
                                label = "likeIcon",
                            ) { liked ->
                                Icon(
                                    imageVector = if (liked) Icons.Rounded.Favorite
                                    else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (liked) "取消喜欢" else "喜欢",
                                    modifier = Modifier.size(26.dp).scale(likeScale),
                                    // 喜欢态用色板的 tertiary 而非固定 error 红：
                                    // 在专辑色温里，固定的 M3 错误红会显得"外来"。
                                    tint = if (liked) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
    }
}



/** 详情面板的一行操作项 */
@Composable
private fun DetailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 图标放进圆形容器。
        //
        // 之前是裸图标 + 文字：四个操作项在面板上没有任何视觉重量，
        // 看上去像同一份纯文字列表（用户反馈"控件太单调"）。
        // 容器同时承担了状态表达：不可用时换成中性色，不需要再靠透明度猜。
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (enabled) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (enabled) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        )
    }
}

/**
 * 「关于歌曲」弹窗里的一行信息：图标 + 标签 … 值。
 *
 * 值右对齐而不是紧跟标签：标签长度差异大（「专辑」2 字 vs「音质规格」4 字），
 * 左对齐会让右侧的值参差不齐。ID 用等宽字体，数字不跳动。
 */
@Composable
private fun SongInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    mono: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}

private fun modeIcon(mode: PlayMode) = when (mode) {
    PlayMode.SINGLE_LOOP -> Icons.Rounded.RepeatOne
    PlayMode.SHUFFLE -> Icons.Rounded.Shuffle
    else -> Icons.Rounded.Repeat
}

private fun playModeLabel(mode: PlayMode): String = when (mode) {
    PlayMode.SEQUENCE -> "顺序播放"
    PlayMode.LIST_LOOP -> "列表循环"
    PlayMode.SINGLE_LOOP -> "单曲循环"
    PlayMode.SHUFFLE -> "随机播放"
}

private fun qualityLabel(q: String): String = when (q) {
    // 本地文件由扩展名承担显示，这里只作兜底
    "local" -> "本地"
    // 未知档位不再一律显示「标准」—— 那会把"服务端给了意料外的值"掩盖成正常状态
    else -> AudioQuality.of(q)?.label ?: q
}

/**
 * 播放队列弹窗。
 *
 * 只做三件事：列出当前队列、标出正在播的那一首、点任意一首跳过去。
 * 顺序调整（拖动排序）不在这一版范围内 —— 队列多数来自歌单/日推，
 * 用户改顺序的诉求远低于"看看后面还有什么"。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueueSheet(onDismiss: () -> Unit) {
    val queue by PlaybackManager.queueFlow.collectAsState()
    val currentIndex by PlaybackManager.currentQueueIndexFlow.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Text(
            text = "播放队列 · ${queue.size} 首",
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            itemsIndexed(queue, key = { i, song -> "$i-${song.id}" }) { index, song ->
                val active = index == currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            PlaybackManager.playAt(index)
                            onDismiss()
                        }
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString(),
                        modifier = Modifier.width(28.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = song.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = song.artistNames,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (active) {
                        // 当前曲用一个等号形的三条短线标记，比动画更容易"扫一眼就找到"
                        Text(
                            text = "正在播放",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 下载音质选择弹窗。
 *
 * 与详情面板分离的原因：详情面板是 BottomSheet，再在 Sheet 里内联展开
 * 一张六档列表，层级关系不清 —— 用户分不清这一块是面板的一部分还是新的一层。
 * 居中弹窗的语义更准确：这是一个需要做决定的模态任务。
 */
@Composable
private fun DownloadQualityDialog(
    song: Song,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppShapes.of(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(24.dp)) {
                // 头部：封面 + 歌名/歌手
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoverImage(
                        url = song.coverUrl,
                        modifier = Modifier.size(48.dp).clip(AppShapes.of(12.dp)),
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "下载歌曲",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = song.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = song.artistNames,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = "选择音质",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))

                // 档位列表：**背景色全部一致**，规格高低改用左侧图标表达。
                //
                // 早先版本用「前两档着色 + 加粗」做梯度，实测这个表达有问题：
                // 在设置类界面里，背景色差异的默认含义是"已选中 / 不可用 / 推荐"，
                // 用它表示"规格更高"会被反复误读；而且它标的并不是最有用的信息 ——
                // 真正决定成败的是账号权益（服务端裁决，客户端不预判）。
                //
                // 所以颜色退回到唯一职责（与选中态、禁用态不冲突），
                // 规格差异交给形状：HighQuality 图标 + tertiary 色。
                //
                // 七档在 360×640dp 上会把弹窗撑到接近满屏，
                // 矮屏/分屏下更会直接顶出可视区，所以限高并允许内部滚动。
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AudioQuality.visibleDescending.forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppShapes.of(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable {
                                    DownloadController.download(song = song, quality = q.level)
                                    onDismiss()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // 不加任何规格标记：档位名本身已经写清楚了
                            // （超清母带 / 臻音全景声 / 无损 …），再叠图标或颜色
                            // 只会让用户多一层"这个标记是什么意思"的猜测。
                            Text(
                                text = q.label,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            q.specText.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        modifier = Modifier.padding(top = 2.dp).size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "实际可下载的音质由当前账号的会员权益决定；应用不会绕过平台版权限制。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                }
            }
        }
    }
}
