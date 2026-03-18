<div align="center">

# 🐾 PetLink

**专为情侣打造的实时情绪共享桌面应用**

*让你的小宠物替你传递心情，无论相隔多远，都能感受到彼此的存在*

---

[![Platform](https://img.shields.io/badge/Platform-macOS-black?style=flat-square&logo=apple)](https://www.apple.com/macos/)
[![Tauri](https://img.shields.io/badge/Tauri-2.0-24C8D8?style=flat-square&logo=tauri)](https://tauri.app/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-6DB33F?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-8-ED8B00?style=flat-square&logo=openjdk)](https://www.java.com/)
[![Rust](https://img.shields.io/badge/Rust-1.70+-CE422B?style=flat-square&logo=rust)](https://www.rust-lang.org/)
[![MySQL](https://img.shields.io/badge/MySQL-5.7+-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7.0+-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

<br/>

</div>

---

## ✨ 这是什么？

**PetLink** 是一款运行在 macOS 菜单栏的情侣情绪共享应用。通过可爱的像素风宠物形象，你和另一半可以随时告知对方自己的心情状态，发送戳一戳，甚至附上一句悄悄话 —— 无需打开手机，无需发送消息，一切都静静地藏在你的菜单栏里。

> "我在想你" "我在工作" "我在摸鱼" —— 小宠物都能帮你说。

---

## 🌟 核心功能

| 功能 | 说明 |
|------|------|
| 🎭 **情绪表达** | 6 种情绪状态（开心、困、工作中、想你、难过、吃饭中），每种都有独特像素动画 |
| 📝 **悄悄话** | 发送情绪时可附加最多 30 字的备注 |
| 👆 **戳一戳** | 一键戳对方，对方会立即收到通知 |
| 🐾 **菜单栏宠物** | tray 图标实时显示对方当前情绪的 emoji |
| ⚡ **实时同步** | 基于 WebSocket，情绪更新即时推送，无需刷新 |
| 🔗 **配对系统** | 生成 8 位配对码，分享给另一半即可建立专属连接 |

---

## 🎨 情绪一览

```
😊 开心     — 黄色小宠，蹦跳动画
😴 困了     — 蓝色小宠，呼吸动画 + zzz 气泡
💼 工作中   — 戴眼镜橙色小宠，左右摇晃
💕 想你     — 粉色小宠，爱心眼 + 心形漂浮
😢 难过     — 蓝色小宠，泪珠滑落
🍜 吃饭中   — 绿色小宠，进食动画
```

---

## 🛠️ 技术架构

```
┌─────────────────────────────────────────────────────┐
│                   macOS Menu Bar                    │
│  ┌─────────────────────────────────────────────┐   │
│  │         Tauri 2 Desktop App (Rust)          │   │
│  │   ┌─────────────┐   ┌───────────────────┐  │   │
│  │   │  index.html  │   │  WebSocket Client │  │   │
│  │   │  Canvas 动画 │   │  (auto-reconnect) │  │   │
│  │   └─────────────┘   └───────────────────┘  │   │
│  │   ┌─────────────────────────────────────┐  │   │
│  │   │    Tray Icon (macOS Private API)    │  │   │
│  │   └─────────────────────────────────────┘  │   │
│  └───────────────────┬─────────────────────────┘   │
└──────────────────────┼──────────────────────────────┘
                       │ HTTP + WebSocket
┌──────────────────────▼──────────────────────────────┐
│              Spring Boot Backend (Java 8)            │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────┐  │
│  │  REST API    │  │  WebSocket   │  │   CORS    │  │
│  │  /api/pair   │  │  Handler     │  │  Config   │  │
│  │  /api/emotion│  │  (实时推送)   │  │           │  │
│  │  /api/poke   │  └──────────────┘  └───────────┘  │
│  └──────┬───────┘                                    │
│         │                                            │
│  ┌──────▼───────┐  ┌──────────────────────────────┐ │
│  │   MySQL 5.7  │  │   Redis (24h 缓存 TTL)        │ │
│  │  pairs 表    │  │   最新情绪快速读取             │ │
│  │  emotions 表 │  └──────────────────────────────┘ │
│  └──────────────┘                                    │
└─────────────────────────────────────────────────────┘
```

### 技术栈

**桌面端**
- [Tauri 2](https://tauri.app/) — 基于 Rust 的轻量级桌面框架
- Rust + Tokio — 异步 WebSocket 连接、断线自动重连
- 原生 HTML5 Canvas — 像素风宠物动画渲染
- Tauri Store Plugin — 本地持久化存储（用户ID、配对ID）
- macOS Private API — 无缝菜单栏集成

**后端**
- Spring Boot 2.7 — REST API + WebSocket
- Spring Data JPA + Hibernate — ORM
- Spring Data Redis — 情绪状态缓存
- MySQL 5.7+ — 持久化数据存储

---

## 📦 项目结构

```
PetLink/
├── petlink-backend/                    # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/petlink/
│       ├── PetLinkApplication.java
│       ├── controller/
│       │   ├── PairController.java     # 配对接口
│       │   ├── EmotionController.java  # 情绪接口
│       │   └── PokeController.java     # 戳一戳接口
│       ├── service/
│       │   ├── PairService.java        # 配对逻辑
│       │   └── EmotionService.java     # 情绪 + Redis 缓存
│       ├── entity/
│       │   ├── Pair.java
│       │   └── EmotionRecord.java
│       ├── websocket/
│       │   └── PetLinkWebSocketHandler.java  # 实时消息推送
│       └── config/
│           ├── WebSocketConfig.java
│           └── CorsConfig.java
│
├── petlink-app/                        # Tauri 桌面应用
│   ├── src/
│   │   └── index.html                  # 全部 UI + Canvas 动画
│   └── src-tauri/
│       ├── Cargo.toml
│       ├── tauri.conf.json
│       └── src/
│           ├── main.rs                 # 程序入口 + Tray 初始化
│           ├── commands.rs             # Tauri IPC 命令
│           ├── tray.rs                 # 动态 Tray 图标更新
│           ├── websocket.rs            # WS 连接 + 指数退避重连
│           └── lib.rs
│
├── init.sql                            # 数据库初始化脚本
└── ws-test.html                        # WebSocket 调试工具
```

---

## 🚀 快速开始

### 环境要求

| 依赖 | 版本 | 用途 |
|------|------|------|
| JDK | 8 | 后端编译运行 |
| Maven | 3.6+ | 后端构建 |
| Rust | 1.70+ | 桌面端编译 |
| Node.js | 16+ | Tauri CLI |
| MySQL | 5.7+ | 数据持久化 |
| Redis | 6.0+ | 情绪状态缓存 |
| macOS | 12+ | 桌面端运行平台 |

---

### 第一步：初始化数据库

```bash
# 登录 MySQL 并执行初始化脚本
mysql -u root -p < init.sql
```

这将创建 `petlink` 数据库及以下表：

```sql
-- 配对表
pairs (id VARCHAR(8), user_a_id, user_b_id, created_at, paired_at)

-- 情绪记录表
emotion_records (id, pair_id, user_id, emotion, note, created_at)
```

---

### 第二步：启动后端

```bash
cd petlink-backend

# 修改数据库配置（如需要）
# 编辑 src/main/resources/application.yml

# 构建并启动
mvn clean package -DskipTests
java -jar target/petlink-backend-0.0.1-SNAPSHOT.jar
```

后端默认运行在 **http://localhost:8080**

**application.yml 关键配置：**

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/petlink
    username: root
    password: your_password   # ← 修改为你的密码

  data:
    redis:
      host: localhost
      port: 6379
```

---

### 第三步：启动桌面应用

```bash
cd petlink-app

# 开发模式（热重载）
cargo tauri dev

# 生产构建
cargo tauri build
# 产物位于: src-tauri/target/release/bundle/macos/PetLink.app
```

---

### 第四步：配对连接

1. 用户 A 打开 PetLink，点击「创建配对码」，获得一个 8 位码（如 `LOVE2026`）
2. 将配对码分享给另一半
3. 用户 B 打开 PetLink，点击「输入配对码」并填入
4. 配对成功！现在可以互相分享情绪了 🎉

---

## 📡 API 文档

### 配对接口

```
POST /api/pair/create
Body: { "userId": "uuid" }
Response: { "pairId": "XXXX", "status": "waiting" }

POST /api/pair/join
Body: { "pairId": "XXXX", "userId": "uuid" }
Response: { "success": true, "pairId": "XXXX" }

GET  /api/pair/{pairId}/status
Response: { "status": "waiting" | "paired" | "not_found" }
```

### 情绪接口

```
POST /api/emotion
Body: { "userId": "uuid", "pairId": "XXXX", "emotion": "happy", "note": "想你了" }
Response: { "success": true }

GET  /api/emotion/latest/{pairId}?userId=uuid
Response: { "emotion": "happy", "note": "想你了", "updatedAt": "2026-03-18T10:30:00" }
```

### 戳一戳接口

```
POST /api/poke
Body: { "userId": "uuid", "pairId": "XXXX" }
Response: { "success": true }
```

### WebSocket

```
连接地址: ws://localhost:8080/ws?userId={userId}&pairId={pairId}

服务端推送消息类型:
{ "type": "EMOTION_UPDATE", "emotion": "happy", "note": "...", "timestamp": "..." }
{ "type": "POKE", "timestamp": "..." }
{ "type": "PAIR_CONNECTED", "timestamp": "..." }
```

---

## ⚙️ WebSocket 重连机制

桌面端实现了指数退避自动重连，保证网络抖动时连接自动恢复：

```
初次断连 → 等待 2s 重连
再次失败 → 等待 4s
再次失败 → 等待 8s
再次失败 → 等待 16s
之后每次 → 最大等待 30s
```

---

## 🗺️ Roadmap

- [ ] Windows / Linux 支持
- [ ] 自定义宠物皮肤
- [ ] 情绪历史记录 & 统计
- [ ] 更多情绪类型
- [ ] 离线消息推送（APNs / FCM）
- [ ] 云端部署一键脚本
- [ ] 多语言支持（English / 日本語）

---

## 🤝 贡献

欢迎 PR 和 Issue！如果你有好玩的想法或发现了 Bug，请：

1. Fork 本仓库
2. 创建你的 feature 分支 (`git checkout -b feat/amazing-feature`)
3. 提交改动 (`git commit -m 'feat: add amazing feature'`)
4. 推送分支 (`git push origin feat/amazing-feature`)
5. 打开 Pull Request

---

## 📄 License

本项目基于 [MIT License](LICENSE) 开源。

---

<div align="center">

用 ❤️ 为另一半而做

如果这个项目让你会心一笑，欢迎点个 ⭐

</div>
