-- ============================================================
-- 2026-12-08 评论点赞（comment like）
--
-- 与文章点赞严格区隔，命名一律带 comment 前缀：
--   文章点赞：forum_posts.like_count + forum_user_follow(followed_type='POSTS')
--   评论点赞：forum_comment.comment_like_count + forum_comment_like
--
-- 1. forum_comment_like：谁对哪条评论点了赞（点赞记录）
-- 2. forum_comment.comment_like_count：该条评论被点赞数
--    一级评论与二级回复同在 forum_comment 表，计数口径完全一致
-- 3. forum_user.comment_like_count：该用户发表的评论累计获赞数（挂到评论作者名下，
--    后续可用于筛选"高质量评论用户"）
-- ============================================================

USE `forum-java`;

-- 1. 评论点赞记录表
CREATE TABLE IF NOT EXISTS `forum_comment_like` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `comment_id` bigint(11) NOT NULL COMMENT '被点赞的评论ID',
  `user_id` bigint(11) NOT NULL COMMENT '点赞人ID',
  `is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '删除标识（0:未删除、1:已删除）',
  `create_at` datetime NOT NULL COMMENT '记录创建时间',
  `update_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_comment_user` (`comment_id`,`user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- 2. 评论被点赞数
ALTER TABLE `forum_comment`
    ADD COLUMN `comment_like_count` bigint(11) NOT NULL DEFAULT '0' COMMENT '评论被点赞数' AFTER `content`;

-- 3. 评论作者累计获赞数（其发表的全部评论收到的点赞总数）
ALTER TABLE `forum_user`
    ADD COLUMN `comment_like_count` bigint(11) NOT NULL DEFAULT '0' COMMENT '发表的评论累计获赞数' AFTER `signature`;

-- ============================================================
-- 存量数据回填（当前无历史评论点赞数据，列默认 0 即可；
-- 若后续出现记录表与计数列不一致，可按下列口径重算）
-- ============================================================

-- 评论被点赞数重算
-- UPDATE `forum_comment` c
-- SET c.`comment_like_count` = (
--     SELECT COUNT(*) FROM `forum_comment_like` l
--     WHERE l.`comment_id` = c.`id` AND l.`is_delete` = 0
-- );

-- 用户评论获赞数重算
-- UPDATE `forum_user` u
-- SET u.`comment_like_count` = (
--     SELECT COUNT(*) FROM `forum_comment_like` l
--     JOIN `forum_comment` c ON c.`id` = l.`comment_id` AND c.`is_delete` = 0
--     WHERE c.`user_id` = u.`id` AND l.`is_delete` = 0
-- );
