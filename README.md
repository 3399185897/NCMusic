<div align="center">

# 云音 NCMusic

**为 Android 打造的网易云音乐第三方客户端**

Jetpack Compose · Material 3 Expressive · Media3

[![Release](https://img.shields.io/github/v/release/3399185897/NCMusic?display_name=tag&label=Release&color=0b57d0)](https://github.com/3399185897/NCMusic/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#兼容性)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)](#技术栈)
[![Compose](https://img.shields.io/badge/Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](#技术栈)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue)](LICENSE)

[下载最新版本](https://github.com/3399185897/NCMusic/releases/latest) · [问题反馈](https://github.com/3399185897/NCMusic/issues)

<img src="screenshots/v1.5-home.jpg" width="330" alt="云音 NCMusic 推荐首页">

</div>

## v1.5.0 更新

- 每日推荐历史扩展为最近 30 个推荐批次，按账号隔离，并遵循每天 06:00 换批规则。
- 恢复原始波浪进度条，已播放段显示波浪，未播放段保持直线，暂停时波浪自然摊平。
- 修正无历史日期的空状态图标，改为单色云朵与独立声波柱。
- 统一 Material 3 shared-axis 页面转场，并完整响应系统“移除动画”设置。
- 主题设置使用真实主页等比预览，搜索状态、账号切换和启动预取逻辑进一步稳定。

完整构建与更新说明见 [v1.5.0 Release](https://github.com/3399185897/NCMusic/releases/tag/v1.5.0)。

## 界面预览

以下截图来自 `v1.5.0` 的 MuMu 模拟器验收版本。

| 推荐首页 | 历史每日推荐 |
| :---: | :---: |
| <img src="screenshots/v1.5-home.jpg" width="320" alt="推荐首页"> | <img src="screenshots/v1.5-daily-history.jpg" width="320" alt="历史每日推荐"> |
| **每日推荐与私人雷达**<br><sub>Expressive 大标题、可切换推荐卡片，以及随账号变化的雷达与推荐歌单。</sub> | **最近 30 个推荐批次**<br><sub>按日期回看每日推荐，明确展示有无记录，并支持整组播放。</sub> |

| 沉浸播放器 | 发现与搜索 |
| :---: | :---: |
| <img src="screenshots/v1.5-player.jpg" width="320" alt="沉浸播放器"> | <img src="screenshots/v1.5-discover.jpg" width="320" alt="发现与搜索"> |
| **封面取色与原版波形**<br><sub>歌词、音质标记和播放控制集中在同一空间，播放段以波浪线表达。</sub> | **热门搜索与排行榜**<br><sub>歌曲、歌单、歌手统一搜索，热门词和多类榜单提供快速入口。</sub> |

| 我的音乐 | 设置 |
| :---: | :---: |
| <img src="screenshots/v1.5-library.jpg" width="320" alt="我的音乐"> | <img src="screenshots/v1.5-settings.jpg" width="320" alt="设置"> |
| **资料、统计与本地曲库**<br><sub>我喜欢的音乐、累计听歌、最近播放、本地音乐和自建歌单集中管理。</sub> | **分组式 Material 3 设置**<br><sub>外观、主页组件、启动页、音质、播放增强和定时关闭分区清晰。</sub> |

| 主题设置 | 空状态 |
| :---: | :---: |
| <img src="screenshots/v1.5-theme.jpg" width="320" alt="主题设置"> | <img src="screenshots/v1.5-empty-state.jpg" width="320" alt="历史空状态"> |
| **所见即所得的主题预览**<br><sub>用真实主页等比缩小后预览 Monet、自选色、默认配色、明暗与纯黑效果。</sub> | **统一、克制的空状态**<br><sub>单色云朵轮廓与独立声波柱组合，清楚说明当前日期没有历史记录。</sub> |

## 主要功能

**账号与登录**

- 支持二维码、手机号密码、短信验证码和 Cookie 登录。
- 每日推荐、雷达、推荐歌单等账号内容在切换账号后隔离刷新。

**播放与队列**

- Media3 ExoPlayer 后台播放、通知栏控制与媒体会话。
- 标准、较高、极高、无损、Hi-Res、超清母带六档音质选择。
- 顺序、列表、单曲、随机播放，以及播放队列和睡眠定时。
- 播放器封面动态取色，原版波浪进度条支持点击与拖动 seek。

**歌词与听歌体验**

- 全屏滚动歌词、逐行高亮、翻译同步和自动定位。
- 桌面悬浮歌词支持拖动、配色和锁定。
- 十段均衡器、响度增强、切歌淡入淡出、USB 独占输出与解码模式切换。

**发现与音乐库**

- 每日推荐、私人雷达、推荐歌单、热门搜索和排行榜。
- 歌曲、歌单、歌手三类搜索结果统一管理。
- 我喜欢的音乐、最近播放、本地音乐、自建歌单和听歌统计。
- 听歌识曲、歌曲下载、收藏和分享。

**外观与动效**

- Material 3 Expressive 组件、药丸悬浮底栏和悬浮播放岛。
- Monet 壁纸取色、自选主题色、应用默认配色、深色模式与 AMOLED 纯黑。
- 自定义背景、悬浮岛间距和真实主页主题预览。
- Navigation Compose shared-axis 转场、播放器上滑转场和歌词轻量上浮。
- 同时响应系统动画、窗口动画和转场动画缩放，减少动态效果时自动降级。

## 下载与安装

从 [Releases](https://github.com/3399185897/NCMusic/releases/latest) 下载最新 APK，安装前需允许当前文件管理器安装未知来源应用。

Release 同时提供：

- `NCMusic-v1.5.0.apk`，可直接安装的应用包。
- `NCMusic-v1.5.0-source.zip`，对应标签的完整源码快照。
- GitHub 自动生成的 `Source code (zip)` 与 `Source code (tar.gz)`。

## 兼容性

| 项目 | 要求 |
| :--- | :--- |
| 系统 | Android 8.0（API 24）及以上 |
| 构建 | JDK 17、Android SDK 36 |
| 网络 | 首次登录及在线播放需要网络 |
| 存储 | 下载、缓存与封面会占用本地空间 |

## 本地构建

```bash
git clone https://github.com/3399185897/NCMusic.git
cd NCMusic
./gradlew assembleRelease
```

Windows：

```powershell
.\gradlew.bat assembleRelease --console=plain
```

默认 Release 开启 R8 代码与资源收缩。APK 输出到：

```text
app/build/outputs/apk/release/app-release.apk
```

如需使用自己的签名，在仓库根目录的 `local.properties` 中添加：

```properties
RELEASE_STORE_FILE=你的签名文件.jks
RELEASE_STORE_PASSWORD=***
RELEASE_KEY_ALIAS=***
RELEASE_KEY_PASSWORD=***
```

未配置发布密钥时，项目会使用 debug 签名完成本地构建，方便直接体验。

## 技术栈

| 层 | 选型 |
| :--- | :--- |
| UI | Jetpack Compose、Material 3 Expressive、Navigation Compose |
| 播放 | Media3 ExoPlayer、MediaSession、自建 DirectApi |
| 数据 | DataStore、内存缓存、本地每日推荐存档、Coil |
| 构建 | Kotlin、Gradle、AGP、R8 代码与资源收缩 |
| 架构 | 单 Activity、Compose Navigation、常驻页面 Pager |

## 数据与隐私

- 每日推荐历史保存在当前设备的应用私有目录，不额外上传到第三方服务器。
- 历史记录按网易云账号 ID 隔离，最多保留最近 30 个推荐批次。
- 应用不包含统计 SDK，登录 Cookie 与偏好设置仅保存在本机。

## 致谢

- 启动动画机制参考 [FluxDown](https://github.com/zerx-lab/FluxDown)（Apache-2.0）的 `LaunchReveal`。
- 界面语言参考 Material 3 Expressive、Pixel UI 与 SukiSU-Ultra。
- 感谢所有提交 Issue、反馈问题和参与测试的用户。

## 免责声明

本项目仅供学习、研究与个人使用。音乐内容及商标版权归网易云音乐及相应权利人所有，本项目与其不存在隶属关系。请勿用于商业用途。项目使用非公开接口，可能因服务端调整而失效。如权利人认为内容侵权，请通过 Issue 联系，维护者将及时处理。

## 开源许可

[GPL-3.0](LICENSE) © 2026 Canelé (3399185897)

<div align="center">

**如果这个项目对你有帮助，欢迎点一个 Star。**

</div>
