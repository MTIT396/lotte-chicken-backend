# Authorization, Store & Employee API

Swagger UI và đặc tả toàn bộ API: [SWAGGER_API.md](SWAGGER_API.md). Mở /swagger-ui.html sau khi khởi động backend.

Tài liệu module menu mới: [Menu Management API](MENU_API.md).

Tài liệu Inventory, Supplier và Recipe: [INVENTORY_RECIPE_API.md](INVENTORY_RECIPE_API.md).

Tài liệu POS, Order và Kitchen: [POS_ORDER_API.md](POS_ORDER_API.md).

Tài liệu Payment và Refund: [PAYMENT_REFUND_API.md](PAYMENT_REFUND_API.md).

## Cấu trúc

Giữ luồng hiện tại: controller/process → service → service/provider/internal (đọc) hoặc service/processor/internal (ghi) → repository. Controller và service có DTO/MapStruct mapper riêng. Response dùng ResponseApi và PageableObject.

## Chạy ứng dụng

Cấu hình PostgreSQL qua DB_URL, DB_USERNAME, DB_PASSWORD (hoặc SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD), cùng LOTTE_PRIVATE_KEY và LOTTE_JWT_SECRET_KEY rồi chạy. Xem [hướng dẫn Docker và cấu hình secret](DEPLOYMENT.md); các integration test bật database cũng cần hai biến secret này.

~~~powershell
mvn spring-boot:run
~~~

Flyway chạy V9 (status, audit, index unique không phân biệt hoa thường) và V10 (permission mặc định, gán cho role ADMIN). Các migration V1–V8 được giữ nguyên. Dữ liệu cũ có mã/email/tên role trùng khi bỏ phân biệt hoa thường cần được xử lý trước V9.

## Xác thực và phân quyền

API dùng JWT Bearer; đăng nhập qua /api/v1/auth/sign-in bằng email và mật khẩu của employee trong database. Khi triển khai, phục vụ qua HTTPS. Mỗi request đọc lại employee, chi nhánh, role và permission; employee/chi nhánh phải ACTIVE. Role/permission INACTIVE không cấp quyền. Migration V18 vô hiệu hóa tài khoản quản trị seed nếu vẫn dùng hash mật khẩu công khai; cần đặt mật khẩu riêng trước khi kích hoạt.

Khởi tạo quản trị viên đầu tiên bằng quy trình vận hành database: tạo store và employee có password BCrypt hợp lệ, trạng thái ACTIVE, rồi gán role ADMIN đã seed. Với một employee đã tồn tại, quản trị database có thể chạy câu lệnh sau bằng tham số psql (thay employee_id bằng ID đã được xác minh):

~~~sql
-- psql: \\set employee_id 10
BEGIN;
UPDATE employees SET status = 'ACTIVE' WHERE id = :employee_id;
INSERT INTO employee_roles (employee_id, role_id)
SELECT :employee_id, id FROM roles WHERE name = 'ADMIN'
ON CONFLICT (employee_id, role_id) DO NOTHING;
COMMIT;
~~~

Chi nhánh của employee đó cũng phải ACTIVE. API không mở công khai để tự tạo quản trị viên.

Role, Permission và Employee Role yêu cầu đồng thời role ACTIVE và permission ACTIVE tương ứng. ADMIN không tự động bỏ qua kiểm tra permission. Nhân viên thông thường không thể tự gán role hoặc sửa permission, kể cả khi chỉ được cấp EMPLOYEE_ROLE_UPDATE. Tất cả route quản trị, menu, kho, nhập hàng, POS, order, payment và refund đều qua lớp authorization tập trung; Store/Employee CRUD yêu cầu permission tương ứng. JWT cũng kiểm tra lại employee ACTIVE và store ACTIVE ở mỗi request.

| Endpoint | Permission |
| --- | --- |
| GET /roles, /roles/{id} | ROLE_VIEW |
| POST /roles | ROLE_CREATE |
| PUT /roles/{id} | ROLE_UPDATE |
| DELETE /roles/{id} | ROLE_DELETE |
| PUT /roles/{id}/permissions | ROLE_PERMISSION_UPDATE |
| GET /permissions, /permissions/{id}, /permissions/modules | PERMISSION_VIEW |
| POST /permissions | PERMISSION_CREATE |
| PUT /permissions/{id} | PERMISSION_UPDATE |
| DELETE /permissions/{id} | PERMISSION_DELETE |
| GET /employees/{id}/roles | EMPLOYEE_ROLE_VIEW |
| PUT /employees/{id}/roles | EMPLOYEE_ROLE_UPDATE |
| GET /stores, /stores/{id} | STORE_VIEW |
| POST /stores | STORE_CREATE |
| PUT /stores/{id}, PATCH /stores/{id}/status | STORE_UPDATE |
| GET /employees, /employees/{id} | EMPLOYEE_VIEW |
| POST /employees | EMPLOYEE_CREATE |
| PUT /employees/{id}, PATCH /employees/{id}/status | EMPLOYEE_UPDATE |
| DELETE /employees/{id} (API có sẵn, soft delete) | EMPLOYEE_DELETE |

Tất cả endpoint có tiền tố /api/v1. DELETE Role/Permission chỉ chuyển sang INACTIVE, giữ dữ liệu và quan hệ để tra cứu. API hiện không có kích hoạt lại Role/Permission. Role name được chuẩn hóa uppercase; permissionCode và module là chuỗi có phân biệt hoa thường khi cấp quyền, nên sử dụng các mã uppercase như bảng trên.

## Request mẫu

~~~http
POST /api/v1/roles
Content-Type: application/json

{"name":"SUPERVISOR","description":"Giám sát chi nhánh"}

POST /api/v1/permissions
Content-Type: application/json

{"permissionCode":"REPORT_VIEW","name":"Xem báo cáo","module":"REPORT","description":"Đọc báo cáo"}

PUT /api/v1/roles/4/permissions
Content-Type: application/json

{"permissionIds":[1,2]}

PUT /api/v1/employees/10/roles
Content-Type: application/json

{"roleIds":[1,2]}

PATCH /api/v1/stores/1/status
Content-Type: application/json

{"status":"INACTIVE"}

PATCH /api/v1/employees/10/status
Content-Type: application/json

{"status":"SUSPENDED"}
~~~

PUT danh sách ID thay thế toàn bộ quan hệ. [] thu hồi toàn bộ; null hoặc thiếu trường bị từ chối. Không gán được role/permission INACTIVE hoặc ID không tồn tại. Các PUT cập nhật thông tin giữ nguyên trường không gửi; payload rỗng bị từ chối.

Store: storeCode, name, address bắt buộc khi tạo; phone tùy chọn. Employee: storeId, employeeCode, fullName, email, password bắt buộc; phone tùy chọn. Employee mới INACTIVE, không có role; quản trị viên kích hoạt và gán role qua endpoint riêng. Mật khẩu không xuất hiện trong response. Không tạo/kích hoạt nhân viên thuộc chi nhánh INACTIVE.

Danh sách hỗ trợ page (bắt đầu từ 0), size (1–100, mặc định 10), keyword, status. Employee có thêm storeId; Permission có module. GET /permissions/modules trả về các tên module có permission ACTIVE, không trùng và được sắp xếp.

~~~http
GET /api/v1/employees?page=0&size=10&keyword=nguyen&status=ACTIVE
GET /api/v1/stores?page=0&size=10&keyword=branch&status=ACTIVE
GET /api/v1/roles?page=0&size=10&status=ACTIVE
GET /api/v1/permissions?page=0&size=10&module=EMPLOYEE&status=ACTIVE
~~~

Response phân trang: data.content, data.current_page (zero-based), data.total_page, data.total_elements. Tham số cũ currentPage/pageSize được thay bằng page/size. Store status dùng JSON body thay cho query active.

HTTP: 201 khi tạo; 200 khi đọc/cập nhật/vô hiệu hóa; 400 khi validation thất bại; 401 chưa xác thực hoặc tài khoản không hoạt động; 403 thiếu quyền; 404 không tìm thấy; 409 trùng dữ liệu/ràng buộc database. Error dùng ResponseApi với data.error_message, không trả SQL hoặc mật khẩu.

## Kiểm thử

Unit test chạy bằng mvn test. Integration test chỉ bật khi có LOTTE_TEST_DB_URL, để không đụng database ứng dụng. Cung cấp database PostgreSQL test riêng, trống ở lần chạy đầu; Flyway migrate và Hibernate validate schema. Dữ liệu mỗi test rollback.

~~~powershell
$env:LOTTE_TEST_DB_URL = 'jdbc:postgresql://localhost:55432/lotte_api_test'
$env:LOTTE_TEST_DB_USER = 'lotte_test'
$env:LOTTE_TEST_DB_PASSWORD = 'your-test-password'
mvn test
~~~

Bao gồm kiểm tra authentication/authorization, CRUD, phân trang/lọc, gán/thu hồi quyền, trạng thái INACTIVE, uniqueness và validation. Có thể dùng -Daether.syncContext.named.factory=noop nếu môi trường hạn chế ghi Maven lock trong cache cục bộ.


