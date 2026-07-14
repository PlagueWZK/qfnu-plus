# QFNU-Plus

曲阜师范大学教务助手 — 前端 Vue 3 + 后端 Spring Boot，通过 [qfnu-java-api](https://github.com/PlagueWZK/qfnu-java-api) SDK 代理访问强智教务系统。

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3, Vite 8, Vue Router 4 |
| 后端 | Spring Boot 4.1, Java 25, Maven |
| SDK | qfnu-java-api (OkHttp + Jsoup + Tesseract OCR) |

## 快速开始

### 环境要求

- **JDK 25**
- Node.js ≥ 22.18
- `qfnu-java-api` 已安装到本地 Maven 仓库（首次需从源码执行 `mvn install -DskipTests`）

### 1. 安装 SDK（首次）

```bash
git clone https://github.com/PlagueWZK/qfnu-java-api.git
cd qfnu-java-api
mvn install -DskipTests
```

SDK 安装到本地 Maven 仓库后，无需保留源码目录。

### 2. 启动后端

```bash
cd qfnu-plus-backend
set JAVA_HOME=C:\Dev\Java\jdk-25.0.2
mvnw spring-boot:run
```

后端运行在 `http://localhost:8080`。

### 3. 启动前端

```bash
cd qfnu-plus-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`，已配置代理将 `/api` 请求转发到后端。

## 项目结构

```
qfnu-plus/
├── qfnu-plus-backend/          # Spring Boot 后端
│   └── src/main/java/.../
│       ├── config/             # TokenStore, WebConfig
│       ├── context/            # ClientContext (ThreadLocal)
│       ├── controller/         # AuthController, InfoController
│       ├── handler/            # GlobalExceptionHandler
│       ├── interceptor/        # AuthInterceptor
│       ├── model/              # Result, DTO
│       └── service/            # AuthService, InfoService + impl
├── qfnu-plus-frontend/         # Vue 3 前端
│   └── src/
│       ├── api/                # fetch 封装（自动带 token）
│       ├── router/             # /login, /home 路由 + 鉴权守卫
│       └── views/              # LoginView, HomeView
└── docs/
    └── API.md                  # 接口文档
```

## 架构

```
浏览器 ←→ Vite(:5173) ←proxy→ Spring Boot(:8080) ←SDK→ 教务系统
```

- **会话管理**: 登录后后端生成 UUID token，存在 `ConcurrentHashMap<String, QFNUClient>` 内存中。前端存 `localStorage`，后续请求带 `Authorization: Bearer <token>`。
- **认证拦截**: `AuthInterceptor` 拦截除 `/api/v1/login` 外的所有请求，验证 token。
- **异常处理**: `@RestControllerAdvice` 全局兜底，Controller 层无需 try-catch。

## API

| 方法 | 路径 | 认证 | 说明 |
|------|------|:--:|------|
| POST | `/api/v1/login` | | 登录，返回 token |
| POST | `/api/v1/logout` | ✅ | 登出 |
| GET | `/api/v1/info/student` | ✅ | 学生信息 |
| GET | `/api/v1/info/notifications` | ✅ | 通知列表 |

详细文档见 [docs/API.md](docs/API.md)。

## 许可证

[MIT](LICENSE)
