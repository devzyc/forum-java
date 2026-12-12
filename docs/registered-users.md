# 已注册用户清单

> 本文档记录本地数据库（`forum-java` 库 `forum_user` 表）中已注册的用户。
> **不定期更新中**：后续再次查询出的用户会增量追加到此表格，已存在的用户不重复记录。

## 用户列表

| 用户名 | 邮箱 | 密码 |
| --- | --- | --- |
| 管理员-0 | admin@developers.pub | （待补充） |
| 开发者客栈 | superadmin@developers.pub | （待补充） |
| zyc | zyc@xx.com | （待补充） |
| zyc2 | zyc2@xx.com | （待补充） |
| zyc3 | zyc3@xx.com | （待补充） |
| wawa | wawa@yy.com | （待补充） |
| st | ed@cc.com | （待补充） |

## 说明

- 密码列当前留空，密码字段在数据库中为加密存储，后续需要时再单独提取补充。
- 数据来源查询语句：

  ```sql
  SELECT id, email, nickname, state, is_delete, create_at
  FROM forum_user
  ORDER BY id;
  ```
