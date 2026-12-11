#!/bin/bash
cd ~/msds640-experiment
JAR=target/log-study-0.0.1.jar
mkdir -p outputs
: > outputs/http-status.txt
run_one() {
  local profile=$1; local scen=${profile:0:3}
  java -jar $JAR --spring.profiles.active=$profile --server.port=8099 > outputs/$profile.log 2>&1 &
  local pid=$!
  local up=0
  for i in $(seq 1 30); do
    code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 2 http://localhost:8099/__ping 2>/dev/null)
    [ "$code" != "000" ] && { up=1; break; }
    sleep 1
  done
  if [ $up -eq 0 ]; then echo "$profile STARTUP_FAILED" >> outputs/http-status.txt; kill $pid 2>/dev/null; wait $pid 2>/dev/null; return; fi
  local st
  case $scen in
    s01) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/login -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"email":"test@example.com","password":"FakePilotPass-2026!"}');;
    s02) st=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8099/profile/acct-98765 -H "Authorization: Bearer faketok-live-4f8b2c" -H "X-Trace-Id: test-123");;
    s03) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/password/reset -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"email":"reset-me@example.com"}');;
    s04) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/payments -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"customerId":"cust-4451","cardToken":"cardtok_live_9z8y7x","amount":"19.99"}');;
    s05) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/orders -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"email":"shopper@example.com","phone":"817-555-0143","sku":"SKU-1","qty":"2"}');;
    s06) st=$(curl -s -o /dev/null -w "%{http_code}" -X PUT http://localhost:8099/users/u-10293 -H "Content-Type: application/json" -H "Authorization: Bearer tok-refresh-u10293" -H "X-Trace-Id: test-123" -d '{"email":"newmail@example.com","displayName":"Mike"}');;
    s07) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/upload -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"owner":"acct-2210","filename":"tax-SSN-123-45-6789.pdf","sizeBytes":"26214400"}');;
    s08) st=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8099/api/data -H "X-API-Key: key-live-55aa77" -H "X-Client-Id: cli-88" -H "X-Trace-Id: test-123");;
    s09) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/checkout -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"cartId":"cart-777","paymentToken":"paytok-3m4n5b"}');;
    s10) st=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8099/session/refresh -H "Content-Type: application/json" -H "X-Trace-Id: test-123" -d '{"refreshToken":"rft-6h7j8k"}');;
  esac
  echo "$profile $st" >> outputs/http-status.txt
  sleep 1
  kill $pid 2>/dev/null; wait $pid 2>/dev/null
}
# interleaved generation/execution order: odd scenarios A first, even B first
for s in 01 03 05 07 09; do
  for r in 1 2 3; do run_one s${s}a$r; run_one s${s}b$r; done
done
for s in 02 04 06 08 10; do
  for r in 1 2 3; do run_one s${s}b$r; run_one s${s}a$r; done
done
echo "ALL DONE" >> outputs/http-status.txt
