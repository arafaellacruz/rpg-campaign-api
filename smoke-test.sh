#!/usr/bin/env bash
# End-to-end smoke test: exercises every endpoint and checks the HTTP status codes.
# Usage: ./smoke-test.sh [base_url]      (default: http://localhost:8080)
# Requires only bash and curl. Start the application first.

BASE="${1:-http://localhost:8080}"
BODY="$(mktemp)"
PASS=0
FAIL=0
trap 'rm -f "$BODY"' EXIT

# request <expected_status> <description> <METHOD> <path> [json_body]
request() {
  local expected="$1" description="$2" method="$3" path="$4" data="${5:-}" status
  if [ -n "$data" ]; then
    status=$(curl -s -o "$BODY" -w '%{http_code}' -X "$method" -H 'Content-Type: application/json' -d "$data" "$BASE$path")
  else
    status=$(curl -s -o "$BODY" -w '%{http_code}' -X "$method" "$BASE$path")
  fi
  if [ "$status" = "$expected" ]; then
    PASS=$((PASS + 1)); printf '  [ OK ] %s (%s)\n' "$description" "$status"
  else
    FAIL=$((FAIL + 1)); printf '  [FAIL] %s: expected %s but got %s\n         %s\n' "$description" "$expected" "$status" "$(cat "$BODY")"
  fi
}

# body_contains <description> <text>
body_contains() {
  if grep -q -- "$2" "$BODY"; then
    PASS=$((PASS + 1)); printf '  [ OK ] %s\n' "$1"
  else
    FAIL=$((FAIL + 1)); printf '  [FAIL] %s: response does not contain %s\n         %s\n' "$1" "$2" "$(cat "$BODY")"
  fi
}

# last_id: first "id" found in the last response body
last_id() { sed -n 's/.*"id":\([0-9][0-9]*\).*/\1/p' "$BODY" | head -1; }

EMAIL="gm$RANDOM$RANDOM@example.com"

echo "== Health"
request 200 "health check" GET /health

echo "== Game masters"
request 201 "create game master" POST /game-masters "{\"name\":\"Morgana\",\"email\":\"$EMAIL\",\"yearsOfExperience\":7}"
GM=$(last_id)
request 400 "reject invalid email" POST /game-masters '{"name":"X","email":"not-an-email","yearsOfExperience":1}'
request 400 "reject unknown JSON field" POST /game-masters '{"name":"X","email":"x@y.com","yearsOfExperience":1,"nickname":"z"}'
request 409 "reject duplicate email" POST /game-masters "{\"name\":\"Other\",\"email\":\"$EMAIL\",\"yearsOfExperience\":2}"
request 200 "list game masters" GET /game-masters
request 200 "read game master" GET "/game-masters/$GM"
request 200 "update game master" PUT "/game-masters/$GM" "{\"name\":\"Morgana Le Fay\",\"email\":\"$EMAIL\",\"yearsOfExperience\":8}"
request 404 "read missing game master" GET /game-masters/999999
request 400 "non numeric id" GET /game-masters/abc

echo "== Campaigns (1..N from game master)"
request 201 "create campaign" POST /campaigns "{\"name\":\"Curse of the Crimson Throne\",\"gameSystem\":\"D&D 5e\",\"startDate\":\"2025-03-01\",\"gameMasterId\":$GM}"
CAMP=$(last_id)
request 400 "campaign with missing game master" POST /campaigns '{"name":"Ghost","gameSystem":"D&D 5e","startDate":"2025-03-01","gameMasterId":999999}'
request 400 "campaign with malformed date" POST /campaigns "{\"name\":\"Bad\",\"gameSystem\":\"D&D 5e\",\"startDate\":\"yesterday\",\"gameMasterId\":$GM}"
request 200 "campaigns of a game master" GET "/game-masters/$GM/campaigns"
body_contains "campaign is listed under its game master" "Crimson"
request 201 "create second campaign" POST /campaigns "{\"name\":\"Another Story\",\"gameSystem\":\"Tormenta20\",\"startDate\":\"2025-04-01\",\"gameMasterId\":$GM}"
CAMP2=$(last_id)

echo "== Sessions (1..N from campaign)"
request 201 "create session 1 in campaign" POST "/campaigns/$CAMP/sessions" '{"number":1,"date":"2025-03-08","storySummary":"The party meets at the tavern","durationMinutes":180}'
S1=$(last_id)
request 201 "create session 2 in campaign" POST "/campaigns/$CAMP/sessions" '{"number":2,"date":"2025-03-15","durationMinutes":120}'
S2=$(last_id)
request 409 "reject duplicate session number" POST "/campaigns/$CAMP/sessions" '{"number":1,"date":"2025-03-22","durationMinutes":60}'
request 400 "reject zero duration" POST "/campaigns/$CAMP/sessions" '{"number":3,"date":"2025-03-22","durationMinutes":0}'
request 404 "sessions of a missing campaign" GET /campaigns/999999/sessions
request 200 "list sessions of campaign" GET "/campaigns/$CAMP/sessions"
request 200 "update session" PUT "/sessions/$S2" "{\"campaignId\":$CAMP,\"number\":2,\"date\":\"2025-03-16\",\"storySummary\":\"The heist\",\"durationMinutes\":150}"

echo "== Characters (inheritance + polymorphic JSON)"
request 201 "create Warrior" POST /characters "{\"type\":\"WARRIOR\",\"name\":\"Thorin\",\"level\":3,\"hitPoints\":40,\"playerName\":\"Ana\",\"campaignId\":$CAMP,\"strength\":10,\"equippedWeapon\":\"Battle Axe\"}"
W=$(last_id)
body_contains "Warrior response carries its type" '"type":"WARRIOR"'
request 201 "create Mage" POST /characters "{\"type\":\"MAGE\",\"name\":\"Elara\",\"level\":5,\"hitPoints\":25,\"playerName\":\"Bruno\",\"campaignId\":$CAMP,\"manaPoints\":40,\"magicSchool\":\"Evocation\"}"
M=$(last_id)
request 201 "create Rogue" POST /characters "{\"type\":\"ROGUE\",\"name\":\"Shade\",\"level\":4,\"hitPoints\":30,\"playerName\":\"Carla\",\"campaignId\":$CAMP,\"stealthPoints\":6}"
R=$(last_id)
request 400 "reject level 0" POST /characters "{\"type\":\"ROGUE\",\"name\":\"Bad\",\"level\":0,\"hitPoints\":1,\"playerName\":\"X\",\"campaignId\":$CAMP,\"stealthPoints\":1}"
request 400 "reject unknown character type" POST /characters "{\"type\":\"BARD\",\"name\":\"Bad\",\"level\":1,\"hitPoints\":1,\"playerName\":\"X\",\"campaignId\":$CAMP}"
request 400 "reject missing mage school" POST /characters "{\"type\":\"MAGE\",\"name\":\"Bad\",\"level\":1,\"hitPoints\":1,\"playerName\":\"X\",\"campaignId\":$CAMP,\"manaPoints\":5}"
request 400 "reject missing campaign" POST /characters '{"type":"ROGUE","name":"Bad","level":1,"hitPoints":1,"playerName":"X","campaignId":999999,"stealthPoints":1}'
request 200 "list characters" GET /characters
request 200 "list characters of campaign" GET "/campaigns/$CAMP/characters"
request 200 "update Warrior" PUT "/characters/$W" "{\"type\":\"WARRIOR\",\"name\":\"Thorin\",\"level\":3,\"hitPoints\":45,\"playerName\":\"Ana\",\"campaignId\":$CAMP,\"strength\":10,\"equippedWeapon\":\"Battle Axe\"}"
request 200 "Warrior damage" GET "/characters/$W/damage"
body_contains "Warrior damage = 10*2 + 3*3 + 5" '"damage":34'
request 200 "Mage damage" GET "/characters/$M/damage"
body_contains "Mage damage = 5*4 + 40/2" '"damage":40'
request 200 "Rogue damage" GET "/characters/$R/damage"
body_contains "Rogue damage = 4*3 + 6*3" '"damage":30'

echo "== Items and inventory (N..N characters <-> items)"
request 201 "create item 1" POST /items '{"name":"Healing Potion","type":"POTION","rarity":"COMMON","goldValue":50}'
I1=$(last_id)
request 201 "create item 2" POST /items '{"name":"Flaming Sword","type":"WEAPON","rarity":"RARE","goldValue":900}'
I2=$(last_id)
request 400 "reject negative gold value" POST /items '{"name":"Bad","type":"WEAPON","rarity":"RARE","goldValue":-1}'
request 201 "add item to inventory" POST "/characters/$W/inventory" "{\"itemId\":$I1,\"quantity\":2,\"equipped\":false}"
request 201 "add second item to inventory" POST "/characters/$W/inventory" "{\"itemId\":$I2}"
request 409 "reject duplicate inventory entry" POST "/characters/$W/inventory" "{\"itemId\":$I1,\"quantity\":1}"
request 400 "reject unknown item" POST "/characters/$W/inventory" '{"itemId":999999,"quantity":1}'
request 400 "reject zero quantity" PUT "/characters/$W/inventory/$I1" '{"quantity":0}'
request 200 "update inventory entry" PUT "/characters/$W/inventory/$I1" '{"quantity":5,"equipped":true}'
request 200 "list inventory" GET "/characters/$W/inventory"
body_contains "inventory shows the new quantity" '"quantity":5'
request 409 "cannot delete an item that is in an inventory" DELETE "/items/$I1"
request 204 "remove inventory entry" DELETE "/characters/$W/inventory/$I1"
request 204 "delete item that is no longer used" DELETE "/items/$I1"

echo "== Participation (N..N characters <-> sessions)"
request 201 "Warrior joins session 1" POST "/sessions/$S1/participations" "{\"characterId\":$W,\"xpEarned\":100,\"attended\":true}"
request 201 "Mage joins session 1" POST "/sessions/$S1/participations" "{\"characterId\":$M,\"xpEarned\":150}"
request 201 "Mage joins session 2" POST "/sessions/$S2/participations" "{\"characterId\":$M,\"xpEarned\":50}"
request 409 "reject duplicate participation" POST "/sessions/$S1/participations" "{\"characterId\":$W,\"xpEarned\":10}"
request 400 "reject participation without characterId" POST "/sessions/$S1/participations" '{"xpEarned":10}'
request 201 "create character in another campaign" POST /characters "{\"type\":\"ROGUE\",\"name\":\"Stranger\",\"level\":1,\"hitPoints\":10,\"playerName\":\"Dani\",\"campaignId\":$CAMP2,\"stealthPoints\":2}"
STRANGER=$(last_id)
request 400 "character cannot play a session of another campaign" POST "/sessions/$S1/participations" "{\"characterId\":$STRANGER,\"xpEarned\":10}"
request 200 "update participation" PUT "/sessions/$S1/participations/$W" '{"xpEarned":120,"attended":true}'
request 409 "character with participations cannot change campaign" PUT "/characters/$W" "{\"type\":\"WARRIOR\",\"name\":\"Thorin\",\"level\":3,\"hitPoints\":45,\"playerName\":\"Ana\",\"campaignId\":$CAMP2,\"strength\":10,\"equippedWeapon\":\"Battle Axe\"}"
request 409 "session with participations cannot change campaign" PUT "/sessions/$S1" "{\"campaignId\":$CAMP2,\"number\":1,\"date\":\"2025-03-08\",\"durationMinutes\":180}"
request 200 "character without participations can change campaign" PUT "/characters/$STRANGER" "{\"type\":\"ROGUE\",\"name\":\"Stranger\",\"level\":1,\"hitPoints\":10,\"playerName\":\"Dani\",\"campaignId\":$CAMP,\"stealthPoints\":2}"
request 200 "move it back" PUT "/characters/$STRANGER" "{\"type\":\"ROGUE\",\"name\":\"Stranger\",\"level\":1,\"hitPoints\":10,\"playerName\":\"Dani\",\"campaignId\":$CAMP2,\"stealthPoints\":2}"
request 200 "list participations of a session" GET "/sessions/$S1/participations"
request 200 "list participations of a character" GET "/characters/$M/participations"
request 404 "participation that does not exist" DELETE "/sessions/$S2/participations/$W"

echo "== Reports"
request 200 "campaign leaderboard" GET "/campaigns/$CAMP/leaderboard"
body_contains "Mage leads with 200 XP" '"totalXp":200'
request 200 "campaign summary" GET "/campaigns/$CAMP/summary"
body_contains "summary counts 2 sessions" '"sessionCount":2'
body_contains "summary sums play time" '"totalPlayMinutes":330'
request 404 "summary of a missing campaign" GET /campaigns/999999/summary

echo "== Routing errors"
request 404 "unknown route" GET /does-not-exist
request 405 "method not allowed" PATCH /campaigns
request 400 "empty body" POST /items
request 400 "null body" POST /items 'null'

echo "== Delete rules (RESTRICT and CASCADE)"
request 409 "cannot delete a game master that has campaigns" DELETE "/game-masters/$GM"
request 204 "remove participation" DELETE "/sessions/$S1/participations/$W"
request 204 "delete campaign (cascades to sessions and characters)" DELETE "/campaigns/$CAMP"
request 404 "characters were deleted with the campaign" GET "/characters/$W"
request 404 "sessions were deleted with the campaign" GET "/sessions/$S1"
request 204 "delete second campaign" DELETE "/campaigns/$CAMP2"
request 204 "delete item 2" DELETE "/items/$I2"
request 204 "delete game master (no campaigns left)" DELETE "/game-masters/$GM"

echo
echo "Result: $PASS passed, $FAIL failed"
[ "$FAIL" -eq 0 ]
