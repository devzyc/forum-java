---
trigger: glob
glob:
  - "forum-portal/src/main/java/pub/developers/forum/portal/controller/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/request/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/response/**/*.java"
  - "forum-api/src/main/java/pub/developers/forum/api/model/**/*.java"
  - "forum-infrastructure/src/main/java/**/*.java"
---
<!-- 列表接口分页规范：新开发/新增的列表接口一律用 offset+limit 滚动分页，存量 pageNumber/pageSize 接口不动；Controller + API 模型 + 持久化层生效 -->

# 列表接口分页规范（offset + limit）

## 适用边界（先判定再动手）

- **只约束新开发的接口**：凡是新写的列表/分页接口（无论列表主体是文章、评论还是其他实体），一律采用 `offset + limit` 滚动分页，不要沿用 `pageNumber + pageSize` 页码模式。
- **存量接口不动**：已有的 `PageRequestModel` / `PageResponseModel`（pageNo + pageSize）接口保持原样，不迁移、不重构，避免影响小程序端已发布版本。
- 适用场景：前端滚动加载、无限下拉类列表。传统页码模式在滚动场景下易因新增数据产生页码漂移导致数据错位，故新接口统一走 offset 机制。

## 请求参数约定

- 新建请求类（参考 `ArticleScrollPageRequest`），字段只有两个：
  - `offset`（Integer，可选，默认 `0`）：从第几条记录开始查询，从 0 开始计；传入 `null` 或 `< 0` 时**静默纠正为 0**，不报错。
  - `limit`（Integer，可选，默认 `10`）：单次拉取条数；**上限 50**，传入 `null`/`<= 0` 取默认 10，`> 50` 直接截断为 50，防止恶意拉取打满网络和内存。
- 归一化逻辑收敛在请求类的 setter / 构造器里静默完成，上层（Facade、Manager）不再重复校验。

## 响应结构约定

- 新建通用响应模型（参考 `ScrollPageResponseModel<T>`），结构固定为 `list` + `hasMore`：
  ```json
  { "code": 200, "data": { "list": [ ... ], "hasMore": true } }
  ```
- `hasMore`（Boolean，必填）：本次返回条数达到 `limit` 即 `true`（后面可能还有数据），否则 `false`（含拉空）。

## 边界与逻辑（硬约束）

1. **数据拉空**：`offset` 超过总条数时直接返回空 `list` + `hasMore: false`，**绝不报错或抛异常**。
2. **不做后端去重**：滚动期间并发新增导致的重复条目，后端严格按 offset/limit 返回即可，由前端按主键（如 `id`）自行去重；不要在后端加去重逻辑。
3. **SQL 实现**：底层用 PageHelper `PageHelper.offsetPage(offset, limit, false)`（等价 `LIMIT {limit} OFFSET {offset}`），**count 必须传 false** 跳过 count 查询，滚动分页不依赖 total，避免深分页额外开销。
4. **排序与索引**：确保排序字段（`create_time` / `id`）有索引，避免 offset 过大时慢查询。
5. **Repository 方法命名**：滚动分页方法用 `pageByOffset(offset, limit, pageQueryValue)` 命名（参考 `ArticleRepository`），与页码分页的 `page(pageNo, pageSize, ...)` 区分开。

## 标杆实现（照此套路写）

全站文章滚动分页接口 `GET /articles`（`ArticleRestController` → `ArticleApiService` → `ArticleManager` → `ArticleRepositoryImpl.pageByOffset`）是完整参考实现，新增列表接口时按同一套分层链路和命名照搬。
