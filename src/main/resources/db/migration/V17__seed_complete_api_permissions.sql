INSERT INTO permissions(permission_code, name, module) VALUES
    ('INGREDIENT_VIEW','Xem nguyên liệu','INVENTORY'),
    ('INGREDIENT_MANAGE','Quản lý nguyên liệu','INVENTORY'),
    ('RECIPE_VIEW','Xem công thức','RECIPE'),
    ('RECIPE_MANAGE','Quản lý công thức','RECIPE'),
    ('SUPPLIER_VIEW','Xem nhà cung cấp','SUPPLIER'),
    ('SUPPLIER_MANAGE','Quản lý nhà cung cấp','SUPPLIER'),
    ('PURCHASE_VIEW','Xem phiếu nhập','PURCHASE'),
    ('PURCHASE_CREATE','Tạo phiếu nhập','PURCHASE'),
    ('PURCHASE_RECEIVE','Nhận hàng vào kho','PURCHASE')
ON CONFLICT (permission_code) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.permission_code IN (
    'INGREDIENT_VIEW','INGREDIENT_MANAGE','RECIPE_VIEW','RECIPE_MANAGE',
    'SUPPLIER_VIEW','SUPPLIER_MANAGE','PURCHASE_VIEW','PURCHASE_CREATE','PURCHASE_RECEIVE')
ON CONFLICT (role_id, permission_id) DO NOTHING;
