-- ============================================================
-- 2026-12-26 关注列表排序支持（sort=time/name/active）
--
-- 1. forum_user 新增 last_post_at：只在发帖或编辑帖子成功时刷新，评论/点赞/浏览不刷新
-- 2. 存量数据按该用户最新一条未删除帖子的 create_at 回填；从未发帖的用户保持 NULL（active 排序排最后）
-- ============================================================

USE `forum-java`;

ALTER TABLE `forum_user`
  ADD COLUMN `last_post_at` datetime DEFAULT NULL COMMENT '最后发帖或编辑帖子时间（不含评论点赞）' AFTER `last_login_time`;

UPDATE `forum_user` u
SET u.last_post_at = (
  SELECT MAX(p.create_at)
  FROM forum_posts p
  WHERE p.author_id = u.id AND p.is_delete = 0
)
WHERE u.last_post_at IS NULL;
