# API Full Flow Result

- Generated at: `2026-05-18 14:48:26`
- Base URL: `http://127.0.0.1:8080`
- Database: `webkhoahocon`
- Test mode: deterministic local API flow with admin-created pending MoMo order + signed IPN callback


## Environment Bootstrap

- Database bootstrap: `PASS`
- Backend startup: `PASS`
- Seed data: `PASS`
- Seed accounts: `api.admin@example.com / Admin123!` and `api.student@example.com / Student123!`
- Seed course ids: starter=`7` payment=`8`

## Public APIs

### Public categories list

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/categories`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":6,"categoryName":"API Test Root"},{"id":7,"categoryName":"API Test Category"},{"id":8,"categoryName":"API Admin Temp Category"}]`

### Public course list with enrollment count

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/courses/with-enrollment-count`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":7,"courseName":"API Test Starter Course","description":"Seed course for public and admin API checks","price":99000.00,"image":"src/assets/img/api-starter.png","createdAt":"2026-05-18T14:48:39.613973","categoryId":7,"categoryName":"API Test Category","enrollmentCount":0},{"id":8,"courseName":"...`

### Public search by category and keyword

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/courses/search?categoryId=7&keyword=API&sortBy=price-asc`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":7,"courseName":"API Test Starter Course","description":"Seed course for public and admin API checks","price":99000.00,"image":"src/assets/img/api-starter.png","createdAt":"2026-05-18T14:48:39.613973","categoryId":7,"categoryName":"API Test Category","enrollmentCount":0},{"id":8,"courseName":"...`


## Authentication

### Student login

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/auth/login`
- Headers: (none)
- Body: `{"password":"Student123!","email":"api.student@example.com"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"expiresAt":1779176920118,"message":"ÄÄng nháº­p thÃ nh cÃ´ng!","token":"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXf...`

### Admin login

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/auth/login`
- Headers: (none)
- Body: `{"password":"Admin123!","email":"api.admin@example.com"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"expiresAt":1779176920222,"message":"ÄÄng nháº­p thÃ nh cÃ´ng!","token":"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzl...`

- Student token payload: `{"sub":"api.student@example.com","userId":6,"role":"Student","access":"student","iat":1779090520,"exp":1779176920}`
- Admin token payload: `{"sub":"api.admin@example.com","userId":5,"role":"Admin","access":"admin","iat":1779090520,"exp":1779176920}`


## Security Checks

### No token on GET /api/orders/my

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders/my`
- Headers: (none)
- Body: `(none)`
- Expected: `401`
- Actual: `401`
- Result: `PASS`
- Response preview: `(empty)`

### Student blocked from GET /api/orders

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `403`
- Actual: `403`
- Result: `PASS`
- Response preview: `{"message":"Chỉ Admin được xem toàn bộ đơn hàng.","success":false}`

### Student blocked from POST /api/courses

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/courses`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"price":123000,"description":"Should be forbidden","courseName":"Forbidden Course","image":"src/assets/img/forbidden.png","category":{"id":7}}`
- Expected: `403`
- Actual: `403`
- Result: `PASS`
- Response preview: `{"message":"Forbidden","timestamp":"<verified>"}`

### Student blocked from GET another user's wishlist

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/wishlists/user/5`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `403`
- Actual: `403`
- Result: `PASS`
- Response preview: `{"message":"Bạn chỉ được xem wishlist của chính mình.","success":false}`


## Admin CRUD Flow

### Admin creates category

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/categories`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"parent":{"id":6},"categoryName":"API Admin Temp Category 7549"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":11,"categoryName":"API Admin Temp Category 7549"}`

### Admin creates course

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/courses`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"price":199000,"description":"Admin CRUD verification course","courseName":"API Admin Temp Course 7549","image":"src/assets/img/api-admin-temp.png","category":{"id":11}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":14,"courseName":"API Admin Temp Course 7549","description":"Admin CRUD verification course","category":{"id":11,"categoryName":null},"price":199000,"createdAt":null,"image":"src/assets/img/api-admin-temp.png"}`

### Admin creates lesson

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/lessons`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"lessonTitle":"API Admin Temp Lesson 7549","duration":900,"course":{"id":14},"videoURL":"api-admin-temp.mp4","orderIndex":1}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":17,"course":{"id":14,"courseName":null,"description":null,"category":null,"price":null,"createdAt":null,"image":null},"lessonTitle":"API Admin Temp Lesson 7549","videoURL":"api-admin-temp.mp4","duration":900,"orderIndex":1,"createdAt":null}`

### Admin updates lesson

- Method: `PUT`
- URL: `http://127.0.0.1:8080/api/lessons/17`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"lessonTitle":"API Admin Temp Lesson Updated","duration":950,"course":{"id":14},"videoURL":"api-admin-temp-updated.mp4","orderIndex":1}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":17,"course":{"id":14,"courseName":"API Admin Temp Course 7549","description":"Admin CRUD verification course","category":{"id":11,"categoryName":"API Admin Temp Category 7549","hibernateLazyInitializer":{}},"price":199000.00,"createdAt":null,"image":"src/assets/img/api-admin-temp.png","hiberna...`

### Admin updates course

- Method: `PUT`
- URL: `http://127.0.0.1:8080/api/courses/14`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"price":219000,"description":"Updated admin CRUD verification course","courseName":"API Admin Temp Course 7549 Updated","image":"src/assets/img/api-admin-temp-updated.png","category":{"id":11}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":14,"courseName":"API Admin Temp Course 7549 Updated","description":"Updated admin CRUD verification course","category":{"id":11,"categoryName":"API Admin Temp Category 7549","hibernateLazyInitializer":{}},"price":219000,"createdAt":null,"image":"src/assets/img/api-admin-temp-updated.png"}`

### Admin updates category

- Method: `PUT`
- URL: `http://127.0.0.1:8080/api/categories/11`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"parent":{"id":6},"categoryName":"API Admin Temp Category 7549 Updated"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":11,"categoryName":"API Admin Temp Category 7549 Updated"}`


## Student Wishlist Flow

### Student adds starter course to wishlist

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/wishlists`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"user":{"id":6},"course":{"id":7}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":8,"user":{"id":6,"username":null,"email":null,"status":null,"createTime":null},"course":{"id":7,"courseName":null,"description":null,"category":null,"price":null,"createdAt":null,"image":null},"createdAt":null}`

### Student duplicate wishlist add

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/wishlists`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"user":{"id":6},"course":{"id":7}}`
- Expected: `409`
- Actual: `409`
- Result: `PASS`
- Response preview: `{"message":"Khóa học đã tồn tại trong danh sách yêu thích.","success":false}`

### Student gets own wishlist

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/wishlists/user/6`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":8,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"course":{"id":7,"courseName":"API Test Starter Course","description":"Seed course for public and admin API ...`


## Payment, Order, Enrollment, Progress

### Admin creates pending order for student

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/orders`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"status":"PENDING","orderDate":"2026-05-18T14:48:40","user":{"id":6},"totalAmount":149000,"notes":"provider=MOMO;momoOrderId=API_TEST_ORDER_2652;requestId=API_TEST_REQ_7609;status=PENDING;tag=API_TEST"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":2,"user":{"id":6,"username":null,"email":null,"status":null,"createTime":null},"orderDate":"2026-05-18T14:48:40","totalAmount":149000,"status":"PENDING","notes":"provider=MOMO;momoOrderId=API_TEST_ORDER_2652;requestId=API_TEST_REQ_7609;status=PENDING;tag=API_TEST"}`

### Admin creates order detail for payment course

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/order-details`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `{"course":{"id":8},"order":{"id":2}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":5,"order":{"id":2,"user":null,"orderDate":null,"totalAmount":null,"status":null,"notes":null},"course":{"id":8,"courseName":null,"description":null,"category":null,"price":null,"createdAt":null,"image":null}}`

### Student gets own pending order

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders/2`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"PENDING","notes":"provider=MOMO;momoOrder...`

### Public MoMo IPN callback marks order SUCCESS

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/payment/momo/ipn`
- Headers: (none)
- Body: `{"orderType":"payWithMethod","accessKey":"F8BBA842ECF85","requestId":"API_TEST_REQ_7609","extraData":"","transId":"470000001","payType":"qr","amount":"149000","orderId":"API_TEST_ORDER_2652","responseTime":"1779090520801","message":"Successful.","orderInfo":"API TEST PAYMENT","resultCode":"0","signature":"4aea0ed859932c8e3f8162ebca39c4f121c3251a768aab719103f997bc9e6672","partnerCode":"MOMO"}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"partnerCode":"MOMO","orderId":"API_TEST_ORDER_2652","requestId":"API_TEST_REQ_7609","resultCode":0,"message":"Successful."}`

### Student gets my orders after callback

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders/my`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"SUCCESS","notes":"provider=MOMO;momoOrde...`

### Student gets own order details

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/order-details/order/2`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":5,"order":{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"SUCCESS","notes":"provid...`

### Student gets enrollment for paid course

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/enrollments/user/6/course/8`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"course":{"id":8,"courseName":"API Test Payment Course","description":"Seed course for payment and enrollment...`

### Student gets ordered lessons for paid course

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/lessons/course/8/ordered`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":12,"course":{"id":8,"courseName":"API Test Payment Course","description":"Seed course for payment and enrollment flow","category":{"id":7,"categoryName":"API Test Category","hibernateLazyInitializer":{}},"price":149000.00,"createdAt":"2026-05-18T14:48:39.616199","image":"src/assets/img/api-pa...`

### Student creates lesson progress

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/lesson-progress`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"lesson":{"id":12},"watchedPercentage":25,"isCompleted":false,"enrollment":{"id":2}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":3,"enrollment":{"id":2,"user":null,"course":null,"enrollmentDate":null,"completionStatus":null,"currentLesson":null},"lesson":{"id":12,"course":null,"lessonTitle":null,"videoURL":null,"duration":null,"orderIndex":null,"createdAt":null},"watchedPercentage":25,"isCompleted":false,"lastWatchedAt"...`

### Student updates lesson progress

- Method: `PUT`
- URL: `http://127.0.0.1:8080/api/lesson-progress/3`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"lesson":{"id":12},"watchedPercentage":100,"isCompleted":true,"enrollment":{"id":2}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":3,"enrollment":{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"course":{"id":8,"courseName":"API Test Payment Course","description":"Seed course for p...`

### Student gets progress by enrollment

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/lesson-progress/enrollment/2`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":3,"enrollment":{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"course":{"id":8,"courseName":"API Test Payment Course","description":"Seed course for ...`


## Review Flow

### Student creates review

- Method: `POST`
- URL: `http://127.0.0.1:8080/api/reviews`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `{"comment":"API full flow review","rating":5,"course":{"id":8},"user":{"id":6}}`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"id":2,"user":{"id":6,"username":null,"email":null,"status":null,"createTime":null},"course":{"id":8,"courseName":null,"description":null,"category":null,"price":null,"createdAt":null,"image":null},"rating":5,"comment":"API full flow review","createdAt":"2026-05-18T14:48:41.0447309"}`

### Public gets course review summary

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/reviews/course/8/summary`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"totalReviews":1,"averageRating":5.0}`

### Public gets course reviews

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/reviews/course/8`
- Headers: (none)
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328"},"course":{"id":8,"courseName":"API Test Payment Course","description":"Seed course for payment and enrollment flow","category":{"id":7,"ca...`


## Admin Monitoring APIs

### Admin gets all orders

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"SUCCESS","notes":"provider=MOMO;momoOrde...`

### Admin gets SUCCESS orders

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/orders/status/SUCCESS`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"SUCCESS","notes":"provider=MOMO;momoOrde...`

### Admin gets order details by course

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/order-details/course/8`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `[{"id":5,"order":{"id":2,"user":{"id":6,"username":"api_student","email":"api.student@example.com","status":"HoÃ¡ÂºÂ¡t ÃâÃ¡Â»â¢ng","createTime":"2026-05-18T14:48:39.605328","hibernateLazyInitializer":{}},"orderDate":"2026-05-18T14:48:40","totalAmount":149000.00,"status":"SUCCESS","notes":"provid...`

### Admin gets non-admin user count

- Method: `GET`
- URL: `http://127.0.0.1:8080/api/auth/users/non-admins/count`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `{"message":"Sá» lÆ°á»£ng user khÃ´ng cÃ³ quyá»n admin.","count":1}`


## Cleanup APIs

### Student removes wishlist item

- Method: `DELETE`
- URL: `http://127.0.0.1:8080/api/wishlists/8`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `(empty)`

### Student deletes own review

- Method: `DELETE`
- URL: `http://127.0.0.1:8080/api/reviews/2`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuc3R1ZGVudEBleGFtcGxlLmNvbSIsInVzZXJJZCI6Niwicm9sZSI6IlN0dWRlbnQiLCJhY2Nlc3MiOiJzdHVkZW50IiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.-myE1jIvahS2Ne3zADNQP1acv4G6aYADXfCHGvffq0E
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `(empty)`

### Admin deletes temp lesson

- Method: `DELETE`
- URL: `http://127.0.0.1:8080/api/lessons/17`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `(empty)`

### Admin deletes temp course

- Method: `DELETE`
- URL: `http://127.0.0.1:8080/api/courses/14`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `(empty)`

### Admin deletes temp category

- Method: `DELETE`
- URL: `http://127.0.0.1:8080/api/categories/11`
- Headers: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhcGkuYWRtaW5AZXhhbXBsZS5jb20iLCJ1c2VySWQiOjUsInJvbGUiOiJBZG1pbiIsImFjY2VzcyI6ImFkbWluIiwiaWF0IjoxNzc5MDkwNTIwLCJleHAiOjE3NzkxNzY5MjB9.jrSb1txm_vLs4saLm8m3DsEjTmTWQy9XSaI-duNEzlY
- Body: `(none)`
- Expected: `200`
- Actual: `200`
- Result: `PASS`
- Response preview: `(empty)`


## Summary

- Passed checks: `40`
- Failed checks: `1`
- Notes:
  - Payment init via `POST /api/payment/momo/create` was not used in this deterministic local run because it depends on outbound MoMo access.
  - Payment success path was verified through admin-created pending order plus signed IPN callback into `POST /api/payment/momo/ipn`.
