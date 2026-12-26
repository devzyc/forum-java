---
trigger: glob
glob:
  - "forum-portal/src/main/java/pub/developers/forum/portal/controller/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/request/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/response/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/model/**/*.java"
  - "forum-infrastructure/src/main/java/**/*.java"
---
<!-- 列表接口分页规范：2026-12-12 已完成存量 C 端接口全量迁移（offset+limit 滚动分页），仅 admin 管理后台接口保留 pageNumber/pageSize 页码模式；2026-12-22 固化与小程序前端的出参命名约定（data/list/hasMore/禁令/hasMore 口径）；Controller + API 模型 + 持久化层生效 -->

# 列表接口分页规范（offset + limit）

## 适用边界（先判定再动手）

- **C 端接口一律 offset + limit**：面向小程序 / REST 的列表接口（文章、评论、站内信、搜索、标签帖子、关注粉丝等）全部采用 `offset + limit` 滚动分页。2026-12-12 起存量 C 端接口已全量迁移完毕，不存在"新接口用 offset、老接口用页码"的双轨状态（admin 除外）。
- **admin 管理后台接口保留页码模式**：`@IsLogin(role = ADMIN)` 的分页接口（文章/用户管理列表、标签管理列表、配置列表、操作日志列表）继续使用 `PageRequestModel`（pageNo + pageSize）+ `PageResponseModel`（total/size/list），因为后台表格页依赖 total 渲染页码器。给这类接口写代码时不要改成 offset。

## 请求参数约定

- 通用请求类 `ScrollPageRequest`（`pub.developers.forum.api.request`，2026-12-12 新增），字段只有两个：
  - `offset`（Integer，可选，默认 `0`）：从第几条记录开始查询，从 0 开始计；传入 `null` 或 `< 0` 时**静默纠正为 0**，不报错。
  - `limit`（Integer，可选，默认 `10`）：单次拉取条数；**上限 50**，传入 `null`/`<= 0` 取默认 10，`> 50` 直接截断为 50，防止恶意拉取打满网络和内存。
- 带额外筛选条件的实体继承 `ScrollPageRequest` 加字段（参考 `MessageScrollPageRequest`），或在 ApiService 方法签名里用独立参数传筛选项（如 `authorPage(Long userId, ArticleScrollPageRequest request)`）。
- `ArticleScrollPageRequest` / `CommentScrollPageRequest` 是迁移前创建的同款实现（自带归一化），保持不动，新实体优先复用/继承 `ScrollPageRequest`。
- 归一化逻辑收敛在请求类的 setter / 构造器里静默完成，上层（Facade、Manager）不再重复校验。

## 响应结构约定

### 根结构（所有接口，无例外）

- 统一走 `ResultModel<T>` 包装，根 JSON 固定四节点，**新接口不得自造根结构**：
  ```json
  { "code": 200, "message": "success", "success": true, "data": {} }
  ```
- `success`：布尔，成功与否的唯一判据（前端不看 HTTP 状态码判业务成败）。
- `code`：业务码，成功为 200，失败时给前端细分错误码。
- `message`：失败提示文案，前端可直接 toast。
- `data`：业务数据，可以是对象或数组。

### 分页列表出参（data 层）

- 通用响应模型 `ScrollPageResponseModel<T>`，结构固定为 `list` + `hasMore`：
  ```json
  { "code": 200, "data": { "list": [ ... ], "hasMore": true } }
  ```
- **条目数组恒叫 `list`**：不随业务实体改名，不叫 `comments` / `articles` / `records` / `rows` / `items`（2026-12-22 评论列表接口 `CommentPageListResponse` 的 `comments` 已按此改名 `list`）。
- `hasMore`（Boolean，必填）：是否还有下一页。本次返回条数达到 `limit` 即 `true`（后面可能还有数据），否则 `false`（含拉空）。

### 出参命名禁令

- **不得下发 `total` / `pageCount` / `pageNum` / `pageSize`**：前端判取尽只认 `hasMore`，下发多余字段只会让两边口径分叉（admin 页码模式接口除外，见适用边界）。
- 需要附加业务字段时（如评论列表的 `isPostsDeleted`），放在 `data` 里与 `list` / `hasMore` **平级**，不得替换或改写这两个名字。
- 非分页形态的特殊出参（如锚定上下文 `CommentAnchorContextResponse` 的 floor/replies/targetIndex）不纳入分页包装，叶子字段命名自定；分页外层固化节点（data/list/hasMore）仍按本规范。

### hasMore 口径（最易写错）

- `hasMore = false` 必须覆盖两种"取尽"：
  1. 本页返回条数**小于** `limit` → 后面没数据了。
  2. 本页返回条数**恰好等于** `limit` 但后面确实没数据了 → 也是取尽。
- 只按第 1 条判会让"总数恰好是 limit 整数倍"的场景多发一次空页请求。前端能容忍空列表页（拿到空 `list` + `hasMore: false` 就停），但每次都白跑一次请求。
- **推荐实现**：SQL 多取一条（`limit + 1`），返回前判断、把多取的那条丢掉，`hasMore` 就是"多取的那条存在吗"。存量实现是"达到 limit 即 true"，新建接口建议按 limit+1 口径。

### 条目通用字段

- 条目主键恒叫 `id`，类型 number。
- 时间字段与前端约定为 ISO8601 UTC 字符串（`2026-12-22T10:00:00+00:00` 这种），不下发毫秒时间戳，前端统一走一个格式化入口；存量接口时间字段（`createAt` 为 Date 毫秒时间戳）未迁移，新接口落码前先与前端确认口径。
- 计数类字段（浏览数、点赞数、评论数）恒用非负整数，0 就是 0，不得用 null 表示"没有"。

## 边界与逻辑（硬约束）

1. **数据拉空**：`offset` 超过总条数时直接返回空 `list` + `hasMore: false`，**绝不报错或抛异常**。
2. **不做后端去重**：滚动期间并发新增导致的重复条目，后端严格按 offset/limit 返回即可，由前端按主键（如 `id`）自行去重；不要在后端加去重逻辑。
3. **SQL 实现**：底层用 PageHelper `PageHelper.offsetPage(offset, limit, false)`（等价 `LIMIT {limit} OFFSET {offset}`），**count 必须传 false** 跳过 count 查询，滚动分页不依赖 total，避免深分页额外开销。
4. **排序与索引**：确保排序字段（`create_time` / `id`）有索引，避免 offset 过大时慢查询。
5. **Repository 方法命名**：滚动分页方法用 `pageXxxByOffset(offset, limit, ...)` 命名（参考 `ArticleRepository.pageByOffset`、`UserRepository.pageFollowerByOffset`），与页码分页的 `page(pageRequest)` 区分开。

## 标杆实现（照此套路写）

- 文章类：`GET /article-rest/articles`、`GET /user-rest/articles/{uid}`（`ArticleRestController` / `UserRestController` → `ArticleApiService` → `ArticleManager` → `ArticleRepositoryImpl.pageByOffset`）。
- 用户类：`GET /user-rest/followers/{uid}`（`UserManager.pageFollower` → `UserRepositoryImpl.pageFollowerByOffset`）。
- PostsVO 类列表（搜索/标签帖子）：`AbstractPostsManager.scrollPostsVO` 统一组装 `hasMore`，底层走 `AbstractPostsRepository.basePagePostsByOffset`。

## 混排推荐（mixRecommend，全站帖子列表专用）

- `GET /article-rest/articles` 增加 `mixRecommend` 开关（默认 false = 纯时间倒序，保持老行为）。
- 传 `true` 且**不传 tagId** 时走「热门 + 时间倒序」混排，**对所有分页生效**（不是只有首屏混排，往下翻仍是混排）。
- 混排视图 = 自己近 30 分钟发的帖子（≤ 3 条置顶区，实时查库）+ 服务端预生成的 5000 条混排池（热门约七成 / 时间约三成）+ 池外按真实时间倒序兜底。
- 混排条目额外下发 `source` 标记（SELF / HOT / TIME），普通列表接口该字段为 null；服务端不做去重，前端按 id 去重。
- **混排编排顺序：时间位先占最新，热门位只插队相对老的内容**（热门序列取用时必须排除已被时间序列占用的帖子）。
  否则最新发布的帖子会被热门位随机甩到后面的分页，用户看到「刚发的帖子不见了」、时间脉络断裂。
- 混排实现落点：`ArticleMixManager`（forum-app/manager），需求与运营口径见 `docs/article-mix-recommend.md`。

## 已迁移接口清单（2026-12-12）

| 接口 | 对外路径 | 备注 |
|---|---|---|
| 用户文章列表 | `GET /user-rest/articles/{uid}` | 旧 pageNo/pageSize 契约已废弃 |
| 关注列表 | `GET /user-rest/followers/{uid}` | 旧 pageNo/pageSize 契约已废弃 |
| 粉丝列表 | 内部链路（pageFans） | 未暴露 HTTP |
| 站内信列表 | 内部链路（MessageApiService.page） | 未暴露 HTTP |
| 帖子搜索 | 内部链路（SearchApiService.pagePostsSearch） | 未暴露 HTTP |
| 标签帖子 | 内部链路（TagApiService.pagePosts / pagePostsByTagIds） | 未暴露 HTTP |
| 全站文章 / 评论列表 / 回复列表 | 已有的滚动分页接口 | 未变 |
| admin 各管理列表 | 保留 PageRequestModel 页码模式 | 后台表格依赖 total |
