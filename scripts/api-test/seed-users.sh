#!/bin/bash
# 批量注册种草社区用户 + 登录取 token（走接口，不碰数据库）
BASE=http://127.0.0.1:8080
declare -a EMAILS=(cat@xx.com geek@xx.com chef@xx.com hike@xx.com luxe@xx.com)
declare -a NICKS=(猫女 极客小哥 巧厨大妈 徒步直男 轻奢姑娘)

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
  # 登录取 token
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
