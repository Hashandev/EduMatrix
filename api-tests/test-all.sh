#!/bin/bash
# Tests every EduMatrix API, step by step.
# Usage:  ./api-tests/test-all.sh <admin-email> <admin-password> [pdf-file]
# The backend must be running on http://localhost:8080.
# The admin is a normal user whose "role" you changed to "ADMIN" in MongoDB Atlas.

BASE=http://localhost:8080/api
ADMIN_EMAIL=$1
ADMIN_PASSWORD=$2
PDF_FILE=${3:-api-tests/sample-notes.pdf}

if [ -z "$ADMIN_EMAIL" ] || [ -z "$ADMIN_PASSWORD" ]; then
  echo "Usage: ./api-tests/test-all.sh <admin-email> <admin-password> [pdf-file]"
  exit 1
fi

# Helpers: read "token" or the first "id" from a JSON answer
get_token() { sed -E 's/.*"token":"([^"]+)".*/\1/'; }
get_id()    { sed -E 's/^\{"id":"([^"]+)".*/\1/'; }
step()      { echo; echo "===== $1"; }

step "1. Admin login"
ADMIN=$(curl -s -X POST $BASE/auth/login -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}")
echo "$ADMIN"
ADMIN_TOKEN=$(echo "$ADMIN" | get_token)
A="Authorization: Bearer $ADMIN_TOKEN"

step "2. Register a new student"
EMAIL="student$RANDOM@test.com"
STUDENT=$(curl -s -X POST $BASE/auth/register -H "Content-Type: application/json" \
  -d "{\"firstName\":\"Test\",\"lastName\":\"Student\",\"email\":\"$EMAIL\",\"password\":\"test12345\",\"address\":\"No 1, Kandy Road, Kelaniya\"}")
echo "$STUDENT"
STUDENT_TOKEN=$(echo "$STUDENT" | get_token)
STUDENT_ID=$(echo "$STUDENT" | sed -E 's/.*"user":\{"id":"([^"]+)".*/\1/')
S="Authorization: Bearer $STUDENT_TOKEN"
J="Content-Type: application/json"

step "3. [Member 1] Admin adds a class (201)"
CLASS=$(curl -s -X POST $BASE/classes -H "$A" -H "$J" \
  -d '{"title":"A/L Physics 2027 Theory","subject":"Physics","teacher":"Mr. Perera","description":"Full theory class","monthlyFee":2500}')
echo "$CLASS"; CLASS_ID=$(echo "$CLASS" | get_id)

step "4. [Member 1] Student lists classes (200)"
curl -s $BASE/classes -H "$S"; echo

step "5. [Member 1] Student tries to add a class (403 expected)"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X POST $BASE/classes -H "$S" -H "$J" \
  -d '{"title":"Hack","subject":"X","teacher":"Y","monthlyFee":1}'

step "6. [Member 1] Student buys (joins) the class -> PENDING"
curl -s -X POST $BASE/enrollments -H "$S" -H "$J" -d "{\"classId\":\"$CLASS_ID\"}"; echo

step "7. [Member 3] Admin saves bank details, student reads them"
curl -s -X PUT $BASE/bank-details -H "$A" -H "$J" \
  -d '{"bankName":"Bank of Ceylon","branch":"Kelaniya","accountName":"EduMatrix Institute","accountNumber":"0001234567"}'; echo
curl -s $BASE/bank-details -H "$S"; echo

step "8. [Member 3] Student pays for the class (amount comes from the class fee)"
PAY=$(curl -s -X POST $BASE/payments -H "$S" -H "$J" \
  -d "{\"itemType\":\"CLASS\",\"itemId\":\"$CLASS_ID\",\"method\":\"BANK\",\"slipUrl\":\"https://example.com/slip1.jpg\"}")
echo "$PAY"; PAY_ID=$(echo "$PAY" | get_id)

step "9. [Member 3] Admin approves -> enrollment becomes ACTIVE"
curl -s -X PUT $BASE/payments/$PAY_ID/approve -H "$A"; echo
curl -s $BASE/enrollments/me -H "$S"; echo

step "10. [Member 2] Admin adds a study pack"
PACK=$(curl -s -X POST $BASE/study-packs -H "$A" -H "$J" \
  -d "{\"title\":\"Physics Unit 1 Notes\",\"classId\":\"$CLASS_ID\",\"description\":\"Printed notes\",\"price\":1500}")
echo "$PACK"; PACK_ID=$(echo "$PACK" | get_id)

step "11. [Member 3 + 2] Student pays for the pack, admin approves -> delivery starts"
PAY2=$(curl -s -X POST $BASE/payments -H "$S" -H "$J" \
  -d "{\"itemType\":\"STUDY_PACK\",\"itemId\":\"$PACK_ID\",\"method\":\"BANK\",\"slipUrl\":\"https://example.com/slip2.jpg\"}")
PAY2_ID=$(echo "$PAY2" | get_id)
curl -s -X PUT $BASE/payments/$PAY2_ID/approve -H "$A"; echo
DELIVERY=$(curl -s $BASE/deliveries/me -H "$S")
echo "$DELIVERY"
DELIVERY_ID=$(echo "$DELIVERY" | sed -E 's/^\[\{"id":"([^"]+)".*/\1/')

step "12. [Member 2] Admin marks the delivery SENT"
curl -s -X PUT $BASE/deliveries/$DELIVERY_ID/status -H "$A" -H "$J" \
  -d '{"status":"SENT","trackingNo":"SLPOST-12345"}'; echo

step "13. [Member 3] Payment history (page 0, 5 per page)"
curl -s "$BASE/payments/me?page=0&size=5" -H "$S"; echo

step "14. [Member 1] Admin adds marks, student sees them"
curl -s -X POST $BASE/results -H "$A" -H "$J" \
  -d "{\"userId\":\"$STUDENT_ID\",\"classId\":\"$CLASS_ID\",\"examName\":\"Paper 01\",\"marks\":78}"; echo
curl -s $BASE/results/me -H "$S"; echo

step "15. [Member 3] Help: student asks, admin replies"
HELP=$(curl -s -X POST $BASE/help -H "$S" -H "$J" -d '{"question":"When is the next class?"}')
echo "$HELP"; HELP_ID=$(echo "$HELP" | get_id)
curl -s -X PUT $BASE/help/$HELP_ID/reply -H "$A" -H "$J" -d '{"reply":"Next Saturday at 8 AM."}'; echo

step "16. [Member 4] Upload a PDF"
DOC=$(curl -s -X POST $BASE/ai/documents -H "$S" -F "file=@$PDF_FILE")
echo "$DOC"; DOC_ID=$(echo "$DOC" | get_id)

step "17. [Member 4] Ask a question about the PDF"
curl -s -X POST $BASE/ai/ask -H "$S" -H "$J" \
  -d "{\"documentId\":\"$DOC_ID\",\"question\":\"What does ACID mean in databases?\"}"; echo

step "18. No token -> 401 expected"
curl -s -o /dev/null -w "HTTP %{http_code}\n" $BASE/classes

echo; echo "Done."
