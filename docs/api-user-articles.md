# 接口文档：获取指定用户的文章列表（v2 · offset+limit 滚动分页）

> ⚠️ **v1 契约（pageNo/pageSize）已于 2026-12-12 废弃**，老对接方式全部失效，请按本文档重新对接。

## 基本信息

| 项 | 值 |
|---|---|
| 接口路径 | `GET /user-rest/articles/{uid}` |
| 请求方法 | `GET` |
| 鉴权 | 非强制登录（游客可调用；带 token 有额外收益，见注意事项第 3 条） |
| 请求头 | `token: <登录凭证>`（可选，小程序端从本地 storage 取） |

## 入参

### 路径参数

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `uid` | Long | 是 | 目标用户 ID。查任何人都行，不区分自己还是别人 |

### Query 参数（均可选，滚动分页）

| 参数 | 类型 | 必填 | 默认 | 说明 |
|---|---|---|---|---|
| `offset` | Integer | 否 | 0 | 从第几条开始拉，从 0 计；传 null / 负数服务端**静默纠正为 0**，不报错 |
| `limit` | Integer | 否 | 10 | 单次条数；`<=0` 取默认 10；**`>50` 直接截断为 50** |

## 出参

**`data` 永远是 `{list, hasMore}` 结构**（v1 的"不传分页参数返回裸数组"行为已删除）：

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [ { ...ArticleItem... } ],
    "hasMore": true
  }
}
```

### ArticleItem 字段说明

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | Long | 文章 ID |
| `auditState` | String | `PASS` 通过 / `WAIT` 待审核 / `REJECT` 驳回（谁能看到非 PASS 见注意事项第 3 条） |
| `title` | String | 标题 |
| `introduction` | String | 摘要 |
| `images` | Array | 帖子图片图床 URL 列表，第一张为封面；无图恒为 `[]`（废弃字段 `postAvatar` 已不再下发） |
| `authorId` | Long | 作者 ID（恒等于路径参数 uid） |
| `authorNickname` | String | 作者昵称 |
| `authorAvatar` | String | 作者头像 |
| `createAt` | Date | 创建时间 |
| `updateAt` | Date | 更新时间 |
| `views` | Long | 浏览量 |
| `likeCount` | Long | 点赞数 |
| `comments` | Long | 一级评论数 |
| `official` / `top` / `marrow` | Boolean | 官方 / 置顶 / 精华 |
| `isLiking` | Boolean | **当前登录用户**是否已点赞（游客恒 false） |
| `tags` | Array | `{ "id": Long, "name": String }` |

## 加载下一页的规则（滚动加载标准姿势）

1. 首屏：`GET /user-rest/articles/{uid}`（不传参，等价 offset=0&limit=10）
2. 翻页：`offset += 本页返回条数`（**不是固定加 limit**），`limit` 保持不变
3. 停止条件：`hasMore === false`，立即停止继续请求
4. 请求在途时禁止发起下一页，防止 offset 错位

## 与 v1 的差异对照（老代码必改点）

| 变更点 | v1（废弃） | v2（现行） |
|---|---|---|
| 分页参数 | `pageNo` / `pageSize` | `offset` / `limit` |
| 全量模式 | 不传分页参数 → 返回**裸数组** | 已删除，恒返回 `{list, hasMore}` |
| 出参包裹 | `{total, size, list}` | `{list, hasMore}`，**没有 total** |
| 翻页方式 | pageNo 递增 | offset 累加实际返回条数 |
| 结束判断 | 与 total 比较 | `hasMore === false` |

## 注意事项（重点）

1. **无 total 字段**：需要"共 N 篇"展示的话，只能通过拉完整个列表（hasMore=false 时的累计数）获得，或等后端另出计数接口。
2. **并发新增可能产生重复条目**：滚动期间新发的文章会使 offset 后移，前端按 `id` 自行去重（全站文章、评论列表接口同口径，不做后端去重）。
3. **游客与本人可见范围不同**（服务端按登录态自动判定，前端无需传参声明）：
   - 游客或查别人：只返回 `auditState = PASS`
   - 登录用户查自己（token 对应 uid == 路径 uid）：额外返回 `WAIT` / `REJECT`
   - 前端按 `auditState` 渲染"待审核/被驳回"标签即可
4. **拉空不报错**：该用户无文章或 offset 超界，正常返回 `{list: [], hasMore: false}`。
5. **401 处理**：本接口不强制登录，但带过期 token 会返回 `code: 401`，前端应清掉本地 token 跳登录页，不要当作"没有文章"。
6. **排序**：时间倒序，最新在前。

## 调用示例

```bash
# 首屏（游客）
curl -s "http://127.0.0.1:8080/user-rest/articles/9"

# 翻页
curl -s "http://127.0.0.1:8080/user-rest/articles/9?offset=10&limit=10"

# 登录态查自己（含未审核文章）
curl -s "http://127.0.0.1:8080/user-rest/articles/9?offset=0&limit=10" -H "token: xxx"
```

### 响应示例（有数据时）

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [
      {
        "id": 26,
        "auditState": "PASS",
        "title": "kaka",
        "introduction": "<p>yiya kkkkkkkkkkk</p>",
        "authorId": 9,
        "authorNickname": "devzyc",
        "views": 5,
        "likeCount": 0,
        "comments": 0,
        "isLiking": false,
        "tags": []
      }
    ],
    "hasMore": false
  }
}
```
