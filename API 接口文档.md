# 博客系统 API 接口文档

> **版本**: v2.8  
> **最后更新**: 2026-04-22  
> **作者**: 后端开发团队  
> **基础 URL**: `http://localhost:8080/api`
> **更新说明**: 
> - ✅ 修复 Bilibili 爬虫封面URL协议问题（http → https）
> - 新增多平台新闻热点爬虫系统，支持微博/B站/知乎/百度/头条/抖音 6 大平台
> - 完善 AI 聊天模块 WebSocket 实时通信功能
> - 新增分类管理、标签管理、新闻管理等模块
> - 详见 [API接口补充文档](./API接口补充文档.md)

## 📋 目录

- [通用说明](#通用说明)
- [🔥 文章封面完整流程（必读）](#-文章封面完整流程必读)
- [用户模块](#用户模块)
- [文章模块](#文章模块)
- [AI 聊天模块](#ai-聊天模块)
- [新闻模块](#新闻模块)
- [新闻爬虫模块](#新闻爬虫模块)
- [错误码说明](#错误码说明)
- [快速开始](#快速开始)
- [相关文档](#相关文档)

---

## 🔗 相关文档

- **[API接口补充文档](./API接口补充文档.md)** - 包含分类管理、标签管理、新闻管理、AI聊天等模块的详细接口说明
- **[Spring AI 配置指南](./前端新闻日志.md)** - AI 功能配置说明
- **[前端封面功能开发指南](./前端封面功能开发指南.md)** - 封面图片功能前端实现指南
- **[新闻后端实现分析文档](./新闻后端实现分析文档.md)** - 新闻爬虫系统技术实现分析

---

## 🔥 文章封面完整流程（必读）

**⚠️ 重要：如果你要实现文章封面功能，请仔细阅读本节！**

### 流程图

```
┌─────────────────────────────────────────────────────────────┐
│                    用户上传封面图片                          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  第 1 步：调用上传接口                                       │
│  POST /api/post/upload-cover                                │
│  Content-Type: multipart/form-data                          │
│  Body: FormData { file: <图片文件> }                        │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  第 2 步：获取返回的封面 URL                                 │
│  Response: {                                                │
│    "code": 200,                                             │
│    "data": "/uploads/covers/cover_xxx.jpg"                  │
│  }                                                          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  第 3 步：保存该 URL                                         │
│  const coverUrl = result.data;                              │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  第 4 步：发布文章时传递该 URL                               │
│  POST /api/post/publish                                     │
│  Content-Type: application/json                             │
│  Body: {                                                    │
│    "title": "文章标题",                                      │
│    "markdownContent": "文章内容",                            │
│    "coverImg": "/uploads/covers/cover_xxx.jpg"  ⭐ 关键字段 │
│  }                                                          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  第 5 步：完成！文章已保存，封面 URL 已存入数据库             │
│  Response: {                                                │
│    "code": 200,                                             │
│    "data": {                                                │
│      "id": 1,                                               │
│      "title": "文章标题",                                    │
│      "coverImg": "/uploads/covers/cover_xxx.jpg"            │
│    }                                                        │
│  }                                                          │
└─────────────────────────────────────────────────────────────┘
```

### 关键要点

1. **两个接口必须按顺序调用**
   - 先调用 `/api/post/upload-cover` 上传图片
   - 再调用 `/api/post/publish` 发布文章

2. **URL 传递是关键**
   - 上传接口返回的 URL 必须在发布接口的 `coverImg` 字段中使用
   - 不要直接传递 File 对象给发布接口

3. **封面是可选的**
   - 如果不传 `coverImg`，文章仍然可以发布
   - 但建议在列表页显示默认封面

### 快速示例

```javascript
// 步骤 1: 上传封面
const formData = new FormData();
formData.append('file', coverFile);

const uploadRes = await fetch('/api/post/upload-cover', {
  method: 'POST',
  headers: { 'Authorization': `Bearer ${token}` },
  body: formData
});

const uploadResult = await uploadRes.json();
const coverUrl = uploadResult.data; // "/uploads/covers/cover_xxx.jpg"

// 步骤 2: 发布文章
const publishRes = await fetch('/api/post/publish', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${token}`
  },
  body: JSON.stringify({
    title: '文章标题',
    markdownContent: '文章内容',
    coverImg: coverUrl  // ⭐ 使用上传后的URL
  })
});

const publishResult = await publishRes.json();
console.log('发布成功，文章ID:', publishResult.data.id);
```

### 相关接口

- [12. 上传封面图片](#12-上传封面图片专门) - 详细文档
- [7. 发布文章](#7-发布文章重要) - 详细文档

---

## 通用说明

### 认证方式
所有需要登录的接口都需要在 Header 中携带 JWT Token：
```http
Authorization: Bearer {token}
```

**前端存储建议：**
- 将 token 保存到 `localStorage` 或 `sessionStorage`
- 每次请求时自动添加到请求头

### 通用响应格式
所有接口统一返回以下 JSON 格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

**字段说明：**
- `code`: 状态码（200 表示成功）
- `message`: 提示信息
- `data`: 数据内容（可能是对象、数组或 null）

### 时间格式
所有时间字段采用 ISO 8601 格式：
```
yyyy-MM-dd'T'HH:mm:ss  // 例如：2024-01-01T10:00:00
```

---

## 用户模块

### 1. 用户注册

**接口地址：** `POST /api/user/register`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| phoneNumber | String | 是 | 手机号码（11 位） | "13800138000" |
| username | String | 是 | 用户名（3-20 位） | "zhangsan" |
| password | String | 是 | 密码（6-20 位） | "123456" |

**请求示例：**
```json
{
  "phoneNumber": "13800138000",
  "username": "zhangsan",
  "password": "123456"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": "注册成功"
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "手机号已被注册",
  "data": null
}
```

**前端实现示例：**
```javascript
async function register(phoneNumber, username, password) {
  const response = await fetch('http://localhost:8080/api/user/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      phoneNumber,
      username,
      password
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('注册成功');
    // 跳转到登录页
  } else {
    alert(result.message);
  }
}
```

---

### 2. 用户登录

**接口地址：** `POST /api/user/login`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| phoneNumber | String | 是 | 手机号码 | "13800138000" |
| password | String | 是 | 密码 | "123456" |
| code | String | 是 | 验证码 | "1234" |

**请求示例：**
```json
{
  "phoneNumber": "13800138000",
  "password": "123456",
  "code": "1234"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "请求响应成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "张三",
      "avatar": "",
      "phoneNumber": "13800138000",
      "role": "USER"
    }
  }
}
```

**前端实现示例：**
```javascript
async function login(phoneNumber, password, code) {
  const response = await fetch('http://localhost:8080/api/user/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      phoneNumber,
      password,
      code
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    // 保存 token 到 localStorage
    localStorage.setItem('token', result.data.token);
    // 保存用户信息
    localStorage.setItem('userInfo', JSON.stringify(result.data.user));
    // 跳转到首页
    window.location.href = '/home';
  } else {
    alert(result.message);
  }
}
```

**注意事项：**
- Token 有效期为 7 天
- 过期后需要重新登录
- 建议在前端拦截器中统一处理 token 过期

---

### 3. 获取验证码

**接口地址：** `GET /api/user/code`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| phoneNumber | String | 是 | 手机号码 | "13800138000" |

**请求示例：**
```
GET /api/user/code?phoneNumber=13800138000
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "message": "验证码已发送",
    "code": "8878"
  }
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "用户不存在",
  "data": null
}
```

**前端实现示例：**
```javascript
// 发送验证码
async function sendCode(phoneNumber) {
  try {
    const response = await fetch(`/api/user/code?phoneNumber=${phoneNumber}`);
    const result = await response.json();
    
    if (result.code === 200) {
      // 开发环境：可以直接看到验证码
      console.log('验证码:', result.data.code);
      alert(`验证码是：${result.data.code}（仅开发环境显示）`);
      
      // 实际项目中应该提示用户"验证码已发送到手机"
      // alert('验证码已发送，请注意查收');
      
      // 开始倒计时 60 秒
      startCountdown();
    } else {
      alert(result.message || '获取验证码失败');
    }
  } catch (error) {
    console.error('获取验证码失败:', error);
    alert('网络错误，请稍后重试');
  }
}

// 倒计时函数
function startCountdown() {
  let seconds = 60;
  const btn = document.getElementById('sendCodeBtn');
  btn.disabled = true;
  
  const timer = setInterval(() => {
    seconds--;
    btn.textContent = `${seconds}秒后重发`;
    
    if (seconds <= 0) {
      clearInterval(timer);
      btn.disabled = false;
      btn.textContent = '发送验证码';
    }
  }, 1000);
}
```

**注意事项：**
- ⚠️ **开发环境**：验证码会直接返回在响应中，方便测试
- ⚠️ **生产环境**：必须删除返回数据中的 `code` 字段，改用短信服务发送
- 验证码有效期为 **10 分钟**
- 同一手机号可以重复获取验证码（建议前端限制 60 秒内只能点击一次）
- 验证码为 **4 位数字**
- 必须先注册才能获取验证码（用户不存在会返回错误）

---

### 4. 更新用户信息

**接口地址：** `PUT /api/user/update`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| phoneNumber | String | 是 | 手机号码 | "13800138000" |
| username | String | 是 | 新用户名 | "lisi" |
| password | String | 是 | 新密码 | "newpass123" |

**请求示例：**
```json
{
  "phoneNumber": "13800138000",
  "username": "lisi",
  "password": "newpass123"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "修改失败",
  "data": null
}
```

**前端实现示例：**
```javascript
async function updateUser(phoneNumber, username, password) {
  try {
    const response = await fetch('http://localhost:8080/api/user/update', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        phoneNumber,
        username,
        password
      })
    });
    
    const result = await response.json();
    if (result.code === 200) {
      alert('修改成功！');
    } else {
      alert(result.message || '修改失败');
    }
  } catch (error) {
    console.error('修改失败:', error);
    alert('网络错误，请稍后重试');
  }
}
```

---

### 5. 上传头像

**接口地址：** `POST /api/user/avatar/upload`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| file | File | 是 | 图片文件（支持 jpg、png 等格式） | - |

**请求示例：**
```javascript
const formData = new FormData();
formData.append('file', fileInput.files[0]);

const response = await fetch('http://localhost:8080/api/user/avatar/upload', {
  method: 'POST',
  body: formData
});
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": "http://localhost:8080/api/file/avatar/1712048400000.jpg"
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "不支持的文件类型",
  "data": null
}
```

**前端实现示例：**
```javascript
async function uploadAvatar(file) {
  try {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await fetch('http://localhost:8080/api/user/avatar/upload', {
      method: 'POST',
      body: formData
    });
    
    const result = await response.json();
    if (result.code === 200) {
      // 返回的是头像访问 URL
      const avatarUrl = result.data;
      console.log('头像上传成功:', avatarUrl);
      // 更新页面显示
      document.getElementById('avatar').src = avatarUrl;
      return avatarUrl;
    } else {
      alert(result.message || '上传失败');
    }
  } catch (error) {
    console.error('上传失败:', error);
    alert('网络错误，请稍后重试');
  }
}
```

**注意事项：**
- 支持常见的图片格式（jpg、jpeg、png、gif 等）
- 文件大小建议在 2MB 以内
- 上传成功后返回的是完整的访问 URL
- 系统会自动清理多余的头像文件（只保留最新的 1 个）

---

### 6. 更新头像

**接口地址：** `POST /api/user/avatar/update`

**是否需要登录：** 否

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| phoneNumber | String | 是 | 手机号码 | "13800138000" |
| avatarUrl | String | 是 | 头像 URL | "http://localhost:8080/api/file/avatar/xxx.jpg" |

**请求示例：**
```json
{
  "phoneNumber": "13800138000",
  "avatarUrl": "http://localhost:8080/api/file/avatar/1712048400000.jpg"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

**前端实现示例：**
```javascript
async function updateAvatar(phoneNumber, avatarUrl) {
  try {
    const response = await fetch('http://localhost:8080/api/user/avatar/update', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        phoneNumber,
        avatarUrl
      })
    });
    
    const result = await response.json();
    if (result.code === 200) {
      alert('头像更新成功！');
    } else {
      alert(result.message || '更新失败');
    }
  } catch (error) {
    console.error('更新失败:', error);
    alert('网络错误，请稍后重试');
  }
}

// 完整流程：先上传，再更新
async function handleAvatarChange(file, phoneNumber) {
  const avatarUrl = await uploadAvatar(file);
  if (avatarUrl) {
    await updateAvatar(phoneNumber, avatarUrl);
  }
}
```

---

### 7. 清理头像文件

**接口地址：** `POST /api/user/avatar/cleanup`

**是否需要登录：** 否

**说明：**
- 执行头像清理任务，删除多余的头像文件
- 系统会保留最新的 1 个头像文件
- 一般在前端上传图片后自动调用，也可手动触发

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "清理任务已执行",
  "data": null
}
```

**前端实现示例：**
```javascript
async function cleanupAvatar() {
  try {
    const response = await fetch('http://localhost:8080/api/user/avatar/cleanup', {
      method: 'POST'
    });
    
    const result = await response.json();
    if (result.code === 200) {
      console.log('头像清理完成');
    }
  } catch (error) {
    console.error('清理失败:', error);
  }
}
```

---

## 文章模块

### 数据库表结构

文章功能涉及以下数据表：

#### post 表 - 文章表
```sql
CREATE TABLE `post` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `title` VARCHAR(255) NOT NULL COMMENT '文章标题',
  `content` TEXT NOT NULL COMMENT '文章内容',
  `cover_image` TEXT DEFAULT NULL COMMENT '封面图片URL或Base64数据',
  `author` VARCHAR(100) DEFAULT NULL COMMENT '作者名称（用于显示）',
  `author_id` INT(11) DEFAULT NULL COMMENT '作者 ID（关联 user 表，用于权限控制）',
  `summary` VARCHAR(500) DEFAULT NULL COMMENT '文章摘要',
  `cover_img` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
  `banner_img` VARCHAR(500) DEFAULT NULL COMMENT '头图URL',
  `status` VARCHAR(20) DEFAULT 'published' COMMENT '文章状态: draft, published, archived',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览量',
  `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
  `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `markdown_content` TEXT COMMENT '原始Markdown内容',
  `html_content` TEXT COMMENT '渲染后的HTML内容',
  `reading_time` INT(11) DEFAULT 0 COMMENT '预计阅读时长(分钟)',
  `word_count` INT(11) DEFAULT 0 COMMENT '字数统计',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_title` (`title`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';
```

**字段说明：**
- **`author`**: 作者名称，可以是昵称、笔名等，用于前端显示
- **`author_id`**: 关联 user 表的 id，用于权限控制和数据隔离
- **`cover_image`**: 封面图片，支持存储 URL 路径或 Base64 数据
- **`cover_img`**: 封面图片URL（与 cover_image 功能相同，建议使用 cover_img）
- **`banner_img`**: 头图URL，用于文章顶部大图展示
- **`markdown_content`**: 原始 Markdown 格式内容
- **`html_content`**: 转换后的 HTML 格式内容
- **数据隔离机制**：每个用户只能查看、编辑、删除自己的文章（通过 author_id 验证）

**注意：** 
- `author_id` 字段与 `user` 表的 `id` 字段关联
- 前端存储时，用户的 id 字段即为 author_id
- JavaScript 中 Number 类型可以安全表示范围内的所有整数

---

### 1. 发布文章

**接口地址：** `POST /api/post`

**是否需要登录：** 是

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| title | String | 是 | 文章标题 | "我的第一篇博客" |
| content | String | 是 | 文章内容（支持 Markdown） | "这是文章内容..." |
| author | String | 是 | 作者名称（显示名） | "张三" |

**请求示例：**
```json
{
  "title": "我的第一篇博客",
  "content": "这是我的第一篇博客文章内容...",
  "author": "张三"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "文章发布成功",
  "data": null
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

**前端实现示例：**
```javascript
async function createPost(title, content, author) {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/post', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      title,
      content,
      author
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    alert('文章发布成功！');
    // 跳转到文章列表或详情页
  } else {
    alert(result.message);
  }
}
```

**说明：**
- 系统会自动从登录信息中获取当前用户的 ID（author_id）
- author 字段为显示名称，可以随意填写
- author_id 字段由后端自动填充，前端无需传递

---

### 2. 删除文章

**接口地址：** `DELETE /api/post/{title}`

**是否需要登录：** 是

**路径参数：**
- `title`: 文章标题

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "文章删除成功",
  "data": null
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "文章不存在，请确认标题是否正确",
  "data": null
}
```

或者
```json
{
  "code": 400,
  "message": "无权限删除该文章（文章存在但作者不是您）",
  "data": null
}
```

**前端实现示例：**
```javascript
async function deletePost(title) {
  const token = localStorage.getItem('token');
  const encodedTitle = encodeURIComponent(title);
  const response = await fetch(`http://localhost:8080/api/post/${encodedTitle}`, {
    method: 'DELETE',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  const result = await response.json();
  if (result.code === 200) {
    alert('文章删除成功！');
    // 刷新文章列表
  } else {
    alert(result.message);
  }
}
```

**说明：**
- 系统会自动验证当前用户是否为文章作者（通过 author_id）
- 只能删除自己的文章
- 如果文章不存在或无权限，会返回不同的错误信息

---

### 3. 更新文章

**接口地址：** `PUT /api/post/{title}`

**是否需要登录：** 是

**路径参数：**
- `title`: 文章标题

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| content | String | 是 | 新的文章内容 | "更新后的内容..." |
| author | String | 是 | 作者名称（可修改） | "李四" |

**请求示例：**
```json
{
  "content": "这是更新后的文章内容...",
  "author": "李四"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "文章更新成功",
  "data": null
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "文章不存在或无权限更新",
  "data": null
}
```

**前端实现示例：**
```javascript
async function updatePost(title, content, author) {
  const token = localStorage.getItem('token');
  const encodedTitle = encodeURIComponent(title);
  const response = await fetch(`http://localhost:8080/api/post/${encodedTitle}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      content,
      author
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    alert('文章更新成功！');
    // 刷新文章详情或列表
  } else {
    alert(result.message);
  }
}
```

**说明：**
- 系统会自动验证当前用户是否为文章作者
- 可以修改文章内容和作者显示名
- author_id 不会改变（始终是创建时的用户 ID）

---

### 4. 查询用户的所有文章（根据电话号码）

**接口地址：** `GET /api/post/author/{phoneNumber}`

**是否需要登录：** 否

**路径参数：**
- `phoneNumber`: 用户手机号码（11 位）

**请求示例：**
```
GET /api/post/author/13800138000
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": null,
  "data": [
    {
      "id": 1,
      "title": "我的第一篇博客",
      "content": "这是我的第一篇博客文章内容...",
      "author": "张三",
      "authorId": 1,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "title": "技术分享：Spring Boot",
      "content": "今天我们来聊聊 Spring Boot...",
      "author": "张三",
      "authorId": 1,
      "createdAt": "2024-01-02T15:30:00",
      "updatedAt": "2024-01-02T16:00:00"
    }
  ]
}
```

**前端实现示例：**
```javascript
async function getPostsByPhoneNumber(phoneNumber) {
  const response = await fetch(`http://localhost:8080/api/post/author/${phoneNumber}`);
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('用户文章列表:', result.data);
    // 渲染文章列表
    renderPostList(result.data);
  } else {
    alert(result.message);
  }
}

// 渲染函数示例
function renderPostList(posts) {
  const container = document.getElementById('postList');
  container.innerHTML = posts.map(post => `
    <div class="post-item">
      <h3>${escapeHtml(post.title)}</h3>
      <p class="author">作者：${escapeHtml(post.author)}</p>
      <p class="time">发布时间：${formatDate(post.createdAt)}</p>
    </div>
  `).join('');
}
```

**说明：**
- 此接口根据电话号码查询用户的所有文章
- 返回的文章按创建时间倒序排列
- 如果用户不存在，会返回错误提示
- 只返回公开可见的文章

---

### 5. 根据关键词搜索文章

**接口地址：** `GET /api/post/title/{keyword}`

**是否需要登录：** 否

**路径参数：**
- `keyword`: 文章标题关键词（模糊匹配）

**请求示例：**
```
GET /api/post/title/Spring
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": null,
  "data": [
    {
      "id": 2,
      "title": "技术分享：Spring Boot",
      "content": "今天我们来聊聊 Spring Boot...",
      "author": "张三",
      "authorId": 1,
      "createdAt": "2024-01-02T15:30:00",
      "updatedAt": "2024-01-02T16:00:00"
    }
  ]
}
```

**说明：**
- 使用 LIKE 进行模糊匹配
- 返回所有包含关键词的文章
- 不需要登录即可访问

---

### 6. 保存草稿

**接口地址：** `POST /api/post/draft`

**是否需要登录：** 是

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| title | String | 是 | 文章标题 | "我的草稿" |
| markdownContent | String | 是 | Markdown 格式内容 | "# 标题\n\n这是内容..." |
| summary | String | 否 | 文章摘要（不传则自动生成） | "这是摘要..." |
| coverImg | String | 否 | 封面图片URL | "/uploads/covers/cover_xxx.jpg" |
| bannerImg | String | 否 | 头图URL | "/uploads/banners/banner_xxx.jpg" |
| categoryIds | Array<Integer> | 否 | 分类ID列表 | [1, 2] |
| tagNames | Array<String> | 否 | 标签名称列表 | ["Java", "Spring"] |

**请求示例：**
```json
{
  "title": "我的草稿",
  "markdownContent": "# 标题\n\n这是文章内容...",
  "summary": "这是一个草稿",
  "coverImg": "/uploads/covers/cover_abc123.jpg",
  "categoryIds": [1, 2],
  "tagNames": ["Java", "Spring Boot"]
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "我的草稿",
    "coverImg": "/uploads/covers/cover_abc123.jpg",
    "status": "draft",
    "wordCount": 1500,
    "readingTime": 5,
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**说明：**
- 自动将 Markdown 转换为 HTML
- 自动计算字数和阅读时长
- 如果未提供摘要，会自动生成
- 标签不存在时会自动创建
- **封面图片必须先上传获取 URL，然后在保存草稿时传递该 URL**

---

### 7. 发布文章（重要！）

**⚠️ 重要提醒：前端必须调用此接口，而非 `POST /api/post`！**

**接口地址：** `POST /api/post/publish`

**是否需要登录：** 是

**接口说明：**
- 这是发布文章的**唯一正确接口**，支持封面、Markdown、分类、标签等所有功能
- ❌ 旧的 `POST /api/post` 接口已被废弃，仅支持标题、内容、作者三个字段
- ✅ 使用此接口可以完整保存封面图片、Banner、Markdown 内容等

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| title | String | 是 | 文章标题 | "我的第一篇博客" |
| markdownContent | String | 是 | Markdown 格式内容 | "# 标题\n\n这是内容..." |
| summary | String | 否 | 文章摘要（不传则自动生成） | "这是摘要..." |
| coverImg | String | **强烈推荐** | **封面图片URL**（先调用上传接口获取） | "/uploads/covers/cover_xxx.jpg" |
| bannerImg | String | 否 | 头图URL（文章顶部大图） | "/uploads/banners/banner_xxx.jpg" |
| categoryIds | Array<Integer> | 否 | 分类ID列表 | [1, 2] |
| tagNames | Array<String> | 否 | 标签名称列表 | ["Java", "Spring"] |
| status | String | 否 | 文章状态（默认 published） | "published" |

---

#### 📸 封面图片完整流程（必读！）

**流程图：**
```
用户选择封面图片
    ↓
前端调用 POST /api/post/upload-cover 上传
    ↓
后端返回封面 URL: "/uploads/covers/cover_xxx.jpg"
    ↓
前端保存该 URL
    ↓
用户点击"发布文章"
    ↓
前端调用 POST /api/post/publish，在请求体中包含 coverImg 字段
    ↓
后端保存文章，封面 URL 存入数据库
    ↓
完成！✅
```

**步骤 1：上传封面图片**

```javascript
/**
 * 上传封面图片
 * @param {File} file - 用户选择的图片文件
 * @returns {Promise<string>} - 返回封面 URL
 */
async function uploadCoverImage(file) {
  // 验证文件
  if (!file) {
    throw new Error('请选择图片文件');
  }
  
  if (!file.type.startsWith('image/')) {
    throw new Error('只能上传图片文件');
  }
  
  // 构建 FormData
  const formData = new FormData();
  formData.append('file', file);
  
  // 调用上传接口
  const response = await fetch('/api/post/upload-cover', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    },
    body: formData
  });
  
  const result = await response.json();
  
  if (result.code === 200) {
    // 成功返回 URL，例如: "/uploads/covers/cover_abc123.jpg"
    console.log('✅ 封面上传成功:', result.data);
    return result.data;
  } else {
    console.error('❌ 封面上传失败:', result.message);
    throw new Error(result.message);
  }
}
```

**步骤 2：发布文章（包含封面）**

```javascript
/**
 * 发布文章（完整流程）
 * @param {Object} articleData - 文章数据
 */
async function publishArticle(articleData) {
  try {
    let coverUrl = null;
    
    // 2.1 如果有封面文件，先上传
    if (articleData.coverFile) {
      console.log('📤 开始上传封面...');
      coverUrl = await uploadCoverImage(articleData.coverFile);
      console.log('✅ 封面上传成功，URL:', coverUrl);
    }
    
    // 2.2 准备发布数据
    const publishData = {
      title: articleData.title,
      markdownContent: articleData.content || articleData.markdownContent,
      coverImg: coverUrl || articleData.coverImg || null,  // ⭐ 关键字段！
      bannerImg: articleData.bannerImg || null,
      summary: articleData.summary || '',
      status: 'published',
      categoryIds: articleData.categoryIds || [],
      tagNames: articleData.tagNames || []
    };
    
    console.log('📤 发送发布请求:', publishData);
    
    // 2.3 调用发布接口
    const response = await fetch('/api/post/publish', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify(publishData)
    });
    
    const result = await response.json();
    
    if (result.code === 200) {
      console.log('✅ 文章发布成功', result.data);
      console.log('文章ID:', result.data.id);
      console.log('封面URL:', result.data.coverImg);
      return result.data;
    } else {
      console.error('❌ 发布失败:', result.message);
      throw new Error(result.message);
    }
  } catch (error) {
    console.error('发布文章异常:', error);
    alert('发布失败：' + error.message);
    throw error;
  }
}
```

**步骤 3：实际使用示例**

```javascript
// Vue 组件示例
export default {
  data() {
    return {
      form: {
        title: '',
        content: '',
        coverFile: null,  // 封面文件对象
        coverImg: null,   // 封面URL（如果已有）
        categoryIds: [],
        tagNames: []
      }
    };
  },
  methods: {
    // 处理封面选择
    handleCoverChange(event) {
      const file = event.target.files[0];
      if (file) {
        this.form.coverFile = file;
        // 预览图片
        this.form.coverImg = URL.createObjectURL(file);
      }
    },
    
    // 发布文章
    async handlePublish() {
      // 验证必填字段
      if (!this.form.title) {
        alert('请输入文章标题');
        return;
      }
      if (!this.form.content) {
        alert('请输入文章内容');
        return;
      }
      
      try {
        // 调用发布函数
        const articleData = {
          title: this.form.title,
          content: this.form.content,
          coverFile: this.form.coverFile,  // 封面文件
          categoryIds: this.form.categoryIds,
          tagNames: this.form.tagNames
        };
        
        const post = await publishArticle(articleData);
        
        // 发布成功，跳转到文章详情页
        this.$router.push(`/post/${post.id}`);
      } catch (error) {
        console.error('发布失败:', error);
      }
    }
  }
};
```

---

**请求示例：**

**场景 1：带封面的文章**
```json
{
  "title": "我的第一篇博客",
  "markdownContent": "# 标题\n\n这是文章内容...",
  "coverImg": "/uploads/covers/cover_abc123.jpg",
  "bannerImg": "/uploads/banners/banner_xyz.jpg",
  "summary": "文章摘要",
  "status": "published",
  "categoryIds": [1, 2],
  "tagNames": ["Java", "Spring Boot"]
}
```

**场景 2：不带封面的文章（不推荐）**
```json
{
  "title": "简单文章",
  "markdownContent": "# 标题\n\n内容...",
  "coverImg": null,
  "summary": "没有封面的文章",
  "status": "published"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "我的第一篇博客",
    "coverImg": "/uploads/covers/cover_abc123.jpg",
    "bannerImg": "/uploads/banners/banner_xyz.jpg",
    "status": "published",
    "publishTime": "2024-01-01T10:00:00",
    "wordCount": 1500,
    "readingTime": 5,
    "createdAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例：**
```json
{
  "code": 500,
  "message": "发布文章失败: 用户未登录",
  "data": null
}
```

---

**⚠️ 常见错误及解决方案：**

| 错误 | 原因 | 解决方案 |
|------|------|----------|
| 封面为 NULL | 调用了错误的接口 `/api/post` | 改用 `/api/post/publish` |
| 封面为 NULL | 没有传递 `coverImg` 字段 | 确保请求体包含 `coverImg` |
| 封面为 NULL | 上传了但没使用返回的 URL | 保存上传接口返回的 URL 并在发布时使用 |
| 404 Not Found | 接口路径错误 | 检查路径是否为 `/api/post/publish` |
| 401 Unauthorized | 未携带 Token | 在 Header 中添加 `Authorization: Bearer {token}` |
| 400 Bad Request | 缺少必填字段 | 确保 `title` 和 `markdownContent` 不为空 |

**调试技巧：**

1. **检查网络请求**
   ```javascript
   // 在浏览器控制台查看
   console.log('请求数据:', JSON.stringify(publishData, null, 2));
   ```

2. **检查后端日志**
   ```
   应该看到：
   ===== 发布文章开始 =====
   DTO 数据 - 标题: xxx, coverImg: /uploads/covers/cover_xxx.jpg, ...
   ✅ 设置封面 URL: /uploads/covers/cover_xxx.jpg
   ===== 发布文章成功，文章ID: xxx, 封面URL: /uploads/covers/cover_xxx.jpg =====
   ```

3. **检查数据库**
   ```sql
   SELECT id, title, cover_img FROM `post` ORDER BY created_at DESC LIMIT 5;
   ```

**说明：**
- 自动将 Markdown 转换为 HTML
- 自动计算字数和阅读时长
- 如果未提供摘要，会自动从内容中生成
- 标签不存在时会自动创建
- **封面图片必须先上传获取 URL，然后在发布时传递该 URL**

---

### 8. 更新文章（推荐）

**接口地址：** `PUT /api/post/{id}`

**是否需要登录：** 是

**路径参数：**
- `id`: 文章ID

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| title | String | 否 | 文章标题 | "更新后的标题" |
| markdownContent | String | 否 | Markdown 内容 | "# 新内容" |
| summary | String | 否 | 文章摘要 | "新摘要" |
| coverImg | String | 否 | 封面图片URL | "/uploads/covers/new_cover.jpg" |
| bannerImg | String | 否 | 头图URL | "/uploads/banners/new_banner.jpg" |
| status | String | 否 | 状态（draft/published/archived） | "published" |
| categoryIds | Array<Integer> | 否 | 分类ID列表 | [1, 2, 3] |
| tagNames | Array<String> | 否 | 标签名称列表 | ["Java", "Spring"] |
| changeSummary | String | 否 | 修改说明（用于版本记录） | "更新了文章内容" |

**请求示例：**
```json
{
  "title": "更新后的标题",
  "markdownContent": "# 更新后的内容",
  "coverImg": "/uploads/covers/new_cover.jpg",
  "changeSummary": "修复了一些错误，更新了内容"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "更新后的标题",
    "updatedAt": "2024-01-02T11:00:00"
  }
}
```

**说明：**
- 只有文章作者可以更新
- 提供 changeSummary 会自动创建版本记录
- 支持部分字段更新

---

### 9. 获取文章详情

**接口地址：** `GET /api/post/{id}`

**是否需要登录：** 否

**路径参数：**
- `id`: 文章ID

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "文章标题",
    "author": "张三",
    "authorId": 1,
    "markdownContent": "# Markdown 内容",
    "htmlContent": "<h1>HTML 内容</h1>",
    "summary": "文章摘要",
    "coverImg": "/uploads/covers/cover_abc123.jpg",
    "bannerImg": "/uploads/banners/banner_xyz.jpg",
    "status": "published",
    "viewCount": 100,
    "likeCount": 10,
    "commentCount": 5,
    "isTop": false,
    "publishTime": "2024-01-01T10:00:00",
    "readingTime": 5,
    "wordCount": 1500,
    "categories": [
      {
        "id": 1,
        "name": "技术",
        "slug": "tech"
      }
    ],
    "tags": [
      {
        "id": 1,
        "name": "Java",
        "slug": "java"
      }
    ],
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-02T11:00:00"
  }
}
```

**说明：**
- 每次访问会自动增加浏览量（viewCount）
- 包含完整的分类和标签信息

---

### 10. 获取文章列表

**接口地址：** `GET /api/post/list`

**是否需要登录：** 否

**查询参数：**

| 参数 | 类型 | 必填 | 默认值 | 说明 | 示例 |
|------|------|------|--------|------|------|
| status | String | 否 | - | 文章状态 | published |
| page | Integer | 否 | 1 | 页码 | 1 |
| size | Integer | 否 | 10 | 每页数量 | 10 |

**请求示例：**
```
GET /api/post/list?status=published&page=1&size=10
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "文章标题",
      "author": "张三",
      "summary": "文章摘要",
      "coverImg": "/uploads/covers/cover_abc123.jpg",
      "status": "published",
      "viewCount": 100,
      "likeCount": 10,
      "commentCount": 5,
      "isTop": false,
      "publishTime": "2024-01-01T10:00:00",
      "readingTime": 5,
      "wordCount": 1500,
      "categoryNames": ["技术", "后端"],
      "tagNames": ["Java", "Spring Boot"]
    }
  ]
}
```

**说明：**
- 按置顶状态和发布时间倒序排列
- 返回列表只包含分类和标签名称，不包含完整对象

---

### 11. 上传普通图片

**接口地址：** `POST /api/post/upload`

**是否需要登录：** 是

**请求参数：** multipart/form-data
- `file`: 图片文件

**前端实现：**
```javascript
const formData = new FormData();
formData.append('file', fileInput.files[0]);

const response = await fetch('http://localhost:8080/api/post/upload', {
  method: 'POST',
  body: formData
});

const result = await response.json();
if (result.code === 200) {
  const imageUrl = result.data; // "/uploads/images/uuid.jpg"
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": "/uploads/images/uuid_123456.jpg"
}
```

**说明：**
- 图片存储在 `uploads/images/` 目录
- 文件名格式：`{UUID}.{extension}`
- 支持 jpg, jpeg, png, gif 等格式

---

### 12. 上传封面图片（专门）

**⚠️ 重要：这是发布带封面文章的第一步！**

**接口地址：** `POST /api/post/upload-cover`

**是否需要登录：** 是

**接口说明：**
- 专门用于上传文章封面图片
- 上传成功后返回图片 URL
- **必须**在发布文章时将该 URL 传递给 `/api/post/publish` 接口

**请求参数：** multipart/form-data

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 封面图片文件（jpg, jpeg, png, gif） |

**前端完整实现：**

```javascript
/**
 * 上传封面图片
 * @param {File} file - 用户选择的图片文件
 * @returns {Promise<string>} 封面 URL
 */
async function uploadCoverImage(file) {
  // 1. 验证文件
  if (!file) {
    throw new Error('请选择图片文件');
  }
  
  if (!file.type.startsWith('image/')) {
    throw new Error('只能上传图片文件');
  }
  
  // 2. 构建 FormData
  const formData = new FormData();
  formData.append('file', file);
  
  try {
    // 3. 调用上传接口
    const response = await fetch('/api/post/upload-cover', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    });
    
    const result = await response.json();
    
    if (result.code === 200) {
      // 4. 成功返回 URL
      const coverUrl = result.data; // 例如: "/uploads/covers/cover_abc123.jpg"
      console.log('✅ 封面上传成功:', coverUrl);
      return coverUrl;
    } else {
      console.error('❌ 封面上传失败:', result.message);
      throw new Error(result.message);
    }
  } catch (error) {
    console.error('上传异常:', error);
    throw error;
  }
}
```

**Vue 组件示例：**

```vue
<template>
  <div class="article-editor">
    <!-- 封面上传区域 -->
    <div class="cover-upload">
      <label>封面图片：</label>
      <input 
        type="file" 
        accept="image/*" 
        @change="handleCoverChange"
      />
      <!-- 预览 -->
      <img v-if="previewUrl" :src="previewUrl" alt="封面预览" />
    </div>
    
    <!-- 其他表单字段 -->
    <input v-model="form.title" placeholder="文章标题" />
    <textarea v-model="form.content" placeholder="文章内容"></textarea>
    
    <!-- 发布按钮 -->
    <button @click="handlePublish" :disabled="publishing">
      {{ publishing ? '发布中...' : '发布文章' }}
    </button>
  </div>
</template>

<script>
export default {
  data() {
    return {
      form: {
        title: '',
        content: '',
        coverFile: null  // 封面文件
      },
      previewUrl: null,
      publishing: false
    };
  },
  methods: {
    // 处理封面选择
    handleCoverChange(event) {
      const file = event.target.files[0];
      if (file) {
        this.form.coverFile = file;
        // 生成预览 URL
        this.previewUrl = URL.createObjectURL(file);
      }
    },
    
    // 发布文章
    async handlePublish() {
      if (this.publishing) return;
      
      // 验证
      if (!this.form.title) {
        alert('请输入标题');
        return;
      }
      if (!this.form.content) {
        alert('请输入内容');
        return;
      }
      
      this.publishing = true;
      
      try {
        let coverUrl = null;
        
        // 步骤 1: 上传封面（如果有）
        if (this.form.coverFile) {
          console.log('📤 正在上传封面...');
          coverUrl = await uploadCoverImage(this.form.coverFile);
        }
        
        // 步骤 2: 发布文章
        console.log('📤 正在发布文章...');
        const publishData = {
          title: this.form.title,
          markdownContent: this.form.content,
          coverImg: coverUrl || null,  // ⭐ 使用上传后的URL
          status: 'published'
        };
        
        const response = await fetch('/api/post/publish', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          },
          body: JSON.stringify(publishData)
        });
        
        const result = await response.json();
        
        if (result.code === 200) {
          alert('✅ 发布成功！');
          console.log('文章ID:', result.data.id);
          console.log('封面URL:', result.data.coverImg);
          
          // 跳转到文章详情页
          this.$router.push(`/post/${result.data.id}`);
        } else {
          alert('发布失败: ' + result.message);
        }
      } catch (error) {
        console.error('发布失败:', error);
        alert('发布失败: ' + error.message);
      } finally {
        this.publishing = false;
      }
    }
  }
};
</script>
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": "/uploads/covers/cover_a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg"
}
```

**失败响应示例：**

**场景 1：文件类型错误**
```json
{
  "code": 400,
  "message": "只支持图片文件",
  "data": null
}
```

**场景 2：文件为空**
```json
{
  "code": 400,
  "message": "文件不能为空",
  "data": null
}
```

**场景 3：未登录**
```json
{
  "code": 401,
  "message": "请先登录",
  "data": null
}
```

---

**📁 文件存储说明：**

| 项目 | 说明 |
|------|------|
| 存储路径 | `项目根目录/uploads/covers/` |
| 文件名格式 | `cover_{UUID}.{extension}` |
| 支持格式 | jpg, jpeg, png, gif, webp 等所有图片格式 |
| 文件大小 | 建议不超过 5MB |
| 访问 URL | `http://localhost:8080/uploads/covers/cover_xxx.jpg` |

**示例：**
- 上传文件：`photo.jpg`
- 保存为：`cover_b5b0bc23-94b4-45ea-846a-5ff9d1e2f3a4.jpg`
- 访问 URL：`http://localhost:8080/uploads/covers/cover_b5b0bc23-94b4-45ea-846a-5ff9d1e2f3a4.jpg`

---

**⚠️ 常见错误及解决方案：**

| 错误 | 原因 | 解决方案 |
|------|------|----------|
| 400 - 只支持图片文件 | 上传了非图片文件 | 确保 `file.type.startsWith('image/')` |
| 400 - 文件不能为空 | 没有选择文件 | 检查 `fileInput.files[0]` 是否存在 |
| 401 - 请先登录 | 未携带 Token | 在 Header 中添加 `Authorization` |
| 500 - 上传失败 | 服务器错误 | 检查后端日志，确认目录权限 |

---

**🔗 与发布文章的关联：**

```
┌─────────────────────────────────────────────────────┐
│  第 1 步：上传封面                                   │
│  POST /api/post/upload-cover                        │
│  Request: FormData(file)                            │
│  Response: "/uploads/covers/cover_xxx.jpg"          │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│  第 2 步：发布文章                                   │
│  POST /api/post/publish                             │
│  Request: {                                         │
│    "title": "xxx",                                  │
│    "markdownContent": "xxx",                        │
│    "coverImg": "/uploads/covers/cover_xxx.jpg"  ⭐  │
│  }                                                  │
│  Response: { id: 1, coverImg: "..." }               │
└─────────────────────────────────────────────────────┘
```

**关键提醒：**
1. ✅ 必须先调用上传接口获取 URL
2. ✅ 然后在发布接口的 `coverImg` 字段中使用该 URL
3. ❌ 不要直接传递 File 对象给发布接口
4. ❌ 不要忘记在发布时使用上传后返回的 URL

---

### 13. 更新文章封面

**接口地址：** `PUT /api/post/{id}/cover`

**是否需要登录：** 是

**路径参数：**
- `id`: 文章ID

**请求方式1:** 上传新图片
```javascript
const formData = new FormData();
formData.append('file', coverFile);

const response = await fetch(`http://localhost:8080/api/post/${postId}/cover`, {
  method: 'PUT',
  body: formData
});
```

**请求方式2:** 使用已有URL
```
PUT /api/post/1/cover?coverUrl=/uploads/covers/existing.jpg
```

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| file | File | 否* | 封面图片文件 | - |
| coverUrl | String | 否* | 封面图片URL | "/uploads/covers/xxx.jpg" |

*注：file 和 coverUrl 至少提供一个，如果同时提供优先使用 file

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": "封面更新成功"
}
```

**失败响应示例：**
```json
{
  "code": 500,
  "message": "无权限操作该文章",
  "data": null
}
```

**说明：**
- 只有文章作者可以更新封面
- 上传新图片会自动保存到 covers 目录
- 也可以直接使用已有的图片URL

---

### 14. 删除文章封面

**接口地址：** `DELETE /api/post/{id}/cover`

**是否需要登录：** 是

**路径参数：**
- `id`: 文章ID

**前端实现：**
```javascript
const response = await fetch(`http://localhost:8080/api/post/${postId}/cover`, {
  method: 'DELETE'
});

const result = await response.json();
if (result.code === 200) {
  console.log('封面删除成功');
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "success",
  "data": "封面删除成功"
}
```

**失败响应示例：**
```json
{
  "code": 500,
  "message": "文章不存在",
  "data": null
}
```

**说明：**
- 只有文章作者可以删除封面
- 只是将封面字段设置为 null，不会删除物理文件
- 删除后文章将没有封面图

---

## AI 聊天模块

### 数据库表结构

AI 聊天功能涉及以下数据表：

#### 1. messages 表 - 消息记录表
```sql
CREATE TABLE `messages`(
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `role` VARCHAR(100) NOT NULL,          -- 角色：user/assistant/system
    `session_id` VARCHAR(100) NOT NULL,    -- 会话 ID
    `content` TEXT NOT NULL,               -- 消息内容
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `user_id` BIGINT NOT NULL,             -- 用户 ID（与 user 表关联）
    FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
```

#### 2. ai_conversation_memory 表 - AI 对话记忆表
```sql
CREATE TABLE `ai_conversation_memory` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户 ID',
  `session_id` VARCHAR(100) NOT NULL COMMENT '会话 ID',
  `role` VARCHAR(20) NOT NULL COMMENT '消息角色（user/assistant/system）',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `token_count` INT(11) DEFAULT NULL COMMENT '消息令牌数',
  `timestamp` DATETIME NOT NULL COMMENT '时间戳',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_session_id` (`session_id`),
  CONSTRAINT `fk_memory_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 对话记忆表';
```

**注意：** 
- 所有表的 `user_id` 字段均为 `BIGINT` 类型，对应 Java 的 `Long` 类型
- 前端 JavaScript 中 Number 类型可以安全表示 2^53 - 1 以内的整数，完全够用

---

**接口地址：** `POST /api/chat/send`

**是否需要登录：** 是

**请求参数：**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| content | String | 是 | 聊天内容 | "你好，AI 助手！" |
| sessionId | String | 是 | 会话 ID（前端生成 UUID） | "session_123456" |
| userId | Long | 是 | 用户 ID（BIGINT 类型） | 1 |

**注意：** userId 字段为 Long 类型（对应数据库 BIGINT），前端 JavaScript 中 Number 类型可以安全表示 2^53 - 1 以内的整数。

**请求示例：**
```json
{
  "content": "你好，AI 助手！",
  "sessionId": "session_123456",
  "userId": 1
}
```

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": "请求响应成功",
  "data": "请求响应成功"
}
```

**失败响应示例：**
```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

**说明：**
- 此接口为异步处理，立即返回成功
- AI 回复会通过 WebSocket 推送给前端
- sessionId 用于标识一次完整的对话会话
- 相同 sessionId 的对话会有上下文关联

---

### 2. 获取聊天历史记录

**接口地址：** `GET /api/chat/history/{userId}`

**是否需要登录：** 是

**路径参数：**
- `userId`: 用户 ID

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": null,
  "data": [
    {
      "id": 1,
      "role": "user",
      "sessionId": "session_123456",
      "content": "你好，AI 助手！",
      "userId": 1,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "role": "assistant",
      "sessionId": "session_123456",
      "content": "你好！我是 AI 助手，有什么我可以帮你的吗？",
      "userId": 1,
      "createdAt": "2024-01-01T10:00:05",
      "updatedAt": "2024-01-01T10:00:05"
    }
  ]
}
```

**说明：**
- 默认返回最近 50 条聊天记录
- 按时间正序排列
- role 字段说明：
  - `user`: 用户发送的消息
  - `assistant`: AI 助手的回复
  - `system`: 系统提示词

---

#### 3. WebSocket 实时聊天（推荐）

**WebSocket 连接地址：**
```
ws://localhost:8080/api/ws
```

**注意：**
- 后端配置路径为 `/api/ws`
- 前端连接时需要使用正确的 URL
- 确保后端服务已启动且端口正确

**连接建立后的消息格式：**

#### 客户端发送消息格式：
```json
{
  "type": "CHAT",
  "content": "你好，AI 助手！",
  "sessionId": "session_123456",
  "userId": 1
}
```

**注意：** userId 字段为 Long 类型（对应数据库 BIGINT），前端 JavaScript 中 Number 类型可以安全表示 2^53 - 1 以内的整数。

#### 服务端推送消息格式：
```json
{
  "type": "CHAT",
  "content": "你好！我是 AI 助手，有什么我可以帮你的吗？",
  "sessionId": "session_123456",
  "userId": 1
}
```

**注意：** 服务端返回的 userId 同样为 Long 类型。

**消息类型说明：**

| type | 说明 |
|------|------|
| CHAT | 聊天消息 |
| CONNECT | 连接成功通知 |
| RECEIVED | 消息接收确认 |
| ERROR | 错误消息 |

**前端完整实现示例：**
```
class ChatWebSocket {
  constructor(userId) {
    this.userId = userId;
    this.ws = null;
    this.sessionId = this.generateSessionId();
  }
  
  generateSessionId() {
    return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
  }
  
  connect() {
    this.ws = new WebSocket('ws://localhost:8080/api/ws');
    
    this.ws.onopen = () => {
      console.log('WebSocket 连接成功');
      this.send({
        type: 'REGISTER_USER',
        userId: this.userId
      });
    };
    
    this.ws.onmessage = (event) => {
      const message = JSON.parse(event.data);
      this.handleMessage(message);
    };
    
    this.ws.onerror = (error) => {
      console.error('WebSocket 错误:', error);
    };
    
    this.ws.onclose = () => {
      console.log('WebSocket 连接关闭');
      setTimeout(() => this.connect(), 5000);
    };
  }
  
  handleMessage(message) {
    switch(message.type) {
      case 'CONNECT':
        console.log('连接成功:', message.content);
        break;
      case 'RECEIVED':
        console.log('消息已接收:', message.content);
        break;
      case 'CHAT':
        this.displayAIReply(message.content);
        break;
      case 'ERROR':
        console.error('错误:', message.content);
        alert(message.content);
        break;
    }
  }
  
  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(data));
    }
  }
  
  sendMessage(content) {
    this.displayUserMessage(content);
    this.send({
      type: 'CHAT',
      content: content,
      sessionId: this.sessionId,
      userId: this.userId
    });
  }
  
  displayUserMessage(content) {
    const chatBox = document.getElementById('chatBox');
    const div = document.createElement('div');
    div.className = 'message-user';
    div.innerHTML = `<div class="message-content">${content}</div>`;
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
  }
  
  displayAIReply(content) {
    const chatBox = document.getElementById('chatBox');
    const div = document.createElement('div');
    div.className = 'message-ai';
    div.innerHTML = `
      <div class="avatar">🤖</div>
      <div class="message-content">${content}</div>
    `;
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
  }
  
  disconnect() {
    if (this.ws) {
      this.ws.close();
    }
  }
}

// 使用示例
const chat = new ChatWebSocket(1);
chat.connect();
```

---

### 4. 获取在线用户列表

**接口地址：** `GET /api/chat/online-users`

**是否需要登录：** 否

**成功响应 (200)：**
```json
{
  "code": 200,
  "message": null,
  "data": {
    "totalOnlineUsers": 10,
    "sessions": [
      {
        "sessionId": "session_123456",
        "userId": 1,
        "connectedAt": "2024-01-01T10:00:00"
      }
    ]
  }
}
```

**说明：**
- 返回当前所有通过 WebSocket 连接的在线用户信息
- `totalOnlineUsers`: 在线用户总数
- `sessions`: 所有会话列表，包含 sessionId、userId 和连接时间

---

## 错误码说明

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式和必填项 |
| 401 | 未授权/Token 过期 | 重新登录获取新 Token |
| 403 | 无权限访问 | 检查用户权限 |
| 404 | 资源不存在 | 检查请求路径或资源 ID |
| 500 | 服务器内部错误 | 联系后端开发人员 |

**错误处理最佳实践：**
```javascript
// 全局错误处理拦截器
axios.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response) {
      const { status, data } = error.response;
      
      switch(status) {
        case 401:
          localStorage.removeItem('token');
          window.location.href = '/login';
          break;
        case 403:
          alert('无权限访问');
          break;
        case 404:
          alert('请求的资源不存在');
          break;
        case 500:
          alert('服务器错误，请稍后重试');
          break;
        default:
          alert(data.message || '请求失败');
      }
    }
    return Promise.reject(error);
  }
);
```

---

## 快速开始

### 1. 前端项目配置

**创建 API 配置文件：**
```javascript
// config/api.js
export const API_BASE_URL = 'http://localhost:8080/api';
export const WS_URL = 'ws://localhost:8080/api/ws';
```

**创建请求封装：**
```javascript
// utils/request.js
import { API_BASE_URL } from '../config/api';

class Request {
  async request(url, options = {}) {
    const token = localStorage.getItem('token');
    
    const defaultOptions = {
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
      }
    };
    
    const response = await fetch(`${API_BASE_URL}${url}`, {
      ...defaultOptions,
      ...options
    });
    
    const result = await response.json();
    
    if (result.code !== 200) {
      throw new Error(result.message);
    }
    
    return result.data;
  }
  
  get(url) {
    return this.request(url);
  }
  
  post(url, data) {
    return this.request(url, {
      method: 'POST',
      body: JSON.stringify(data)
    });
  }
  
  put(url, data) {
    return this.request(url, {
      method: 'PUT',
      body: JSON.stringify(data)
    });
  }
  
  delete(url) {
    return this.request(url, {
      method: 'DELETE'
    });
  }
}

export default new Request();
```

### 2. 使用示例

```javascript
import request from './utils/request';

// 用户登录
export async function login(phoneNumber, password, code) {
  return request.post('/user/login', {
    phoneNumber,
    password,
    code
  });
}

// 获取文章列表
export async function getPosts(page = 1, size = 10) {
  return request.get(`/post/list?page=${page}&size=${size}`);
}

// 发送聊天消息
export async function sendChatMessage(content, sessionId, userId) {
  return request.post('/chat/send', {
    content,
    sessionId,
    userId
  });
}
```

---

## 常见问题 FAQ

### Q1: WebSocket 连接失败怎么办？
**A:** 检查以下几点：
1. 确认后端服务已启动
2. 检查 WebSocket URL 是否正确（`ws://localhost:8080/api/ws`）
3. 查看浏览器控制台错误信息
4. 确认防火墙没有阻止 WebSocket 连接
5. 考虑使用降级方案（HTTP 轮询）

### Q2: Token 如何刷新？
**A:** 当前 Token 有效期为 7 天，建议在以下情况重新登录：
- Token 过期（收到 401 错误）
- 用户主动退出登录
- 更换设备

### Q3: 聊天历史记录最多保存多少条？
**A:** 默认保存最近 50 条记录，可通过配置修改。

### Q4: AI 回复一般需要多长时间？
**A:** 通常 1-3 秒，复杂问题可能需要更长时间。

### Q5: Bilibili 爬虫封面图片为什么为空？
**A:** 可能原因及解决方案：

#### 问题背景
B站API返回的封面URL存在多种协议格式，如果处理不当会导致前端无法显示封面。

#### 常见原因

1. **API 响应结构变化** 
   - 检查 `pic` 字段是否存在
   - B站API可能调整返回结构，需要定期检查

2. **缺少请求头** 
   - 确保添加了 `Referer: https://www.bilibili.com/`
   - 确保添加了 `Origin: https://www.bilibili.com`
   - 设置正确的 `User-Agent`

3. **URL 协议问题（已修复）** ⚠️
   
   **问题描述：**
   - B站API返回的封面URL可能是 `http://i1.hdslb.com/...`
   - 在HTTPS页面上加载HTTP资源会触发浏览器的 **Mixed Content** 安全策略
   - 浏览器会阻止加载，导致封面无法显示
   
   **修复方案：**
   ```java
   // 统一处理 http:// 和 // 开头的URL
   if (coverImage != null && !coverImage.isEmpty()) {
       if (coverImage.startsWith("//")) {
           coverImage = "https:" + coverImage;
       } else if (coverImage.startsWith("http://")) {
           coverImage = coverImage.replaceFirst("^http://", "https://");
       }
   }
   ```
   
   **URL转换示例：**
   | 原始URL | 转换后URL | 状态 |
   |---------|----------|------|
   | `http://i1.hdslb.com/...` | `https://i1.hdslb.com/...` | ✅ 已修复 |
   | `//i0.hdslb.com/...` | `https://i0.hdslb.com/...` | ✅ 正常 |
   | `https://i2.hdslb.com/...` | `https://i2.hdslb.com/...` | ✅ 不变 |

4. **查看详细日志** 
   - 后端会输出 `[B站] 视频 xxx 封面图为空` 的警告日志
   - 开启DEBUG级别日志可查看封面URL: `[B站] 视频封面: xxx, URL: ...`

#### 验证方法

**终端测试命令：**
```powershell
$headers = @{
    "User-Agent"="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
    "Referer"="https://www.bilibili.com/"
    "Origin"="https://www.bilibili.com"
}
$response = Invoke-WebRequest -Uri "https://api.bilibili.com/x/web-interface/popular?ps=2&pn=1" -Headers $headers -UseBasicParsing
$json = $response.Content | ConvertFrom-Json
$firstVideo = $json.data.list[0]
Write-Host "标题: $($firstVideo.title)"
Write-Host "封面URL: $($firstVideo.pic)"
```

**预期输出：**
```
标题: 《异环》娜娜莉角色短片丨一个「老大」的邀请
封面URL: http://i1.hdslb.com/bfs/archive/xxx.jpg
```

#### 排查步骤

1. **检查API返回** - 使用上述命令验证API是否正常返回 `pic` 字段
2. **查看后端日志** - 确认爬虫是否正确解析并转换了URL
3. **检查数据库** - 查询 `news_article` 表的 `cover_image` 字段是否为HTTPS协议
4. **前端控制台** - 查看是否有 Mixed Content 警告

#### 相关代码文件

- 爬虫实现: [BilibiliCrawler.java](file:///C:/Users/李佳兴/IdeaProjects/myblog/src/main/java/com/myBlog/Crawler/platform/BilibiliCrawler.java)
- 抽象基类: [AbstractNewsCrawler.java](file:///C:/Users/李佳兴/IdeaProjects/myblog/src/main/java/com/myBlog/Crawler/AbstractNewsCrawler.java)
- 数据传输对象: [NewsArticleDTO.java](file:///C:/Users/李佳兴/IdeaProjects/myblog/src/main/java/com/myBlog/Dto/NewsArticleDTO.java)

### Q6: 新闻爬虫支持哪些平台？
**A:** 目前支持 6 大平台：
- 微博热搜
- B站热门视频
- 知乎热榜
- 百度热搜
- 今日头条热榜
- 抖音热点

### Q7: 如何手动触发新闻爬取？
**A:** 调用接口 `POST /api/news/crawler/crawl-all` 或指定平台 `POST /api/news/crawler/crawl/{platform}`

---

## 📚 补充文档索引

本文档仅包含核心模块的基础说明，更多详细接口请参考：

### 1. [API接口补充文档](./API接口补充文档.md)
包含以下模块的完整接口说明：
- ✅ **分类管理模块** - 6个接口（CRUD + 树形结构）
- ✅ **标签管理模块** - 6个接口（CRUD + 热门标签）
- ✅ **新闻模块** - 6个接口（文章CRUD + 排行榜 + 最新新闻）
- ✅ **新闻分类管理模块** - 5个接口（CRUD + 列表）
- ✅ **新闻爬虫模块** - 3个接口（全平台爬取 + 单平台爬取 + 平台列表）
- ✅ **AI 聊天模块** - 5个接口（HTTP发送 + 历史记录 + 在线用户 + WebSocket）

**总计新增接口: 31个**

### 2. [Spring AI 配置指南](./前端新闻日志.md)
- Spring AI 环境配置
- API Key 设置
- 模型选择与调优

### 3. [前端封面功能开发指南](./前端封面功能开发指南.md)
- 封面上传完整流程
- Vue/React 组件示例
- 常见问题排查

### 4. [新闻后端实现分析文档](./新闻后端实现分析文档.md)
- 爬虫架构设计
- 数据去重策略
- 热度计算算法

---

## 技术支持

如有问题请联系：
- 后端开发：后端团队
- 邮箱：backend@example.com
- 项目仓库：https://github.com/your-project
