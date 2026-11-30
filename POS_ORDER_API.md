# Module 5 — POS & Order Management

Giữ kiến trúc `controller/process → service → provider (đọc) / processor (ghi) → repository`.
API dùng JWT Bearer hiện tại, `ResponseApi`, `PageableObject`, Bean Validation và transaction tại service.
Không bổ sung dependency. Tất cả đường dẫn dưới đây có tiền tố `/api/v1`.

## Phạm vi và phân quyền

Chi nhánh và nhân viên thao tác được lấy từ tài khoản JWT, không nhận `storeId` hoặc `employeeId` từ request.
Mỗi request kiểm tra lại nhân viên ACTIVE, chi nhánh ACTIVE, role ACTIVE và permission ACTIVE trong database.
Không có quyền mặc định theo tên role; ADMIN cũng phải được gán permission. Migration V14 gán các permission mới cho ADMIN.
Gán các permission phù hợp qua module quản trị hiện có cho nhân viên thu ngân/bếp.
Đơn/tác vụ thuộc chi nhánh khác được xử lý như không tồn tại (404).

| Method | Endpoint | Permission | Chức năng |
| --- | --- | --- | --- |
| GET | `/pos/menu` | POS_MENU_VIEW | Món đang bán tại chi nhánh, giá riêng của chi nhánh |
| POST | `/orders` | ORDER_CREATE | Tạo đơn DRAFT, có thể chưa có món |
| GET | `/orders` | ORDER_VIEW | Danh sách, lọc status/orderCode, phân trang |
| GET | `/orders/{id}` | ORDER_VIEW | Chi tiết đơn và món |
| POST | `/orders/{id}/items` | ORDER_UPDATE | Thêm một dòng món |
| PUT | `/orders/{id}/items/{itemId}` | ORDER_UPDATE | Sửa số lượng/giảm giá dòng |
| DELETE | `/orders/{id}/items/{itemId}` | ORDER_UPDATE | Xóa dòng món |
| POST | `/orders/{id}/confirm` | ORDER_UPDATE | Chốt đơn để thanh toán |
| POST | `/orders/{id}/pay` | ORDER_PAY | Thu tiền mặt, tạo yêu cầu bếp |
| POST | `/orders/{id}/cancel` | ORDER_CANCEL | Hủy đơn chưa thanh toán |
| GET | `/orders/{id}/receipt` | ORDER_VIEW | Hóa đơn JSON sau thanh toán |
| GET | `/kitchen/tasks` | KITCHEN_VIEW | Hàng đợi bếp tại chi nhánh |
| PATCH | `/kitchen/tasks/{id}/start` | KITCHEN_UPDATE | Bắt đầu nấu và xuất nguyên liệu |
| PATCH | `/kitchen/tasks/{id}/complete` | KITCHEN_UPDATE | Hoàn thành tác vụ |

`confirm` và `pay` được bổ sung vì danh sách endpoint ban đầu thiếu thao tác chuyển sang PENDING_PAYMENT/PAID.
Hiện chỉ hỗ trợ thu tiền mặt tại quầy; chi tiết payment/refund, idempotency và hoàn tiền xem [PAYMENT_REFUND_API.md](PAYMENT_REFUND_API.md). Chưa tích hợp cổng thanh toán hoặc thanh toán từng phần.
`customerId` tùy chọn, phải dương nếu truyền; hiện chưa có module/bảng customers nên chưa kiểm chứng khách hàng và chưa có foreign key cho trường này.

## Quy tắc nghiệp vụ

```text
DRAFT → PENDING_PAYMENT → PAID → PREPARING → COMPLETED
DRAFT hoặc PENDING_PAYMENT → CANCELLED
```

- Chỉ sửa món khi DRAFT/PENDING_PAYMENT. Sửa đơn đã xác nhận sẽ đưa về DRAFT, yêu cầu xác nhận lại.
- Xác nhận/thanh toán đơn rỗng bị từ chối. Mỗi đơn tối đa 100 dòng, mỗi dòng số lượng 1–9999.
- Món phải được cấu hình tại chi nhánh, `isAvailable=true`, món/danh mục/chi nhánh đều ACTIVE.
- Giá và tên món được snapshot khi thêm dòng; sửa số lượng không áp giá mới. Thêm lại cùng món tạo dòng riêng.
- Không nhận giá bán hoặc tổng tiền từ client. Tiền dùng BigDecimal và DECIMAL(12,2), từ 0 đến 9999999999.99; không tự làm tròn số có quá 2 chữ số thập phân.
- `order_items.subtotal = unitPrice × quantity − item.discountAmount`.
- `orders.subtotal = tổng subtotal các dòng`; `totalAmount = subtotal − order.discountAmount`.
- Giảm giá không vượt thành tiền tương ứng. Bỏ trường giảm giá khi PUT sẽ giữ giá trị cũ; truyền 0 để bỏ giảm giá dòng. Khi xóa dòng cuối, giảm giá đơn được đưa về 0.
- Khi thanh toán: yêu cầu PENDING_PAYMENT, kiểm tra lại món đang bán và công thức ACTIVE còn hiệu lực, chọn version mới nhất. Công thức phải có nguyên liệu ACTIVE và định lượng dương.
- `paidAmount = totalAmount`, `cashReceived` là tiền khách đưa, `changeAmount = cashReceived − paidAmount`. Tiền khách đưa phải đủ, chưa trừ nguyên liệu ở bước thanh toán.
- Một dòng món tạo một preparation_task với quantity bằng số lượng dòng. Snapshot định lượng vào `preparation_task_ingredients`, nên sửa công thức sau thanh toán không thay đổi lượng nguyên liệu phải xuất cho tác vụ đó.
- Khi bắt đầu bếp: khóa đơn và khóa các lô kho, xuất FIFO theo receivedAt/id, bỏ lô đã hết hạn trước ngày hiện tại. Lô có expiryDate hôm nay vẫn dùng được. Định lượng xuất = snapshot công thức × số lượng món.
- Kiểm tra đủ tất cả nguyên liệu trước khi thay đổi tồn kho; thiếu nguyên liệu thì transaction không tạo phiếu xuất, không bắt đầu nấu, không để tồn âm.
- Ghi phiếu kho `PRODUCTION_CONSUMPTION`, mã `PREP-{taskId}`, referenceCode là orderCode; lưu từng lô và đơn giá vốn. Nhân viên trên tác vụ là người bắt đầu nấu.
- Hoàn thành tác vụ cập nhật cả order_item; chỉ khi mọi dòng hoàn thành mới chuyển đơn COMPLETED.
- Gọi lại pay với cùng cashReceived, start hoặc complete đã thành công không tạo thêm tác vụ/phiếu xuất. Pay lại với số tiền khác trả 409. Đây là tính lặp an toàn trên cùng ID đơn/tác vụ; POST tạo đơn vẫn tạo đơn mới mỗi lần.
- Hủy yêu cầu lý do, chỉ áp dụng DRAFT/PENDING_PAYMENT. Đơn PAID/PREPARING/COMPLETED bị từ chối vì chưa có quy trình hoàn tiền. Không tự hoàn kho cho món đã chế biến.
- Các thao tác ghi khóa cùng aggregate đơn, bao gồm khi xử lý hai dòng bếp song song. Truy vấn lô kho dùng chung với điều chỉnh giảm kho cũng được khóa để tránh ghi đè lượng tồn.

## Ví dụ luồng thu ngân và bếp

Các ID bên dưới chỉ minh họa; dùng ID thực từ response/database. Request dùng camelCase.

```http
GET /api/v1/pos/menu
Authorization: Bearer <access-token>

POST /api/v1/orders
Authorization: Bearer <access-token>
Content-Type: application/json

{
  "note": "Ăn tại quầy",
  "discountAmount": 500,
  "items": [
    {"menuItemId": 20, "quantity": 2, "discountAmount": 1000}
  ]
}

POST /api/v1/orders/30/items
Content-Type: application/json

{"menuItemId": 21, "quantity": 1}

PUT /api/v1/orders/30/items/41
Content-Type: application/json

{"quantity": 3, "discountAmount": 0}

DELETE /api/v1/orders/30/items/42

POST /api/v1/orders/30/confirm

POST /api/v1/orders/30/pay
Content-Type: application/json

{"cashReceived": 100000}

GET /api/v1/orders/30/receipt

GET /api/v1/kitchen/tasks?page=0&size=10

PATCH /api/v1/kitchen/tasks/50/start

PATCH /api/v1/kitchen/tasks/50/complete
```

Mọi request đều cần Authorization Bearer. Ví dụ hủy đơn chưa thanh toán:

```http
POST /api/v1/orders/31/cancel
Content-Type: application/json

{"reason": "Khách thay đổi nhu cầu"}
```

Danh sách đơn hỗ trợ `status`, `orderCode` chính xác, `page` từ 0, `size` 1–100 (mặc định 10), mới nhất trước.
Danh sách bếp mặc định chỉ QUEUED/PREPARING thuộc đơn PAID/PREPARING, cũ nhất trước;
truyền `status=COMPLETED` để xem lịch sử đã hoàn tất. Các status khác: QUEUED, PREPARING, CANCELLED.

Response đơn gồm: id, orderCode, storeId, employeeId, customerId, subtotal, discountAmount, totalAmount,
paidAmount, cashReceived, status, note, cancellationReason, paidAt, createdAt, updatedAt và items.
Mỗi item có id, menuItemId, itemName, unitPrice, quantity, discountAmount, subtotal, preparationStatus.
Hóa đơn trả order cùng storeName, storeAddress, storePhone, cashierName và changeAmount; chưa phải hóa đơn điện tử thuế hoặc file in/PDF.
Response task có id, orderId, orderCode, orderItemId, itemName, recipeId, employeeId, quantity, status,
startedAt, completedAt, createdAt, note. Nội dung định lượng kho không đưa ra response bếp.
Phân trang nằm trong `data.content`, `data.current_page`, `data.total_page`, `data.total_elements`.

HTTP: 201 tạo đơn, 200 thành công, 400 request/tiền/số lượng không hợp lệ, 401 chưa xác thực hoặc tài khoản/chi nhánh ngừng hoạt động,
403 thiếu permission, 404 không có dữ liệu trong chi nhánh, 409 trạng thái xung đột/thiếu kho/khóa cạnh tranh/ràng buộc database.

## Migration và kiểm thử

- V14: các bảng đơn/món/tác vụ, bảng snapshot định lượng, constraints/index, permission và gán cho ADMIN.
- V15: thêm `deleted_at` còn thiếu ở stores/employees/roles bằng IF NOT EXISTS; tương thích database đã được Hibernate tự bổ sung cột.
- Giữ nguyên V1–V13. Khi chạy môi trường triển khai nên dùng Flyway và `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`.
- Unit test: `OrderProcessorTest`; kiểm tra kiến trúc: `ServiceLayerBoundaryTest`.
- Integration test: `OrderApiIntegrationTest`, chỉ bật khi có POS_TEST_DB_URL; dùng database PostgreSQL test riêng đã tạo sẵn, không dùng database nghiệp vụ.

```powershell
mvn '-Daether.syncContext.named.factory=noop' '-DforkCount=0' test

$env:POS_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/lotte_pos_test'
$env:POS_TEST_DB_USER = 'postgres'
$env:POS_TEST_DB_PASSWORD = 'your-test-password'
mvn '-Daether.syncContext.named.factory=noop' '-DforkCount=0' '-Dtest=OrderProcessorTest,OrderApiIntegrationTest,ServiceLayerBoundaryTest' test
```

Integration test chạy Flyway, Hibernate validate và JWT/MockMvc trên PostgreSQL, rollback fixture mỗi test.
`forkCount=0` tránh lỗi đường dẫn classpath Windows của Surefire trong môi trường hiện tại.
