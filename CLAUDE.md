# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

QFNU-Plus 是一个面向曲阜师范大学学生的教务助手 Web 应用。后端作为中间层，前端请求后端 API，后端通过 `qfnu-java-api` SDK 代理调用学校教务系统（强智平台），返回结构化数据。

## 构建与运行

> [!IMPORTANT]
> 以下命令使用 **bash** 语法（`./mvnw`）。如果在 IDE 中点击运行，请确保终端是 **Git Bash**，而非 PowerShell。
> PowerShell 中需将 `./` 替换为 `.\`（如 `.\mvnw compile`），或用 Git Bash 打开终端。

### 前置条件

- `qfnu-java-api` 已安装到本地 Maven 仓库（`pom.xml` 依赖 `io.github.plaguewzk:qfnu-java-api:0.0.1-SNAPSHOT`）。
> SDK开发文档路径:C:\Projects\QFNU-Java-API\docs\DEVELOPER_GUIDE.md

### 后端

```bash
cd qfnu-plus-backend
./mvnw compile      # 编译
./mvnw spring-boot:run  # 启动（端口 8080）
```

### 前端

```bash
cd qfnu-plus-frontend
npm install        # 首次
npm run dev        # 开发服务器（端口 5173）
npm run build      # 生产构建
```

Vite 已配置代理：`/api` 请求自动转发到 `http://localhost:8080`，开发时只需访问 `localhost:5173`。

## 项目结构

```
qfnu-plus/
├── qfnu-plus-backend/     # Spring Boot 4.1.0 + Java 25
├── qfnu-plus-frontend/    # Vue 3 + Vite 8 + Vue Router
└── docs/API.md            # API 文档
```

## 后端架构

### 分层

```
controller → service → qfnu-java-api SDK → 教务系统
     ↑           ↑
     │           │
  ClientContext  TokenStore (ConcurrentHashMap)
  (ThreadLocal)  (token → QFNUClient)
```

### 会话管理

- **TokenStore** (`config/`): `ConcurrentHashMap<String, QFNUClient>`，登录时创建，登出时销毁。QFNUClient 持有教务系统的 cookie/session，由 SDK 的 `SessionInterceptor` 自动维护（过期重登）。
- **ClientContext** (`context/`): 静态 `ThreadLocal<QFNUClient>`，请求级持有。`AuthInterceptor` 在 `preHandle` 中从 Header 提取 Bearer token 查 TokenStore 后注入，`afterCompletion` 中清除（只清引用，不碰 TokenStore 中的对象）。
- **AuthInterceptor** (`interceptor/`): 拦截除 `/api/v1/login` 外的所有路径，无 token 或 token 无效返回 401。
- 密码不在后端存储/哈希，仅转发给教务系统做验证。

### 统一返回

`Result` record: `(int code, String message, Object data)`。
- `Result.success(data)` → `{ code: 200, message: "success", data: ... }`
- `Result.failure(msg)` → `{ code: 500, message: "...", data: null }`

### 异常处理

`GlobalExceptionHandler` (`handler/`): `@RestControllerAdvice` 统一拦截未处理异常，按类型分发（如 `InvalidCredentialsException` → "学号或密码错误"）。Controller 层不再写 try-catch。

### qfnu-java-api 关键 API

```java
QFNUClient client = QFNUClient.builder().account(id, password).build();
client.service(LoginService.class).autoLogin(10);     // 验证凭证
client.service(StudentService.class).getStudentInfo(); // 学生信息
client.service(NotificationService.class).getList();   // 通知列表
// 还有 GradeService, CourseService, ExamScheduleService 等
```

QFNUClient 构造是惰性的，登录由 `SessionInterceptor` 在首次 HTTP 请求时自动触发（含验证码 OCR 识别和自动重试）。

## 前端架构

- **路由**: hash 模式，`/login`（登录页）和 `/home`（主页面），鉴权守卫检查 localStorage 中是否有 token
- **API 层** (`src/api/index.js`): fetch 封装，自动携带 `Authorization: Bearer <token>`，401 自动跳登录页
- **页面**: `LoginView.vue`（登录表单）、`HomeView.vue`（个人信息卡片 + 通知列表 + 退出按钮）
- 通知渲染使用 `n.html` 字段（结构化 HTML），不是 `n.content`

## 接口一览

| 方法 | 路径 | 认证 | 说明 |
|------|------|:--:|------|
| POST | `/api/v1/login` | ❌ | 登录，返回 UUID token |
| POST | `/api/v1/logout` | ✅ | 登出，销毁客户端 |
| GET | `/api/v1/info/student` | ✅ | 学生基本信息 |
| GET | `/api/v1/info/notifications` | ✅ | 通知列表 |
