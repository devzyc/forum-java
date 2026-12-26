#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""种子用户按兴趣领域批量收藏帖子（走 /collect 接口，9992 重复收藏跳过，幂等可重跑）"""
import json, urllib.request

BASE = "http://127.0.0.1:8080"

def login(k):
    r = urllib.request.urlopen(urllib.request.Request(
        f"{BASE}/user-rest/login", data=json.dumps({"email": f"{k}@xx.com", "password": "123"}).encode(),
        headers={"Content-Type": "application/json"}))
    d = json.load(r)
    assert d["code"] == 200 and d["data"], (k, d)
    return d["data"]

def collect(pid, tok):
    req = urllib.request.Request(f"{BASE}/collect/{pid}", data=b"{}",
        headers={"Content-Type": "application/json", "token": tok})
    return json.load(urllib.request.urlopen(req))

# 领域帖子池（按内容归类，id 均为存活种子帖）
BEAUTY = [42, 43, 47, 48, 55, 56, 63, 64, 65, 66, 67, 68, 73, 74, 75, 85, 86, 87, 94, 95, 96, 97, 98, 99]  # 美妆/萌宠/穿搭/泛生活
DIGITAL = [44, 49, 50, 60, 61, 62, 76, 77, 78, 91, 92, 93]
OUTDOOR = [46, 53, 54, 57, 58, 59, 82, 83, 84, 88, 89, 90]
FOOD = [45, 51, 52, 69, 70, 71, 79, 80, 81, 100, 101, 102] + list(range(133, 153))
# 各用户自己发的帖子（收藏排除自己发的内容）
OWN = {
    "cat": [42, 43, 48, 73, 74, 75], "luxe": [47, 55, 56, 85, 86, 87],
    "kitty": [63, 64, 65, 94, 95, 96], "pretty": [66, 67, 68, 97, 98, 99],
    "geek": [44, 49, 50, 76, 77, 78], "pixel": [60, 61, 62, 91, 92, 93],
    "hike": [46, 53, 54, 82, 83, 84], "uncle": [57, 58, 59, 88, 89, 90],
    "chef": [45, 51, 52, 79, 80, 81, 133, 134, 141, 148, 152],
    "foodie": [69, 70, 71, 100, 101, 102, 135, 136, 142, 149],
    "bake": [137, 138, 143, 144, 151], "noodle": [139, 140, 145, 146, 150],
}
# 每人：主领域池 + 少量跨域调剂
PLAN = {
    "cat":    ("BEAUTY", [45, 133, 60]),        # 21+3
    "luxe":   ("BEAUTY", [133, 46, 137]),       # 18+3
    "kitty":  ("BEAUTY", [69, 90, 148]),        # 18+3
    "pretty": ("BEAUTY", [100, 49, 84]),        # 18+3
    "geek":   ("DIGITAL", [42, 46, 133, 148]),  # 6+4
    "pixel":  ("DIGITAL", [63, 84, 45, 141]),   # 6+4
    "hike":   ("OUTDOOR", [43, 61, 148, 99]),   # 6+4
    "uncle":  ("OUTDOOR", [44, 96, 51, 133]),   # 6+4
    "chef":   ("FOOD", [42, 65, 91, 83]),       # 21+4 → 翻页
    "foodie": ("FOOD", [47, 78, 57, 96]),       # 22+4 → 翻页
    "bake":   ("FOOD", [48, 66, 86, 60, 57, 43]),  # 27+6 → 巨多
    "noodle": ("FOOD", [64, 67, 87, 62, 59, 42]),  # 27+6 → 巨多
}
POOLS = {"BEAUTY": BEAUTY, "DIGITAL": DIGITAL, "OUTDOOR": OUTDOOR, "FOOD": FOOD}

toks = {k: login(k) for k in PLAN}
total, dup, missing, fail = 0, 0, 0, 0
for user, (pool, extra) in PLAN.items():
    pids = [p for p in POOLS[pool] if p not in OWN[user]] + extra
    done = 0
    for pid in pids:
        r = collect(pid, toks[user])
        if r["code"] == 200:
            done += 1; total += 1
        elif r["code"] == 9992:
            done += 1; dup += 1  # 已收藏过，计入有效收藏
        elif r["code"] == 7993:
            missing += 1
        else:
            fail += 1
            print(f"  异常: {user} 收藏 {pid} -> {r['code']} {r['message']}")
    print(f"{user}: 收藏 {done}/{len(pids)}")
print(f"总计: 成功新增 {total}，重复跳过 {dup}，帖不存在 {missing}，异常 {fail}")
