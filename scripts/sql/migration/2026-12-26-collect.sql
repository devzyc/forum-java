-- ============================================================
-- 2026-12-26 帖子收藏（post collect）
--
-- 与帖子点赞严格区隔：
--   帖子点赞：forum_posts.like_count + forum_user_follow(followed_type='POSTS')
--   帖子收藏：forum_collect（无计数字段，不做自收藏拦截）
--
-- 列表查询口径：按 user_id 查收藏记录，inner join forum_posts 过滤软删帖，
-- order by create_at desc, id desc（最新收藏在前），offset + limit 分页。
-- ============================================================

USE `forum-java`;

CREATE TABLE IF NOT EXISTS `forum_collect` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `posts_id` bigint(11) NOT NULL COMMENT '收藏的帖子ID',
  `user_id` bigint(11) NOT NULL COMMENT '收藏人ID',
  `is_delete` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '删除标识（0:未删除、1:已删除）',
  `create_at` datetime NOT NULL COMMENT '收藏时间',
  `update_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_user_posts` (`user_id`,`posts_id`),
  KEY `idx_user_create` (`user_id`,`create_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子收藏表';
