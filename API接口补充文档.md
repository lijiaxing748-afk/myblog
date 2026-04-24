# 新增接口模块补充文档

> **说明**: 本文档补充主接口文档中缺失的模块内容  
> **最后更新**: 2026-04-22  
> **适用版本**: v2.8+  
> **重要更新**: 
> - ✅ **v2.8 (2026-04-22)**: 修复 Bilibili 爬虫封面URL协议问题，所有旧数据已批量更新为 HTTPS
> - 详见 [主文档 FAQ Q5](./API%20接口文档.md#q5-bilibili-爬虫封面图片为什么为空)

---

## 分类管理模块

### 1. 获取所有分类

**接口地址:** `GET /api/categories`

**是否需要登录:** 否

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "技术",
      "slug": "tech",
      "parentId": null,
      "sortOrder": 1,
      "description": "技术类文章",
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "name": "生活",
      "slug": "life",
      "parentId": null,
      "sortOrder": 2,
      "description": "生活随笔",
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

**前端实现示例:**
```javascript
async function getCategories() {
  const response = await fetch('http://localhost:8080/api/categories');
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('分类列表:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

---

### 2. 获取分类树

**接口地址:** `GET /api/categories/tree`

**是否需要登录:** 否

**说明:**
- 返回层级结构的分类树
- 支持多级分类嵌套
- 按排序权重排列

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "技术",
      "slug": "tech",
      "parentId": null,
      "children": [
        {
          "id": 3,
          "name": "前端",
          "slug": "frontend",
          "parentId": 1,
          "children": []
        },
        {
          "id": 4,
          "name": "后端",
          "slug": "backend",
          "parentId": 1,
          "children": []
        }
      ]
    }
  ]
}
```

---

### 3. 根据ID获取分类

**接口地址:** `GET /api/categories/{id}`

**是否需要登录:** 否

**路径参数:**
- `id`: 分类ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "技术",
    "slug": "tech",
    "parentId": null,
    "sortOrder": 1,
    "description": "技术类文章",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "分类不存在",
  "data": null
}
```

---

### 4. 创建分类

**接口地址:** `POST /api/categories`

**是否需要登录:** 是

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 是 | 分类名称 | "前端开发" |
| slug | String | 是 | URL 友好标识 | "frontend-dev" |
| parentId | Integer | 否 | 父分类ID(null为顶级) | 1 |
| sortOrder | Integer | 否 | 排序权重(数字越小越靠前) | 1 |
| description | String | 否 | 分类描述 | "前端相关文章" |

**请求示例:**
```json
{
  "name": "前端开发",
  "slug": "frontend-dev",
  "parentId": 1,
  "sortOrder": 1,
  "description": "前端开发相关文章"
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 5,
    "name": "前端开发",
    "slug": "frontend-dev",
    "parentId": 1,
    "sortOrder": 1,
    "description": "前端开发相关文章",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "创建分类失败: slug已存在",
  "data": null
}
```

**前端实现示例:**
```javascript
async function createCategory(categoryData) {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/categories', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(categoryData)
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('分类创建成功:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

---

### 5. 更新分类

**接口地址:** `PUT /api/categories/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 分类ID

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 否 | 分类名称 | "前端技术" |
| slug | String | 否 | URL 友好标识 | "frontend-tech" |
| parentId | Integer | 否 | 父分类ID | 1 |
| sortOrder | Integer | 否 | 排序权重 | 2 |
| description | String | 否 | 分类描述 | "前端技术文章" |

**请求示例:**
```json
{
  "name": "前端技术",
  "slug": "frontend-tech",
  "sortOrder": 2,
  "description": "前端技术相关文章"
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 5,
    "name": "前端技术",
    "slug": "frontend-tech",
    "parentId": 1,
    "sortOrder": 2,
    "description": "前端技术相关文章",
    "updatedAt": "2024-01-02T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "更新分类失败: 分类不存在",
  "data": null
}
```

---

### 6. 删除分类

**接口地址:** `DELETE /api/categories/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 分类ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": "删除成功"
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "删除分类失败: 该分类下还有文章",
  "data": null
}
```

**前端实现示例:**
```javascript
async function deleteCategory(id) {
  const token = localStorage.getItem('token');
  const response = await fetch(`http://localhost:8080/api/categories/${id}`, {
    method: 'DELETE',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  const result = await response.json();
  if (result.code === 200) {
    alert('分类删除成功');
  } else {
    alert(result.message);
  }
}
```

**说明:**
- 如果分类下还有文章,可能无法删除
- 删除前建议先转移或清空关联的文章

---

## 标签管理模块

### 1. 获取所有标签

**接口地址:** `GET /api/tags`

**是否需要登录:** 否

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Java",
      "slug": "java",
      "useCount": 15,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "name": "Spring Boot",
      "slug": "spring-boot",
      "useCount": 10,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

**字段说明:**
- `useCount`: 标签使用次数(被多少篇文章使用)

**前端实现示例:**
```javascript
async function getTags() {
  const response = await fetch('http://localhost:8080/api/tags');
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('标签列表:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

---

### 2. 获取热门标签

**接口地址:** `GET /api/tags/hot`

**是否需要登录:** 否

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 | 示例 |
|------|------|------|--------|------|------|
| limit | Integer | 否 | 10 | 返回数量 | 10 |

**请求示例:**
```
GET /api/tags/hot?limit=10
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Java",
      "slug": "java",
      "useCount": 15,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

**说明:**
- 按使用次数降序排列
- 返回最常用的标签

---

### 3. 根据ID获取标签

**接口地址:** `GET /api/tags/{id}`

**是否需要登录:** 否

**路径参数:**
- `id`: 标签ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "Java",
    "slug": "java",
    "useCount": 15,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "标签不存在",
  "data": null
}
```

---

### 4. 创建标签

**接口地址:** `POST /api/tags`

**是否需要登录:** 是

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 是 | 标签名称 | "Vue.js" |
| slug | String | 是 | URL 友好标识 | "vuejs" |
| color | String | 否 | 标签颜色(十六进制) | "#42b983" |

**请求示例:**
```json
{
  "name": "Vue.js",
  "slug": "vuejs",
  "color": "#42b983"
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 3,
    "name": "Vue.js",
    "slug": "vuejs",
    "color": "#42b983",
    "useCount": 0,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "创建标签失败: slug已存在",
  "data": null
}
```

**前端实现示例:**
```javascript
async function createTag(tagData) {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/tags', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(tagData)
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('标签创建成功:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

---

### 5. 更新标签

**接口地址:** `PUT /api/tags/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 标签ID

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 否 | 标签名称 | "Vue3" |
| slug | String | 否 | URL 友好标识 | "vue3" |
| color | String | 否 | 标签颜色 | "#42b983" |

**请求示例:**
```json
{
  "name": "Vue3",
  "slug": "vue3",
  "color": "#42b983"
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 3,
    "name": "Vue3",
    "slug": "vue3",
    "color": "#42b983",
    "useCount": 0,
    "updatedAt": "2024-01-02T10:00:00"
  }
}
```

---

### 6. 删除标签

**接口地址:** `DELETE /api/tags/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 标签ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": "删除成功"
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "删除标签失败: 该标签正在被使用",
  "data": null
}
```

**说明:**
- 如果标签正在被文章使用,可能无法删除
- 建议先解除标签与文章的关联

---

## 新闻模块

### 数据库表结构

#### news_article 表 - 新闻文章表
```sql
CREATE TABLE `news_article` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `unique_key` VARCHAR(255) NOT NULL COMMENT '唯一标识(用于去重)',
  `title` VARCHAR(500) NOT NULL COMMENT '新闻标题',
  `content` TEXT COMMENT '新闻内容',
  `summary` VARCHAR(1000) DEFAULT NULL COMMENT '新闻摘要',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
  `author` VARCHAR(200) DEFAULT NULL COMMENT '作者/来源',
  `source_platform` VARCHAR(50) NOT NULL COMMENT '来源平台',
  `source_url` VARCHAR(1000) DEFAULT NULL COMMENT '原文链接',
  `category_id` INT(11) DEFAULT NULL COMMENT '分类ID',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `hot_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '热度得分',
  `view_count` INT(11) DEFAULT 0 COMMENT '阅读量',
  `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
  `share_count` INT(11) DEFAULT 0 COMMENT '分享数',
  `is_hot` TINYINT(1) DEFAULT 0 COMMENT '是否热门',
  `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
  `status` VARCHAR(20) DEFAULT 'published' COMMENT '状态',
  `crawl_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '爬取时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_unique_key` (`unique_key`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_source_platform` (`source_platform`),
  KEY `idx_publish_time` (`publish_time`),
  KEY `idx_hot_score` (`hot_score`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻文章表';
```

#### news_category 表 - 新闻分类表
```sql
CREATE TABLE `news_category` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序权重',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻分类表';
```

---

### 1. 保存或更新新闻

**接口地址:** `POST /api/news`

**是否需要登录:** 是

**接口说明:**
- 根据 `uniqueKey` 自动判断是新增还是更新
- 如果 `uniqueKey` 已存在则更新,否则新增

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| uniqueKey | String | 是 | 唯一标识(用于去重) | "weibo_123456" |
| title | String | 是 | 新闻标题 | "重要新闻标题" |
| summary | String | 否 | 新闻摘要 | "新闻摘要..." |
| contentUrl | String | 否 | 原文跳转链接 | "https://weibo.com/xxx" |
| coverImage | String | 否 | 封面图片URL | "https://example.com/image.jpg" |
| categoryId | Integer | 否 | 分类ID | 1 |
| sourcePlatform | String | 是 | 来源平台 | "微博" |
| author | String | 否 | 作者/来源 | "人民日报" |
| publishTime | String | 否 | 发布时间(ISO格式) | "2024-01-01T10:00:00" |
| hotValue | Integer | 否 | 原始热度值 | 1000000 |

**请求示例:**
```json
{
  "uniqueKey": "weibo_123456",
  "title": "重要新闻标题",
  "summary": "新闻摘要",
  "contentUrl": "https://weibo.com/xxx",
  "coverImage": "https://example.com/image.jpg",
  "author": "人民日报",
  "sourcePlatform": "微博",
  "categoryId": 1,
  "publishTime": "2024-01-01T10:00:00",
  "hotValue": 1000000
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "uniqueKey": "weibo_123456",
    "title": "重要新闻标题",
    "summary": "新闻摘要",
    "contentUrl": "https://weibo.com/xxx",
    "coverImage": "https://example.com/image.jpg",
    "sourcePlatform": "微博",
    "author": "人民日报",
    "categoryId": 1,
    "publishTime": "2024-01-01T10:00:00",
    "createTime": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "uniqueKey不能为空",
  "data": null
}
```

---

### 2. 分页查询新闻列表

**接口地址:** `GET /api/news/list`

**是否需要登录:** 否

**重要说明:**
- ✅ **显示所有文章**: 该接口会返回数据库中所有的新闻文章，包括已被逻辑删除的文章
- 📊 **数据来源**: 包含手动添加和爬虫自动抓取的所有新闻
- 🔍 **过滤条件**: 支持按分类、关键词、来源平台、时间范围进行筛选

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 | 示例 |
|------|------|------|--------|------|------|
| categoryId | Integer | 否 | - | 分类ID | 1 |
| keyword | String | 否 | - | 搜索关键词 | "科技" |
| sourcePlatform | String | 否 | - | 来源平台 | "weibo" |
| startTime | String | 否 | - | 开始时间 | "2024-01-01 00:00:00" |
| endTime | String | 否 | - | 结束时间 | "2024-01-31 23:59:59" |
| page | Integer | 否 | 1 | 页码 | 1 |
| size | Integer | 否 | 10 | 每页大小 | 10 |

**请求示例:**
```
GET /api/news/list?categoryId=1&keyword=科技&page=1&size=10
```

**🔥 平台筛选功能详细说明:**

本接口支持按来源平台筛选新闻，方便用户查看特定平台的内容。

#### 支持的平台列表

| 平台名称 | sourcePlatform值 | 说明 |
|---------|-----------------|------|
| 微博 | `微博` | 微博热搜榜 |
| 知乎 | `知乎` | 知乎热榜 |
| B站 | `B站` | Bilibili热门视频 |
| 今日头条 | `今日头条` | 头条热点 |
| 澎湃新闻 | `澎湃新闻` | 澎湃热点新闻 |
| 36氪 | `36氪` | 36氪科技资讯 |

> **注意**: 平台名称区分大小写，必须与上表完全一致。

#### 平台筛选使用场景

**场景1: 只查看微博热搜**
```
GET /api/news/list?sourcePlatform=微博&page=1&size=20
```

**场景2: 查看B站热门视频**
```
GET /api/news/list?sourcePlatform=B站&page=1&size=15
```

**场景3: 组合筛选 - 知乎平台的科技类新闻**
```
GET /api/news/list?sourcePlatform=知乎&categoryId=1&page=1&size=10
```

**场景4: 多条件综合筛选**
```
GET /api/news/list?sourcePlatform=微博&keyword=人工智能&startTime=2024-01-01%2000:00:00&endTime=2024-01-31%2023:59:59&page=1&size=10
```

#### 前端实现示例

**Vue.js 示例:**
```vue
<template>
  <div class="news-filter">
    <!-- 平台选择器 -->
    <el-select v-model="selectedPlatform" placeholder="选择平台" clearable @change="handlePlatformChange">
      <el-option label="全部平台" value="" />
      <el-option label="微博" value="微博" />
      <el-option label="知乎" value="知乎" />
      <el-option label="B站" value="B站" />
      <el-option label="今日头条" value="今日头条" />
      <el-option label="澎湃新闻" value="澎湃新闻" />
      <el-option label="36氪" value="36氪" />
    </el-select>
  </div>
</template>

<script>
export default {
  data() {
    return {
      selectedPlatform: '',
      newsList: [],
      currentPage: 1,
      pageSize: 10
    };
  },
  methods: {
    async handlePlatformChange(platform) {
      this.currentPage = 1;
      await this.fetchNewsList();
    },
    
    async fetchNewsList() {
      const params = {
        page: this.currentPage,
        size: this.pageSize
      };
      
      // 如果选择了平台，添加筛选条件
      if (this.selectedPlatform) {
        params.sourcePlatform = this.selectedPlatform;
      }
      
      try {
        const response = await this.$http.get('/api/news/list', { params });
        if (response.data.code === 200) {
          this.newsList = response.data.data.records;
          this.total = response.data.data.total;
        }
      } catch (error) {
        console.error('获取新闻列表失败:', error);
      }
    }
  }
};
</script>
```

**React 示例:**
```jsx
import { useState, useEffect } from 'react';
import { Select } from 'antd';

const { Option } = Select;

function NewsFilter() {
  const [selectedPlatform, setSelectedPlatform] = useState('');
  const [newsList, setNewsList] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  
  const platforms = ['微博', '知乎', 'B站', '今日头条', '澎湃新闻', '36氪'];
  
  const fetchNewsList = async (platform, page) => {
    const params = new URLSearchParams({
      page: page,
      size: 10,
      ...(platform && { sourcePlatform: platform })
    });
    
    try {
      const response = await fetch(`/api/news/list?${params}`);
      const result = await response.json();
      
      if (result.code === 200) {
        setNewsList(result.data.records);
      }
    } catch (error) {
      console.error('获取新闻列表失败:', error);
    }
  };
  
  const handlePlatformChange = (value) => {
    setSelectedPlatform(value);
    setCurrentPage(1);
    fetchNewsList(value, 1);
  };
  
  useEffect(() => {
    fetchNewsList(selectedPlatform, currentPage);
  }, [currentPage]);
  
  return (
    <div>
      <Select
        placeholder="选择平台"
        style={{ width: 200 }}
        allowClear
        value={selectedPlatform}
        onChange={handlePlatformChange}
      >
        <Option value="">全部平台</Option>
        {platforms.map(platform => (
          <Option key={platform} value={platform}>{platform}</Option>
        ))}
      </Select>
      
      {/* 新闻列表渲染 */}
      <div className="news-list">
        {newsList.map(news => (
          <div key={news.id} className="news-item">
            <span className="platform-tag">{news.sourcePlatform}</span>
            <h3>{news.title}</h3>
          </div>
        ))}
      </div>
    </div>
  );
}
```

**原生 JavaScript 示例:**
```javascript
// 获取所有可用平台（可通过爬虫接口获取）
async function getAvailablePlatforms() {
  try {
    const response = await fetch('/api/news/crawler/platforms');
    const result = await response.json();
    return result.data || [];
  } catch (error) {
    console.error('获取平台列表失败:', error);
    return ['微博', '知乎', 'B站', '今日头条', '澎湃新闻', '36氪'];
  }
}

// 根据平台筛选新闻
async function getNewsByPlatform(platform, page = 1, size = 10) {
  const queryParams = new URLSearchParams({
    page: page,
    size: size
  });
  
  if (platform) {
    queryParams.append('sourcePlatform', platform);
  }
  
  try {
    const response = await fetch(`/api/news/list?${queryParams}`);
    const result = await response.json();
    
    if (result.code === 200) {
      return {
        newsList: result.data.records,
        total: result.data.total,
        currentPage: result.data.current,
        totalPages: result.data.pages
      };
    } else {
      throw new Error(result.message);
    }
  } catch (error) {
    console.error('获取新闻列表失败:', error);
    throw error;
  }
}

// 使用示例
(async () => {
  // 获取微博平台的新闻
  const weiboNews = await getNewsByPlatform('微博', 1, 20);
  console.log('微博新闻:', weiboNews);
  
  // 获取所有平台的新闻
  const allNews = await getNewsByPlatform('', 1, 10);
  console.log('全部新闻:', allNews);
})();
```

#### 后端实现原理

**Controller层:**
```java
@GetMapping("/list")
public Result<IPage<NewsArticleListVO>> listArticles(
    @RequestParam(required = false) Integer categoryId,
    @RequestParam(required = false) String keyword,
    @RequestParam(required = false) String sourcePlatform,  // 平台筛选参数
    @RequestParam(required = false) LocalDateTime startTime,
    @RequestParam(required = false) LocalDateTime endTime,
    @RequestParam(defaultValue = "1") Integer page,
    @RequestParam(defaultValue = "10") Integer size) {
    
    IPage<NewsArticleListVO> result = newsArticleService.listArticles(
        categoryId, keyword, sourcePlatform, startTime, endTime, page, size);
    return Result.success(result);
}
```

**Mapper XML动态SQL:**
```xml
<select id="selectPageWithCategory" resultType="com.myBlog.Dao.NewsArticle">
    SELECT a.* FROM news_article a
    WHERE 1=1
    
    <!-- 来源平台筛选 -->
    <if test="sourcePlatform != null and sourcePlatform != ''">
        AND a.source_platform = #{sourcePlatform}
    </if>
    
    ORDER BY a.publish_time DESC
</select>
```

#### 性能优化建议

1. **索引优化**: `source_platform` 字段已建立索引，查询性能良好
2. **缓存策略**: 对于热门平台的查询结果，可使用Redis缓存（TTL: 5分钟）
3. **分页限制**: 建议单次查询不超过100条（size <= 100）

#### 常见问题

**Q1: 为什么有些平台没有数据？**
A: 可能该平台的爬虫还未执行或暂无热点新闻。可先调用 `/api/news/crawler/crawl/{platform}` 触发爬取。

**Q2: 平台名称是否支持模糊匹配？**
A: 不支持。必须使用精确的平台名称（如"微博"而非"微"）。

**Q3: 如何获取所有可用的平台列表？**
A: 调用 `GET /api/news/crawler/platforms` 接口获取当前系统支持的所有平台。

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "重要新闻标题",
        "summary": "新闻摘要",
        "coverImage": "https://example.com/image.jpg",
        "contentUrl": "https://www.bilibili.com/video/BV1dHoKBDE3x",
        "categoryName": "热点",
        "author": "人民日报",
        "sourcePlatform": "微博",
        "publishTime": "2024-01-01T10:00:00",
        "viewCount": 1000,
        "hotScore": 95.50,
        "hotTrend": 1
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

**字段说明:**
- `categoryName`: 分类名称(关联 news_category 表)
- `contentUrl`: **原始网页链接** - 点击封面或标题可跳转到原文页面
- `hotScore`: 热度得分(综合计算)
- `hotTrend`: 热度趋势方向(1=上升, 0=持平, -1=下降)
```

**前端实现示例:**
```javascript
async function getNewsList(params = {}) {
  const queryParams = new URLSearchParams({
    page: params.page || 1,
    size: params.size || 10,
    ...(params.categoryId && { categoryId: params.categoryId }),
    ...(params.keyword && { keyword: params.keyword }),
    ...(params.sourcePlatform && { sourcePlatform: params.sourcePlatform })
  });
  
  const response = await fetch(`http://localhost:8080/api/news/list?${queryParams}`);
  const result = await response.json();
  
  if (result.code === 200) {
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

---

### 3. 获取新闻详情（含原始URL）

**接口地址:** `GET /api/news/{id}`

**是否需要登录:** 否

**重要说明:**
- 🔗 **包含原始链接**: 返回 `contentUrl` 字段，可直接跳转到原文页面
- 📈 **自动增加阅读量**: 每次调用此接口，该新闻的阅读量会自动 +1
- 📊 **完整信息**: 包含分类、热度指标等详细信息

**路径参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| id | Long | 是 | 新闻ID | 1 |

**请求示例:**
```
GET /api/news/123
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 123,
    "title": "B站热门视频：Spring Boot实战教程",
    "summary": "本视频详细介绍了Spring Boot的核心特性和最佳实践...",
    "contentUrl": "https://www.bilibili.com/video/BV1dHoKBDE3x",
    "coverImage": "https://i1.hdslb.com/bfs/archive/abc123.jpg",
    "category": {
      "id": 2,
      "name": "科技"
    },
    "sourcePlatform": "B站",
    "author": "编程导师",
    "publishTime": "2024-01-15T14:30:00",
    "createTime": "2024-01-15T15:00:00",
    "hotMetrics": {
      "hotValue": 8500,
      "hotScore": 92.5,
      "viewCount": 1523,
      "hotTrend": 1,
      "updateTime": "2024-01-15T16:00:00"
    }
  }
}
```

**字段详细说明:**

| 字段 | 类型 | 说明 | 使用场景 |
|------|------|------|----------|
| id | Long | 新闻唯一标识 | 用于再次请求详情或删除 |
| title | String | 新闻标题 | 列表页、详情页展示 |
| summary | String | 摘要/简述 | 列表页预览 |
| **contentUrl** | **String** | **原始网页链接** | **点击跳转到原文页面** |
| coverImage | String | 封面图URL | 封面展示 |
| category | Object | 分类信息 | 显示所属分类 |
| category.id | Integer | 分类ID | - |
| category.name | String | 分类名称 | 如"科技"、"财经" |
| sourcePlatform | String | 来源平台 | 如"微博"、"知乎"、"B站" |
| author | String | 作者/发布者 | 显示作者信息 |
| publishTime | String | 发布时间 | ISO 8601格式 |
| createTime | String | 入库时间 | 系统记录时间 |
| hotMetrics | Object | 热度指标 | 热度相关数据 |
| hotMetrics.hotValue | Integer | 原始热度值 | 来自第三方平台 |
| hotMetrics.hotScore | Double | 综合得分 | 算法计算后的分数 |
| hotMetrics.viewCount | Integer | 本站阅读量 | 每次查看详情+1 |
| hotMetrics.hotTrend | Integer | 热度趋势 | 1=上升↑, 0=持平→, -1=下降↓ |
| hotMetrics.updateTime | String | 最后更新时间 | 热度指标更新时间 |

#### 🔗 contentUrl 使用说明

**contentUrl 是新闻的核心字段之一，它存储了原始网页的链接地址。**

##### 不同平台的 URL 示例

| 平台 | contentUrl 示例 | 说明 |
|------|----------------|------|
| B站 | `https://www.bilibili.com/video/BV1dHoKBDE3x` | B站视频页面 |
| 微博 | `https://m.weibo.cn/detail/123456789` | 微博文章页面 |
| 知乎 | `https://www.zhihu.com/question/12345678` | 知乎问题页面 |
| 今日头条 | `https://www.toutiao.com/article/123456` | 头条文章页面 |
| 澎湃新闻 | `https://www.thepaper.cn/newsDetail_forward_123456` | 澎湃新闻页面 |
| 36氪 | `https://36kr.com/p/123456789` | 36氪文章页面 |

##### 前端实现：点击跳转

**Vue.js 示例:**
```vue
<template>
  <div class="news-detail">
    <!-- 方式1: 使用 router-link（同域） -->
    <a :href="news.contentUrl" target="_blank" rel="noopener noreferrer">
      <img :src="news.coverImage" alt="封面" />
      <h2>{{ news.title }}</h2>
    </a>
    
    <!-- 方式2: 使用按钮跳转 -->
    <el-button type="primary" @click="openOriginalLink">
      查看原文
    </el-button>
    
    <!-- 方式3: 卡片整体可点击 -->
    <div class="news-card" @click="openOriginalLink">
      <img :src="news.coverImage" />
      <h3>{{ news.title }}</h3>
      <p>{{ news.summary }}</p>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      news: null
    };
  },
  async created() {
    await this.fetchNewsDetail();
  },
  methods: {
    async fetchNewsDetail() {
      const newsId = this.$route.params.id;
      try {
        const response = await this.$http.get(`/api/news/${newsId}`);
        if (response.data.code === 200) {
          this.news = response.data.data;
        }
      } catch (error) {
        console.error('获取新闻详情失败:', error);
      }
    },
    
    openOriginalLink() {
      if (this.news && this.news.contentUrl) {
        // 新标签页打开
        window.open(this.news.contentUrl, '_blank', 'noopener,noreferrer');
      } else {
        this.$message.warning('暂无原文链接');
      }
    }
  }
};
</script>

<style scoped>
.news-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.news-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>
```

**React 示例:**
```jsx
import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';

function NewsDetail() {
  const { id } = useParams();
  const [news, setNews] = useState(null);
  
  useEffect(() => {
    fetchNewsDetail();
  }, [id]);
  
  const fetchNewsDetail = async () => {
    try {
      const response = await fetch(`/api/news/${id}`);
      const result = await response.json();
      
      if (result.code === 200) {
        setNews(result.data);
      }
    } catch (error) {
      console.error('获取新闻详情失败:', error);
    }
  };
  
  const handleOpenLink = () => {
    if (news?.contentUrl) {
      window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
    }
  };
  
  if (!news) return <div>加载中...</div>;
  
  return (
    <div className="news-detail">
      <img src={news.coverImage} alt="封面" />
      <h1>{news.title}</h1>
      <p>{news.summary}</p>
      
      <div className="meta-info">
        <span>来源: {news.sourcePlatform}</span>
        <span>作者: {news.author}</span>
        <span>发布时间: {new Date(news.publishTime).toLocaleString()}</span>
      </div>
      
      <button onClick={handleOpenLink} className="btn-primary">
        查看原文
      </button>
    </div>
  );
}

export default NewsDetail;
```

**原生 JavaScript 示例:**
```javascript
// 获取新闻详情并渲染
async function loadNewsDetail(newsId) {
  try {
    const response = await fetch(`/api/news/${newsId}`);
    const result = await response.json();
    
    if (result.code === 200) {
      renderNewsDetail(result.data);
    } else {
      console.error('获取失败:', result.message);
    }
  } catch (error) {
    console.error('网络错误:', error);
  }
}

// 渲染新闻详情
function renderNewsDetail(news) {
  const container = document.getElementById('news-detail');
  
  container.innerHTML = `
    <article class="news-article">
      <header>
        <img src="${news.coverImage}" alt="${news.title}" class="cover-image" />
        <h1>${news.title}</h1>
        <div class="meta">
          <span class="platform">${news.sourcePlatform}</span>
          <span class="author">${news.author || '未知'}</span>
          <time datetime="${news.publishTime}">
            ${new Date(news.publishTime).toLocaleString('zh-CN')}
          </time>
        </div>
      </header>
      
      <section class="summary">
        <p>${news.summary || '暂无摘要'}</p>
      </section>
      
      <footer>
        <a href="${news.contentUrl}" 
           target="_blank" 
           rel="noopener noreferrer"
           class="original-link-btn">
          🔗 查看原文
        </a>
        
        <div class="stats">
          <span>👁️ 阅读: ${news.hotMetrics?.viewCount || 0}</span>
          <span>🔥 热度: ${news.hotMetrics?.hotScore || 0}</span>
          <span>${getTrendIcon(news.hotMetrics?.hotTrend)}</span>
        </div>
      </footer>
    </article>
  `;
}

// 获取趋势图标
function getTrendIcon(trend) {
  switch(trend) {
    case 1: return '📈 上升';
    case -1: return '📉 下降';
    default: return '➡️ 持平';
  }
}

// 使用示例
loadNewsDetail(123);
```

##### 安全注意事项

**使用 `target="_blank"` 时必须添加 `rel="noopener noreferrer"`：**

```html
<!-- ✅ 正确做法 -->
<a href="${news.contentUrl}" target="_blank" rel="noopener noreferrer">
  查看原文
</a>

<!-- ❌ 危险做法（可能导致钓鱼攻击） -->
<a href="${news.contentUrl}" target="_blank">
  查看原文
</a>
```

**原因：**
- `noopener`: 防止新页面通过 `window.opener` 访问原页面
- `noreferrer`: 不发送 Referer 头，保护隐私

##### 移动端适配

```css
/* 移动端优化 */
.original-link-btn {
  display: block;
  width: 100%;
  padding: 12px 20px;
  text-align: center;
  background: #1890ff;
  color: white;
  border-radius: 8px;
  text-decoration: none;
  font-size: 16px;
  margin-top: 20px;
}

.original-link-btn:active {
  opacity: 0.8;
}

/* 防止长按弹出菜单 */
.original-link-btn {
  -webkit-touch-callout: none;
  -webkit-user-select: none;
  user-select: none;
}
```

##### 常见问题

**Q1: contentUrl 为空怎么办？**  
A: 可能是爬虫未抓取到或手动添加时未填写。建议显示"暂无原文链接"提示。

**Q2: 如何在新窗口打开链接？**  
A: 使用 `window.open(url, '_blank')` 或 `<a target="_blank">`。

**Q3: 能否在内嵌 iframe 中显示？**  
A: 大多数网站禁止 iframe 嵌入（X-Frame-Options）。建议直接跳转。

**Q4: 如何统计外链点击次数？**  
A: 可在跳转前调用后端接口记录点击事件：
```javascript
async function trackAndOpen(url) {
  await fetch('/api/news/click-track', {
    method: 'POST',
    body: JSON.stringify({ newsId: news.id })
  });
  window.open(url, '_blank');
}
```

---

### 5. 获取热门新闻排行榜

**接口地址:** `GET /api/news/hot-ranking`

**是否需要登录:** 否

**重要说明:**
- 🔥 **按热度排序**: 根据 `hotScore` 降序排列
- 📊 **综合计算**: hotScore 由阅读量、点赞量、评论量等综合计算
- 🎯 **常用场景**: 首页侧边栏、热门新闻模块

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| limit | Integer | 否 | 10 | 返回数量，建议 5-20 |

**请求示例:**
```
GET /api/news/hot-ranking?limit=10
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "newsId": 123,
      "title": "B站热门视频：Spring Boot实战教程",
      "coverImage": "https://i1.hdslb.com/bfs/archive/abc123.jpg",
      "categoryName": "科技",
      "sourcePlatform": "B站",
      "hotScore": 95.5,
      "hotValue": 8500,
      "viewCount": 1523,
      "hotTrend": 1,
      "rank": 1
    },
    {
      "newsId": 456,
      "title": "知乎热榜：AI技术突破",
      "coverImage": "https://pic1.zhimg.com/v2-xyz.jpg",
      "categoryName": "科技",
      "sourcePlatform": "知乎",
      "hotScore": 88.2,
      "hotValue": 7200,
      "viewCount": 1205,
      "hotTrend": 0,
      "rank": 2
    }
  ]
}
```

**字段说明:**

| 字段 | 类型 | 说明 |
|------|------|------|
| newsId | Long | 新闻ID，用于跳转详情 |
| title | String | 新闻标题 |
| coverImage | String | 封面图URL |
| categoryName | String | 分类名称 |
| sourcePlatform | String | 来源平台 |
| hotScore | Double | 综合热度得分（算法计算） |
| hotValue | Integer | 原始热度值（来自第三方平台） |
| viewCount | Integer | 本站阅读量 |
| hotTrend | Integer | 热度趋势：1=上升↑, 0=持平→, -1=下降↓ |
| rank | Integer | 排名（从1开始） |

---

### 6. 获取最新新闻

**接口地址:** `GET /api/news/latest`

**是否需要登录:** 否

**重要说明:**
- 🕒 **按时间排序**: 根据 `publishTime` 降序排列
- 📰 **最新发布**: 展示最近入库的新闻
- 🎯 **常用场景**: 首页新闻轮播、最新动态

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| limit | Integer | 否 | 10 | 返回数量，建议 5-20 |

**请求示例:**
```
GET /api/news/latest?limit=10
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 999,
      "title": "最新科技资讯",
      "summary": "今日科技圈大事件...",
      "coverImage": "https://example.com/image.jpg",
      "categoryName": "科技",
      "sourcePlatform": "36氪",
      "author": "科技日报",
      "publishTime": "2024-01-20T10:00:00",
      "viewCount": 156,
      "hotScore": 45.2,
      "hotTrend": 1
    }
  ]
}
```

**使用场景对比:**

| 接口 | 排序方式 | 适用场景 |
|------|---------|----------|
| `/api/news/list` | publishTime DESC | 新闻列表页，支持筛选和分页 |
| `/api/news/hot-ranking` | hotScore DESC | 热门排行、侧边栏推荐 |
| `/api/news/latest` | publishTime DESC | 最新动态、轮播图、首屏展示 |

---

### ⚠️ 重要提示：Bilibili 封面URL协议修复

#### 问题说明

之前由于代码bug，部分B站视频封面URL使用了 `http://` 协议，导致在HTTPS页面上无法显示（浏览器Mixed Content安全策略阻止）。

**现已修复：**
1. ✅ **代码层面**: [BilibiliCrawler.java](file:///C:/Users/李佳兴/IdeaProjects/myblog/src/main/java/com/myBlog/Crawler/platform/BilibiliCrawler.java) 已支持自动转换
2. ✅ **数据层面**: 所有旧数据已批量更新为 `https://` 协议
3. ✅ **验证结果**: 57条B站新闻封面全部为 HTTPS

#### 前端检查清单

**1. 检查封面URL协议**
```javascript
// 渲染新闻列表时，检查B站新闻的封面URL
newsList.forEach(news => {
  if (news.sourcePlatform === 'B站') {
    console.log('B站新闻:', news.title);
    console.log('封面URL:', news.coverImage);
    
    // 应该都是 https:// 开头
    if (news.coverImage && !news.coverImage.startsWith('https://')) {
      console.warn('⚠️ 警告: 封面URL不是HTTPS协议!', news.coverImage);
    }
  }
});
```

**2. 图片加载错误处理**
```javascript
// 在 img 标签中添加错误处理
<img 
  :src="news.coverImage" 
  @error="handleImageError"
  alt="封面"
/>

<script>
methods: {
  handleImageError(event) {
    const newsId = event.target.dataset.newsId;
    console.error(`新闻 ${newsId} 封面加载失败`);
    
    // 设置默认封面
    event.target.src = '/default-cover.jpg';
  }
}
</script>
```

**3. 浏览器控制台检查**

打开浏览器开发者工具 → Console，检查是否有以下警告：
```
Mixed Content: The page at 'https://...' was loaded over HTTPS, 
but requested an insecure image 'http://...'. 
This request has been blocked; the content must be served over HTTPS.
```

如果看到此警告，说明仍有HTTP协议的封面URL，请联系后端处理。

**4. Network面板检查**

打开 Network 面板，过滤 `img` 类型请求：
- ✅ 正常: 状态码 200，Protocol 列显示 `h2` 或 `http/1.1`
- ❌ 异常: 状态码 (blocked:mixed-content) 或被阻止

#### 预期效果

修复后，B站视频封面应该能正常显示：

| 平台 | 封面URL示例 | 状态 |
|------|------------|------|
| B站 | `https://i1.hdslb.com/bfs/archive/xxx.jpg` | ✅ 正常 |
| 微博 | `https://wxX.sinaimg.cn/xxx.jpg` | ✅ 正常 |
| 知乎 | `https://picX.zhimg.com/xxx.jpg` | ✅ 正常 |

#### 相关问题排查

如果B站封面仍然无法显示，请检查：

1. **数据库中的URL是否正确**
   ```sql
   SELECT id, title, cover_image 
   FROM news_article 
   WHERE source_platform = 'B站' 
   LIMIT 5;
   ```

2. **图片URL是否可访问**
   - 在浏览器中直接打开封面URL
   - 确认能正常显示图片

3. **CORS跨域问题**
   - B站图片服务器通常允许跨域
   - 检查Network面板是否有CORS错误

4. **缓存问题**
   - 清除浏览器缓存
   - 或使用无痕模式测试

**详细文档**: [主文档 FAQ Q5](./API%20接口文档.md#q5-bilibili-爬虫封面图片为什么为空)

---

### 🔗 新闻点击跳转功能实现指南

**更新日期**: 2026-04-22  
**功能说明**: 点击新闻封面或标题,跳转到原始网页(B站视频、微博文章等)

#### 后端支持

✅ **数据库字段**: `content_url` (varchar(500))  
✅ **API返回**: 新闻列表和详情接口都包含 `contentUrl` 字段  
✅ **数据来源**: 爬虫自动抓取并存储原始链接

**数据示例:**
```sql
SELECT id, title, content_url, source_platform 
FROM news_article 
WHERE source_platform = 'B站' 
LIMIT 3;
```

**返回结果:**
```
| id | title                    | content_url                                      | source_platform |
|----|--------------------------|--------------------------------------------------|----------------|
| 31 | 《崩坏：星穹铁道》动画短片 | https://www.bilibili.com/video/BV1dHoKBDE3x     | B站            |
| 32 | 《抽烟有益身心健康》       | https://www.bilibili.com/video/BV1uGdkB6EDD     | B站            |
| 33 | 美国伊朗真乃卧龙凤雏       | https://www.bilibili.com/video/BV1Uzd1BUEAS     | B站            |
```

#### 前端实现方案

**方案1: Vue.js 实现**

```vue
<template>
  <div class="news-list">
    <div 
      v-for="news in newsList" 
      :key="news.id" 
      class="news-card"
      @click="openNewsLink(news)"
    >
      <!-- 封面图片 - 可点击 -->
      <div class="cover-wrapper">
        <img 
          :src="news.coverImage" 
          :alt="news.title"
          class="cover-image"
          @error="handleImageError"
        />
        <!-- 播放图标 (B站视频) -->
        <div v-if="news.sourcePlatform === 'B站'" class="play-icon">
          ▶
        </div>
      </div>
      
      <!-- 标题 - 可点击 -->
      <h3 class="news-title">{{ news.title }}</h3>
      
      <!-- 摘要 -->
      <p class="news-summary">{{ news.summary }}</p>
      
      <!-- 元信息 -->
      <div class="news-meta">
        <span class="platform">{{ news.sourcePlatform }}</span>
        <span class="author">{{ news.author }}</span>
        <span class="time">{{ formatTime(news.publishTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      newsList: []
    };
  },
  methods: {
    // 打开新闻链接
    openNewsLink(news) {
      if (!news.contentUrl) {
        this.$message.warning('该新闻暂无原文链接');
        return;
      }
      
      // 在新标签页中打开
      window.open(news.contentUrl, '_blank');
      
      // 可选: 记录点击事件
      this.trackClick(news.id);
    },
    
    // 图片加载错误处理
    handleImageError(event) {
      event.target.src = '/default-cover.jpg';
    },
    
    // 格式化时间
    formatTime(time) {
      if (!time) return '';
      const date = new Date(time);
      return date.toLocaleString('zh-CN');
    },
    
    // 追踪点击(可选)
    trackClick(newsId) {
      console.log(`用户点击了新闻: ${newsId}`);
      // 可以发送到后端统计
    }
  }
};
</script>

<style scoped>
.news-card {
  cursor: pointer; /* 鼠标悬停显示手型 */
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
}

.news-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.cover-wrapper {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  opacity: 0.9;
}

.news-title {
  padding: 12px 16px 8px;
  margin: 0;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.news-summary {
  padding: 0 16px;
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

.news-meta {
  padding: 8px 16px;
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.platform {
  color: #007bff;
  font-weight: 500;
}
</style>
```

**方案2: React 实现**

```jsx
import React from 'react';

const NewsCard = ({ news }) => {
  const handleClick = () => {
    if (!news.contentUrl) {
      alert('该新闻暂无原文链接');
      return;
    }
    
    // 在新标签页打开
    window.open(news.contentUrl, '_blank');
  };

  const handleImageError = (e) => {
    e.target.src = '/default-cover.jpg';
  };

  return (
    <div 
      className="news-card" 
      onClick={handleClick}
      style={{ cursor: 'pointer' }}
    >
      <div className="cover-wrapper">
        <img 
          src={news.coverImage} 
          alt={news.title}
          onError={handleImageError}
        />
        {news.sourcePlatform === 'B站' && (
          <div className="play-icon">▶</div>
        )}
      </div>
      
      <h3>{news.title}</h3>
      <p>{news.summary}</p>
      
      <div className="meta">
        <span>{news.sourcePlatform}</span>
        <span>{news.author}</span>
      </div>
    </div>
  );
};

export default NewsCard;
```

**方案3: 纯HTML/JavaScript**

```html
<div class="news-list">
  <!-- 新闻卡片 -->
  <div class="news-card" onclick="openNewsLink('https://www.bilibili.com/video/BV1dHoKBDE3x')">
    <img src="https://i0.hdslb.com/bfs/archive/xxx.jpg" alt="封面" />
    <h3>新闻标题</h3>
    <p>新闻摘要</p>
  </div>
</div>

<script>
function openNewsLink(url) {
  if (!url) {
    alert('该新闻暂无原文链接');
    return;
  }
  
  // 新标签页打开
  window.open(url, '_blank');
}
</script>
```

#### 交互设计建议

**1. 视觉反馈**
- ✅ 鼠标悬停时显示手型光标 (`cursor: pointer`)
- ✅ 悬停时添加阴影或缩放效果
- ✅ 点击时有按压效果

**2. 平台标识**
- B站视频: 显示播放按钮图标 ▶
- 微博: 显示微博logo
- 知乎: 显示知乎logo

**3. 新标签页打开**
- 使用 `window.open(url, '_blank')` 在新标签页打开
- 避免跳出当前页面,保持用户体验

**4. 错误处理**
- 如果 `contentUrl` 为空,给出友好提示
- 图片加载失败时显示默认封面

**5. 无障碍访问**
```html
<!-- 添加键盘支持 -->
<div 
  class="news-card" 
  tabindex="0"
  role="button"
  @click="openNewsLink(news)"
  @keydown.enter="openNewsLink(news)"
  @keydown.space.prevent="openNewsLink(news)"
>
```

#### 各平台链接示例

| 平台 | contentUrl 示例 | 打开效果 |
|------|----------------|----------|
| B站 | `https://www.bilibili.com/video/BV1dHoKBDE3x` | B站视频播放页 |
| 微博 | `https://m.weibo.cn/detail/xxx` | 微博详情页 |
| 知乎 | `https://www.zhihu.com/question/xxx` | 知乎问题页 |
| 百度 | `https://top.baidu.com/board?tab=xxx` | 百度热点页 |
| 抖音 | `https://www.douyin.com/hot/xxx` | 抖音热点页 |
| 头条 | `https://www.toutiao.com/hot-event/xxx` | 头条热点页 |

#### 测试检查清单

- [ ] 点击封面能跳转到正确页面
- [ ] 点击标题能跳转到正确页面
- [ ] B站视频能正常播放
- [ ] 新标签页打开,不影响当前页面
- [ ] 鼠标悬停显示手型光标
- [ ] 无 contentUrl 时有友好提示
- [ ] 移动端点击正常工作
- [ ] 键盘Tab键可以聚焦,Enter键可以打开

#### 高级功能(可选)

**1. 右键菜单**
```javascript
// 阻止默认右键菜单,提供自定义选项
<div @contextmenu.prevent="showContextMenu(news)">
```

**2. 中键打开**
```javascript
// 鼠标中键点击也在新标签页打开
<div @mousedown="handleMouseDown($event, news)">

methods: {
  handleMouseDown(event, news) {
    if (event.button === 1) { // 中键
      window.open(news.contentUrl, '_blank');
    }
  }
}
```

**3. 复制链接**
```javascript
// 长按或右键复制新闻链接
async function copyLink(news) {
  try {
    await navigator.clipboard.writeText(news.contentUrl);
    this.$message.success('链接已复制');
  } catch (err) {
    this.$message.error('复制失败');
  }
}
```

**4. 分享功能**
```javascript
// 调用系统分享
function shareNews(news) {
  if (navigator.share) {
    navigator.share({
      title: news.title,
      text: news.summary,
      url: news.contentUrl
    });
  } else {
    // 降级方案: 复制链接
    copyLink(news);
  }
}
```

---

### 3. 获取新闻详情

**接口地址:** `GET /api/news/{id}`

**是否需要登录:** 否

**路径参数:**
- `id`: 新闻ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "重要新闻标题",
    "summary": "新闻摘要",
    "contentUrl": "https://weibo.com/xxx",
    "coverImage": "https://example.com/image.jpg",
    "category": {
      "id": 1,
      "name": "热点"
    },
    "sourcePlatform": "微博",
    "author": "人民日报",
    "publishTime": "2024-01-01T10:00:00",
    "createTime": "2024-01-01T10:00:00",
    "hotMetrics": {
      "hotValue": 1000000,
      "hotScore": 95.50,
      "viewCount": 1001,
      "hotTrend": 1,
      "updateTime": "2024-01-01T10:05:00"
    }
  }
}
```

**字段说明:**
- `category`: 分类信息对象,包含 id 和 name
- `contentUrl`: 原文跳转链接(前端可用于"查看原文"按钮)
- `hotMetrics`: 热度指标对象
  - `hotValue`: 原始热度值(来自爬虫)
  - `hotScore`: 综合热度得分
  - `viewCount`: 阅读量
  - `hotTrend`: 热度趋势(1=上升, 0=持平, -1=下降)
  - `updateTime`: 热度数据更新时间

**说明:**
- 每次访问会自动增加阅读量(viewCount)
- 包含完整的分类信息

---

### 4. 删除新闻

**接口地址:** `DELETE /api/news/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 新闻ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": "删除成功"
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "删除失败",
  "data": null
}
```

**说明:**
- 采用逻辑删除,不会真正从数据库删除
- 将 status 字段设置为 'deleted'

---

### 5. 获取热门新闻排行榜

**接口地址:** `GET /api/news/hot-ranking`

**是否需要登录:** 否

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 | 示例 |
|------|------|------|--------|------|------|
| limit | Integer | 否 | 10 | 返回数量 | 10 |

**请求示例:**
```
GET /api/news/hot-ranking?limit=10
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "newsId": 1,
      "title": "重要新闻标题",
      "coverImage": "https://example.com/image.jpg",
      "categoryName": "热点",
      "sourcePlatform": "微博",
      "hotScore": 95.50,
      "hotValue": 1000000,
      "viewCount": 1000,
      "hotTrend": 1,
      "rank": 1
    },
    {
      "newsId": 2,
      "title": "第二条新闻",
      "coverImage": "https://example.com/image2.jpg",
      "categoryName": "娱乐",
      "sourcePlatform": "B站",
      "hotScore": 88.30,
      "hotValue": 800000,
      "viewCount": 800,
      "hotTrend": 0,
      "rank": 2
    }
  ]
}
```

**字段说明:**
- `newsId`: 新闻ID
- `hotScore`: 综合热度得分
- `hotValue`: 原始热度值
- `hotTrend`: 热度趋势(1=上升, 0=持平, -1=下降)
- `rank`: 排名位置
```

**说明:**
- 按热度得分(hotScore)降序排列
- 返回最热门的新闻

---

### 6. 获取最新新闻

**接口地址:** `GET /api/news/latest`

**是否需要登录:** 否

**查询参数:**

| 参数 | 类型 | 必填 | 默认值 | 说明 | 示例 |
|------|------|------|--------|------|------|
| limit | Integer | 否 | 10 | 返回数量 | 10 |

**请求示例:**
```
GET /api/news/latest?limit=10
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "最新新闻标题",
      "summary": "新闻摘要",
      "coverImage": "https://example.com/image.jpg",
      "categoryName": "科技",
      "author": "新华社",
      "sourcePlatform": "百度",
      "publishTime": "2024-01-01T12:00:00",
      "viewCount": 500,
      "hotScore": 75.20,
      "hotTrend": 1
    }
  ]
}
```

**说明:**
- ⚠️ **逻辑删除**: 采用逻辑删除，不会真正从数据库删除
- 📌 **is_deleted 字段**: 将 `is_deleted` 字段设置为 `1`
- 👁️ **仍可查看**: 删除后的文章仍然可以通过 `/api/news/list` 接口查询到
- 🔒 **建议操作**: 如需彻底隐藏文章，建议前端根据业务需求进行过滤

---

## 新闻分类管理模块

### 1. 获取所有分类

**接口地址:** `GET /api/news/category/list`

**是否需要登录:** 否

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "热点",
      "sortOrder": 1,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    },
    {
      "id": 2,
      "name": "科技",
      "sortOrder": 2,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

**说明:**
- 按排序权重(sortOrder)降序返回
- 数字越小越靠前

---

### 2. 根据ID获取分类

**接口地址:** `GET /api/news/category/{id}`

**是否需要登录:** 否

**路径参数:**
- `id`: 分类ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "热点",
    "sortOrder": 1,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

---

### 3. 创建分类

**接口地址:** `POST /api/news/category`

**是否需要登录:** 是

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 是 | 分类名称 | "娱乐" |
| sortOrder | Integer | 否 | 排序权重 | 3 |

**请求示例:**
```
POST /api/news/category?name=娱乐&sortOrder=3
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 3,
    "name": "娱乐",
    "sortOrder": 3,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "分类名称不能为空",
  "data": null
}
```

---

### 4. 更新分类

**接口地址:** `PUT /api/news/category/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 分类ID

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| name | String | 是 | 分类名称 | "娱乐新闻" |
| sortOrder | Integer | 否 | 排序权重 | 2 |

**请求示例:**
```
PUT /api/news/category/3?name=娱乐新闻&sortOrder=2
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": "更新成功"
}
```

---

### 5. 删除分类

**接口地址:** `DELETE /api/news/category/{id}`

**是否需要登录:** 是

**路径参数:**
- `id`: 分类ID

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": "删除成功"
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "删除失败",
  "data": null
}
```

---

## 新闻爬虫模块

### 1. 全平台爬取

**接口地址:** `POST /api/news/crawler/crawl-all`

**是否需要登录:** 是

**接口说明:**
- 手动触发所有平台的新闻爬取
- 支持的平台:微博、B站、知乎、百度、头条、抖音

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalPlatforms": 6,
    "successPlatforms": 5,
    "failedPlatforms": 1,
    "totalArticles": 150,
    "details": {
      "微博": {
        "status": "success",
        "articleCount": 30
      },
      "B站": {
        "status": "success",
        "articleCount": 25
      },
      "知乎": {
        "status": "success",
        "articleCount": 20
      },
      "百度": {
        "status": "success",
        "articleCount": 35
      },
      "头条": {
        "status": "success",
        "articleCount": 40
      },
      "抖音": {
        "status": "failed",
        "error": "网络超时"
      }
    }
  }
}
```

**前端实现示例:**
```javascript
async function crawlAllPlatforms() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/news/crawler/crawl-all', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('爬取完成:', result.data);
    alert(`爬取完成!共获取 ${result.data.totalArticles} 条新闻`);
  } else {
    alert(result.message);
  }
}
```

---

### 2. 指定平台爬取

**接口地址:** `POST /api/news/crawler/crawl/{platform}`

**是否需要登录:** 是

**路径参数:**
- `platform`: 平台名称(微博/B站/知乎/百度/头条/抖音)

**请求示例:**
```
POST /api/news/crawler/crawl/微博
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "platform": "微博",
    "status": "success",
    "articleCount": 30,
    "duration": "5.2s"
  }
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "爬取失败: 不支持的平台",
  "data": null
}
```

**前端实现示例:**
```javascript
async function crawlPlatform(platform) {
  const token = localStorage.getItem('token');
  const response = await fetch(`http://localhost:8080/api/news/crawler/crawl/${encodeURIComponent(platform)}`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log(`${platform} 爬取完成:`, result.data);
    alert(`${platform} 爬取完成!获取 ${result.data.articleCount} 条新闻`);
  } else {
    alert(result.message);
  }
}
```

**支持的平台:**

| 平台名称 | 参数值 | 说明 |
|---------|--------|------|
| 微博 | 微博 | 微博热搜 |
| B站 | B站 | B站热门视频 |
| 知乎 | 知乎 | 知乎热榜 |
| 百度 | 百度 | 百度热搜 |
| 头条 | 头条 | 今日头条热榜 |
| 抖音 | 抖音 | 抖音热点 |

**注意:** 平台参数使用中文名称,URL中需要编码。例如: `/api/news/crawler/crawl/%E5%BE%AE%E5%8D%9A`

---

### 3. 获取可用平台列表

**接口地址:** `GET /api/news/crawler/platforms`

**是否需要登录:** 否

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "success",
  "data": ["微博", "B站", "知乎", "百度", "头条", "抖音"]
}
```

**前端实现示例:**
```javascript
async function getAvailablePlatforms() {
  const response = await fetch('http://localhost:8080/api/news/crawler/platforms');
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('可用平台:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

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

### 1. 发送聊天消息（HTTP 方式）

**接口地址:** `POST /api/chat/send`

**是否需要登录:** 是

**接口说明:**
- 此接口为异步处理，立即返回成功
- AI 回复会通过 WebSocket 推送给前端
- sessionId 用于标识一次完整的对话会话
- 相同 sessionId 的对话会有上下文关联

**请求参数:**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| content | String | 是 | 聊天内容 | "你好，AI 助手！" |
| sessionId | String | 是 | 会话 ID（前端生成 UUID） | "session_123456" |
| userId | Long | 是 | 用户 ID | 1 |

**请求示例:**
```json
{
  "content": "你好，AI 助手！",
  "sessionId": "session_123456",
  "userId": 1
}
```

**成功响应 (200):**
```json
{
  "code": 200,
  "message": "请求响应成功",
  "data": "请求响应成功"
}
```

**失败响应示例:**
```json
{
  "code": 400,
  "message": "参数错误",
  "data": null
}
```

**前端实现示例:**
```javascript
async function sendChatMessage(content, sessionId, userId) {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:8080/api/chat/send', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      content,
      sessionId,
      userId
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    console.log('消息已发送，等待 AI 回复...');
    // AI 回复会通过 WebSocket 推送
  } else {
    alert(result.message);
  }
}
```

**说明:**
- 推荐使用 WebSocket 方式进行实时聊天（见下方 WebSocket 章节）
- HTTP 方式适合测试或特殊场景

---

### 2. 获取聊天历史记录

**接口地址:** `GET /api/chat/history/{userId}`

**是否需要登录:** 否

**路径参数:**
- `userId`: 用户 ID

**成功响应 (200):**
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

**字段说明:**
- `role`: 消息角色
  - `user`: 用户发送的消息
  - `assistant`: AI 助手的回复
  - `system`: 系统提示词
- `sessionId`: 会话 ID，相同会话的消息具有相同的 sessionId
- `createdAt`: 消息创建时间

**前端实现示例:**
```javascript
async function getChatHistory(userId) {
  const response = await fetch(`http://localhost:8080/api/chat/history/${userId}`);
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('聊天历史:', result.data);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 渲染聊天历史
function renderChatHistory(messages) {
  const chatBox = document.getElementById('chatBox');
  chatBox.innerHTML = '';
  
  messages.forEach(msg => {
    const div = document.createElement('div');
    div.className = msg.role === 'user' ? 'message-user' : 'message-ai';
    
    if (msg.role === 'user') {
      div.innerHTML = `<div class="message-content">${msg.content}</div>`;
    } else {
      div.innerHTML = `
        <div class="avatar">🤖</div>
        <div class="message-content">${msg.content}</div>
      `;
    }
    
    chatBox.appendChild(div);
  });
  
  chatBox.scrollTop = chatBox.scrollHeight;
}
```

**说明:**
- 默认返回最近 50 条聊天记录
- 按时间正序排列
- 可用于恢复之前的对话会话

---

### 3. 根据用户ID获取聊天历史（备用接口）

**接口地址:** `GET /api/chat/history/user/{userId}`

**是否需要登录:** 否

**路径参数:**
- `userId`: 用户 ID

**说明:**
- 与 `/api/chat/history/{userId}` 功能相同
- 作为备用接口，提供更明确的路径语义
- 响应格式完全一致

---

### 4. 获取在线用户列表

**接口地址:** `GET /api/chat/online-users`

**是否需要登录:** 否

**成功响应 (200):**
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
      },
      {
        "sessionId": "session_789012",
        "userId": 2,
        "connectedAt": "2024-01-01T10:05:00"
      }
    ]
  }
}
```

**字段说明:**
- `totalOnlineUsers`: 在线用户总数
- `sessions`: 所有会话列表
  - `sessionId`: 会话 ID
  - `userId`: 用户 ID
  - `connectedAt`: 连接时间

**前端实现示例:**
```javascript
async function getOnlineUsers() {
  const response = await fetch('http://localhost:8080/api/chat/online-users');
  const result = await response.json();
  
  if (result.code === 200) {
    console.log('在线用户数:', result.data.totalOnlineUsers);
    console.log('会话列表:', result.data.sessions);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

**说明:**
- 返回当前所有通过 WebSocket 连接的在线用户信息
- 可用于显示在线人数或会话管理

---

### 5. WebSocket 实时聊天（推荐）

**WebSocket 连接地址:**
```
ws://localhost:8080/api/ws
```

**注意:**
- 后端配置路径为 `/api/ws`
- 前端连接时需要使用正确的 URL
- 确保后端服务已启动且端口正确

#### 客户端发送消息格式

**注册会话:**
```json
{
  "type": "REGISTER_USER",
  "userId": 1
}
```

**发送聊天消息:**
```json
{
  "type": "CHAT",
  "content": "你好，AI 助手！",
  "sessionId": "session_123456",
  "userId": 1
}
```

#### 服务端推送消息格式

**连接成功通知:**
```json
{
  "type": "CONNECT",
  "content": "连接成功",
  "sessionId": "session_123456",
  "userId": 1
}
```

**消息接收确认:**
```json
{
  "type": "RECEIVED",
  "content": "消息已接收",
  "sessionId": "session_123456",
  "userId": 1
}
```

**AI 回复消息:**
```json
{
  "type": "CHAT",
  "content": "你好！我是 AI 助手，有什么我可以帮你的吗？",
  "sessionId": "session_123456",
  "userId": 1
}
```

**错误消息:**
```json
{
  "type": "ERROR",
  "content": "错误信息",
  "sessionId": "session_123456",
  "userId": 1
}
```

**消息类型说明:**

| type | 说明 | 方向 |
|------|------|------|
| REGISTER_USER | 注册用户会话 | 客户端 → 服务端 |
| CHAT | 聊天消息 | 双向 |
| CONNECT | 连接成功通知 | 服务端 → 客户端 |
| RECEIVED | 消息接收确认 | 服务端 → 客户端 |
| ERROR | 错误消息 | 服务端 → 客户端 |

**前端完整实现示例:**

```javascript
class ChatWebSocket {
  constructor(userId) {
    this.userId = userId;
    this.ws = null;
    this.sessionId = this.generateSessionId();
    this.reconnectAttempts = 0;
    this.maxReconnectAttempts = 5;
  }
  
  generateSessionId() {
    return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
  }
  
  connect() {
    console.log('正在连接 WebSocket...');
    this.ws = new WebSocket('ws://localhost:8080/api/ws');
    
    this.ws.onopen = () => {
      console.log('✅ WebSocket 连接成功');
      this.reconnectAttempts = 0;
      
      // 注册用户会话
      this.send({
        type: 'REGISTER_USER',
        userId: this.userId
      });
    };
    
    this.ws.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data);
        this.handleMessage(message);
      } catch (error) {
        console.error('解析消息失败:', error);
      }
    };
    
    this.ws.onerror = (error) => {
      console.error('❌ WebSocket 错误:', error);
    };
    
    this.ws.onclose = () => {
      console.log('⚠️ WebSocket 连接关闭');
      this.attemptReconnect();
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
      default:
        console.warn('未知消息类型:', message.type);
    }
  }
  
  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(data));
    } else {
      console.error('WebSocket 未连接');
    }
  }
  
  sendMessage(content) {
    // 显示用户消息
    this.displayUserMessage(content);
    
    // 发送到服务器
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
    div.innerHTML = `<div class="message-content">${this.escapeHtml(content)}</div>`;
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
  }
  
  displayAIReply(content) {
    const chatBox = document.getElementById('chatBox');
    const div = document.createElement('div');
    div.className = 'message-ai';
    div.innerHTML = `
      <div class="avatar">🤖</div>
      <div class="message-content">${this.escapeHtml(content)}</div>
    `;
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
  }
  
  escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
  }
  
  attemptReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++;
      const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000);
      console.log(`${delay}ms 后尝试重连 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`);
      setTimeout(() => this.connect(), delay);
    } else {
      console.error('达到最大重连次数，请刷新页面重试');
      alert('连接断开，请刷新页面重试');
    }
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

// 发送消息
function sendMessage() {
  const input = document.getElementById('messageInput');
  const content = input.value.trim();
  if (content) {
    chat.sendMessage(content);
    input.value = '';
  }
}
```

**Vue 组件示例:**

```vue
<template>
  <div class="chat-container">
    <!-- 聊天消息区域 -->
    <div class="chat-box" ref="chatBox">
      <div 
        v-for="msg in messages" 
        :key="msg.id"
        :class="['message', msg.role === 'user' ? 'message-user' : 'message-ai']"
      >
        <div v-if="msg.role === 'assistant'" class="avatar">🤖</div>
        <div class="message-content">{{ msg.content }}</div>
      </div>
    </div>
    
    <!-- 输入区域 -->
    <div class="input-area">
      <input 
        v-model="inputMessage" 
        @keyup.enter="sendMessage"
        placeholder="输入消息..."
      />
      <button @click="sendMessage" :disabled="sending">
        {{ sending ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      ws: null,
      sessionId: '',
      userId: 1, // 从登录信息获取
      messages: [],
      inputMessage: '',
      sending: false
    };
  },
  mounted() {
    this.initWebSocket();
    this.loadChatHistory();
  },
  beforeDestroy() {
    if (this.ws) {
      this.ws.close();
    }
  },
  methods: {
    initWebSocket() {
      this.sessionId = 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
      this.ws = new WebSocket('ws://localhost:8080/api/ws');
      
      this.ws.onopen = () => {
        console.log('WebSocket 连接成功');
        this.ws.send(JSON.stringify({
          type: 'REGISTER_USER',
          userId: this.userId
        }));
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
      };
    },
    
    handleMessage(message) {
      switch(message.type) {
        case 'CHAT':
          this.messages.push({
            id: Date.now(),
            role: 'assistant',
            content: message.content
          });
          this.scrollToBottom();
          break;
        case 'ERROR':
          alert(message.content);
          break;
      }
    },
    
    async sendMessage() {
      if (!this.inputMessage.trim() || this.sending) return;
      
      const content = this.inputMessage.trim();
      this.sending = true;
      
      // 添加用户消息到列表
      this.messages.push({
        id: Date.now(),
        role: 'user',
        content: content
      });
      this.scrollToBottom();
      
      // 通过 WebSocket 发送
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.ws.send(JSON.stringify({
          type: 'CHAT',
          content: content,
          sessionId: this.sessionId,
          userId: this.userId
        }));
      }
      
      this.inputMessage = '';
      this.sending = false;
    },
    
    async loadChatHistory() {
      try {
        const response = await fetch(`/api/chat/history/${this.userId}`);
        const result = await response.json();
        
        if (result.code === 200) {
          this.messages = result.data.map(msg => ({
            id: msg.id,
            role: msg.role,
            content: msg.content
          }));
          this.scrollToBottom();
        }
      } catch (error) {
        console.error('加载聊天历史失败:', error);
      }
    },
    
    scrollToBottom() {
      this.$nextTick(() => {
        const chatBox = this.$refs.chatBox;
        if (chatBox) {
          chatBox.scrollTop = chatBox.scrollHeight;
        }
      });
    }
  }
};
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-box {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  margin-bottom: 15px;
  display: flex;
}

.message-user {
  justify-content: flex-end;
}

.message-ai {
  justify-content: flex-start;
}

.avatar {
  font-size: 24px;
  margin-right: 10px;
}

.message-content {
  max-width: 70%;
  padding: 10px 15px;
  border-radius: 10px;
  background: #f0f0f0;
}

.message-user .message-content {
  background: #007bff;
  color: white;
}

.input-area {
  display: flex;
  padding: 10px;
  border-top: 1px solid #ddd;
}

.input-area input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
}

.input-area button {
  margin-left: 10px;
  padding: 10px 20px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

.input-area button:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>
```

**注意事项:**
1. **自动重连**: 实现了指数退避重连策略
2. **XSS 防护**: 对用户输入进行 HTML 转义
3. **会话管理**: 每个连接生成唯一的 sessionId
4. **消息顺序**: 保证消息按时间顺序显示
5. **滚动定位**: 新消息自动滚动到底部

---

## 总结

本文档补充了以下模块的完整接口说明:

1. **分类管理模块** - 6个接口(CRUD + 树形结构)
2. **标签管理模块** - 6个接口(CRUD + 热门标签)
3. **新闻模块** - 6个接口(文章CRUD + 排行榜 + 最新新闻)
4. **新闻分类管理模块** - 5个接口(CRUD + 列表)
5. **新闻爬虫模块** - 3个接口(全平台爬取 + 单平台爬取 + 平台列表)
6. **AI 聊天模块** - 5个接口(HTTP发送 + 历史记录 + 在线用户 + WebSocket)

**总计新增接口: 31个**

所有接口均包含:
- 详细的请求参数说明
- 完整的请求/响应示例
- 前端JavaScript实现代码
- Vue组件示例（部分接口）
- 错误处理说明
- 使用注意事项

### 📢 重要更新通知

#### v2.8 (2026-04-22) - Bilibili 封面URL协议修复

**问题**: B站视频封面无法显示

**原因**: 旧数据中封面URL使用 `http://` 协议，浏览器Mixed Content安全策略阻止加载

**解决方案**:
1. ✅ 后端代码已修复 ([BilibiliCrawler.java](file:///C:/Users/李佳兴/IdeaProjects/myblog/src/main/java/com/myBlog/Crawler/platform/BilibiliCrawler.java))
2. ✅ 数据库旧数据已批量更新为 HTTPS
3. ✅ 新爬取的数据自动使用 HTTPS

**前端需要做的**:
- ✅ 检查新闻列表中的B站封面是否正常显示
- ✅ 查看浏览器控制台是否有 Mixed Content 警告
- ✅ 如有问题，参考 [前端检查清单](#️-重要提示bilibili-封面url协议修复)

**详细文档**: [主文档 FAQ Q5](./API%20接口文档.md#q5-bilibili-爬虫封面图片为什么为空)

---

## 🚀 前端新闻跳转功能 - 完整实现指南

**更新日期**: 2026-04-22  
**适用对象**: 前端开发人员  
**难度等级**: ⭐⭐ (初级)

### 📋 目录

1. [快速开始](#快速开始)
2. [API数据说明](#api数据说明)
3. [Vue.js 完整实现](#vuejs-完整实现)
4. [React 完整实现](#react-完整实现)
5. [原生 JavaScript 实现](#原生-javascript-实现)
6. [移动端适配](#移动端适配)
7. [常见问题](#常见问题)
8. [最佳实践](#最佳实践)

---

### 快速开始

#### 核心概念

新闻系统中的每条数据都包含一个 `contentUrl` 字段，这是原始网页的链接地址。前端需要实现点击新闻卡片后跳转到这个URL。

**最简单的实现：**
```html
<a :href="news.contentUrl" target="_blank" rel="noopener noreferrer">
  {{ news.title }}
</a>
```

---

### API数据说明

#### 1. 列表接口返回的数据结构

**请求:**
```
GET /api/news/list?page=1&size=10
```

**响应:**
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 246,
        "title": "学会这个就可以去仙鹤制衣了",
        "summary": "摘要内容...",
        "contentUrl": "https://www.bilibili.com/video/BV1UPdmBnEGQ",  // ⭐ 关键字段
        "coverImage": "https://i1.hdslb.com/bfs/archive/...jpg",
        "sourcePlatform": "B站",
        "author": "作者名",
        "publishTime": "2024-01-20T10:00:00",
        "viewCount": 1523,
        "hotScore": 95.5,
        "hotTrend": 1
      }
    ]
  }
}
```

#### 2. 详情接口返回的数据结构

**请求:**
```
GET /api/news/246
```

**响应:**
```json
{
  "code": 200,
  "data": {
    "id": 246,
    "title": "学会这个就可以去仙鹤制衣了",
    "contentUrl": "https://www.bilibili.com/video/BV1UPdmBnEGQ",  // ⭐ 关键字段
    "coverImage": "https://i1.hdslb.com/bfs/archive/...jpg",
    "category": {
      "id": 2,
      "name": "科技"
    },
    "sourcePlatform": "B站",
    "author": "作者名",
    "publishTime": "2024-01-20T10:00:00",
    "hotMetrics": {
      "viewCount": 1523,
      "hotScore": 95.5,
      "hotTrend": 1
    }
  }
}
```

#### 3. contentUrl 字段说明

| 属性 | 说明 |
|------|------|
| 字段名 | `contentUrl` |
| 类型 | String |
| 是否必填 | 是（但可能为null） |
| 示例值 | `https://www.bilibili.com/video/BV1UPdmBnEGQ` |
| 用途 | 点击后跳转到原始网页 |

**不同平台的URL示例：**

| 平台 | URL示例 |
|------|---------|
| B站 | `https://www.bilibili.com/video/BV1xxx` |
| 微博 | `https://m.weibo.cn/detail/xxx` |
| 知乎 | `https://www.zhihu.com/question/xxx` |
| 抖音 | `https://www.douyin.com/search/xxx` |
| 今日头条 | `https://www.toutiao.com/article/xxx` |
| 36氪 | `https://36kr.com/p/xxx` |

---

### Vue.js 完整实现

#### 方案1: 基础版（推荐新手）

```vue
<template>
  <div class="news-list">
    <div 
      v-for="news in newsList" 
      :key="news.id" 
      class="news-card"
      @click="handleNewsClick(news)"
    >
      <!-- 封面图 -->
      <img :src="news.coverImage" :alt="news.title" />
      
      <!-- 标题 -->
      <h3>{{ news.title }}</h3>
      
      <!-- 摘要 -->
      <p>{{ news.summary }}</p>
      
      <!-- 平台标识 -->
      <span class="platform-tag">{{ news.sourcePlatform }}</span>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      newsList: []
    };
  },
  async created() {
    await this.fetchNewsList();
  },
  methods: {
    // 获取新闻列表
    async fetchNewsList() {
      try {
        const response = await this.$http.get('/api/news/list', {
          params: { page: 1, size: 10 }
        });
        
        if (response.data.code === 200) {
          this.newsList = response.data.data.records;
        }
      } catch (error) {
        console.error('获取新闻列表失败:', error);
        this.$message.error('加载失败');
      }
    },
    
    // ⭐ 处理新闻点击 - 核心方法
    handleNewsClick(news) {
      // 1. 检查是否有链接
      if (!news.contentUrl) {
        this.$message.warning('该新闻暂无原文链接');
        return;
      }
      
      // 2. 在新标签页打开
      window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
    }
  }
};
</script>

<style scoped>
.news-card {
  padding: 15px;
  margin-bottom: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
  cursor: pointer;  /* ⭐ 显示手型光标 */
  transition: all 0.3s;
}

.news-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);  /* ⭐ 悬停效果 */
  transform: translateY(-2px);
}

.news-card img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.platform-tag {
  display: inline-block;
  padding: 2px 8px;
  background: #f0f0f0;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
}
</style>
```

#### 方案2: 进阶版（带平台图标和动画）

```vue
<template>
  <div class="news-grid">
    <div 
      v-for="news in newsList" 
      :key="news.id" 
      class="news-card"
      :class="getPlatformClass(news.sourcePlatform)"
      @click="openNewsLink(news)"
      @mouseenter="hoveredId = news.id"
      @mouseleave="hoveredId = null"
    >
      <!-- 封面图容器 -->
      <div class="cover-wrapper">
        <img 
          :src="news.coverImage || '/default-cover.jpg'" 
          :alt="news.title"
          @error="handleImageError"
        />
        
        <!-- 平台图标 -->
        <div class="platform-icon">
          {{ getPlatformIcon(news.sourcePlatform) }}
        </div>
        
        <!-- 播放按钮（仅B站） -->
        <div v-if="news.sourcePlatform === 'B站'" class="play-button">
          ▶
        </div>
        
        <!-- 悬停遮罩 -->
        <div v-show="hoveredId === news.id" class="hover-overlay">
          <span>点击查看原文</span>
        </div>
      </div>
      
      <!-- 内容区 -->
      <div class="content">
        <h3 class="title">{{ news.title }}</h3>
        <p class="summary">{{ news.summary }}</p>
        
        <div class="meta">
          <span class="author">{{ news.author }}</span>
          <span class="time">{{ formatTime(news.publishTime) }}</span>
          <span class="views">👁️ {{ news.viewCount }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      newsList: [],
      hoveredId: null
    };
  },
  async created() {
    await this.fetchNewsList();
  },
  methods: {
    async fetchNewsList() {
      const response = await this.$http.get('/api/news/list', {
        params: { page: 1, size: 12 }
      });
      
      if (response.data.code === 200) {
        this.newsList = response.data.data.records;
      }
    },
    
    // ⭐ 打开新闻链接
    openNewsLink(news) {
      if (!news.contentUrl) {
        this.$notify({
          title: '提示',
          message: '该新闻暂无原文链接',
          type: 'warning'
        });
        return;
      }
      
      // 新标签页打开，并添加安全参数
      window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
    },
    
    // 图片加载失败处理
    handleImageError(event) {
      event.target.src = '/default-cover.jpg';
    },
    
    // 获取平台图标
    getPlatformIcon(platform) {
      const icons = {
        'B站': '📺',
        '微博': '🔥',
        '知乎': '💡',
        '抖音': '🎵',
        '今日头条': '📰',
        '36氪': '💼'
      };
      return icons[platform] || '📄';
    },
    
    // 获取平台样式类
    getPlatformClass(platform) {
      return `platform-${platform}`;
    },
    
    // 格式化时间
    formatTime(time) {
      if (!time) return '';
      const date = new Date(time);
      const now = new Date();
      const diff = now - date;
      
      // 小于1小时显示分钟
      if (diff < 3600000) {
        return `${Math.floor(diff / 60000)}分钟前`;
      }
      // 小于24小时显示小时
      if (diff < 86400000) {
        return `${Math.floor(diff / 3600000)}小时前`;
      }
      // 否则显示日期
      return date.toLocaleDateString('zh-CN');
    }
  }
};
</script>

<style scoped>
.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  padding: 20px;
}

.news-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.news-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.cover-wrapper {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.news-card:hover .cover-wrapper img {
  transform: scale(1.05);
}

.platform-icon {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 8px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: 4px;
  font-size: 16px;
}

.play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  line-height: 60px;
  text-align: center;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  border-radius: 50%;
  font-size: 24px;
  opacity: 0;
  transition: opacity 0.3s;
}

.news-card:hover .play-button {
  opacity: 1;
}

.hover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  font-weight: bold;
}

.content {
  padding: 15px;
}

.title {
  margin: 0 0 10px 0;
  font-size: 16px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.summary {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}
</style>
```

---

### React 完整实现

#### 使用 Hooks 的实现

```jsx
import React, { useState, useEffect } from 'react';

// 新闻卡片组件
const NewsCard = ({ news }) => {
  const [imageError, setImageError] = useState(false);
  
  // ⭐ 处理点击事件
  const handleClick = () => {
    if (!news.contentUrl) {
      alert('该新闻暂无原文链接');
      return;
    }
    
    // 新标签页打开
    window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
  };
  
  // 图片错误处理
  const handleImageError = () => {
    setImageError(true);
  };
  
  // 获取平台图标
  const getPlatformIcon = (platform) => {
    const icons = {
      'B站': '📺',
      '微博': '🔥',
      '知乎': '💡',
      '抖音': '🎵'
    };
    return icons[platform] || '📄';
  };
  
  return (
    <div 
      className="news-card"
      onClick={handleClick}
      style={{ cursor: 'pointer' }}
    >
      {/* 封面图 */}
      <div className="cover-wrapper">
        <img 
          src={imageError ? '/default-cover.jpg' : news.coverImage} 
          alt={news.title}
          onError={handleImageError}
        />
        
        {/* 平台图标 */}
        <span className="platform-icon">
          {getPlatformIcon(news.sourcePlatform)}
        </span>
      </div>
      
      {/* 内容 */}
      <div className="content">
        <h3>{news.title}</h3>
        <p>{news.summary}</p>
        
        <div className="meta">
          <span>{news.author}</span>
          <span>👁️ {news.viewCount}</span>
        </div>
      </div>
    </div>
  );
};

// 新闻列表组件
const NewsList = () => {
  const [newsList, setNewsList] = useState([]);
  const [loading, setLoading] = useState(true);
  
  useEffect(() => {
    fetchNewsList();
  }, []);
  
  const fetchNewsList = async () => {
    try {
      setLoading(true);
      const response = await fetch('/api/news/list?page=1&size=10');
      const result = await response.json();
      
      if (result.code === 200) {
        setNewsList(result.data.records);
      }
    } catch (error) {
      console.error('获取新闻列表失败:', error);
    } finally {
      setLoading(false);
    }
  };
  
  if (loading) {
    return <div>加载中...</div>;
  }
  
  return (
    <div className="news-grid">
      {newsList.map(news => (
        <NewsCard key={news.id} news={news} />
      ))}
    </div>
  );
};

export default NewsList;
```

**CSS样式 (App.css):**

```css
.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  padding: 20px;
}

.news-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.news-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.cover-wrapper {
  position: relative;
  height: 200px;
}

.cover-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.platform-icon {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 8px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: 4px;
}

.content {
  padding: 15px;
}

.content h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
}

.content p {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}
```

---

### 原生 JavaScript 实现

#### 纯HTML + JavaScript

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>新闻列表</title>
  <style>
    * {
      margin: 0;
      padding: 0;
      box-sizing: border-box;
    }
    
    body {
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
      background: #f5f5f5;
      padding: 20px;
    }
    
    .news-container {
      max-width: 1200px;
      margin: 0 auto;
    }
    
    .news-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
    }
    
    .news-card {
      background: white;
      border-radius: 12px;
      overflow: hidden;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
      cursor: pointer;
      transition: all 0.3s;
    }
    
    .news-card:hover {
      transform: translateY(-8px);
      box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
    }
    
    .cover-wrapper {
      position: relative;
      height: 200px;
    }
    
    .cover-wrapper img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .platform-badge {
      position: absolute;
      top: 10px;
      left: 10px;
      padding: 4px 8px;
      background: rgba(0, 0, 0, 0.6);
      color: white;
      border-radius: 4px;
      font-size: 12px;
    }
    
    .content {
      padding: 15px;
    }
    
    .title {
      font-size: 16px;
      margin-bottom: 10px;
      line-height: 1.5;
    }
    
    .summary {
      font-size: 14px;
      color: #666;
      margin-bottom: 10px;
      line-height: 1.6;
    }
    
    .meta {
      display: flex;
      justify-content: space-between;
      font-size: 12px;
      color: #999;
    }
    
    .loading {
      text-align: center;
      padding: 40px;
      font-size: 16px;
      color: #999;
    }
    
    .error {
      text-align: center;
      padding: 40px;
      color: #ff4d4f;
    }
  </style>
</head>
<body>
  <div class="news-container">
    <h1>热点新闻</h1>
    <div id="newsGrid" class="news-grid">
      <div class="loading">加载中...</div>
    </div>
  </div>

  <script>
    // ⭐ 核心函数：打开新闻链接
    function openNewsLink(contentUrl) {
      if (!contentUrl) {
        alert('该新闻暂无原文链接');
        return;
      }
      
      // 新标签页打开，并添加安全参数
      window.open(contentUrl, '_blank', 'noopener,noreferrer');
    }
    
    // 获取平台图标
    function getPlatformIcon(platform) {
      const icons = {
        'B站': '📺',
        '微博': '🔥',
        '知乎': '💡',
        '抖音': '🎵',
        '今日头条': '📰',
        '36氪': '💼'
      };
      return icons[platform] || '📄';
    }
    
    // 格式化时间
    function formatTime(timeStr) {
      if (!timeStr) return '';
      
      const date = new Date(timeStr);
      const now = new Date();
      const diff = now - date;
      
      if (diff < 3600000) {
        return Math.floor(diff / 60000) + '分钟前';
      } else if (diff < 86400000) {
        return Math.floor(diff / 3600000) + '小时前';
      } else {
        return date.toLocaleDateString('zh-CN');
      }
    }
    
    // 创建新闻卡片HTML
    function createNewsCard(news) {
      return `
        <div class="news-card" onclick="openNewsLink('${news.contentUrl}')">
          <div class="cover-wrapper">
            <img src="${news.coverImage || '/default-cover.jpg'}" alt="${news.title}" 
                 onerror="this.src='/default-cover.jpg'" />
            <span class="platform-badge">
              ${getPlatformIcon(news.sourcePlatform)} ${news.sourcePlatform}
            </span>
          </div>
          <div class="content">
            <h3 class="title">${news.title}</h3>
            <p class="summary">${news.summary || ''}</p>
            <div class="meta">
              <span>${news.author || '未知'}</span>
              <span>👁️ ${news.viewCount || 0}</span>
            </div>
          </div>
        </div>
      `;
    }
    
    // 加载新闻列表
    async function loadNewsList() {
      const newsGrid = document.getElementById('newsGrid');
      
      try {
        const response = await fetch('/api/news/list?page=1&size=12');
        const result = await response.json();
        
        if (result.code === 200) {
          const newsList = result.data.records;
          
          // 清空加载提示
          newsGrid.innerHTML = '';
          
          // 渲染新闻卡片
          newsList.forEach(news => {
            newsGrid.innerHTML += createNewsCard(news);
          });
        } else {
          newsGrid.innerHTML = '<div class="error">加载失败: ' + result.message + '</div>';
        }
      } catch (error) {
        console.error('加载新闻失败:', error);
        newsGrid.innerHTML = '<div class="error">网络错误，请稍后重试</div>';
      }
    }
    
    // 页面加载完成后执行
    document.addEventListener('DOMContentLoaded', loadNewsList);
  </script>
</body>
</html>
```

---

### 移动端适配

#### 触摸优化

```css
/* 移动端专用样式 */
@media (max-width: 768px) {
  .news-grid {
    grid-template-columns: 1fr;  /* 单列布局 */
    gap: 15px;
    padding: 10px;
  }
  
  .news-card {
    /* 增大点击区域 */
    min-height: 120px;
  }
  
  .cover-wrapper {
    height: 180px;
  }
  
  /* 移除悬停效果（移动端无鼠标） */
  .news-card:hover {
    transform: none;
  }
  
  /* 点击反馈 */
  .news-card:active {
    opacity: 0.7;
    transform: scale(0.98);
  }
  
  /* 防止长按弹出菜单 */
  .news-card {
    -webkit-touch-callout: none;
    -webkit-user-select: none;
    user-select: none;
  }
}
```

#### 手势支持

```javascript
// 添加滑动切换功能（可选）
let touchStartX = 0;
let touchEndX = 0;

document.addEventListener('touchstart', e => {
  touchStartX = e.changedTouches[0].screenX;
});

document.addEventListener('touchend', e => {
  touchEndX = e.changedTouches[0].screenX;
  handleSwipe();
});

function handleSwipe() {
  const swipeThreshold = 50;
  const diff = touchStartX - touchEndX;
  
  if (Math.abs(diff) > swipeThreshold) {
    if (diff > 0) {
      // 向左滑动 - 下一页
      loadNextPage();
    } else {
      // 向右滑动 - 上一页
      loadPrevPage();
    }
  }
}
```

---

### 常见问题

#### Q1: 为什么点击后没有反应？

**可能原因：**
1. `contentUrl` 为空或 null
2. 浏览器阻止了弹窗
3. JavaScript 报错

**解决方案：**
```javascript
// 1. 先检查URL是否存在
if (!news.contentUrl) {
  console.warn('contentUrl为空:', news);
  alert('该新闻暂无原文链接');
  return;
}

// 2. 确保使用正确的打开方式
window.open(news.contentUrl, '_blank', 'noopener,noreferrer');

// 3. 检查浏览器控制台是否有错误
console.log('准备打开:', news.contentUrl);
```

#### Q2: 如何在新窗口而不是新标签页打开？

**答：** 现代浏览器通常由用户设置决定，无法通过代码强制。但可以尝试：

```javascript
// 方法1: 指定窗口名称
window.open(news.contentUrl, 'newsWindow', 'width=1200,height=800');

// 方法2: 使用 target="_blank"（推荐）
<a href="${news.contentUrl}" target="_blank">查看</a>
```

#### Q3: 如何统计外链点击次数？

**答：** 在跳转前调用后端接口记录：

```javascript
async function trackAndOpen(news) {
  try {
    // 1. 先记录点击
    await fetch('/api/news/click-track', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ newsId: news.id })
    });
    
    // 2. 再打开链接
    window.open(news.contentUrl, '_blank');
  } catch (error) {
    console.error('记录点击失败:', error);
    // 即使记录失败，也要打开链接
    window.open(news.contentUrl, '_blank');
  }
}
```

#### Q4: 如何在当前页面嵌入外部网页？

**答：** 大多数网站禁止 iframe 嵌入（X-Frame-Options）。建议直接跳转：

```html
<!-- ❌ 不推荐（可能被阻止） -->
<iframe :src="news.contentUrl"></iframe>

<!-- ✅ 推荐 -->
<a :href="news.contentUrl" target="_blank">查看原文</a>
```

#### Q5: 如何处理HTTPS页面的HTTP链接？

**答：** 浏览器会阻止 Mixed Content。后端已修复所有URL为HTTPS，如果仍有问题：

```javascript
// 强制转换为HTTPS
function ensureHttps(url) {
  if (url && url.startsWith('http://')) {
    return url.replace('http://', 'https://');
  }
  return url;
}

// 使用
window.open(ensureHttps(news.contentUrl), '_blank');
```

#### Q6: 如何实现右键菜单自定义？

**答：**

```vue
<template>
  <div 
    class="news-card"
    @contextmenu.prevent="showContextMenu($event, news)"
  >
    <!-- 内容 -->
  </div>
  
  <!-- 自定义右键菜单 -->
  <div v-show="contextMenu.visible" 
       :style="{ top: contextMenu.y + 'px', left: contextMenu.x + 'px' }"
       class="context-menu">
    <div @click="openInNewTab">新标签页打开</div>
    <div @click="copyLink">复制链接</div>
    <div @click="shareNews">分享</div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      contextMenu: {
        visible: false,
        x: 0,
        y: 0,
        news: null
      }
    };
  },
  methods: {
    showContextMenu(event, news) {
      this.contextMenu = {
        visible: true,
        x: event.clientX,
        y: event.clientY,
        news: news
      };
    },
    
    openInNewTab() {
      if (this.contextMenu.news?.contentUrl) {
        window.open(this.contextMenu.news.contentUrl, '_blank');
      }
      this.contextMenu.visible = false;
    },
    
    async copyLink() {
      if (this.contextMenu.news?.contentUrl) {
        await navigator.clipboard.writeText(this.contextMenu.news.contentUrl);
        this.$message.success('链接已复制');
      }
      this.contextMenu.visible = false;
    }
  }
};
</script>
```

---

### 最佳实践

#### 1. 安全性 ⭐⭐⭐⭐⭐

**必须添加的安全参数：**

```javascript
// ✅ 正确做法
window.open(url, '_blank', 'noopener,noreferrer');

// ❌ 危险做法（可能导致钓鱼攻击）
window.open(url, '_blank');
```

**原因：**
- `noopener`: 防止新页面通过 `window.opener` 访问原页面
- `noreferrer`: 不发送 Referer 头，保护用户隐私

#### 2. 用户体验 ⭐⭐⭐⭐⭐

**视觉反馈：**
```css
/* 鼠标悬停 */
.news-card {
  cursor: pointer;
  transition: all 0.3s;
}

.news-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

/* 点击反馈 */
.news-card:active {
  opacity: 0.8;
  transform: scale(0.98);
}
```

**加载状态：**
```javascript
const [loading, setLoading] = useState(false);

const handleClick = async (news) => {
  setLoading(true);
  try {
    window.open(news.contentUrl, '_blank');
  } finally {
    setLoading(false);
  }
};
```

#### 3. 性能优化 ⭐⭐⭐⭐

**图片懒加载：**
```vue
<img 
  :src="news.coverImage" 
  loading="lazy"  /* ⭐ 原生懒加载 */
  alt="封面"
/>
```

**虚拟滚动（大数据量）：**
```javascript
// 使用 vue-virtual-scroller 或 react-window
import { RecycleScroller } from 'vue-virtual-scroller';

<RecycleScroller
  :items="newsList"
  :item-size="200"
  key-field="id"
>
  <template v-slot="{ item }">
    <NewsCard :news="item" />
  </template>
</RecycleScroller>
```

#### 4. 无障碍访问 ⭐⭐⭐⭐

**键盘支持：**
```vue
<div 
  class="news-card"
  tabindex="0"
  role="button"
  @click="openNewsLink(news)"
  @keydown.enter="openNewsLink(news)"
  @keydown.space.prevent="openNewsLink(news)"
  aria-label="查看新闻: {{ news.title }}"
>
```

**屏幕阅读器：**
```html
<img 
  :src="news.coverImage" 
  :alt="news.title"  /* ⭐ 必须有alt文本 */
/>
```

#### 5. 错误处理 ⭐⭐⭐⭐⭐

**完整的错误处理：**
```javascript
async function openNewsSafely(news) {
  // 1. 验证数据
  if (!news) {
    console.error('新闻数据为空');
    return;
  }
  
  if (!news.contentUrl) {
    showMessage('该新闻暂无原文链接', 'warning');
    return;
  }
  
  // 2. 验证URL格式
  try {
    new URL(news.contentUrl);
  } catch (e) {
    console.error('无效的URL:', news.contentUrl);
    showMessage('链接格式错误', 'error');
    return;
  }
  
  // 3. 尝试打开
  try {
    const newWindow = window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
    
    // 4. 检查是否被拦截
    if (!newWindow || newWindow.closed || typeof newWindow.closed === 'undefined') {
      showMessage('弹窗被拦截，请允许此网站的弹窗', 'warning');
    }
  } catch (error) {
    console.error('打开链接失败:', error);
    showMessage('打开链接失败，请手动复制链接', 'error');
  }
}
```

#### 6. SEO优化 ⭐⭐⭐

**使用语义化HTML：**
```html
<article class="news-card">
  <a :href="news.contentUrl" target="_blank" rel="noopener noreferrer">
    <figure>
      <img :src="news.coverImage" :alt="news.title" />
      <figcaption>{{ news.sourcePlatform }}</figcaption>
    </figure>
    <header>
      <h2>{{ news.title }}</h2>
    </header>
    <p>{{ news.summary }}</p>
  </a>
</article>
```

---

### 总结

#### 核心要点回顾

1. **数据来源**: `contentUrl` 字段来自后端API
2. **打开方式**: 使用 `window.open(url, '_blank', 'noopener,noreferrer')`
3. **安全检查**: 必须先判断 `contentUrl` 是否存在
4. **用户体验**: 添加悬停效果、加载状态、错误提示
5. **安全性**: 必须添加 `noopener,noreferrer` 参数
6. **移动端**: 优化触摸体验，增大点击区域

#### 快速上手代码

```javascript
// 最简实现（3行代码）
function openNews(news) {
  if (!news.contentUrl) return alert('暂无链接');
  window.open(news.contentUrl, '_blank', 'noopener,noreferrer');
}
```

#### 下一步

- 📖 阅读 [Vue.js官方文档 - 事件处理](https://cn.vuejs.org/guide/essentials/event-handling.html)
- 📖 阅读 [React官方文档 - 事件处理](https://react.dev/learn/responding-to-events)
- 🔧 根据项目需求选择合适的实现方案
- ✨ 添加更多交互效果提升用户体验

---

前端开发人员可直接参考本文档进行开发集成。

**相关文档:**
- [主接口文档](./API%20接口文档.md) - 包含用户、文章等核心模块
- [Spring AI 配置指南](./前端新闻日志.md) - AI 功能配置说明
