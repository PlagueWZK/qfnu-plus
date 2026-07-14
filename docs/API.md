# QFNU-Plus API 文档

Base URL: `http://localhost:8080/api/v1`

---

## 通用说明

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `code` | int | `200` 成功，`500` 失败 |
| `message` | string | 提示信息 |
| `data` | object/null | 业务数据，成功时携带 |

### 认证方式

除登录接口外，所有接口需在请求头携带 token：

```
Authorization: Bearer <token>
```

---

## 接口列表

### 1. 登录

用学号密码换取访问令牌。

```
POST /api/v1/login
Content-Type: application/json
```

**请求体：**

```json
{
  "studentID": "2020123456",
  "password": "mypassword"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| `studentID` | string | ✅ | 学号 |
| `password` | string | ✅ | 教务系统密码 |

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": "550e8400-e29b-41d4-a716-446655440000"
}
```

`data` 为 UUID 格式的 token，后续请求需携带。

**失败响应：**

```json
{
  "code": 500,
  "message": "学号或密码错误",
  "data": null
}
```

---

### 2. 登出

销毁服务端持有的会话，token 立即失效。

```
POST /api/v1/logout
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

---

### 3. 获取学生信息

获取当前登录用户的基本信息。

```
GET /api/v1/info/student
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "name": "张三",
    "studentId": "2020123456",
    "academy": "网络空间安全学院",
    "major": "软件工程",
    "className": "2020级软件工程1班"
  }
}
```

`data` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `name` | string | 姓名 |
| `studentId` | string | 学号 |
| `academy` | string | 学院 |
| `major` | string | 专业 |
| `className` | string | 班级 |

---

### 4. 获取通知列表

获取教务系统的通知列表（含详情）。

```
GET /api/v1/info/notifications
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "12345",
      "linkContent": "查看详情",
      "title": "关于2024-2025学年第二学期选课通知",
      "publisher": "教务处",
      "datetime": "2025/07/15 14:30:00",
      "content": "各位同学：<br>2024-2025学年第二学期...",
      "html": "<div>...</div>",
      "loaded": true
    }
  ]
}
```

`data[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | string | 通知 ID |
| `title` | string | 标题 |
| `publisher` | string | 发布者 |
| `datetime` | string | 发布时间 |
| `content` | string | 通知正文（HTML） |
| `linkContent` | string | 链接文本 |
| `html` | string | 原始 HTML |
| `loaded` | boolean | 详情是否已加载 |
