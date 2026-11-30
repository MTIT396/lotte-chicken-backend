# Swagger / OpenAPI

Swagger mô tả toàn bộ 77 thao tác API hiện có, chia 17 nhóm chức năng. Tài liệu sinh trực tiếp từ controller và DTO; có schema request/response, enum, ràng buộc validation, tham số lọc/phân trang và mô tả tiếng Việt.

## Mở tài liệu

Chạy backend bằng cấu hình database hiện tại:

```powershell
mvn spring-boot:run
```

Trên host/port backend đang chạy, mở:

- `/swagger-ui.html`: giao diện Swagger UI (chuyển tới `/swagger-ui/index.html`).
- `/v3/api-docs`: đặc tả OpenAPI JSON, có thể import vào Postman.
- `/v3/api-docs.yaml`: đặc tả YAML.

Ví dụ nếu backend chạy cổng 8080: `http://localhost:8080/swagger-ui.html`.
Các đường dẫn tài liệu không yêu cầu JWT. Các API nghiệp vụ vẫn giữ nguyên yêu cầu xác thực/phân quyền hiện tại.

## Thử API với JWT

1. Mở nhóm **01. Xác thực**, chọn `POST /api/v1/auth/sign-in` rồi **Try it out**.
2. Nhập email và password của tài khoản thực, bấm **Execute**.
3. Sao chép `data.access_token` trong response.
4. Bấm **Authorize**, dán token nguyên bản, không thêm tiền tố `Bearer`, rồi xác nhận.
5. Chọn API cần thử, nhập ID/query/body và bấm **Execute**. Swagger tự thêm header Authorization.

Refresh dùng cookie HttpOnly `refresh_token` được server thiết lập khi đăng nhập. Swagger bật gửi cookie cùng origin; không nhập cookie vào query/body. Cookie hiện tại có Secure nên cần HTTPS để thử đầy đủ luồng cookie trên trình duyệt. Logout và reset-password vẫn theo yêu cầu JWT của SecurityConfig hiện tại; không thay đổi cơ chế auth trong lần bổ sung tài liệu này.

## Quy ước

- Các API có tiền tố `/api/v1`.
- Request/response schema hiển thị đúng JSON property, gồm `access_token`, `error_message` và trường phân trang snake_case.
- Mặc định `page` hiện khác nhau theo controller: một số bắt đầu 1, số khác bắt đầu 0. Xem mặc định và mô tả ngay tại endpoint; `data.current_page` của response luôn bắt đầu 0. Không thay đổi hành vi API chỉ để đồng nhất tài liệu.
- Body ví dụ do Swagger sinh từ schema; thay ID bằng dữ liệu thực trước khi thực thi. POST/PUT/PATCH/DELETE thực thi thao tác thật trên database backend đang kết nối.
- POS/Order/Kitchen có mô tả permission và các điều kiện chuyển trạng thái. Tài liệu chi tiết nghiệp vụ: `POS_ORDER_API.md`.
- Khi thêm endpoint mới, khai báo `@Operation`, nhóm `@Tag` và success response cụ thể; dùng schema envelope trong `ApiSchemas` nếu controller trả `ResponseApi<?>`.

## Kiểm thử

Integration test dùng database PostgreSQL test riêng, bật bằng `POS_TEST_DB_URL`, `POS_TEST_DB_USER`, `POS_TEST_DB_PASSWORD` như bộ POS hiện có:

```powershell
mvn '-Daether.syncContext.named.factory=noop' '-DforkCount=0' '-Dtest=OpenApiIntegrationTest,OrderApiIntegrationTest,OrderProcessorTest,ServiceLayerBoundaryTest' test
```

Test đối chiếu mọi mapping của controller với OpenAPI, kiểm tra success schema, JWT security scheme, truy cập public của Swagger/UI assets/JSON/YAML và đảm bảo API nghiệp vụ vẫn từ chối request không có JWT. Đặc tả kiểm thử được ghi ở `target/openapi.json`, thống kê ở `target/openapi-coverage.txt`.
