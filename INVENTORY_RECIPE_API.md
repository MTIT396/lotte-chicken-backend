# Inventory, Supplier & Recipe API

Tất cả endpoint dùng tiền tố `/api/v1` và yêu cầu Bearer JWT theo cấu hình hiện tại.

## Ingredients

- `GET /ingredients?page=0&size=10&keyword=chicken&status=ACTIVE`
- `POST /ingredients`
- `GET /ingredients/{id}`
- `PUT /ingredients/{id}`

Nguyên liệu dùng `baseUnitId`, `minimumStock` và mã được chuẩn hóa uppercase.
Các trường bắt buộc khi tạo là `ingredientCode`, `name`, `baseUnitId` và `minimumStock`.

## Suppliers

- `GET /suppliers?page=0&size=10&keyword=abc&status=ACTIVE`
- `POST /suppliers`
- `GET /suppliers/{id}`
- `PUT /suppliers/{id}`

Nhà cung cấp mới có trạng thái `ACTIVE`; mã nhà cung cấp là duy nhất không phân biệt hoa thường.

## Purchase orders

- `POST /purchase-orders`
- `GET /purchase-orders?page=0&size=10`
- `GET /purchase-orders/{id}`
- `POST /purchase-orders/{id}/receive`

Tạo phiếu nhập nhận `storeId`, `supplierId`, `employeeId` và danh sách item gồm
`ingredientId`, `orderedQuantity`, `unitCost`. Tổng tiền được tính từ quantity × unit cost.
Phiếu nhận hàng tạo batch tồn kho và transaction `PURCHASE_RECEIPT`. Endpoint nhận hàng
được thực hiện trong transaction và không nhận lại phiếu đã `RECEIVED` hoặc `CANCELLED`.

## Inventory

- `GET /inventory?storeId=1`
- `GET /inventory?storeId=1&ingredientId=2`
- `GET /inventory/transactions?storeId=1&page=0&size=10`
- `POST /inventory/adjustments`

Tồn kho được tính từ tổng `remainingQuantity` của các batch. Điều chỉnh tăng tạo batch
`ADJUSTMENT_IN`; điều chỉnh giảm trừ batch theo FIFO và tạo `ADJUSTMENT_OUT`.
Nếu số lượng khả dụng không đủ, request bị từ chối để không tạo tồn kho âm.
Response tồn kho có `lowStock=true` khi số lượng nhỏ hơn hoặc bằng `minimumStock`.
Nhân viên điều chỉnh được lấy từ principal JWT hiện tại.

## Recipes

- `GET /recipes?page=0&size=10`
- `POST /recipes`
- `GET /recipes/{id}`
- `PUT /recipes/{id}`
- `GET /menu/items/{menuItemId}/recipe`

Recipe tạo/cập nhật gồm trạng thái, khoảng hiệu lực và danh sách nguyên liệu với
`quantityRequired` theo base unit. `(menuItemId, version)` là duy nhất. Endpoint menu
recipe chọn version cao nhất có `ACTIVE` và đang hiệu lực; endpoint cũ
`GET /menu-items/{id}/recipe` vẫn được giữ để tương thích module menu trước đó.

Recipe chưa tự trừ kho khi chế biến vì module order/production chưa được triển khai.
Khi có luồng chế biến, cần tạo `PRODUCTION_CONSUMPTION` và dùng cùng cơ chế FIFO,
đồng thời từ chối nếu tồn kho không đủ.
