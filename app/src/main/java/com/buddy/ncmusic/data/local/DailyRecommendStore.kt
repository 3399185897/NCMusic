package com.buddy.ncmusic.data.local

import android.content.Context
import com.buddy.ncmusic.data.model.Album
import com.buddy.ncmusic.data.model.Artist
import com.buddy.ncmusic.data.model.Song
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 历史每日推荐。
 *
 * ## 为什么需要客户端存档
 *
 * 网易云的每日推荐接口（`/weapi/v1/discovery/recommend/songs`）**只返回当天**
 * 那一批，服务端不提供按日期回溯的接口。所以"看昨天推荐了什么"这件事
 * 只能由客户端自己记：每次成功拿到当日推荐就按日期落盘一份。
 *
 * ## 为什么只存精简字段
 *
 * [Song] 带了一整组音质档位对象（`h`/`m`/`l`/`sq`/`hr`）与会员标记，
 * 这些字段体积大且**随账号权益变化**，存进历史没有意义 ——
 * 历史只该保留"那天推了哪些歌"，播放时由播放链路按 id 重新解析。
 * 因此这里只落 id / 歌名 / 歌手 / 封面 / 时长五项。
 *
 * ## 保留策略
 *
 * 每天约 30 首 × 200 字节 ≈ 6KB，保留 30 天不到 200KB。
 * 超出部分在每次写入后按文件名（日期倒序）裁掉。
 *
 * ## 账号隔离
 *
 * 每日推荐是账号级内容。存档按 `daily_recommend/<userId>/<date>.json` 分目录，
 * 切换账号后看到的是该账号自己的历史，不会把上一位用户的推荐泄露给下一位。
 */
class DailyRecommendStore(private val context: Context) {

    @Serializable
    data class StoredArtist(val id: Long, val name: String)

    @Serializable
    data class StoredSong(
        val id: Long,
        val name: String,
        val artists: List<StoredArtist>,
        val albumName: String,
        val coverUrl: String,
        val duration: Long,
    )

    @Serializable
    data class DailyEntry(
        val date: String,
        val savedAt: Long,
        val songs: List<StoredSong>,
    )

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        /** 最多保留的天数 */
        const val HISTORY_DAYS = 30

        /** 服务端每天 6:00 换批。 */
        private const val REFRESH_HOUR = 6

        private const val ROOT_DIR = "daily_recommend"

        /**
         * 迁移可能由仓库、历史页等不同实例并发触发。
         * 锁放在 companion object，保证同一进程内所有实例互斥。
         */
        private val legacyMigrationLock = Any()

        private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        /**
         * 当前推荐批次对应的日期（本地时区）。
         *
         * 推荐在 6:00 换批，因此 00:00~05:59 仍属于前一天的批次。
         * 若按自然日归档，这段时间拿到的前一天内容会被错误记到今天。
         */
        fun today(now: Date = Date()): String {
            val calendar = Calendar.getInstance().apply {
                time = now
                add(Calendar.HOUR_OF_DAY, -REFRESH_HOUR)
            }
            return dateFormat().format(calendar.time)
        }

        /** 把 `2026-12-06` 显示成 `12月6日 周日` */
        fun displayDate(date: String): String = runCatching {
            if (!isDate(date)) return date
            val parsed = dateFormat().parse(date) ?: return date
            val md = SimpleDateFormat("M月d日", Locale.CHINA).format(parsed)
            val week = SimpleDateFormat("EEE", Locale.CHINA).format(parsed)
            "$md $week"
        }.getOrDefault(date)

        /**
         * 最近 [days] 个推荐批次日期，新的在前。
         *
         * 推荐在 6:00 换批，所以这里从 [today] 往回推自然日，而不是直接从
         * 当前时刻减去天数。否则凌晨打开历史页时，首项会提前跳一天。
         */
        fun recentDates(days: Int = HISTORY_DAYS, now: Date = Date()): List<String> {
            val safeDays = days.coerceIn(1, HISTORY_DAYS)
            val calendar = Calendar.getInstance().apply {
                time = now
                add(Calendar.HOUR_OF_DAY, -REFRESH_HOUR)
            }
            return List(safeDays) {
                val value = dateFormat().format(calendar.time)
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                value
            }
        }

        private fun isDate(value: String): Boolean {
            val parsed = runCatching { dateFormat().parse(value) }.getOrNull() ?: return false
            return dateFormat().format(parsed) == value
        }
    }

    private fun dirFor(userId: Long): File =
        File(File(context.filesDir, ROOT_DIR), userId.toString())

    private fun datedFiles(dir: File): List<File> = runCatching {
        dir.listFiles()
            ?.filter { file ->
                file.isFile &&
                    file.name.endsWith(".json") &&
                    isDate(file.name.removeSuffix(".json"))
            }
            .orEmpty()
    }.getOrDefault(emptyList())

    private fun datesIn(dir: File): List<String> =
        datedFiles(dir)
            .map { it.name.removeSuffix(".json") }
            .sortedDescending()

    private fun fileFor(userId: Long, date: String): File? {
        if (userId <= 0L || !isDate(date)) return null
        return File(dirFor(userId), "$date.json")
    }

    /**
     * 把旧版未分账号的根目录存档一次性迁入当前账号目录。
     *
     * 旧格式无法判断历史数据属于哪位用户，因此只在首次升级后迁移一次，
     * 之后保留迁移标记，避免后续账号再次读到这批数据。
     */
    fun migrateLegacy(userId: Long) {
        if (userId <= 0L) return
        synchronized(legacyMigrationLock) {
            val root = File(context.filesDir, ROOT_DIR)
            val marker = File(root, ".legacy_migrated")
            if (marker.exists()) return
            val legacyFiles = datedFiles(root)
            if (legacyFiles.isEmpty()) {
                runCatching { root.mkdirs(); marker.writeText(userId.toString()) }
                return
            }
            val targetDir = dirFor(userId)
            runCatching {
                targetDir.mkdirs()
                legacyFiles.forEach { source ->
                    val target = File(targetDir, source.name)
                    if (!target.exists()) {
                        source.copyTo(target, overwrite = false)
                    }
                    source.delete()
                }
                marker.writeText(userId.toString())
            }
        }
    }

    /**
     * 存档当日推荐。
     *
     * 同一天重复写入会覆盖 —— 界面下拉刷新拿到的是同一批内容，
     * 覆盖能避免同一天出现多份记录。
     *
     * @return 是否真的写入（空列表或非法日期不写，避免产生无效历史条目）
     */
    fun save(songs: List<Song>, userId: Long, date: String = today()): Boolean {
        if (songs.isEmpty() || userId <= 0L) return false
        val target = fileFor(userId, date) ?: return false
        val dir = target.parentFile ?: return false
        val entry = DailyEntry(
            date = date,
            savedAt = System.currentTimeMillis(),
            songs = songs.map { song ->
                StoredSong(
                    id = song.id,
                    name = song.name,
                    artists = song.artists.map { StoredArtist(it.id, it.name) },
                    albumName = song.album?.name.orEmpty(),
                    coverUrl = song.coverUrl,
                    duration = song.duration,
                )
            },
        )
        return runCatching {
            dir.mkdirs()
            // 先写临时文件再原子替换，避免进程在写入途中被杀后留下半截 JSON。
            val temp = File(dir, ".$date.${System.nanoTime()}.tmp")
            try {
                temp.writeText(json.encodeToString(entry))
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                    temp.delete()
                }
            } finally {
                temp.delete()
            }
            prune(dir)
            true
        }.getOrDefault(false)
    }

    /** 读某天的推荐；文件损坏或不存在都返回 null（历史页显示"没有记录"即可）。 */
    fun load(userId: Long, date: String): DailyEntry? = runCatching {
        if (userId <= 0L) return null
        val file = fileFor(userId, date) ?: return null
        if (!file.exists()) return null
        json.decodeFromString<DailyEntry>(file.readText())
    }.getOrNull()

    /** 已有存档的日期，新的在前。 */
    fun listDates(userId: Long): List<String> =
        if (userId > 0L) datesIn(dirFor(userId)) else emptyList()

    /** 删掉超出保留期的旧记录。日期是 `yyyy-MM-dd`，字典序即时间序。 */
    private fun prune(dir: File) {
        runCatching {
            val dates = datesIn(dir)
            dates.drop(HISTORY_DAYS).forEach { File(dir, "$it.json").delete() }
        }
    }
}

/** 存档 → 可播放的 [Song]。 */
fun DailyRecommendStore.StoredSong.toSong(): Song = Song(
    id = id,
    name = name,
    artists = artists.map { Artist(id = it.id, name = it.name) },
    album = Album(name = albumName, picUrl = coverUrl),
    duration = duration,
)
