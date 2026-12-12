---
trigger: glob
glob:
  - "forum-portal/src/main/java/pub/developers/forum/portal/controller/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/request/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/response/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/model/**/*.java"
  - "forum-infrastructure/src/main/java/**/*.java"
---
<!-- 列表接口分页规范：2026-12-12 已完成存量 C 端接口全量迁移（offset+limit 滚动分页），仅 admin 管理后台接口保留 pageNumber/pageSize 页码模式；Controller + API 模型 + 持久化层生效 -->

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

- 通用响应模型 `ScrollPageResponseModel<T>`，结构固定为 `list` + `hasMore`：
  ```json
  { "code": 200, "data": { "list": [ ... ], "hasMore": true } }
  ```
- `hasMore`（Boolean，必填）：本次返回条数达到 `limit` 即 `true`（后面可能还有数据），否则 `false`（含拉空）。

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
