-- ============================================================
-- 2026-12-03 重命名 approval → like（点赞体系重命名）
-- 1. forum_posts.approvals → like_count（点赞总数列）
-- 2. forum_message.type 历史数据 APPROVAL_ARTICLE → LIKE_ARTICLE
--    （MessageTypeEn.APPROVAL_ARTICLE 枚举值同步重命名）
-- ============================================================

USE `forum-java`;

-- 1. 点赞总数列重命名（数据保留）
ALTER TABLE `forum_posts`
    CHANGE COLUMN `approvals` `like_count` bigint(11) NOT NULL DEFAULT '0' COMMENT '点赞数';

-- 2. 消息类型历史数据迁移
UPDATE `forum_message` SET `type` = 'LIKE_ARTICLE' WHERE `type` = 'APPROVAL_ARTICLE';
