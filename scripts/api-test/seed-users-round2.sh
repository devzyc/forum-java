#!/bin/bash
# 第二批 5 个人设账号注册 + 登录取 token（年龄/性别覆盖：中年大叔×2、未成年女生、男大学生、青年女生）
BASE=http://127.0.0.1:8080
declare -a EMAILS=(uncle@xx.com pixel@xx.com kitty@xx.com pretty@xx.com foodie@xx.com)
declare -a NICKS=(老胡爱钓鱼 数码老炮 高中小喵 精致男大 干饭姑娘)

for i in 0 1 2 3 4; do
  EMAIL="${EMAILS[$i]}"; NICK="${NICKS[$i]}"
  KEY="${EMAIL%%@*}"
  RESP=$(curl -s -X POST $BASE/user-rest/register -H "Content-Type: application/json" \
    -d "{\"email\":\"$EMAIL\",\"nickname\":\"$NICK\",\"password\":\"123\"}")
  CODE=$(echo "$RESP" | python3 -c "import sys,json;print(json.load(sys.stdin)['code'])")
  if [ "$CODE" = "200" ]; then
    echo "注册成功: $EMAIL ($NICK)"
  else
    echo "注册返回 $CODE: $EMAIL ($NICK) -> $(echo "$RESP" | python3 -c "import sys,json;print(json.load(sys.stdin)['message'])")"
  fi
  TOKEN=$(curl -s -X POST $BASE/user-rest/login -H "Content-Type: application/json" \
    -d "{\"email\":\"$EMAIL\",\"password\":\"123\"}" \
    | python3 -c "import sys,json;print(json.load(sys.stdin).get('data') or '')")
  if [ -n "$TOKEN" ]; then
    echo "$TOKEN" > /tmp/tok_$KEY.txt
    echo "   登录成功，token -> /tmp/tok_$KEY.txt"
  else
    echo "   登录失败，终止"
    exit 1
  fi
done
