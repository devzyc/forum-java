-- ============================================================
-- 2026-12-09 删除 zyc3（user id=5）发布的全部文章及关联数据
--
-- 口径与代码 AbstractPostsManager.delete() 完全对齐：
--   标签映射 → 评论 → 文章本体 →（事件监听器）收藏记录、search 索引、站内消息
--   （消息里 LIKE_ARTICLE / COMMENT_ARTICLE 的 title 即被删 postsId）
-- 额外补充（接口本身不清理，防脏数据）：
--   forum_user_follow(followed_type='POSTS')：文章点赞记录（本库无 forum_like 表，
--   文章点赞存于关注表；接口删除路径不处理，文章没了会留孤儿记录）
--   forum_comment_like：zyc3 文章的评论下的点赞记录
--   forum_user.comment_like_count：重算 zyc3 全部评论作者累计获赞数
-- 注意：zyc3 本人发出的评论、用户间关注关系不动（只删"发布的文章"）
-- ============================================================

USE `forum-java`;

START TRANSACTION;

-- 0. 备份（回滚依据，mysqldump 全量备份另见 /tmp/zyc3_delete_backup_20261209.sql）
CREATE TABLE IF NOT EXISTS `bak_20261209_posts_zyc3`          AS SELECT * FROM `forum_posts`          WHERE `author_id` = 5;
CREATE TABLE IF NOT EXISTS `bak_20261209_tag_mapping_zyc3`    AS SELECT * FROM `forum_tag_posts_mapping` WHERE `posts_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);
CREATE TABLE IF NOT EXISTS `bak_20261209_comment_zyc3`        AS SELECT * FROM `forum_comment`         WHERE `posts_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);
CREATE TABLE IF NOT EXISTS `bak_20261209_comment_like_zyc3`   AS SELECT * FROM `forum_comment_like`     WHERE `comment_id` IN (SELECT `id` FROM `forum_comment` WHERE `posts_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5));
CREATE TABLE IF NOT EXISTS `bak_20261209_user_food_zyc3`      AS SELECT * FROM `forum_user_food`        WHERE `posts_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);
CREATE TABLE IF NOT EXISTS `bak_20261209_search_zyc3`         AS SELECT * FROM `forum_search`           WHERE `entity_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);
CREATE TABLE IF NOT EXISTS `bak_20261209_message_zyc3`        AS SELECT * FROM `forum_message`          WHERE `type` IN ('LIKE_ARTICLE','COMMENT_ARTICLE') AND `title` COLLATE utf8mb4_unicode_ci IN (SELECT CAST(`id` AS CHAR) COLLATE utf8mb4_unicode_ci FROM `forum_posts` WHERE `author_id` = 5);
CREATE TABLE IF NOT EXISTS `bak_20261209_postsfollow_zyc3`    AS SELECT * FROM `forum_user_follow`      WHERE `followed_type` = 'POSTS' AND `followed` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);

-- 1. 标签-文章映射（对应 tagRepository.deletePostsMapping）
DELETE FROM `forum_tag_posts_mapping` WHERE `posts_id` IN (SELECT `id` FROM `forum_posts` WHERE `author_id` = 5);

-- 2. 文章下评论的点赞记录（先于评论删，依赖 comment 表关联）
DELETE cl FROM `forum_comment_like` cl
JOIN `forum_comment` c ON c.`id` = cl.`comment_id`
WHERE c.`posts_id` IN (SELECT `id` FROM `bak_20261209_posts_zyc3`);

-- 3. 评论（对应 commentRepository.deleteByPostsId）
DELETE FROM `forum_comment` WHERE `posts_id` IN (SELECT `id` FROM `bak_20261209_posts_zyc3`);

-- 4. 文章本体（对应 postsRepository.delete）
DELETE FROM `forum_posts` WHERE `author_id` = 5;

-- 5. 收藏记录（对应 FoodPostsDeleteListener）
DELETE FROM `forum_user_food` WHERE `posts_id` IN (SELECT `id` FROM `bak_20261209_posts_zyc3`);

-- 6. 搜索索引（对应 SearchPostsDeleteListener）
DELETE FROM `forum_search` WHERE `entity_id` IN (SELECT `id` FROM `bak_20261209_posts_zyc3`);

-- 7. 站内消息：点赞/评论通知（对应 MessagePostsDeleteListener，title 存 postsId）
DELETE FROM `forum_message`
WHERE `type` IN ('LIKE_ARTICLE','COMMENT_ARTICLE')
  AND `title` COLLATE utf8mb4_unicode_ci IN (SELECT CAST(`id` AS CHAR) COLLATE utf8mb4_unicode_ci FROM `bak_20261209_posts_zyc3`);

-- 8. 文章点赞记录（followed=postsId，接口不清理，补删防孤儿）
DELETE FROM `forum_user_follow` WHERE `followed_type` = 'POSTS'
  AND `followed` IN (SELECT `id` FROM `bak_20261209_posts_zyc3`);

-- 9. 重算 zyc3 全部评论作者的累计获赞数（防引用计数不同步）
UPDATE `forum_user` u
SET u.`comment_like_count` = (
    SELECT COUNT(*) FROM `forum_comment_like` l
    JOIN `forum_comment` c ON c.`id` = l.`comment_id` AND c.`is_delete` = 0
    WHERE c.`user_id` = u.`id` AND l.`is_delete` = 0
)
WHERE u.`id` = 5;

COMMIT;
