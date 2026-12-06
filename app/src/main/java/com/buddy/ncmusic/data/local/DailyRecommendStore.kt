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

    private val dir: File by lazy {
        File(context.filesDir, "daily_recommend").apply { mkdirs() }
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        /** 最多保留的天数 */
        private const val KEEP_DAYS = 30

        private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        /** 今天（本地时区）。接口每天 6:00 换批，这里按自然日归档，足够用。 */
        fun today(): String = dateFormat().format(Date())

        /** 把 `2026-12-06` 显示成 `12月6日 周日` */
        fun displayDate(date: String): String = runCatching {
            val parsed = dateFormat().parse(date) ?: return date
            val md = SimpleDateFormat("M月d日", Locale.CHINA).format(parsed)
            val week = SimpleDateFormat("EEE", Locale.CHINA).format(parsed)
            "$md $week"
        }.getOrDefault(date)
    }

    /**
     * 存档当日推荐。
     *
     * 同一天重复写入会覆盖 —— 界面下拉刷新拿到的是同一批内容，
     * 覆盖能避免同一天出现多份记录。
     *
     * @return 是否真的写入（空列表不写，避免"当天没推歌"也占一个历史条目）
     */
    fun save(songs: List<Song>, date: String = today()): Boolean {
        if (songs.isEmpty()) return false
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
            File(dir, "$date.json").writeText(json.encodeToString(entry))
            prune()
            true
        }.getOrDefault(false)
    }

    /** 读某天的推荐；文件损坏或不存在都返回 null（历史页显示"没有记录"即可）。 */
    fun load(date: String): DailyEntry? = runCatching {
        val file = File(dir, "$date.json")
        if (!file.exists()) return null
        json.decodeFromString<DailyEntry>(file.readText())
    }.getOrNull()

    /** 已有存档的日期，新的在前。 */
    fun listDates(): List<String> = runCatching {
        dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".json") }
            ?.map { it.name.removeSuffix(".json") }
            ?.sortedDescending()
            ?: emptyList()
    }.getOrDefault(emptyList())

    /** 删掉超出保留期的旧记录。日期是 `yyyy-MM-dd`，字典序即时间序。 */
    private fun prune() {
        runCatching {
            val dates = dir.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".json") }
                ?.map { it.name.removeSuffix(".json") }
                ?.sortedDescending()
                ?: return
            dates.drop(KEEP_DAYS).forEach { File(dir, "$it.json").delete() }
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
