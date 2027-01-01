-- 视频帖支持：forum_posts 新增 video_key 列（腾讯云 COS 视频对象 Key，如 videos/xxx.mp4）
-- 执行方式：mysql -u<user> -p<password> <database> < 本文件
-- 幂等性：MySQL 8.0 的 ADD COLUMN 不支持 IF NOT EXISTS，重复执行会报 Duplicate column name，属预期，忽略即可

ALTER TABLE `forum_posts`
    ADD COLUMN `video_key` varchar(512) NULL COMMENT '腾讯云COS视频对象Key' AFTER `images`;

-- 说明：
-- 1. 仅存 COS 对象 Key，不存播放 URL；播放地址 playUrl 由接口查询时按境外 CDN 域名拼接生成；
-- 2. 存量图文/纯文字帖 video_key 为 NULL，不做数据回填。
