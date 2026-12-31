#!/usr/bin/env python3
# 临时诊断（用后即删）：遍历混排视图，定位讨论保底帖（评论数最高）的实际位置
import json, urllib.request

BASE = "http://127.0.0.1:8080"
token = open("/tmp/forum_token.txt").read().strip()
offset, pos = 0, 0
import time
targets = {26, 63, 60, 69, 42, 44, 46}
for i in range(10):
    req = urllib.request.Request(f"{BASE}/article-rest/articles?offset=0&limit=10&mixRecommend=true",
                                 headers={"token": token})
    raw = urllib.request.urlopen(req).read().decode("utf-8", "replace")
    d = json.loads(raw, strict=False)
    lst = d["data"]["list"]
    print("%s n=%d src=%s ids=%s" % (time.strftime('%H:%M:%S'), len(lst),
          sorted(set(str(a.get("source")) for a in lst)), [a["id"] for a in lst[:5]]))
    time.sleep(7)
