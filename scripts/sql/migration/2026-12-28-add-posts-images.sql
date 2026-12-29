-- 图文分离改造：forum_posts 新增 images 列（帖子图片图床 URL 列表，JSON 数组字符串，最多 9 张）
-- 执行方式：mysql -u<user> -p<password> <database> < 本文件
-- 幂等性：MySQL 8.0 的 ADD COLUMN 不支持 IF NOT EXISTS，重复执行会报 Duplicate column name，属预期，忽略即可

ALTER TABLE forum_posts
    ADD COLUMN `images` text NULL COMMENT '帖子图片图床URL列表(JSON数组字符串),最多9张' AFTER `html_content`;

-- 说明：
-- 1. head_img 列保留不删（论坛时代封面图，已废弃不再写入新值、不再下发；Java 侧字段已改名 postAvatar，靠 mapper 显式映射），存量数据不动；
-- 2. 历史帖子图片混在 html_content 里的 <img> 不做自动迁移，老帖 images 为空数组，前端按无图渲染。
