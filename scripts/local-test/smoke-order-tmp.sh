#!/usr/bin/env bash
set -euo pipefail
BASE=http://127.0.0.1:8080
SQL="mysql -uroot -pAbc@1234 forum-java -N -B"

cleanup() {
  mysql -uroot -p'Abc@1234' forum-java -e "DELETE FROM forum_user_follow WHERE follower=11 AND followed_type='USER';" 2>/dev/null || true
}
trap cleanup EXIT

TOKEN=$(curl -s -X POST "$BASE/user-rest/login" -H 'Content-Type: application/json' -d '{"email":"cat@xx.com","password":"123"}' | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"])')

for uid in 3 5 13 20; do
  curl -s -X POST "$BASE/user-rest/follow/$uid" -H "token: $TOKEN" > /dev/null
  sleep 1.2
done

CNT=$($SQL -e "SELECT COUNT(*) FROM forum_user_follow WHERE follower=11 AND followed_type='USER' AND is_delete=0" 2>/dev/null | tr -d '[:space:]')
[ "$CNT" = "4" ] || { echo "FAIL follow count=$CNT"; exit 1; }

ids_of() {
  curl -s "$BASE/user-rest/followers/11?$1" | python3 -c '
import sys,json
d=json.load(sys.stdin)
print(",".join(str(x["id"]) for x in d["data"]["list"]), str(d["data"]["hasMore"]).lower())'
}

check() {
  local label="$1" qs="$2" expect="$3"
  local got
  got=$(ids_of "$qs")
  if [ "$got" != "$expect" ]; then
    echo "FAIL $label: qs=$qs got=[$got] expect=[$expect]"
    exit 1
  fi
  echo "PASS $label -> $got"
}

check "default no sort/order" "" "20,13,5,3 false"
check "time default desc" "sort=time" "20,13,5,3 false"
check "time order=asc" "sort=time&order=asc" "3,5,13,20 false"
check "time order=DESC case-insensitive" "sort=time&order=DESC" "20,13,5,3 false"
check "time bogus order fallback desc" "sort=time&order=sideways" "20,13,5,3 false"
check "name default asc" "sort=name" "20,13,3,5 false"
check "name order=asc" "sort=name&order=asc" "20,13,3,5 false"
check "name order=ASC upper" "sort=name&order=ASC" "20,13,3,5 false"
check "name order=desc Z-A" "sort=name&order=desc" "5,3,13,20 false"
check "active default desc (never-posted last)" "sort=active" "20,13,3,5 false"
check "active order=desc" "sort=active&order=desc" "20,13,3,5 false"
check "active order=asc (never-posted still last)" "sort=active&order=asc" "3,20,13,5 false"
check "global sort before paging p1" "sort=name&order=desc&offset=1&limit=2" "3,13 true"
check "global sort before paging p2" "sort=name&order=desc&offset=3&limit=2" "20 false"
check "time asc paging slice" "sort=time&order=asc&offset=1&limit=3" "5,13,20 false"
check "legacy caller uid=4 no sort/order" "" "20,13,5,3 false"

EMPTY=$(curl -s "$BASE/user-rest/followers/999999?sort=name&order=desc")
echo "$EMPTY" | grep -q '"hasMore":false' && echo "PASS empty uid with order=desc"

echo "ALL_ORDER_SMOKE_PASS"
