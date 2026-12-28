#!/usr/bin/env bash
set -euo pipefail
BASE=http://127.0.0.1:8080
MYSQL=(mysql -uroot -pAbc@1234 --database=forum-java -N -B)
TAG_ID=205

for i in $(seq 1 45); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "$BASE/user-rest/followers/4" || true)
  [ "$code" = "200" ] && break
  sleep 1
done

PRE_U=$("${MYSQL[@]}" -e "SELECT COUNT(*) FROM forum_user_follow WHERE follower=11 AND followed_type='USER'")
[ "$PRE_U" = "0" ] || { echo "PRECONDITION_FAIL user follows=$PRE_U"; exit 1; }
BASE_13_LP=$("${MYSQL[@]}" -e "SELECT IFNULL(DATE_FORMAT(last_post_at,'%Y-%m-%d %H:%i:%s'),'NULL') FROM forum_user WHERE id=13")
BASE_13_UA=$("${MYSQL[@]}" -e "SELECT DATE_FORMAT(update_at,'%Y-%m-%d %H:%i:%s') FROM forum_user WHERE id=13")
MSG_MAX=$("${MYSQL[@]}" -e "SELECT COALESCE(MAX(id),0) FROM forum_message")
SRCH_MAX=$("${MYSQL[@]}" -e "SELECT COALESCE(MAX(id),0) FROM forum_search")
POST_ID=""

cleanup() {
  if [ -n "$POST_ID" ]; then
    "${MYSQL[@]}" -e "DELETE FROM forum_posts WHERE id=$POST_ID;
                      DELETE FROM forum_tag_posts_mapping WHERE posts_id=$POST_ID;"
  fi
  "${MYSQL[@]}" -e "DELETE FROM forum_search WHERE id>$SRCH_MAX;
                    DELETE FROM forum_user_follow WHERE follower=11 AND followed_type='USER';
                    DELETE FROM forum_message WHERE type='FOLLOW_USER' AND sender='11' AND id>$MSG_MAX;
                    UPDATE forum_user SET last_post_at='$BASE_13_LP', update_at='$BASE_13_UA' WHERE id=13;"
}
trap cleanup EXIT

ids_of() { python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["code"]==200 and d["success"] is True, d; print(",".join(str(x["id"]) for x in d["data"]["list"]), str(d["data"]["hasMore"]).lower(), sep=" ")'; }

# 登录取 token：猫女(11) 作关注者，巧厨大妈(13) 作发帖/编辑者
CAT_TOKEN=$(curl -s -X POST "$BASE/user-rest/login" -H 'Content-Type: application/json' -d '{"email":"cat@xx.com","password":"123"}' | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"])')
CHEF_TOKEN=$(curl -s -X POST "$BASE/user-rest/login" -H 'Content-Type: application/json' -d '{"email":"chef@xx.com","password":"123"}' | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"])')

# 1. 通过真实关注接口间隔 1.2s 依次关注 3, 20, 5, 13，让 create_at 真实落库且秒级可区分
for U in 3 20 5 13; do
  R=$(curl -s -X POST "$BASE/user-rest/follow/$U" -H "token: $CAT_TOKEN")
  echo "$R" | python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["code"]==200, d'
  sleep 1.2
done
FRESH=$( "${MYSQL[@]}" -e "SELECT COUNT(*) FROM forum_user_follow WHERE follower=11 AND followed_type='USER' AND create_at IS NOT NULL" )
DISTINCT_TS=$( "${MYSQL[@]}" -e "SELECT COUNT(DISTINCT create_at) FROM forum_user_follow WHERE follower=11 AND followed_type='USER'" )
[ "$FRESH" = "4" ] && [ "$DISTINCT_TS" = "4" ]
echo "PASS 1 follow API create_at recorded (4 non-null distinct timestamps)"

# 2. 默认（不传 sort）、sort=time、未知值 sort=bogus 均按关注时间倒序 [13,5,20,3]
[ "$(curl -s "$BASE/user-rest/followers/11?offset=0&limit=10" | ids_of)" = "13,5,20,3 false" ]
[ "$(curl -s "$BASE/user-rest/followers/11?offset=0&limit=10&sort=time" | ids_of)" = "13,5,20,3 false" ]
[ "$(curl -s "$BASE/user-rest/followers/11?offset=0&limit=10&sort=bogus" | ids_of)" = "13,5,20,3 false" ]
[ "$(curl -s "$BASE/user-rest/followers/11?offset=0&limit=10&sort=TIME" | ids_of)" = "13,5,20,3 false" ]
echo "PASS 2 default/time/bogus sort all -> 13,5,20,3 hasMore=false"

# 3. sort=name 拼音 A→Z：干(20) < 巧(13) < zyc(3) < zyc3(5)
[ "$(curl -s "$BASE/user-rest/followers/11?sort=name" | ids_of)" = "20,13,3,5 false" ]
# 分页切片验证：offset=1&limit=2 -> 13,3 且 hasMore=true；末页 offset=3&limit=2 -> 5 且 hasMore=false
[ "$(curl -s "$BASE/user-rest/followers/11?sort=name&offset=1&limit=2" | ids_of)" = "13,3 true" ]
[ "$(curl -s "$BASE/user-rest/followers/11?sort=name&offset=3&limit=2" | ids_of)" = "5 false" ]
# 大小写兼容
[ "$(curl -s "$BASE/user-rest/followers/11?sort=NAME" | ids_of)" = "20,13,3,5 false" ]
echo "PASS 3 sort=name A-Z -> 20,13,3,5 and pagination slices ok"

# 4. sort=active：先把13的活跃时间临时调早到 12-20，预期 20(12-25) > 13(12-20) > 3(12-22? 注意12-22晚于12-20) -> 实际 20 > 3 > 13 > 5(NULL最后)
"${MYSQL[@]}" -e "UPDATE forum_user SET last_post_at='2026-12-20 00:00:00' WHERE id=13;"
[ "$(curl -s "$BASE/user-rest/followers/11?sort=active" | ids_of)" = "20,3,13,5 false" ]
echo "PASS 4 initial active order -> 20,3,13,5 (never-posted 5 last)"

# 5. 真实发帖刷新 last_post_at：13 现在变为最新，active 顺序变为 13 > 20 > 3 > 5
POST_ID=$(curl -s -X POST "$BASE/article-rest/save" -H "token: $CHEF_TOKEN" -H 'Content-Type: application/json' -d "{\"title\":\"关注排序冒烟临时帖\",\"htmlContent\":\"<p>sort smoke body</p>\",\"headImg\":\"\",\"tagIds\":[$TAG_ID]}" | python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["code"]==200, d; print(d["data"])')
LP_AFTER_CREATE=$("${MYSQL[@]}" -e "SELECT DATE_FORMAT(last_post_at,'%Y-%m-%d %H:%i:%s') FROM forum_user WHERE id=13")
[ "$LP_AFTER_CREATE" != "2026-12-20 00:00:00" ] && [ "$LP_AFTER_CREATE" \> "2026-12-25" ]
[ "$(curl -s "$BASE/user-rest/followers/11?sort=active" | ids_of)" = "13,20,3,5 false" ]
echo "PASS 5 create post -> last_post_at=$LP_AFTER_CREATE, active order 13,20,3,5"

# 6. 真实编辑帖子再次刷新 last_post_at
sleep 1.2
curl -s -X POST "$BASE/article-rest/save" -H "token: $CHEF_TOKEN" -H 'Content-Type: application/json' -d "{\"id\":$POST_ID,\"title\":\"关注排序冒烟临时帖-已编辑\",\"htmlContent\":\"<p>sort smoke edited</p>\",\"headImg\":\"\",\"tagIds\":[$TAG_ID]}" | python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["code"]==200, d'
LP_AFTER_EDIT=$("${MYSQL[@]}" -e "SELECT DATE_FORMAT(last_post_at,'%Y-%m-%d %H:%i:%s') FROM forum_user WHERE id=13")
python3 -c "from datetime import datetime as D; assert D.strptime('$LP_AFTER_EDIT','%Y-%m-%d %H:%M:%S') > D.strptime('$LP_AFTER_CREATE','%Y-%m-%d %H:%M:%S'), ('$LP_AFTER_CREATE','$LP_AFTER_EDIT')"
[ "$(curl -s "$BASE/user-rest/followers/11?sort=active" | ids_of)" = "13,20,3,5 false" ]
echo "PASS 6 edit post -> last_post_at advanced $LP_AFTER_CREATE -> $LP_AFTER_EDIT"

# 7. 存量无 sort 调用兼容 + 空列表 + 分页参数不受影响
[ "$(curl -s "$BASE/user-rest/followers/4?offset=0&limit=10" | ids_of)" = "5,3 false" ]
[ "$(curl -s "$BASE/user-rest/followers/99999999?sort=name" | ids_of)" = " false" ]
curl -s "$BASE/user-rest/followers/99999999?sort=active" | python3 -c 'import sys,json; d=json.load(sys.stdin); assert d["data"]=={"list":[],"hasMore":False}, d'
echo "PASS 7 legacy callers & empty list regression ok"

# 主动清理并核对还原
cleanup
trap - EXIT
LEFT_U=$("${MYSQL[@]}" -e "SELECT COUNT(*) FROM forum_user_follow WHERE follower=11 AND followed_type='USER'")
LEFT_P=$("${MYSQL[@]}" -e "SELECT COUNT(*) FROM forum_posts WHERE id=$POST_ID")
LP_NOW=$("${MYSQL[@]}" -e "SELECT DATE_FORMAT(last_post_at,'%Y-%m-%d %H:%i:%s') FROM forum_user WHERE id=13")
[ "$LEFT_U" = "0" ] && [ "$LEFT_P" = "0" ] && [ "$LP_NOW" = "$BASE_13_LP" ]
echo "DB_CLEAN_OK user_follow_restored posts_removed last_post_at_restored=$LP_NOW"
echo "ALL_SMOKE_PASS"
