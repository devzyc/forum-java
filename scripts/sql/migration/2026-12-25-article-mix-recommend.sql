-- ============================================================
-- 2026-12-25 全站帖子混排推荐（mixRecommend）
--
-- 配套需求文档：docs/article-mix-recommend.md
--
-- 1. 索引：混排推荐的三条查询依赖（热门候选按热度粗排、自己近况、池子基准序列）
-- 2. 配置：帖子热门规则（ARTICLE_HOT_RULE），不配置则服务端按天自动轮换
--
-- 说明：MySQL 5.7 不支持 CREATE INDEX IF NOT EXISTS，重复执行第 1 步会报
--       "Duplicate key name"，执行前可先查 information_schema.statistics 确认。
-- ============================================================

USE `forum-java`;

-- 1. 混排推荐相关索引
-- 1.1 热门候选：时间窗口内按点赞数 / 评论数 / 蹿升值粗排
ALTER TABLE `forum_posts`
    ADD INDEX `idx_posts_hot` (`is_delete`, `create_at`, `like_count`);

ALTER TABLE `forum_posts`
    ADD INDEX `idx_posts_hot_comment` (`is_delete`, `create_at`, `comments`);

-- 1.2 池子基准序列：全站最新帖子（is_delete + sort + create_at）
ALTER TABLE `forum_posts`
    ADD INDEX `idx_posts_feed` (`is_delete`, `sort`, `create_at`);

-- 1.3 置顶区：某作者近 N 分钟发布的帖子
ALTER TABLE `forum_posts`
    ADD INDEX `idx_posts_author_recent` (`author_id`, `is_delete`, `create_at`);

-- ============================================================
-- 2. 帖子热门规则（可选，不插入则按天轮换 LIKE / COMMENT / TREND）
--    运营可在后台「配置管理」页面新增 type=ARTICLE_HOT_RULE 的配置，
--    也可用下面这条 SQL 初始化。
-- ============================================================

-- INSERT INTO `forum_config`
--     (`state`, `type`, `name`, `content`, `start_at`, `end_at`, `creator`, `is_delete`, `create_at`, `update_at`)
-- VALUES
--     ('PASS', 'ARTICLE_HOT_RULE', '帖子热门规则', 'LIKE', NOW(), '2099-12-31 23:59:59', 1, 0, NOW(), NOW());