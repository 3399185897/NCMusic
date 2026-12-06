package com.buddy.ncmusic.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

/**
 * 歌曲。网易云不同接口字段命名不一致（ar/al 与 artists/album 并存），
 * 通过 @JsonNames 统一兼容。
 */
@Serializable
data class Song(
    val id: Long = 0,
    val name: String = "",
    @JsonNames("ar", "artists") val artists: List<Artist> = emptyList(),
    @JsonNames("al", "album") val album: Album? = null,
    /**
     * 时长（毫秒）。
     *
     * 网易云的列表接口用 `dt` 表示时长，只有少数接口才给 `duration` ——
     * 此前只映射 `duration`，导致绝大多数列表里 Song.duration 恒为 0：
     * 播放时看不出来（总时长由 ExoPlayer 上报），
     * 但"恢复上次播放"这类离线场景一暴露，进度条就成了 00:39 / 00:00。
     */
    @JsonNames("dt") val duration: Long = 0,
    val fee: Int = 0,
    val mv: Long = 0,
    // ============================================================
    // 各档位可用性
    //
    // 网易云不同接口给出的字段不一致：
    //  · `song/detail` 会给 `maxbr`（单一数值）
    //  · 其余接口通常只给 `h`/`m`/`l`/`sq`/`hr` 这组**档位对象**
    //
    // 因此两者都要收：只读 `maxbr` 会在多数列表场景下拿不到值，
    // 导致"音质限制"形同虚设。
    // ============================================================

    /** 服务端直接给出的最高码率（部分接口才有） */
    @JsonNames("maxbr") val maxBrRaw: Int = 0,

    val l: QualityInfo? = null,
    val m: QualityInfo? = null,
    val h: QualityInfo? = null,
    val sq: QualityInfo? = null,
    val hr: QualityInfo? = null,
    /** 本地文件路径（本地歌单歌曲专用；网络歌曲为空） */
    @kotlinx.serialization.Transient val localPath: String? = null,
) {
    /** 是否为本地歌曲 */
    val isLocal: Boolean get() = !localPath.isNullOrBlank()

    /** 艺人名，多个用 " / " 连接 */
    val artistNames: String
        get() = if (artists.isEmpty()) "未知艺人" else artists.joinToString(" / ") { it.name }

    /** 专辑封面地址 */
    val coverUrl: String
        get() = album?.picUrl.orEmpty()

    /**
     * 该曲目在服务端**可提供的最高码率**（bps）；`0` 表示未知。
     *
     * 取「显式 `maxbr`」与「各档位对象码率」的较大者 ——
     * 后者用于补全只给档位对象的接口。
     */
    val maxBr: Int
        get() = maxOf(
            maxBrRaw,
            l?.br ?: 0,
            m?.br ?: 0,
            h?.br ?: 0,
            sq?.br ?: 0,
            hr?.br ?: 0,
        )
}

/**
 * 单个音质档位的可用性信息。
 *
 * `br` 为码率（bps），`size` 为文件字节数 —— 网易云在歌曲对象里
 * 以 `h` / `m` / `l` / `sq` / `hr` 的形式给出。
 */
@Serializable
data class QualityInfo(
    val br: Int = 0,
    val size: Long = 0,
)

@Serializable
data class Artist(
    val id: Long = 0,
    val name: String = "",
    // 以下三项只在「搜索歌手」(type=100) 的结果里出现；
    // 歌曲里的 artists 列表只带 id/name，所以全部给默认值。
    /** 歌手头像 */
    val picUrl: String? = null,
    /** 专辑数 */
    val albumSize: Int = 0,
    /** 歌曲数 */
    val musicSize: Int = 0,
)

@Serializable
data class Album(
    val id: Long = 0,
    val name: String = "",
    @JsonNames("picUrl", "blurPicUrl", "coverImgUrl") val picUrl: String? = null,
)

/** 歌单中的歌曲 ID 占位（playlist/detail 只返回 id 列表，需另行拉取全量歌曲） */
@Serializable
data class TrackId(
    val id: Long = 0,
)
