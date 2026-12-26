# 小程序接口对接文档：关注 / 取消关注 / 我关注的人列表

> 本批共 **3 个接口**：添加关注、取消关注、获取当前用户关注的人列表。
> 三个接口均已通过本地 curl + MySQL 落库冒烟验证（含 `offset + limit` 翻页与异常分支）。

## 通用约定

| 项 | 说明 |
|---|---|
| 服务地址 | 本地联调 `http://127.0.0.1:8080` |
| 鉴权方式 | 请求头携带 `token: <登录凭证>`（从本地 storage 读取），无需 Cookie |
| 响应包装 | 根结构固定 `{ "code": 200, "message": "success", "success": true, "data": ... }`，业务成败看 `success`（或 `code === 200`） |
| HTTP 状态码 | **未登录 / token 无效过期**返回 **HTTP 401** + `code: 8998`（`message: "用户未登陆"`）；**其余业务失败**返回 **HTTP 200** + `success: false` + 业务错误码 |
| 请求体 | 这 3 个接口都**没有 JSON 请求体**，参数在 URL 路径或 Query 中 |

## 接口速览

| # | 功能 | 方法与路径 | 是否需登录 | 成功 `data` |
|---|---|---|---|---|
| 1 | 添加关注 | `POST /user-rest/follow/{followed}` | 是 | `null` |
| 2 | 取消关注 | `POST /user-rest/cancel-follow/{followed}` | 是 | `null` |
| 3 | 我关注的人列表 | `GET /user-rest/followers/{uid}` | 否（公开） | `{ list: [...], hasMore: true/false }` |

> **路径命名提醒（重要）**：接口 3 路径里的 `followers` 是历史命名，实际语义是 **「`uid` 关注的人（关注列表）」**，**不是粉丝列表**。
> 获取 **当前登录用户** 的关注列表时，把 `{uid}` 传成 **当前登录用户自己的用户 ID**（可通过 `GET /user-rest/current` 返回的 `data.id` 获取，或读本地已保存的 uid）。
> 所有 `{followed}` / `{uid}` 都是 **用户主键 ID**，不是关注关系记录 ID。以上路径均为存量契约，保留 `/user-rest` 前缀，不要自行改写。

---

## 1. 添加关注

- **方法与路径**：`POST /user-rest/follow/{followed}`
- **Header**：`token: <登录凭证>`（必填）
- **路径参数**：`followed`（number，要关注的用户 ID）
- **请求体**：无

### 响应与错误码

| 场景 | HTTP 状态 | `code` | `success` | `message` | `data` | 前端建议 |
|---|---|---|---|---|---|---|
| 关注成功 | 200 | 200 | true | `success` | null | 本地按钮置为「已关注」 |
| 重复关注（已关注过） | 200 | 9992 | false | `重复操作` | null | 视为已关注即可，直接置「已关注」状态，不报错 |
| 关注自己 | 200 | 7989 | false | `不能关注自己` | null | toast `message`；本人主页建议直接隐藏关注按钮 |
| 目标用户不存在 | 200 | 7996 | false | `用户不存在` | null | toast `message` |
| 未登录 / token 失效 | 401 | 8998 | false | `用户未登陆` | null | 走登录流程，不要重试轰炸 |

### 业务说明

- 首次关注成功后，被关注人会**异步**收到一条「关注你」的站内信；重复关注返回 `9992`，**不会**重复写入关系或重复发站内信。

---

## 2. 取消关注

- **方法与路径**：`POST /user-rest/cancel-follow/{followed}`
- **Header**：`token: <登录凭证>`（必填）
- **路径参数**：`followed`（number，要取消关注的用户 ID）
- **请求体**：无

### 响应与错误码

| 场景 | HTTP 状态 | `code` | `success` | `data` | 前端建议 |
|---|---|---|---|---|---|
| 取消成功（或原本就未关注） | 200 | 200 | true | null | 直接把本地状态置为「未关注」 |
| 未登录 / token 失效 | 401 | 8998 | false | null | 走登录流程 |

- **幂等**：重复调用取消关注、或对未关注的人调用取消关注，均返回 `code: 200, success: true`。
- 取消后重新关注，该用户会按最新关注时间排到「我关注的人」列表最前面。

---

## 3. 获取我关注的人列表

- **方法与路径**：`GET /user-rest/followers/{uid}`
- **鉴权**：公开接口，不传 `token` 也可访问（传了也不会改变返回结果）
- **路径参数**：`uid`（number）。**查“我关注的人”就传当前登录用户的 ID**；查别人的关注列表就传对方的 ID。

### Query 参数（均为可选）

| 参数 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| `offset` | number | `0` | 从第几条开始拉（从 0 计）；传负数或空值静默纠正为 `0` |
| `limit` | number | `10` | 每页条数；传 `<=0` 或空值取默认 `10`；`>50` 直接截断为 `50` |
| `sort` | string | `time` | 排序方式：`time`（关注时间）、`name`（昵称拼音）、`active`（最后发帖/编辑帖子时间）；大小写不敏感，传未知值静默回落 `time` |
| `order` | string | 随 `sort` 默认 | 升降序：`asc`（升序）/ `desc`（降序），大小写不敏感，非法值等同不传。不传时默认方向：`time`→`desc`、`name`→`asc`、`active`→`desc` |

#### `sort` 与 `order` 组合说明

- `time`：按关注动作发生时间排（同一秒内按关系 ID 排兜底）。`desc`（默认）最近关注在最前；`asc` 最早关注在最前。
- `name`：汉字按拼音字母顺序处理（MySQL 拼音排序规则 `utf8mb4_zh_0900_as_cs`，`LOWER` 后英文不区分大小写混排），同名按用户 ID 兜底。`asc`（默认）A→Z；`desc` 为 Z→A。
- `active`：按对方**最后一次发帖或编辑帖子的时间**排（**评论、点赞、浏览均不算活跃**）。`desc`（默认）最近活跃在前；`asc` 最久未活跃在前；**从未发过帖的用户无论升降序都固定排在最后**。
- 排序在服务端对**全量关注列表**完成后再按 `offset`/`limit` 分页切片，不是只排当前页。切换 `sort` 或 `order` 时请重置 `offset=0`。

### 成功响应示例

```json
{
  "code": 200,
  "message": "success",
  "success": true,
  "data": {
    "list": [
      {
        "id": 13,
        "nickname": "巧厨大妈",
        "avatar": "https://.../avatar.png",
        "signature": "好好吃饭",
        "sex": "未知",
        "role": "用户",
        "state": "正常",
        "email": "chef@xx.com",
        "createAt": "2026-12-24 14:01:29",
        "updateAt": "2026-12-24 14:01:29"
      }
    ],
    "hasMore": false
  }
}
```

### `data.list` 条目字段说明

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | number | 被关注用户的用户 ID（前端列表 `key`、点进主页或取消关注都传它） |
| `nickname` | string | 昵称 |
| `avatar` | string | 头像 URL |
| `signature` | string | 个性签名（可能为空字符串） |
| `sex` | string | 性别文案（如 `"未知"`、`"男"`、`"女"`） |
| `role` | string | 角色文案 |
| `state` | string | 账号状态文案 |
| `email` | string | 后端当前会下发的邮箱字段，**C 端列表请忽略不展示** |
| `createAt` | string | **该用户的注册时间**，格式 `"yyyy-MM-dd HH:mm:ss"`，**不是关注时间，也不是 ISO8601 时间戳** |
| `updateAt` | string | 资料更新时间，格式同上 |

### 分页与边界口径（实测核对）

1. **外层字段**：固定 `data.list` + `data.hasMore`，**没有 `total`**；`list` 为空时返回 `{"list": [], "hasMore": false}` 且 `code: 200`，不报错。
2. **排序**：默认（`sort=time`、不传 `order`）按关注时间倒序，最近关注的排在最前；翻页过程中切换 `sort` 或 `order` 时请重置 `offset=0` 重新拉第一页。
3. **`hasMore` 口径（重要）**：后端按「本页返回条数达到 `limit` 即 `true`」判定（未做多取 1 条预取）。因此当总条数恰好是 `limit` 的整数倍时，最后一页满页仍返回 `hasMore: true`，下一页才会拿到空 `list` + `hasMore: false`。
   - **前端停止加载条件**：`hasMore === false` **或** `list.length === 0`。
   - **游标累加**：`offset += 本页实际返回条数`。
4. **无后端跨页去重**：滚动过程中若用户新增/取消关注导致位移，前端按条目 `id` 自行去重。
5. **不存在的 `uid`**：返回空列表 `{ "list": [], "hasMore": false }`（不抛 `7996`）。
6. **在途防抖**：加载下一页期间避免并发重复请求相同 `offset`。
7. 列表项本身全部是我已关注的人；若需要在列表项展示「回关 TA」按钮（对方是否关注我），当前出参不含回关标记，本期可不做或单独确认。

---

## 前端交互串联建议

1. **进入「我的关注」页**：先确保知道当前登录用户 `uid`（登录响应或 `GET /user-rest/current` 的 `data.id`），再调 `GET /user-rest/followers/{我的uid}?offset=0&limit=10`。
2. **列表内取消关注**：点击某行「取消关注」→ 调 `POST /user-rest/cancel-follow/{该行id}` → 返回 `code === 200` 后从本地 `list` 移除该行（或刷新当前页）。
3. **关注新用户**：调 `POST /user-rest/follow/{目标id}` → 返回 `code === 200` 或 `code === 9992` 均视为已关注；若当前正展示「我的关注」列表，返回页面时重新拉第一页即可。
4. **请求在途防连点**：关注/取消请求未返回前禁用对应按钮。
5. **401 统一处理**：接口 1、2 返回 HTTP 401（`code: 8998`）时，清理本地失效 token 并跳转/触发登录。

---

## 本地实测 curl 清单

```bash
BASE=http://127.0.0.1:8080

# 登录取 token（测试账号猫女，注意单账号单会话会顶掉旧 token）
TOKEN=$(curl -s -X POST "$BASE/user-rest/login" \
  -H 'Content-Type: application/json' \
  -d '{"email":"cat@xx.com","password":"123"}' | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"])')

# 取当前登录用户 uid（本例返回 data.id=11）
MY_UID=$(curl -s "$BASE/user-rest/current" -H "token: $TOKEN" | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')

# 1. 添加关注巧厨大妈(13)
curl -s -X POST "$BASE/user-rest/follow/13" -H "token: $TOKEN"

# 2. 我关注的人列表（offset + limit）
curl -s "$BASE/user-rest/followers/$MY_UID?offset=0&limit=10" -H "token: $TOKEN"

# 3. 取消关注巧厨大妈(13)（再调一次也返回 code=200）
curl -s -X POST "$BASE/user-rest/cancel-follow/13" -H "token: $TOKEN"
```
