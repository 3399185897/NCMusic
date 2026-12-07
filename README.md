<div align="center">

<img src="assets/brand/ncmusic-mark.svg" width="104" alt="云音 NCMusic 图标">

# 云音 NCMusic

**把「今天听什么」重新做成一屏之内的事。**

网易云音乐第三方 Android 客户端，以 Material 3 Expressive 为骨架，
用大标题、圆润容器、封面取色和克制的动效组织每一次播放。

<br>

[![下载 v1.5.0](https://img.shields.io/badge/下载-v1.5.0-D13030?style=for-the-badge&logo=android&logoColor=white)](https://github.com/3399185897/NCMusic/releases/tag/v1.5.0)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#开始使用)
[![GPL-3.0](https://img.shields.io/badge/GPL-3.0-2465D8?style=for-the-badge)](LICENSE)

<br>

<img src="screenshots/v1.5-home.jpg" width="260" alt="推荐首页">
<img src="screenshots/v1.5-daily-history.jpg" width="260" alt="历史每日推荐">
<img src="screenshots/v1.5-player.jpg" width="260" alt="沉浸播放器">

</div>

---

## 这不是另一个播放器外壳

云音从「今天听什么」出发，把推荐、搜索、播放和歌词串成一条连续路径。
你不需要在层叠的页面里寻找入口，首页已经给出最可能想听的内容。

| 打开就听 | 找到想听的 | 沉浸其中 |
| :---: | :---: | :---: |
| **每日推荐**<br>每天 06:00 换批，最近 30 个批次可以回看。 | **发现与搜索**<br>歌曲、歌单、歌手和排行榜共用一套搜索体验。 | **播放器与歌词**<br>封面决定氛围，歌词跟随当前句，控件只在需要时出现。 |
| **私人雷达**<br>随账号口味变化，不重复推荐歌单。 | **听歌识曲**<br>听见一首歌，直接从结果开始播放。 | **桌面歌词**<br>离开应用后，歌词仍可悬浮、拖动与锁定。 |
| **播放全部**<br>列表即队列，单曲与整组播放语义一致。 | **本地音乐**<br>设备曲库和下载内容与在线内容放在一起。 | **播放记忆**<br>重新打开应用，仍从上次那首歌继续。 |

## 一条路径，四个画面

<table>
<tr>
<td width="25%" valign="top">

### 01 · 推荐

大标题先告诉你今天是哪一天。每日推荐卡给出当天的完整歌单，雷达与推荐歌单继续向下延伸。

</td>
<td width="25%" valign="top">

### 02 · 回看

日期轴固定展示最近 30 个推荐批次。有记录、无记录和当天状态使用同一套视觉语言。

</td>
<td width="25%" valign="top">

### 03 · 播放

封面主色同时影响背景、歌词和控件。播放、暂停、上一曲、下一曲和喜欢保持单手可达。

</td>
<td width="25%" valign="top">

### 04 · 歌词

当前句高亮，翻译跟随原文。手动滑动后暂停自动定位，稍后自然恢复。

</td>
</tr>
</table>

## 界面导览

<table>
<tr>
<td width="50%" valign="top">

<img src="screenshots/v1.5-home.jpg" width="100%" alt="推荐首页">

**推荐首页**

Expressive 大标题、可切换的每日推荐、雷达轮播和推荐歌单形成一条连续的浏览路径。

</td>
<td width="50%" valign="top">

<img src="screenshots/v1.5-daily-history.jpg" width="100%" alt="历史每日推荐">

**历史每日推荐**

横向日期轴负责回看，播放全部负责立刻开始。记录仅保存在当前设备，并按账号隔离。

</td>
</tr>
<tr>
<td width="50%" valign="top">

<img src="screenshots/v1.5-player.jpg" width="100%" alt="沉浸播放器">

**沉浸播放器**

封面、歌词预览、歌曲信息和播放控制共享一张色板，音质档位直接显示在封面之上。

</td>
<td width="50%" valign="top">

<img src="screenshots/v1.5-discover.jpg" width="100%" alt="发现与搜索">

**发现与搜索**

热搜词提供即时入口，排行榜承接浏览需求，搜索结果可在歌曲、歌单和歌手之间切换。

</td>
</tr>
<tr>
<td width="50%" valign="top">

<img src="screenshots/v1.5-library.jpg" width="100%" alt="我的音乐">

**我的音乐**

资料、喜欢、听歌统计、最近播放、本地音乐和自建歌单使用色彩磁贴分区。

</td>
<td width="50%" valign="top">

<img src="screenshots/v1.5-settings.jpg" width="100%" alt="设置">

**设置**

外观、主页组件、启动页、音质、播放增强和定时关闭按使用频率组织。

</td>
</tr>
<tr>
<td width="50%" valign="top">

<img src="screenshots/v1.5-theme.jpg" width="100%" alt="主题设置">

**主题设置**

真实主页的等比预览让配色变化立即可见，Monet、自选色、默认配色与明暗模式互不干扰。

</td>
<td width="50%" valign="top">

<img src="screenshots/v1.5-empty-state.jpg" width="100%" alt="无历史记录的空状态">

**空状态**

单色云朵与独立声波柱构成品牌化的空状态，文案直接说明为什么没有内容。

</td>
</tr>
</table>

## 设计语言

<table>
<tr>
<td width="33%" valign="top">

### 大标题，不是小标签

页面用日期、歌名和统计数字建立层级。信息先被看见，再被点击。

</td>
<td width="33%" valign="top">

### 圆润，但有秩序

卡片、磁贴、底栏和悬浮岛使用不同圆角与容器色，层级依靠形状和色彩区分。

</td>
<td width="33%" valign="top">

### 动效服务于方向

页面沿共享轴移动，播放器自底部展开，歌词轻量上浮。系统关闭动画后立即切换。

</td>
</tr>
</table>

主题可以跟随壁纸、跟随封面，也可以完全由你决定。

- **Monet**：使用系统壁纸生成整套配色。
- **自选主题色**：从颜色种子派生完整色板。
- **应用默认**：使用云音内置配色。
- **明暗与纯黑**：浅色、深色和 AMOLED 纯黑独立切换。
- **封面取色**：播放器与悬浮岛跟随当前歌曲。

## 声音也不被忽略

播放不只是「点下去有声音」。云音把音质、输出和听感放进同一个设置体系。

- 六档音质，从标准到超清母带。
- 十段均衡器与响度增强。
- 切歌淡入淡出。
- USB 音频设备独占输出。
- 硬解与软解切换。
- 睡眠定时与自定义停止时间。

## v1.5.0 的变化

这一版把重点放在每日推荐、页面动效和状态稳定性上。

- 每日推荐历史扩展为最近 30 个推荐批次，并遵循每天 06:00 换批。
- 无历史日期使用新的单色声波云空状态。
- 页面转场统一为 Material 3 shared-axis。
- 主题设置使用真实主页等比预览。
- 搜索、账号切换与启动预取的状态逻辑更加稳定。

完整版本记录见 [CHANGELOG.md](CHANGELOG.md)，构建与下载地址见 [v1.5.0 Release](https://github.com/3399185897/NCMusic/releases/tag/v1.5.0)。

## 开始使用

### 安装

1. 前往 [v1.5.0 Release](https://github.com/3399185897/NCMusic/releases/tag/v1.5.0)。
2. 下载 `NCMusic-v1.5.0.apk`。
3. 允许当前文件管理器安装未知来源应用。
4. 打开云音并登录网易云账号。

### 从源码构建

需要 JDK 17 和 Android SDK 36。

```bash
git clone https://github.com/3399185897/NCMusic.git
cd NCMusic
./gradlew assembleRelease
```

Windows：

```powershell
.\gradlew.bat assembleRelease --console=plain
```

APK 输出到 `app/build/outputs/apk/release/app-release.apk`。Release 构建默认开启 R8 代码与资源收缩。

如需使用自己的签名，在仓库根目录的 `local.properties` 中添加：

```properties
RELEASE_STORE_FILE=你的签名文件.jks
RELEASE_STORE_PASSWORD=***
RELEASE_KEY_ALIAS=***
RELEASE_KEY_PASSWORD=***
```

未配置发布密钥时，项目会使用 debug 签名完成本地构建。

## 技术构成

| 层 | 选型 |
| :--- | :--- |
| 界面 | Jetpack Compose、Material 3 Expressive、Navigation Compose |
| 播放 | Media3 ExoPlayer、MediaSession |
| 网络 | 自建 DirectApi，封装网易云接口 |
| 数据 | DataStore、内存缓存、本地每日推荐存档、Coil |
| 构建 | Kotlin、Gradle、AGP、R8 |
| 架构 | 单 Activity、Compose Navigation、常驻页面 Pager |

## 数据边界

- 每日推荐历史保存在当前设备的应用私有目录。
- 历史记录按网易云账号 ID 隔离，最多保留最近 30 个推荐批次。
- 应用不包含统计 SDK。
- 登录 Cookie 与偏好设置仅保存在本机。

## 致谢

- 启动动画机制参考 [FluxDown](https://github.com/zerx-lab/FluxDown) 的 `LaunchReveal`。
- 界面语言参考 Material 3 Expressive、Pixel UI 与 SukiSU-Ultra。
- 感谢所有提交 Issue、反馈问题和参与测试的用户。

## 免责声明

本项目仅供学习、研究与个人使用。音乐内容及商标版权归网易云音乐及相应权利人所有，本项目与其不存在隶属关系。请勿用于商业用途。项目使用非公开接口，可能因服务端调整而失效。如权利人认为内容侵权，请通过 Issue 联系，维护者将及时处理。

## 开源许可

[GPL-3.0](LICENSE) © 2026 Canelé (3399185897)

<div align="center">

**如果云音陪你听完了今天，欢迎点一个 Star。**

</div>
