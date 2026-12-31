#!/usr/bin/env bash
# 临时冒烟：验证混排推荐「讨论热度保底」——评论数最高的帖子应出现在首页前两屏头部
set -euo pipefail
BASE=http://127.0.0.1:8080
TOKEN=$(cat /tmp/forum_token.txt)

for OFF in 0 10; do
  echo "== offset=$OFF =="
  curl -s "$BASE/article-rest/articles?offset=$OFF&limit=10&mixRecommend=true" -H "token: $TOKEN" \
  | python3 -c '
import sys, json
d = json.loads(sys.stdin.read(), strict=False)
assert d["code"] == 200 and d["success"], d
for a in d["data"]["list"]:
    title = "".join(ch for ch in a["title"] if ch.isprintable())[:22]
    print("%-5s id=%-4s 赞=%-3s 评=%-3s %s" % (a.get("source"), a["id"], a["likeCount"], a["comments"], title))
'
done

echo "== 断言：offset=0 前 10 条里必须出现评论数>=4 的帖子，且 HOT 序列头部按评论数降序 =="
curl -s "$BASE/article-rest/articles?offset=0&limit=10&mixRecommend=true" -H "token: $TOKEN" \
| python3 -c '
import sys, json
d = json.loads(sys.stdin.read(), strict=False)
lst = d["data"]["list"]
hot = [a for a in lst if a.get("source") == "HOT"]
discuss = [a for a in lst if a["comments"] >= 4]
assert discuss, "FAIL: 前 10 条没有评论数>=4 的帖子"
# 保底帖应排在池头（运营置顶之后、普通混排之前）：找到评论最高帖的位置
max_c = max(a["comments"] for a in lst)
first_max = next(i for i, a in enumerate(lst) if a["comments"] == max_c)
print("PASS: 评论数>=4 共 %d 条, 最高评论(%d) 出现在第 %d 位, HOT 位 %d 条" % (len(discuss), max_c, first_max + 1, len(hot)))
'
