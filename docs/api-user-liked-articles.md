# 接口对接文档：获取指定用户点赞过的帖子列表

## 基本信息

| 项 | 值 |
|---|---|
| 接口路径 | `GET /like/user/{userId}` |
| 请求方法 | `GET` |
| 鉴权 | 非强制登录（游客可直接调用；带有效 token 时 `isLiking` 返回当前登录用户的真实点赞态） |
| 请求头 | `token: <登录凭证>`（可选，小程序端从本地 storage 取） |

## 入参

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `userId` | Long | 是 | 目标用户 ID。查自己或查别人都可以，不限制本人 |

### Query 参数（均可选，`offset + limit` 滚动分页）

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| `offset` | Integer | 否 | 0 | 从第几条开始拉，从 0 计；传 null / 负数服务端**静默纠正为 0**，不报错 |
| `limit` | Integer | 否 | 10 | 单次拉取条数；`<= 0` 取默认 10；**`> 50` 直接截断为 50** |

## 出参

统一 `ResultModel` 包装，根节点固定为 `code` / `message` / `success` / `data`，前端以 `success`（或 `code === 200`）判断成败。`data` 固定为 `{ list, hasMore }`，**没有 `total`**。

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [ { ...PostItem... } ],
    "hasMore": true
  }
}
```

### PostItem 字段说明

条目结构与全站帖子列表（`GET /article-rest/articles`）、用户帖子列表（`GET /user-rest/articles/{uid}`）完全一致，卡片组件可直接复用。

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | Long | 帖子 ID（列表主键，前端按它去重与渲染 key） |
| `title` | String | 帖子标题 |
| `introduction` | String | 帖子正文摘要（含 HTML 标签） |
| `images` | Array | 帖子图片图床 URL 列表，第一张为封面；无图恒为 `[]`（废弃字段 `postAvatar` 已不再下发） |
| `authorId` | Long | **帖子作者的 ID**（注意：不等于路径参数 `userId`，`userId` 是点赞人） |
| `authorNickname` | String | 帖子作者昵称 |
| `authorAvatar` | String | 帖子作者头像 |
| `createAt` | String | 帖子发布时间（ISO8601 UTC 字符串，如 `2026-12-24T07:03:02.000+00:00`；**不是**点赞时间） |
| `updateAt` | String | 帖子最近更新时间（ISO8601 UTC 字符串） |
| `viewCount` | Long | 浏览量 |
| `likeCount` | Long | 帖子点赞数 |
| `comments` | Long | 评论数 |
| `official` / `top` / `marrow` | Boolean | 官方 / 置顶 / 精华标记 |
| `isLiking` | Boolean | **当前登录（请求方）用户**是否已点赞：游客恒 `false`；查自己时恒 `true`；查别人时按请求方自己的点赞态计算 |
| `tags` | Array | 标签列表：`[{ "id": 197, "name": "食品饮品" }]` |
| `source` | String \| null | 混排来源标记，本接口恒为 `null`，忽略即可 |

## 排序与过滤口径（重要）

1. **按点赞时间倒序**：最近点赞的帖子排最前；取消点赞后重新点赞，会回到列表第一位。
2. **已删除（软删）帖子直接过滤**：`list` 中只出现当前仍存活的帖子；已删帖子不占分页条数、不会造成页内空洞。被删帖子的点赞关系保留，若将来恢复也按原点赞时间回到对应位置。
3. **只含帖子点赞**：与「关注用户」互不相干，返回的全部是帖子条目。

## 加载下一页的标准姿势

1. 首屏：`GET /like/user/{userId}?offset=0&limit=10`（不传参等价于 `offset=0&limit=10`）。
2. 翻页：`offset += 本页实际返回条数`（通常就是 `+ limit`，但不建议写死加 limit），`limit` 保持不变。
3. 停止条件：`hasMore === false` 立即停止。`hasMore` 由服务端按 `limit + 1` 预取判定：即使最后一页恰好满 `limit` 条但后面没数据了，也会准确返回 `hasMore: false`；拉空时返回 `{ "list": [], "hasMore": false }`，不报错。
4. 请求在途时禁止并发发起下一页；滚动期间若被查询用户新点了赞导致条目位移/重复，前端按 `id` 自行去重（后端不做跨页去重，与全站帖子列表口径一致）。

## 异常与边界情况

| 场景 | 表现 | 前端处理建议 |
|---|---|---|
| 目标用户不存在 | HTTP 200，业务体 `success: false`，`code: 7996`，`message: "用户不存在"` | toast `message` 或展示空态，不要当网络错误重试 |
| 用户没有点过赞 / `offset` 超界 | `code: 200`，`data: { "list": [], "hasMore": false }` | 展示「暂无点赞内容」空态 |
| 参数越界（负数 offset 等） | 静默纠正后正常返回 200 | 无需特殊处理 |

## 调用示例

```bash
# 首屏（游客）
curl -s "http://127.0.0.1:8080/like/user/11?offset=0&limit=10"

# 翻页（登录态）
curl -s "http://127.0.0.1:8080/like/user/11?offset=10&limit=10" \
  -H "token: $(cat /tmp/forum_token.txt)"
```

### 实测响应示例（裁剪 `introduction`）

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [
      {
        "id": 102,
        "official": false,
        "top": false,
        "marrow": false,
        "title": "🧋办公室自制奶茶升级版，加了真茶叶",
        "images": [],
        "authorId": 20,
        "authorNickname": "干饭姑娘",
        "authorAvatar": "https://sdn.geekzu.org/avatar/9c8ca662984ca7950127c495d015b653?d=retro",
        "createAt": "2026-12-24T07:03:02.000+00:00",
        "updateAt": "2026-12-26T17:05:21.000+00:00",
        "viewCount": 2,
        "likeCount": 3,
        "comments": 1,
        "isLiking": false,
        "source": null,
        "tags": [
          { "id": 197, "name": "食品饮品" },
          { "id": 228, "name": "自制奶茶" }
        ]
      }
    ],
    "hasMore": true
  }
}
```
