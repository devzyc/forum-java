-- 2026-12-03: 帖子评论数改为只统计一级评论
-- forum_posts.comments 原语义为"全部评论条目数"（一级评论 + 二次盖楼的回复都 +1），
-- 现改为只统计针对本篇文章的一级评论数，二次盖楼的回复不再参与统计
-- （回复数已随评论列表接口每楼的 replyCount 字段下发）。
-- 代码侧 CommentManager.create 已改为仅一级评论（reply_id 为空）时 increaseComments，
-- 本脚本按同一口径重算存量数据，需与新 JAR 同批上线，否则旧代码发回复会继续污染计数。
-- 一级评论判定口径与评论列表接口一致：is_delete = 0 且 reply_id / reply_reply_id 均为空。

UPDATE `forum_posts` p
SET p.`comments` = (
    SELECT COUNT(*)
    FROM `forum_comment` c
    WHERE c.`posts_id` = p.`id`
      AND c.`is_delete` = 0
      AND c.`reply_id` IS NULL
      AND c.`reply_reply_id` IS NULL
);
