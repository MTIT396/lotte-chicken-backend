# Menu Management API

## Cấu trúc

Module tuân theo luồng hiện tại:

`controller/process/menu → service/menu → service/provider/internal/menu` (đọc)
hoặc `service/processor/internal/menu` (ghi) `→ repository/menu`.

Request/response, DTO, mapper và entity nằm trong package `menu` tại từng tầng.
Dùng `ResponseApi`, `PageableObject`, `Pagination`, exception handler và xác thực
Bearer JWT hiện có. Chưa thêm cơ chế phân quyền riêng cho menu.

## Database

- V11: `menu_categories`, `menu_items`, `store_menu_items`, foreign key, index,
  unique mã món không phân biệt hoa thường, unique (store, món), giá không âm.
- V12: `units`, `ingredients`, `recipes`, `recipe_items` theo schema công thức.
  Định lượng phải > 0, version > 0, khoảng hiệu lực hợp lệ.

Không sửa các migration V1–V10. Flyway tự chạy migration khi khởi động.
Entity menu có audit riêng gồm created_at và updated_at, không thêm deleted_at
vào schema được cung cấp. Danh mục được vô hiệu hóa qua status.

## Endpoint

Tất cả endpoint có tiền tố `/api/v1` và yêu cầu `Authorization: Bearer <token>`.

| Method | Endpoint | Chức năng |
| --- | --- | --- |
| POST | /menu-categories | Tạo danh mục ACTIVE |
| GET | /menu-categories | Danh sách phân trang |
| GET | /menu-categories/{id} | Chi tiết |
| PUT | /menu-categories/{id} | Cập nhật name, description |
| DELETE | /menu-categories/{id} | Đổi status thành INACTIVE |
| POST | /menu-items | Tạo món ACTIVE |
| GET | /menu-items | Danh sách phân trang |
| GET | /menu-items/{id} | Chi tiết |
| PUT | /menu-items/{id} | Cập nhật thông tin |
| PATCH | /menu-items/{id}/status | Đổi ACTIVE / INACTIVE |
| GET | /menu-items/{id}/recipe | Công thức ACTIVE đang có hiệu lực |
| GET | /stores/{storeId}/menu | Danh sách món đã cấu hình tại chi nhánh |
| PUT | /stores/{storeId}/menu/{menuItemId} | Tạo/cập nhật giá và trạng thái bán |
| GET | /stores/{storeId}/menu/available | Các món thực sự đang bán |

Danh sách danh mục/món hỗ trợ `page` (từ 0), `size` (1–100, mặc định 10),
`keyword`, `status`. Món có thêm `categoryId`. Keyword tìm theo tên danh mục,
hoặc mã/tên món, không phân biệt hoa thường. Thứ tự id giảm dần.
Response phân trang nằm trong data.content, data.current_page, data.total_page,
data.total_elements.

Store menu trả mảng, sắp xếp categoryId rồi menuItemId. Các món chưa có
cấu hình giá tại chi nhánh không xuất hiện. `?available=true` tương đương
`/available`; `?available=false` trả các cấu hình hiện không thể bán.
Không truyền available trả tất cả cấu hình, kể cả món/danh mục/chi nhánh INACTIVE.

## Request mẫu

~~~http
POST /api/v1/menu-categories
Content-Type: application/json

{"name":"Gà rán","description":"Các món gà"}

POST /api/v1/menu-items
Content-Type: application/json

{"categoryId":1,"itemCode":"CHICKEN_01","name":"Gà rán giòn","description":"Một miếng","imageUrl":"https://example.com/chicken.jpg"}

PUT /api/v1/menu-items/1
Content-Type: application/json

{"name":"Gà rán giòn cay"}

PATCH /api/v1/menu-items/1/status
Content-Type: application/json

{"status":"INACTIVE"}

PUT /api/v1/stores/1/menu/1
Content-Type: application/json

{"sellingPrice":35000.00,"isAvailable":true}

GET /api/v1/stores/1/menu?available=true
GET /api/v1/menu-items?categoryId=1&keyword=chicken&status=ACTIVE&page=0&size=10
GET /api/v1/menu-items/1/recipe
~~~

Tạo danh mục cần name (tối đa 100 ký tự).
Tạo món cần categoryId, itemCode (tối đa 30, chữ ASCII/số/gạch dưới/gạch ngang),
name (tối đa 150); imageUrl tối đa 500.
Mã món chuẩn hóa uppercase và unique không phân biệt hoa thường.
PUT thông tin giữ nguyên trường null/không gửi; payload không có trường cập nhật
bị từ chối. Dùng chuỗi rỗng để xóa description/imageUrl.
Không gán hoặc tạo món vào danh mục INACTIVE, không kích hoạt món thuộc danh mục INACTIVE.

PUT menu chi nhánh là upsert theo cặp (storeId, menuItemId); luôn trả 200.
Cả sellingPrice và isAvailable đều bắt buộc.
Giá dùng BigDecimal DECIMAL(12,2), từ 0 đến 9999999999.99, tối đa 2 số thập phân.
Có thể tắt bán cấu hình kể cả khi chi nhánh/món/danh mục INACTIVE.
Chỉ cho phép bật bán khi cả ba đều ACTIVE.

Response store menu chứa `isAvailable` là cờ cấu hình của chi nhánh,
và `available` là kết quả thực tế:
`isAvailable && storeStatus == ACTIVE && status == ACTIVE && categoryStatus == ACTIVE`.
Khi vô hiệu hóa danh mục hoặc món, cấu hình và giá chi nhánh được giữ lại,
nhưng món bị loại khỏi danh sách POS đang bán.

## Công thức

Chọn recipe thỏa:
- status = ACTIVE;
- effectiveFrom null hoặc <= thời điểm hiện tại của server;
- effectiveTo null hoặc > thời điểm hiện tại của server.

Nếu có nhiều phiên bản phù hợp, chọn version cao nhất.
Trả 404 khi món không tồn tại hoặc chưa có công thức đang hiệu lực.
Response gồm id, menuItemId, version, status, effectiveFrom, effectiveTo,
createdAt và items. Mỗi item gồm ingredientId, ingredientCode, ingredientName,
ingredientStatus, baseUnitId, unitCode, unitName, unitType, quantityRequired,
note. quantityRequired tính theo đơn vị cơ sở của nguyên liệu; không chuyển đổi
đơn vị, không loại nguyên liệu INACTIVE khỏi công thức để bảo toàn thông tin.

Chỉ triển khai đọc công thức trong module menu; chưa thêm CRUD nguyên liệu,
đơn vị hoặc công thức.

## HTTP và lỗi

201 khi POST thành công; 200 khi đọc/cập nhật/vô hiệu hóa; 400 khi payload,
phân trang hoặc trạng thái tham chiếu không hợp lệ; 401 khi thiếu JWT; 404 khi
không tìm thấy; 409 khi mã món trùng hoặc vi phạm ràng buộc database.
Lỗi đi qua GlobalExceptionHandler và ResponseApi hiện có.

## Kiểm thử

`MenuApiIntegrationTest` chạy với PostgreSQL test riêng, tuyệt đối không dùng
database ứng dụng. Test chạy migration V1–V12 trên database trống, rollback dữ liệu
từng test và dùng JWT thực qua MockMvc. Không cần mở HTTP server.
Không đặt MENU_TEST_DB_URL thì suite menu được skip.

~~~powershell
$env:MENU_TEST_DB_URL = 'jdbc:postgresql://127.0.0.1:55439/menu_api_test'
$env:MENU_TEST_DB_USER = 'menu_test'
$env:MENU_TEST_DB_PASSWORD = 'your-test-password'
mvn '-Daether.syncContext.named.factory=noop' test
~~~

Test dùng ddl-auto=update như cấu hình ứng dụng hiện tại vì các entity cũ
có deleted_at mà migration cũ chưa tạo đầy đủ. V11/V12 tạo đầy đủ schema cho menu.
Suite cũ sử dụng LOTTE_TEST_DB_URL và HTTP Basic, độc lập với suite menu dùng JWT.

