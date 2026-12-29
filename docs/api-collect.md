# 接口对接文档：帖子收藏（我的收藏列表 + 收藏操作）

> 本次上线全新的「帖子收藏」能力，与「点赞」完全独立（互不影响，同一篇帖子可以同时点赞和收藏）。
> 支持：查询当前登录用户收藏的帖子列表、收藏、取消收藏（两个独立接口），并在各存量帖子列表/详情接口中同步下发了 `isCollected` 字段。

## 通用约定

| 项 | 说明 |
|---|---|
| 鉴权 | 本组接口**全部要求登录**，必须在请求头携带 `token: <登录凭证>`（小程序从本地 storage 取） |
| 响应包装 | `{ "code": 200, "message": "success", "success": true, "data": ... }`，业务成败看 `success`（或 `code === 200`） |
| HTTP 状态码口径 | 业务异常（如重复收藏、帖子不存在）返回 **HTTP 200 + `success: false`**；**未登录 / token 无效或过期返回 HTTP 401**，响应体为 `{"code":8998,"message":"用户未登陆","success":false,"data":null}`。前端请求拦截器遇到 401 请走「跳登录 / 静默重新登录」流程，不要当网络故障重试 |

## 接口速览

| 功能 | 方法与路径 | 是否需登录 | 说明 |
|---|---|---|---|
| 当前用户收藏的帖子列表 | `GET /collect/user` | 是 | `offset + limit` 滚动分页，按收藏时间倒序 |
| 收藏帖子 | `POST /collect/{postsId}` | 是 | 成功 `data: true`；已收藏时报 `9992` |
| 取消收藏 | `POST /collect/cancel/{postsId}` | 是 | 成功 `data: false`；未收藏时报 `9991` |

> 前端按钮点击按当前 `isCollected` 分别调用：未收藏调 `POST /collect/{postsId}`，已收藏调 `POST /collect/cancel/{postsId}`。没有 toggle 二合一接口（`/collect/toggle/{postsId}` 已删除，调用会 404）。

注意：`{postsId}` 全部是**帖子 ID**（即卡片上的 `id`），不是收藏记录 ID。

---

## 1. 查询当前登录用户收藏的帖子列表

### 基本信息

- 路径：`GET /collect/user`
- 鉴权：必须登录，查询结果固定属于 **token 对应的当前登录用户**，无需也不支持传 `userId`

### Query 参数（均可选）

| 参数 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| `offset` | number | `0` | 从第几条开始拉，从 0 计；传负数服务端静默纠正为 0 |
| `limit` | number | `10` | 单次拉取条数；`<= 0` 取默认 10；`> 50` 直接截断为 50 |

### 出参

`data` 固定为 `{ list, hasMore }`，**没有 `total`**。`list` 元素结构与全站帖子列表（`GET /article-rest/articles`）、用户帖子列表（`GET /user-rest/articles/{uid}`）完全一致，卡片组件可直接复用。

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | number | 帖子 ID（前端渲染 key 与按 id 去重的依据） |
| `title` | string | 帖子标题 |
| `introduction` | string | 帖子正文摘要（含 HTML 标签） |
| `images` | array | 帖子图片图床 URL 列表，第一张为封面；无图恒为 `[]`（废弃字段 `postAvatar` 已不再下发） |
| `authorId` | number | 帖子作者 ID（不一定是当前登录用户，收藏的是别人或自己的帖子都有可能） |
| `authorNickname` | string | 帖子作者昵称 |
| `authorAvatar` | string | 帖子作者头像 |
| `createAt` | string | **帖子发布时间**（ISO8601 UTC 字符串，如 `2026-12-25T12:50:17.000+00:00`），**不是收藏时间** |
| `updateAt` | string | 帖子最近更新时间（ISO8601 UTC 字符串） |
| `viewCount` | number | 浏览量 |
| `likeCount` | number | 点赞数 |
| `comments` | number | 评论数 |
| `official` / `top` / `marrow` | boolean | 官方 / 置顶 / 精华标记 |
| `isLiking` | boolean | **当前登录用户**是否已点赞该帖子 |
| `isCollected` | boolean | 当前登录用户是否已收藏：**本接口返回的条目恒为 `true`** |
| `tags` | array | 标签列表：`[{ "id": 197, "name": "食品饮品" }]` |
| `source` | string \| null | 混排来源标记，本接口恒为 `null`，忽略即可 |

### 排序与过滤口径（重要）

1. **按收藏时间倒序**：最近收藏的排最前；取消收藏后重新收藏，会回到列表第一位。
2. **已删除帖子直接过滤**：作者已删除的帖子不会出现在 `list` 中，也不占分页条数、不会造成页内空洞。
3. **包含收藏自己的帖子**：收藏不限制作者本人，自己的帖子被收藏后同样出现在列表里。
4. **只含收藏帖子**：与点赞列表（`GET /like/user/{userId}`）互不相干。

### 翻页标准姿势

1. 首屏：`GET /collect/user?offset=0&limit=10`（不传参等价）。
2. 翻页：`offset += 本页实际返回条数`，`limit` 保持不变。
3. 停止条件：`hasMore === false`。服务端按 `limit + 1` 预取判定：即使最后一页恰好满 `limit` 条，只要后面没数据就会准确返回 `hasMore: false`。
4. 拉空时返回 `{ "list": [], "hasMore": false }` 且 `code: 200`，不报错，直接展示「暂无收藏」空态。
5. 请求在途时不要并发发起下一页；滚动期间发生新收藏导致条目位移/重复时，前端按 `id` 去重（后端不做跨页去重）。

### 收藏列表内取消收藏的前端建议

在「我的收藏」页面用 `POST /collect/cancel/{postsId}` 取消收藏后，建议直接从本地列表数组中按 `id` 移除该条目，后续翻页的 `offset` 继续按「本地已展示条数」计算（或服务端重新下拉刷新首屏）。若取消后不做移除、直接继续翻页，因服务端列表已缩短，可能出现跳过一条的视觉效果。

---

## 2. 收藏 / 取消收藏（两个独立接口）

### 2.1 收藏帖子

- 路径：`POST /collect/{postsId}`
- 无请求体
- 成功返回：`{ "code": 200, "message": "success", "success": true, "data": true }`
- 语义：`data: true` 表示当前已是已收藏状态。若返回 `9992`（重复收藏），说明此前已收藏成功，前端可直接把本地 `isCollected` 置为 `true`，无需当失败报错。

### 2.2 取消收藏

- 路径：`POST /collect/cancel/{postsId}`
- 无请求体
- 成功返回：`{ "code": 200, "message": "success", "success": true, "data": false }`
- 语义：`data: false` 表示当前已是未收藏状态。若返回 `9991`（未收藏过），前端同样可直接把本地 `isCollected` 置为 `false`。

### 2.3 按钮状态同步建议

- 列表/详情下发的 `isCollected` 决定调用哪个接口；调用成功（或命中 `9992`/`9991` 幂等边界）后更新本地 `isCollected`。
- 并发连点期间建议禁用按钮或忽略重复点击，避免先发「收藏」后发「取消」乱序到达。

### 业务错误码汇总

| 场景 | HTTP 状态 | `code` | `message` | 前端建议 |
|---|---|---|---|---|
| 成功 | 200 | 200 | `success` | 按返回状态更新 UI |
| 未登录 / token 无效 / 过期 | **401** | 8998 | 用户未登陆 | 触发登录流程，登录后可重试原操作 |
| 收藏时帖子不存在或已被作者删除 | 200 | 7993 | 帖子不存在 | toast `message`，提示后刷新列表 |
| 重复调用「收藏」 | 200 | 9992 | 重复操作 | 可直接将本地 `isCollected` 视为 `true` |
| 取消一个未收藏的帖子 | 200 | 9991 | 操作数据不存在 | 可直接将本地 `isCollected` 视为 `false` |

---

## 3. 存量接口新增 `isCollected` 字段（收藏按钮态展示）

以下接口的响应中均新增了 `isCollected` 字段，**前端无需改请求参数**，升级后端后即自动下发：

- `GET /article-rest/articles`（全站列表，含 `mixRecommend=true` 混排与 `tagId` 筛选）
- `GET /user-rest/articles/{uid}`（指定用户发布的帖子列表）
- `GET /like/user/{userId}`（点赞过的帖子列表）
- `POST /article-rest/{id}`（帖子详情）

口径：
- 游客或未带有效 token：`isCollected` 恒为 `false`。
- 携带有效 token：按**当前请求方用户**的真实收藏状态返回（与查的是谁的列表无关）。

---

## 调用示例与实测响应

```bash
# 1. 登录拿 token（本地联调）
TOKEN=$(curl -s -X POST http://127.0.0.1:8080/user-rest/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"zyc3@xx.com","password":"123"}' | sed -E 's/.*"data":"([^"]+)".*/\1/')

# 2. 收藏帖子 151、150
curl -s -X POST http://127.0.0.1:8080/collect/151 -H "token: $TOKEN"
curl -s -X POST http://127.0.0.1:8080/collect/150 -H "token: $TOKEN"

# 3. 拉取我的收藏第一页
curl -s "http://127.0.0.1:8080/collect/user?offset=0&limit=10" -H "token: $TOKEN"

# 4. 取消收藏帖子 151
curl -s -X POST http://127.0.0.1:8080/collect/cancel/151 -H "token: $TOKEN"
```

实测响应（裁剪 `introduction`）：

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [
      {
        "id": 151,
        "official": false,
        "top": false,
        "marrow": false,
        "title": "🍕周末在家烤披萨，孩子抢着吃",
        "introduction": "<p>饼底提前一晚冷藏发酵……</p>",
        "images": [],
        "authorId": 21,
        "authorNickname": "烤箱大叔",
        "authorAvatar": "https://sdn.geekzu.org/avatar/331fbbe06fe9553c9d11fe78b1265c9f?d=retro",
        "createAt": "2026-12-25T12:50:17.000+00:00",
        "updateAt": "2026-12-26T02:50:17.000+00:00",
        "viewCount": 6,
        "likeCount": 3,
        "comments": 3,
        "isLiking": false,
        "isCollected": true,
        "source": null,
        "tags": [
          { "id": 197, "name": "食品饮品" },
          { "id": 195, "name": "家庭生活" }
        ]
      }
    ],
    "hasMore": false
  }
}
```
