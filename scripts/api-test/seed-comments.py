#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""五用户互相评论（走接口）"""
import json, urllib.request

BASE = "http://127.0.0.1:8080"

def load_token(key):
    with open(f"/tmp/tok_{key}.txt") as f:
        return f.read().strip()

def comment(tok, posts_id, content, label):
    payload = {"postsId": posts_id, "content": content}
    req = urllib.request.Request(
        f"{BASE}/comment-rest/create",
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json", "token": tok},
    )
    r = json.load(urllib.request.urlopen(req))
    print(f"  code={r['code']} commentId={r.get('data')}  [{label}] -> 帖子{posts_id}")
    assert r["code"] == 200, r

# 评论清单：(评论者 token key, 帖子 id, 内容)
COMMENTS = [
    # 在极客的平板咨询帖下互动
    ("hike", 50, "安卓那款我去实体店摸过笔，延迟还能接受，但笔记软件生态一般，楼主可以再对比下再下手"),
    ("cat", 50, "蹲一个后续！我也想入平板看剧用，楼主定了记得回来更新呀🙏"),
    # 在猫女的猫条帖下互动
    ("chef", 43, "我家也有只橘座，同款猫条囤了三盒，橘猫吃到翻肚皮😂 姐妹这消耗速度跟我家一模一样"),
    ("luxe", 43, "云吸猫路过🐾 上次去闺蜜家喂猫条差点被它咬到手，你家主子脾气好好啊"),
    # 在大妈的排骨帖下互动
    ("cat", 45, "妈妈同款配方！我也被我妈教着放黄豆，真的会烂得快✨ 今晚就安排"),
    ("hike", 45, "徒步完回家最想吃的就是这种软烂入味的炖菜，看饿了，周末照着炖一锅🤤"),
    # 在徒步直男的登山鞋帖下互动
    ("geek", 46, "两百多公里的实测很有说服力了。想问下鞋带容易散吗？我以前那双走一半要系两次😅"),
    ("luxe", 46, "虽然是直男帖，但这个排版莫名舒适👍 下次要给我弟也整一双"),
    # 在轻奢姑娘的通勤包帖下互动
    ("cat", 56, "选 A！托特包能装电脑这点通勤党赢麻了，软皮怕刮可以买个内胆套解决💕"),
    ("chef", 56, "大妈视角：选 B，斜挎的省肩膀，装不下电脑就背双肩包呗，包是给人服务的～"),
    # 在极客的耳机帖下互动
    ("hike", 49, "通透模式听报站这个点很关键，地铁党刚需。续航三十小时确实猛👍"),
    ("cat", 49, "姐妹同款场景！我就是被地铁外放折磨到入的头戴式，世界清净了😂"),
    # 在大妈的预制菜帖下互动
    ("luxe", 52, "真的别囤！我也踩过同款坑，鱼片碎到夹不起来，汤齁咸😤 阿姨血泪总结太真实了"),
    ("geek", 52, "这波避雷贴必须顶。预制菜看生产日期确实是基本功，半年前的直接 pass"),
    # 在猫女的面霜帖下互动
    ("luxe", 42, "同干皮，这款我也空瓶两回了，秋冬就是它救我的脸😭 姐妹的用法可以抄"),
    # 在徒步的露营帖下互动
    ("chef", 54, "帐篷别买太复杂的，免搭建的充气款带着省心，大妈我带娃露营都搞得定😏"),
    # 在猫女的香薰帖下互动
    ("geek", 48, "白茶味我宿舍也点过一支，确实是那种不抢戏的香，赶工的时候点着挺解压的"),
]

for key, pid, content in COMMENTS:
    comment(load_token(key), pid, content, key)

print(f"共 {len(COMMENTS)} 条评论全部完成")
