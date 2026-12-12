# HX-CF-Drive Client（Android）

HX-CF-Drive 的第三方 **Android API 客户端**，使用 **Jetpack Compose** 编写。

> 注意：本仓库**只是一个客户端**，通过 HTTP 调用 HX-CF-Drive 服务端的 `/api/v1/*` 接口，不包含任何服务端代码、数据库结构或部署脚本。

服务端 [HX-CF-Drive](https://github.com/HengXin666/HX-CF-Drive) 是一个运行在 Cloudflare Worker 上的网盘服务（D1 存元数据 + Telegram 分片存文件），本项目只包含**客户端**。

> 本项目不预置任何服务器地址，也不包含服务端代码。使用前请自行部署服务端，或向服务端管理员索取地址与密钥，然后在 App 的「设置 → 服务端管理」中填写。

> 🤖 **AI 生成声明**：本项目的代码由 AI 编写生成，仓库的发布（源码推送、Release、标签）也由 AI 完成。人工负责提出需求、测试和验收。使用前请自行审查代码。

---

## 功能

### 文件
- 目录浏览、面包屑导航、下拉刷新
- 长按菜单：下载 / 复制直链 / 收藏 / 分享 / **信息** / 多选 / 重命名 / 删除
- **文件信息**：名称、类型、大小、创建时间、修改时间、到期时间、完整路径、节点 ID
- 搜索：按关键词搜索当前目录及其子目录（服务端限频 6 次/分钟）
- 多选批量：收藏、下载、删除

### 上传 / 下载
- 分片上传（19 MiB/片），支持 SHA-256 秒传
- 上传前本地缓存：只读一次源文件，边算哈希边落盘临时文件，分片阶段读本地缓存
- 多线程 Range 下载，线程数 **1–512 可手动输入**（默认 16）
- 实时进度与速度（指数平滑，不抖动）、暂停 / 继续、断点续传
- 下载完成后可直接分享文件到其它应用
- 可选 Gopeed 外部下载器（未安装时可回退内置下载器）

### 回收站
- 回收站列表、删除时间、到期时间
- 多选恢复 / 彻底删除，一键清空

### 收藏 / 分享
- 收藏列表、搜索、取消收藏
- 创建分享：访问密码、有效期、**下载次数上限**
- 分享信息：名称、大小、分享时间、到期时间、剩余天数、状态、下载次数、是否有密码
- 分享多选删除、一键复制分享链接

### 其它
- 多服务端配置与快速切换（密钥仅保存在本机）
- 存储统计：已用空间、文件数、文件夹数，支持手动刷新
- Material 3 大圆角主题，Android 12+ 跟随系统动态取色

## 技术栈

| 项目 | 版本 |
|---|---|
| 语言 | Kotlin 2.2.20 |
| UI | Jetpack Compose + Material 3 1.4.0 |
| 构建 | AGP 8.13.0 / Gradle 9.0.0 |
| compileSdk / targetSdk / minSdk | 36 / 34 / 24 |
| 混淆 | R8（release 开启 minify + shrinkResources） |
| 包名 | `com.hxcf.drive` |

## 构建

### 环境要求

- JDK 17
- Android SDK：platform 36、build-tools 35 及以上
- 无需 Android Studio，命令行即可

### 步骤

```bash
# 1. 指定 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 构建 release
./gradlew assembleRelease
```

产物：`app/build/outputs/apk/release/app-release.apk`（未配置签名时为 `app-release-unsigned.apk`）

### 签名

仓库**不包含签名密钥**，release 默认不签名。需要签名时二选一：

1. 在仓库根目录放 `release.keystore`，并设置环境变量：

```bash
export HXCF_STORE_PASSWORD=你的store密码
export HXCF_KEY_ALIAS=你的别名
export HXCF_KEY_PASSWORD=你的key密码
```

2. 构建完成后手动签名：

```bash
apksigner sign --ks release.keystore \
  --out app-signed.apk app-release-unsigned.apk
```

## 目录结构

```
app/src/main/
├── kotlin/com/hxcf/drive/
│   ├── MainActivity.kt      # 全部界面与业务逻辑（Compose，单文件）
│   └── TransferService.kt   # 前台保活服务
├── res/
│   ├── drawable/            # 自适应图标（前景 / 背景）
│   └── mipmap-*/            # 各密度启动图标
└── AndroidManifest.xml
```

## 接口兼容性

客户端实现遵循 HX-CF-Drive 的 `/api/v1/*` 接口：

| 功能 | 接口 |
|---|---|
| 目录 / 文件 | `/fs/list` `/fs/stat` `/fs/mkdir` `/fs/move` `/fs/copy` `/fs/delete` |
| 搜索 | `/fs/search` |
| 回收站 | `/fs/trash` `/fs/restore` `/fs/purge` `/fs/trash/empty` |
| 直链 | `/fs/link` `/fs/links` |
| 上传 | `/uploads` `/uploads/chunk` `/uploads/fold` `/uploads/commit` |
| 收藏 | `/fs/stars` `/fs/star` |
| 分享 | `/shares` |
| 容量统计 | `/admin/stats`（快照，可先 `/admin/maintenance` 触发重算） |

## 已知限制

- `/admin/stats` 是快照数据（默认 6 小时更新），App 会先尝试触发 `maintenance` 再查询；无管理员权限时回退到客户端遍历统计
- 通过 `/fs/link` 签名直链下载**不会**增加分享的下载次数，只有从分享页 `/s/<id>` 下载才会计数
- 搜索接口限频 6 次/分钟，输入过快可能返回 429
- Gopeed 为外部应用，交给它之后 App 无法获取真实进度

## 许可证

[MIT](LICENSE)

## 免责声明

本项目为个人学习与自用工具，与服务端项目作者无隶属关系。请遵守当地法律法规以及服务端所在平台的使用条款，不要用于存储或传播违法违规内容。
