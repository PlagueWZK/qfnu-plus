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

---

### 5. 获取当前课表

获取当前学期默认课表。

```
GET /api/v1/info/courses
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "term": "2025-2026-2",
    "week": 1,
    "courses": [
      {
        "weekday": "星期一",
        "courseName": "软件工程",
        "weeks": "1-18",
        "section": "[03-04]",
        "location": "西联二多媒体教室301",
        "teacher": "李老师"
      }
    ],
    "note": "",
    "remark": ""
  }
}
```

`data` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `term` | string | 学期标识，格式 `YYYY-YYYY-N` |
| `week` | int | 周数，当前课表默认为 0 |
| `courses` | array | 课程列表 |
| `note` | string | 备注 |
| `remark` | string | 标记 |

`courses[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `weekday` | string | 星期（星期一 ~ 星期日） |
| `courseName` | string | 课程名称 |
| `weeks` | string | 周次范围（如 `1-18`） |
| `section` | string | 节次（如 `[03-04]`） |
| `location` | string | 上课地点 |
| `teacher` | string | 授课教师 |

---

### 6. 获取指定学期周课表

按学期和周数查询理论课表。

```
GET /api/v1/info/courses/{term}/{week}
Authorization: Bearer <token>
```

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `term` | string | 学期标识，格式 `YYYY-YYYY-N`（如 `2025-2026-2` 表示第二学期） |
| `week` | int | 周数（1 ~ 20） |

**成功响应（200）：**

与 [获取当前课表](#5-获取当前课表) 格式相同。

---

### 7. 获取成绩列表

获取全部课程成绩。

```
GET /api/v1/info/grades
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "serialNumber": "1",
      "startSemester": "2025-2026-1",
      "courseId": "CS301",
      "courseName": "软件工程",
      "groupName": "",
      "grade": "92",
      "gradeSymbol": "优",
      "credit": "3.0",
      "classHours": "48",
      "gradePointAverage": "4.0",
      "makeUpSemester": "",
      "assessmentMethod": "考试",
      "examinationNature": "正常考试",
      "courseAttributes": "必修",
      "courseNature": "专业课",
      "courseCategories": ""
    }
  ]
}
```

`data[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `serialNumber` | string | 序号 |
| `startSemester` | string | 开课学期 |
| `courseId` | string | 课程编号 |
| `courseName` | string | 课程名称 |
| `groupName` | string | 分组名称 |
| `grade` | string | 成绩（分数或等级） |
| `gradeSymbol` | string | 成绩符号（优/良/中/及格/不及格） |
| `credit` | string | 学分 |
| `classHours` | string | 课时 |
| `gradePointAverage` | string | 绩点 |
| `makeUpSemester` | string | 补考学期 |
| `assessmentMethod` | string | 考核方式（考试/考查） |
| `examinationNature` | string | 考试性质 |
| `courseAttributes` | string | 课程属性（必修/任选/公选） |
| `courseNature` | string | 课程性质（公共课/专业课等） |
| `courseCategories` | string | 课程类别 |

---

### 8. 获取成绩报告

获取完整成绩报告（含 GPA、平均分等统计）。

```
GET /api/v1/info/grades/report
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "queryCondition": "全部成绩",
    "totalCourseCount": 42,
    "totalCredits": 128.0,
    "averageCreditGradePoint": 3.52,
    "averageScore": 85.6,
    "grades": [ ... ]
  }
}
```

`data` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `queryCondition` | string | 查询条件描述 |
| `totalCourseCount` | int | 课程总数 |
| `totalCredits` | double | 总学分 |
| `averageCreditGradePoint` | double | 平均学分绩点 (GPA) |
| `averageScore` | double | 平均分 |
| `grades` | array | 成绩列表，结构同 [成绩列表](#7-获取成绩列表) |

---

### 9. 获取考试安排（本学期）

获取当前学期所有考试安排。

```
GET /api/v1/info/exams
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "index": "1",
      "campus": "曲阜校区",
      "session": "1",
      "courseId": "CS301",
      "courseName": "软件工程",
      "instructor": "李老师",
      "examTime": "2026-01-15 09:00-11:00",
      "examRoom": "综合楼301",
      "seatNumber": "12",
      "admissionNo": "20260115001",
      "remarks": "",
      "operation": ""
    }
  ]
}
```

`data[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `index` | string | 序号 |
| `campus` | string | 校区 |
| `session` | string | 场次 |
| `courseId` | string | 课程编号 |
| `courseName` | string | 课程名称 |
| `instructor` | string | 授课教师 |
| `examTime` | string | 考试时间 |
| `examRoom` | string | 考场 |
| `seatNumber` | string | 座位号 |
| `admissionNo` | string | 准考证号 |
| `remarks` | string | 备注 |
| `operation` | string | 操作 |

---

### 10. 获取考试安排（指定学期）

按学期查询考试安排。

```
GET /api/v1/info/exams/{term}
Authorization: Bearer <token>
```

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `term` | string | 学期标识，格式 `YYYY-YYYY-N`（如 `2025-2026-2`） |

**成功响应（200）：**

与 [获取考试安排（本学期）](#9-获取考试安排本学期) 格式相同。

---

### 11. 获取评教入口列表

获取待评价入口列表。

```
GET /api/v1/info/evaluation
Authorization: Bearer <token>
```

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "index": 0,
      "term": "2025-2026-2",
      "category": "理论课评教",
      "batch": "第1批次",
      "startDate": "2026-06-01",
      "endDate": "2026-07-15",
      "pj0502id": "xxx",
      "pj01id": "xxx",
      "enterUrl": "/xspj/xspj_list.do?..."
    }
  ]
}
```

`data[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `index` | int | 序号（用于后续评教操作） |
| `term` | string | 学期 |
| `category` | string | 评教分类 |
| `batch` | string | 批次 |
| `startDate` | string | 开始日期 |
| `endDate` | string | 截止日期 |
| `pj0502id` | string | 批次 ID（内部用） |
| `pj01id` | string | 分类 ID（内部用） |
| `enterUrl` | string | 入口 URL（内部用） |

---

### 12. 一键评教

对指定入口的所有课程自动评分并保存（前 40% 接近满分，剩余接近 90 分）。

> ⚠️ **注意**：此接口仅保存评分，评教尚未最终提交，数据仍可修改。

```
POST /api/v1/info/evaluation/auto/{entryIndex}
Authorization: Bearer <token>
```

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `entryIndex` | int | 评教入口索引（从 [获取评教入口列表](#11-获取评教入口列表) 的 `index` 字段获取） |

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "course": {
        "index": 1,
        "courseId": "CS301",
        "courseName": "软件工程",
        "teacher": "李老师",
        "evalCategory": "理论课",
        "totalScore": 100.0,
        "evaluated": false,
        "submitted": false,
        "evalUrl": "/xspj/xspj_edit.do?...",
        "jx02id": "xxx",
        "jx0404id": "xxx",
        "jg0101id": "xxx",
        "xsflid": "xxx",
        "zpf": "xxx"
      },
      "scheme": "CLOSEST_TO_FULL",
      "success": true,
      "score": 98.5,
      "errorMessage": null
    }
  ]
}
```

`data[]` 字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `course` | object | 被评课程信息 |
| `scheme` | string | 评分方案：`CLOSEST_TO_FULL`（接近满分）或 `CLOSEST_TO_90`（接近 90 分） |
| `success` | boolean | 是否评分成功 |
| `score` | double | 实际评分总分 |
| `errorMessage` | string / null | 失败时的错误信息 |

---

### 13. 最终提交评教

提交指定入口的评教结果。**提交后不可修改。**

```
POST /api/v1/info/evaluation/submit/{entryIndex}
Authorization: Bearer <token>
```

**路径参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `entryIndex` | int | 评教入口索引（同 [一键评教](#12-一键评教)） |

**成功响应（200）：**

```json
{
  "code": 200,
  "message": "success",
  "data": "评教最终提交成功"
}
```

**典型调用流程：**

```
1. GET  /evaluation          → 获取入口列表，选择合适的 entryIndex
2. POST /evaluation/auto/0   → 一键评完所有课程
3. POST /evaluation/submit/0 → 确认无误后最终提交（不可逆）
```
