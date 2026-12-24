#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""全量点赞：30 篇帖子每篇被 3-4 个非作者账号点赞 + 关键评论点赞"""
import json, urllib.request

BASE = "http://127.0.0.1:8080"
USERS = ["cat", "geek", "chef", "hike", "luxe", "uncle", "pixel", "kitty", "pretty", "foodie"]
_tokens = {}
for k in USERS:
    with open(f"/tmp/tok_{k}.txt") as f:
        _tokens[k] = f.read().strip()

def like_posts(posts_id, who):
    req = urllib.request.Request(
        f"{BASE}/like-rest/like/{posts_id}", data=b"", method="POST",
        headers={"Content-Type": "application/json", "token": _tokens[who]},
    )
    r = json.load(urllib.request.urlopen(req))
    assert r["code"] == 200, (posts_id, who, r)
    return r["data"]

def like_comment(comment_id, who):
    req = urllib.request.Request(
        f"{BASE}/comment-like/toggle/{comment_id}", data=b"", method="POST",
        headers={"Content-Type": "application/json", "token": _tokens[who]},
    )
    r = json.load(urllib.request.urlopen(req))
    assert r["code"] == 200, (comment_id, who, r)

# 帖子 -> 作者
OWNERS = {
    42: "cat", 43: "cat", 44: "geek", 45: "chef", 46: "hike", 47: "luxe",
    48: "cat", 49: "geek", 50: "geek", 51: "chef", 52: "chef", 53: "hike",
    54: "hike", 55: "luxe", 56: "luxe", 57: "uncle", 58: "uncle", 59: "uncle",
    60: "pixel", 61: "pixel", 62: "pixel", 63: "kitty", 64: "kitty", 65: "kitty",
    66: "pretty", 67: "pretty", 68: "pretty", 69: "foodie", 70: "foodie", 71: "foodie",
}

fail = 0
for pid, owner in OWNERS.items():
    likers = [u for u in USERS if u != owner]
    # 轮转取 4 个点赞者（不足 4 个取 3 个）
    start = pid % len(likers)
    picks = [likers[(start + i) % len(likers)] for i in range(4)]
    ok = 0
    for u in picks:
        try:
            like_posts(pid, u)
            ok += 1
        except Exception as e:
            print(f"  点赞失败 帖子{pid} {u}: {e}")
            fail += 1
    print(f"帖子{pid} <- {','.join(picks[:ok])}")

# 评论点赞（吵架楼与非自赞）
COMMENT_LIKES = [
    (135, "cat"), (136, "cat"), (136, "pretty"), (137, "kitty"), (138, "pretty"),
    (139, "cat"), (140, "pixel"), (141, "geek"), (142, "pixel"), (144, "uncle"),
    (145, "hike"), (148, "geek"), (152, "pretty"), (156, "chef"), (157, "foodie"),
]
for cid, who in COMMENT_LIKES:
    try:
        like_comment(cid, who)
    except Exception as e:
        print(f"  评论点赞失败 评论{cid} {who}: {e}")
        fail += 1
print(f"帖子与评论点赞完成，失败 {fail} 项")
