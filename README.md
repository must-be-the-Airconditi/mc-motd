<p align="center">
  <img src="assets/banner.svg" alt="mc-motd" width="880" />
</p>

<p align="center">
  <a href="https://github.com/must-be-the-Airconditi/mc-motd/actions/workflows/cli.yml"><img src="https://github.com/must-be-the-Airconditi/mc-motd/actions/workflows/cli.yml/badge.svg" alt="cli" /></a>
  <a href="https://github.com/must-be-the-Airconditi/mc-motd/releases"><img src="https://img.shields.io/github/v/release/must-be-the-Airconditi/mc-motd?include_prereleases&label=release&style=flat-square" alt="release" /></a>
  <img src="https://img.shields.io/badge/license-MIT-4a9e5c?style=flat-square" alt="license" />
  <img src="https://img.shields.io/badge/Node.js-18%2B-339933?style=flat-square&logo=nodedotjs&logoColor=white" alt="node" />
  <img src="https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="java" />
</p>

<p align="center">
  <b>简体中文</b> &nbsp;·&nbsp; <a href="README.en.md">English</a>
</p>

<p align="center">
  <a href="https://must-be-the-airconditi.github.io/mc-motd/">主页</a>
</p>

<p align="center">
  看 Minecraft <b>Java / 基岩版</b>服务器 MOTD 的小工具：命令行、本地网页版、桌面 GUI、Android 四种形态，<br />
  直接实现服务器列表 Ping（Server List Ping）协议，零运行时依赖。
</p>

> [!NOTE]
> 这个项目是 **vibe-coding** 出来的：代码和文档大部分由 AI 生成，作者负责提需求、review 和发布。
> 功能能跑、有测试、CI 全绿，但不保证实现精致；遇到奇怪的写法欢迎开 issue 吐槽。

<p align="center">
  <a href="https://keepandroidopen.org">
    <img src="assets/keep-android-open.svg" alt="Android will become a locked-down platform in September 2026 — keepandroidopen.org">
  </a>
</p>


---

<details>
<summary><b>目录</b></summary>

- [特性](#特性)
- [截图](#截图)
- [快速开始](#快速开始)
- [命令行](#命令行)
- [Shell 补全](#shell-补全)
- [网页版](#网页版)
- [桌面版 GUI](#桌面版-gui)
- [Android](#android)
- [连不上怎么办](#连不上怎么办)
- [离线自测](#离线自测)
- [项目结构](#项目结构)
- [协议备忘](#协议备忘)
- [发版约定](#发版约定)
- [许可](#许可)

</details>

## 特性

| | 能力 | 说明 |
| :---: | --- | --- |
| 🔌 | **直连协议** | 手写 SLP，1.7+ 现代协议 + 1.6 及以前自动回退 |
| 🎨 | **MOTD 渲染** | `§` 颜色码、`§x` 十六进制、粗体/斜体/下划线/删除线/乱码、JSON 组件嵌套 |
| 🌐 | **自动 SRV** | 没写端口时查 `_minecraft._tcp`，和游戏客户端行为一致 |
| 🖼 | **服务器图标** | 网页显示 favicon，桌面端显示成图标 |
| 🔀 | **代理** | `socks5://`、`socks4://`、`http(s)://` |
| 🎨 | **主题** | 跟随系统明暗，另带 Catppuccin Mocha / Latte 两套配色 |
| 💬 | **中英双语** | CLI 与网页版都能切中英文 |
| 🖥 | **三种形态** | 命令行、本地网页、Java 桌面端；另有 Android 客户端 |
| 🎮 | **双版本** | Java 版（TCP 25565）+ 基岩版（UDP 19132，RakNet） |
| 📦 | **零依赖** | CLI / 网页只用 Node 内置模块 |

## 截图

![网页版演示](assets/demo.gif)

| 网页版 | 桌面版 |
| :---: | :---: |
| <img src="screenshot.png" width="520" alt="web ui" /> | <img src="gui/screenshot.png" width="420" alt="desktop gui" /> |

### Catppuccin 主题

| 网页版 · Mocha | 网页版 · Latte |
| :---: | :---: |
| <img src="screenshot-mocha.png" width="420" alt="web ui mocha" /> | <img src="screenshot-latte.png" width="420" alt="web ui latte" /> |

| 桌面版 · Mocha | 桌面版 · Latte |
| :---: | :---: |
| <img src="gui/screenshot-mocha.png" width="400" alt="desktop gui mocha" /> | <img src="gui/screenshot-latte.png" width="400" alt="desktop gui latte" /> |

## 快速开始

命令行 / 网页版需要 Node.js ≥ 18（无需 `npm install`）：

```bash
node motd.js play.cubecraft.net
node motd.js play.cubecraft.net:25565 --timeout 8000
node motd.js localhost --proxy http://127.0.0.1:31181   # 走 DevSidecar / Clash 等
node motd.js play.cubecraft.net --lang en               # 英文输出
node motd.js --bedrock play.cubecraft.net               # 基岩版
node motd.js --web                                      # 网页版 → http://127.0.0.1:8720
```

也可以在 npm 上装（不用克隆仓库）：

```bash
npx mc-motd play.cubecraft.net          # 临时跑一次
npm i -g mc-motd && motd play.cubecraft.net   # 全局安装，直接 motd
```

也可以用 [Bun](https://bun.sh) 跑同一份代码（不用改任何东西）。冷启动更快、内存更省——本机实测：

| 运行时 | `--version` | 单次 Ping | 常驻内存（网页版） |
| :--- | ---: | ---: | ---: |
| Node 26 | 116 ms | 140 ms | ~66 MB |
| Bun 1.4 | **54 ms** | **71 ms** | **~28 MB** |

```bash
bun motd.js play.cubecraft.net   # 或者 bunx mc-motd
bun motd.js --web                # 网页版同样能跑（静态资源与 /api/ping 已验证）
bun test                         # 同一套测试，33 个全过
```

桌面版从 [Releases](https://github.com/must-be-the-Airconditi/mc-motd/releases) 下载对应安装包（自带运行时），
或者用 `portable.zip` / 通用 jar（需要 Java 17+ 与 JavaFX 21）：

```bash
java --module-path javafx --add-modules javafx.controls -jar mc-motd-gui.jar
```

想装成全局命令：

```bash
npm link          # 之后直接用 motd <地址>
```

## 命令行

```
mc-motd 1.6.0 — 看 Minecraft Java / 基岩版服务器的 MOTD

用法:
  motd <地址...> [选项]        查询服务器（可一次查多个）
  motd --web                  启动网页版

选项:
  --json           输出 JSON
  --timeout <ms>   超时时间，默认 5000
  --proxy <url>    走代理，如 http://127.0.0.1:31181 / socks5://127.0.0.1:7890
  --bedrock        查询基岩版服务器（UDP 19132）
  --no-srv         不解析 SRV 记录
  --no-legacy      现代协议失败时不回退旧版 Ping
  --no-color       关闭颜色（也支持 NO_COLOR 环境变量）
  --image[=proto]  在支持图片的终端显示服务器图标（kitty / iterm / none，默认自动检测）
  --no-image       不显示图标
  --lang <zh|en>   输出语言，默认跟随系统
  --web            启动网页版
  --port <n>       网页端口，默认 8720
  --host <h>       网页监听地址，默认 127.0.0.1
```

输出示例：

```
╭──────────────────────────────────────────────────────────────╮
│ play.cubecraft.net                             ▂▄ 196.2 ms │
│ ···························································· │
│                 ⏴ CᴜʙᴇCʀᴀꜰᴛ Gᴀᴍᴇꜱ [AS] ⏵                     │
│     NEW CUSTOM TRAILS, BEDWARS + PILLARS                     │
│                                                              │
│  742/5000 在线  ·  CubeCraft (769)                           │
│  目标 play.cubecraft.net:25565                               │
│  玩家 CubeCraft, Forums > cubecraft.net, …                   │
╰──────────────────────────────────────────────────────────────╯
```

JSON 模式方便接脚本：

```bash
node motd.js --json play.cubecraft.net | jq '.results[0].players'
```

## Shell 补全

仓库自带 zsh / bash / fish 补全脚本，一条命令装好，不需要 sudo：

```bash
bash completions/install.sh                 # 自动识别 zsh / bash / fish
bash completions/install.sh --shell fish    # 指定 shell
bash completions/install.sh --uninstall     # 卸载
```

脚本会挑对应的位置安装：

| 环境 | 装到哪 |
| --- | --- |
| oh-my-zsh | `$ZSH_CUSTOM/completions/_motd`（已在 `$fpath` 里，不用改配置） |
| 原生 zsh | `~/.zfunc/_motd`，并把 `fpath` 写进 `~/.zshrc`（插在 `compinit` 之前） |
| bash（有 bash-completion） | `~/.local/share/bash-completion/completions/motd` |
| bash（没有 bash-completion） | 在 `~/.bashrc` 里 source `motd.bash` |
| fish | `~/.config/fish/completions/motd.fish`（fish 启动时自动加载，不用改配置） |

重开终端后 `motd -<Tab>` 就能补全 `--bedrock`、`--lang` 等参数。用 npm 全局安装的话，补全文件在包里，路径换成 `bash "$(npm root -g)/mc-motd/completions/install.sh"` 即可。

补全里显示的说明文字也跟随语言，规则和 CLI 一致：`MC_MOTD_LANG` > `LC_ALL` > `LANG`，`en*` 用英文，其余（含 `zh_CN`）用中文。bash 的补全本身不显示说明文字，所以只有候选、没有语言问题。

## 网页版

界面支持中文 / English：右上角 `EN` / `中文` 切换，默认跟随浏览器语言，选择会记住（localStorage）。
地址框右边可以选 **Java / Bedrock**，基岩版走 UDP 19132；接口参数是 `edition=bedrock`。
报错信息由服务端按 `lang` 参数本地化，也会一起切换。

```bash
node motd.js --web            # 默认 http://127.0.0.1:8720
node motd.js --web --port 9000 --proxy socks5://127.0.0.1:7890
```

浏览器没有裸 TCP，所以页面通过本地 `/api/ping` 由 Node 发起连接：

```
GET /api/ping?address=play.cubecraft.net&timeout=5000&proxy=http://127.0.0.1:31181&lang=zh
```

服务只监听 `127.0.0.1`，带 40 次/分钟的限流和 20 秒结果缓存；查询过的地址存在浏览器 localStorage 里。

## 桌面版 GUI

JavaFX 原生窗口（Material 3 风格：跟随系统明暗，草绿主色），不是网页；一套源码跑 macOS / Windows / Linux / BSD，界面支持中文 / English（跟随系统语言，右上角可切换），地址框右侧可选 **Java / 基岩版**。

| 平台 | 下载 |
|---|---|
| Windows x64 | `mc-motd-*-windows-x64.zip`（解压运行 `mc-motd.exe`） |
| Linux x64 | `mc-motd-*-linux-x64.tar.gz` |
| macOS（Apple Silicon） | `mc-motd-*-macos-arm64.zip` 或 `mc-motd-<版本>.dmg`（内置运行时） |
| macOS（Intel）/ BSD / 其他 | `mc-motd-*-portable.zip`（自带 JavaFX 库，需 Java 17+）或 `mc-motd-gui.jar`（需 Java 17+ 与 JavaFX 21） |

安装包没有签名，首次打开会被系统拦一下：

- **macOS**：右键 → 打开；或者 `xattr -dr com.apple.quarantine /Applications/mc-motd.app`
- **Windows**：SmartScreen 里选“仍要运行”

macOS 的 `.dmg` / `.app` 只有 Apple Silicon（arm64），Intel Mac 用通用 jar。

功能：服务器卡片（favicon / 两行 MOTD / 人数 / 延迟信号条）、详情、玩家列表、原始 JSON、查询历史、代理输入框、Java / 基岩版切换。

从源码构建需要 JDK 17+。首次构建先下载 JavaFX（默认阿里云镜像，可用 `JAVAFX_MIRROR` 换源）：

```bash
bash gui/fetch-javafx.sh
bash gui/build.sh
java --module-path gui/.javafx/lib --add-modules javafx.controls -jar gui/dist/mc-motd-gui.jar
```

也可以直接用 `gui/launcher/mc-motd`（Windows 为 `mc-motd.bat`），它会在同目录找 `javafx/` 库。

想双击 jar 就开（类似 HMCL）：`bash gui/build.sh --fat` 会生成自带 JavaFX 的 `gui/dist/mc-motd-gui-fat.jar`，双击即可（需要 Java 17+）。

更多见 [gui/README.md](gui/README.md)。

## Android

`android/` 是一个原生 Kotlin 客户端（Material 3，支持跟随系统明暗 + Catppuccin Mocha / Latte、中英双语，Java 版与基岩版都能查）。构建与安装见 [android/README.md](android/README.md)；也可以直接用 Release 里的 `mc-motd-android.apk`。

## 连不上怎么办

- 服务器没开 / 端口错：确认地址和端口，默认 25565
- 国内网络到某些海外服（如 Hypixel）会直接超时：用代理，`--proxy` 或在网页请求里带 `proxy` 参数

## 离线自测

仓库里带了一个假服务器，可以完全不联网验证协议、渲染和网页：

```bash
node tools/mock-server.js            # 现代协议，25565
node tools/mock-server.js --legacy   # 旧版协议
node tools/mock-server.js --port 25566 --bot   # 两种都回

node motd.js localhost:25565
```

跑测试：

```bash
npm test        # node --test，27 个用例，覆盖 Java/基岩协议、解析、代理、i18n 和网页 API
```

## 项目结构

```
motd.js               CLI 入口（参数解析、终端渲染）
src/slp.js            SLP 协议：VarInt、分帧、现代/旧版 Ping、SRV
src/proxy.js          SOCKS5 / SOCKS4 / HTTP CONNECT 隧道
src/motd.js           聊天组件 & § 码解析、ANSI / 前端片段、结果规范化
src/i18n.js           服务端中英文案
src/bedrock.js        基岩版 RakNet 查询（UDP）
src/web.js            HTTP 服务 + /api/ping
public/               网页版前端（无构建步骤）
gui/                  桌面版（JavaFX，见 gui/README.md）
tools/mock-server.js  假服务器（含代码生成 favicon）
test/run.test.js      node:test 用例
test/bedrock.test.js  基岩版解析与本地 UDP 假服务器测试
assets/               仓库素材（banner 等）
CHANGELOG.md          版本变更记录
RELEASING.md          发版流程
.github/workflows/    cli（Node 测试/发布）+ gui（Java 打包）+ codeql
```

## 协议备忘

1. TCP 连上 `host:port`
2. 发 Handshake：`packetId=0x00`、协议号、地址、端口、nextState=1
3. 发 Status Request：`0x00`
4. 收 VarInt 长度前缀 + `packetId=0x00` + JSON（version / players / description / favicon）
5. 旧版：直接发 `0xFE 0x01`，收 `0xFF` + 长度 + UTF-16BE 字符串

## 发版约定

两条线独立发布，tag 前缀不同：

- **CLI / 网页版（Node）**：打 `cli-vX.Y.Z`，触发 `cli` 工作流，测试通过后自动发布 npm tarball
- **桌面 GUI（Java）**：打 `gui-vX.Y.Z`，触发 `gui` 工作流，自动打 Windows / Linux / macOS 安装包 + 通用 jar + portable 包

拆分前的旧 tag `v1.0.0`（CLI / 网页）和 `v1.1.0`（GUI）仍有效，作为历史版本保留。

具体步骤见 [RELEASING.md](RELEASING.md)，改动记录见 [CHANGELOG.md](CHANGELOG.md)。原则是**攒一批再发**，不按提交发版。

## 许可

MIT。

---

如果这个小工具帮到你，点个 ⭐ 能让更多人找到它。
