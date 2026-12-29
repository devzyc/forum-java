#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""给已有 30 篇帖子按内容相关性追加新标签（走 save 编辑接口，事务闭环，ref_count 自动维护）"""
import json, urllib.request

BASE = "http://127.0.0.1:8080"
NICK2KEY = {"猫女":"cat","极客小哥":"geek","巧厨大妈":"chef","徒步直男":"hike",
            "轻奢姑娘":"luxe","老胡爱钓鱼":"uncle","数码老炮":"pixel",
            "高中小喵":"kitty","精致男大":"pretty","干饭姑娘":"foodie"}

# 帖子 -> 追加的新标签 id（按标题强相关，45 砂锅炖排骨 / 61 移动硬盘避雷 无对应不强安）
ADD = {
    42: [210, 212],  # 面霜测评+成分党
    43: [217, 215],  # 猫条+猫咪日常
    44: [222],       # 键盘外设
    46: [234, 232],  # 登山鞋+徒步登山
    47: [219],       # 通勤穿搭
    48: [238],       # 香薰好物
    49: [223],       # 耳机评测
    50: [224],       # 平板选购
    51: [227],       # 空气炸锅
    52: [231],       # 预制菜
    53: [235],       # 冲锋衣
    54: [233],       # 露营装备
    55: [221],       # 围巾配饰
    56: [221],       # 围巾配饰（通勤包）
    57: [236],       # 钓鱼
    58: [236],       # 钓鱼
    59: [232],       # 徒步登山
    60: [225],       # 路由器
    62: [226],       # 数码收纳
    63: [213],       # 水乳
    64: [237],       # 书桌改造
    65: [218, 215],  # 流浪猫+猫咪日常
    66: [211],       # 防晒实测
    67: [214],       # 洗面奶
    68: [214],       # 洗面奶（护肤流程）
    69: [228],       # 自制奶茶
    70: [229],       # 减脂餐
    71: [230],       # 夜市探店
}

def load_token(key):
    with open(f"/tmp/tok_{key}.txt") as f:
        return f.read().strip()

def update_tags(pid, add_ids):
    tok = load_token(NICK2KEY[detail["authorNickname"]])
    tag_ids = sorted(set(t["id"] for t in (detail.get("tags") or [])) | set(add_ids))
    payload = {
        "id": pid,
        "title": detail["title"],
        "htmlContent": detail["htmlContent"],
        "postAvatar": detail.get("postAvatar") or "",
        "tagIds": tag_ids,
    }
    req = urllib.request.Request(f"{BASE}/article-rest/save",
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json", "token": tok})
    r = json.load(urllib.request.urlopen(req))
    assert r["code"] == 200, (pid, r)
    return tag_ids

with open("/tmp/posts_detail.json") as f:
    details = json.load(f)

for pid_str, detail in details.items():
    pid = int(pid_str)
    if pid not in ADD:
        print(f"{pid} {detail['title'][:16]} 跳过（无强相关新标签）")
        continue
    tag_ids = update_tags(pid, ADD[pid])
    print(f"{pid} {detail['title'][:16]} -> tags={tag_ids}")
print("done")
