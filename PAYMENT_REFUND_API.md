# Module 8 — Payment & Refund Management

Module này bổ sung sổ thu tiền và hoàn tiền cho POS hiện có. Luồng cũ `POST /api/v1/orders/{id}/pay` vẫn hoạt động để tương thích, nhưng từ V16 mọi lần thu tiền đều ghi vào `payments`.

## Endpoint

| Method | Endpoint | Permission | Chức năng |
| --- | --- | --- | --- |
| GET | `/payment-methods` | PAYMENT_METHOD_VIEW | Danh sách phương thức |
| POST | `/payment-methods` | PAYMENT_METHOD_MANAGE | Tạo phương thức |
| PUT | `/payment-methods/{id}` | PAYMENT_METHOD_MANAGE | Đổi tên/trạng thái |
| POST | `/payments` | PAYMENT_CREATE | Tạo yêu cầu thu tiền PENDING |
| GET | `/payments` | PAYMENT_VIEW | Danh sách thanh toán |
| GET | `/payments/{id}` | PAYMENT_VIEW | Chi tiết và hạn mức hoàn còn lại |
| PATCH | `/payments/{id}/status` | PAYMENT_PROCESS | Xác nhận SUCCESS/FAILED/CANCELLED |
| POST | `/refunds` | REFUND_CREATE | Tạo yêu cầu hoàn tiền PENDING |
| GET | `/refunds` | REFUND_VIEW | Danh sách hoàn tiền |
| GET | `/refunds/{id}` | REFUND_VIEW | Chi tiết hoàn tiền |
| PATCH | `/refunds/{id}/status` | REFUND_PROCESS | Xác nhận SUCCESS/FAILED/CANCELLED |

Tất cả đường dẫn có tiền tố `/api/v1`, lấy nhân viên và chi nhánh từ JWT. Dữ liệu của chi nhánh khác trả 404. Permission phải ACTIVE và được gán qua module quản trị.

## Trạng thái

```text
payment: PENDING → SUCCESS
                  ├→ FAILED
                  └→ CANCELLED

refund:  PENDING → SUCCESS
                  ├→ FAILED
                  └→ CANCELLED
```

Trạng thái cuối không được chuyển tiếp. Gọi lại đúng trạng thái đã xử lý là idempotent; gửi trạng thái khác trả 409.

## Quy tắc thu tiền

- Hiện chỉ xử lý `CASH`. Phương thức khác có thể được tạo để chuẩn bị tích hợp, nhưng khi thu sẽ trả 409 cho đến khi có processor tương ứng.
- `POST /payments` nhận `orderId`, `paymentMethodId`, `cashReceived` và bắt buộc header `Idempotency-Key` dài tối đa 100 ký tự. Server tự tính `amount` từ tổng đơn, không tin số tiền client gửi.
- Đơn phải ở `PENDING_PAYMENT`, có món và chưa có payment PENDING/SUCCESS. Tạo payment chỉ ghi PENDING, chưa chuyển đơn sang PAID, chưa tạo task bếp và chưa trừ kho.
- `PATCH /payments/{id}/status` với SUCCESS xác nhận đã nhận tiền mặt. Transaction này chuyển đơn PAID, snapshot công thức, tạo task bếp và ghi payment SUCCESS. FAILED/CANCELLED bắt buộc note.
- `payment_code`, `transaction_reference`, nhân viên xử lý, thời điểm thu và số tiền khách đưa được lưu để đối soát. `changeAmount = cashReceived - amount`.
- Cùng idempotency key và cùng payload sẽ trả lại payment cũ. Cùng key nhưng khác phương thức hoặc tiền mặt trả 409. Payment FAILED/CANCELLED có thể tạo lại bằng key mới.
- `POST /orders/{id}/pay` vẫn gọi compatibility path: tạo CASH payment với key nội bộ và xác nhận SUCCESS. Gọi lại cùng số tiền không tạo payment/task thứ hai; nếu đang có payment PENDING thì yêu cầu xử lý qua `/payments/{id}/status`.

Ví dụ:

```http
POST /api/v1/payments
Authorization: Bearer <access-token>
Idempotency-Key: pos-order-30-attempt-1
Content-Type: application/json

{"orderId": 30, "paymentMethodId": 1, "cashReceived": 100000}
```

```http
PATCH /api/v1/payments/55/status
Authorization: Bearer <access-token>
Content-Type: application/json

{"status": "SUCCESS"}
```

## Quy tắc hoàn tiền

- Chỉ hoàn payment SUCCESS và chỉ hoàn CASH. Header `Idempotency-Key` bắt buộc cho `POST /refunds`.
- Tổng `PENDING + SUCCESS` của các refund trên một payment không được vượt số tiền payment. Payment response trả `refundedAmount`, `pendingRefundAmount`, `refundableAmount`.
- Đơn `PAID` chưa bắt đầu chế biến: chỉ cho hoàn toàn bộ. Khi refund SUCCESS, các task QUEUED bị CANCELLED, các dòng món bị CANCELLED và đơn chuyển CANCELLED. Không tạo giao dịch kho vì chưa xuất nguyên liệu.
- Đơn `PREPARING` không cho hoàn; phải hoàn tất hoặc xử lý nghiệp vụ riêng trước khi hoàn.
- Đơn `COMPLETED` cho hoàn một phần hoặc toàn bộ. Đơn vẫn COMPLETED, lịch sử payment/order và giao dịch xuất kho vẫn giữ nguyên; hệ thống không tự cộng lại nguyên liệu.
- Refund PENDING giữ chỗ hạn mức và chặn bắt đầu bếp. Refund FAILED/CANCELLED giải phóng giữ chỗ; có thể tạo yêu cầu mới bằng key mới.
- Khi hoàn SUCCESS, `orders.refunded_amount` tăng nhưng `paid_amount` giữ nguyên là số tiền gốc đã thu. Không cho hoàn quá số đã thu hoặc hoàn trùng do retry.

Ví dụ hoàn toàn bộ đơn chưa nấu:

```http
POST /api/v1/refunds
Authorization: Bearer <access-token>
Idempotency-Key: refund-order-30-1
Content-Type: application/json

{"paymentId": 55, "amount": 68501, "reason": "Khách yêu cầu hủy"}
```

```http
PATCH /api/v1/refunds/90/status
Authorization: Bearer <access-token>
Content-Type: application/json

{"status": "SUCCESS"}
```

## Migration

V16 tạo:

- enum `payment_status`, `refund_status`;
- `payment_methods`, `payments`, `refunds`;
- `orders.refunded_amount` và constraint hoàn tiền;
- payment method mặc định `CASH`;
- permission PAYMENT/REFUND và gán cho ADMIN;
- payment SUCCESS legacy từ các đơn đã thu qua V14 trước khi V16 được chạy.

Các bảng có unique key và index cho đối soát, idempotency, lọc theo order/payment/status và khóa dữ liệu theo transaction.

## Kiểm thử

`PaymentApiIntegrationTest` có 20 test trên PostgreSQL riêng: pending/success, retry, idempotency, thu qua endpoint cũ, hoàn trước bếp, hoàn sau COMPLETED, giữ chỗ PENDING, retry FAILED, scope chi nhánh, permission và phương thức không hỗ trợ.

```powershell
$env:POS_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/lotte_pos_test'
mvn '-Daether.syncContext.named.factory=noop' '-DforkCount=0' '-Dtest=PaymentApiIntegrationTest,OpenApiIntegrationTest,OrderApiIntegrationTest,OrderProcessorTest,ServiceLayerBoundaryTest' test
```

Swagger/OpenAPI hiện bao phủ 88 thao tác tại `/swagger-ui.html`, `/v3/api-docs` và `/v3/api-docs.yaml`.
