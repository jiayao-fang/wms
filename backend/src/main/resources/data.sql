-- 默认用户 (密码: admin123)
MERGE INTO sys_user (id, username, password, real_name, role, status) KEY(id)
VALUES (1, 'admin', 'admin123', '系统管理员', 'admin', 1);
MERGE INTO sys_user (id, username, password, real_name, role, status) KEY(id)
VALUES (2, 'operator', '123456', '仓库操作员', 'user', 1);

-- 初始数据
MERGE INTO supplier (id, supplier_code, supplier_name, contact_person, contact_phone) KEY(id)
VALUES (1, 'SUP001', '一汽大众零部件有限公司', '张三', '13800138001');
MERGE INTO supplier (id, supplier_code, supplier_name, contact_person, contact_phone) KEY(id)
VALUES (2, 'SUP002', '长春汽车零部件厂', '李四', '13800138002');
MERGE INTO supplier (id, supplier_code, supplier_name, contact_person, contact_phone) KEY(id)
VALUES (3, 'SUP003', '东北精密制造有限公司', '王五', '13800138003');

MERGE INTO material (id, material_code, material_name, supplier_id, unit, category) KEY(id)
VALUES (1, 'MAT001', '发动机缸体', 1, '个', '发动机');
MERGE INTO material (id, material_code, material_name, supplier_id, unit, category) KEY(id)
VALUES (2, 'MAT002', '刹车片', 2, '套', '制动系统');
MERGE INTO material (id, material_code, material_name, supplier_id, unit, category) KEY(id)
VALUES (3, 'MAT003', '车灯总成', 3, '个', '电气系统');
MERGE INTO material (id, material_code, material_name, supplier_id, unit, category) KEY(id)
VALUES (4, 'MAT004', '轮胎螺栓', 1, '个', '紧固件');
MERGE INTO material (id, material_code, material_name, supplier_id, unit, category) KEY(id)
VALUES (5, 'MAT005', '空调压缩机', 2, '台', '空调系统');

MERGE INTO packaging (id, material_id, material_code, supplier_id, packaging_model, packaging_capacity) KEY(id)
VALUES (1, 1, 'MAT001', 1, 'PK-A01', 10);
MERGE INTO packaging (id, material_id, material_code, supplier_id, packaging_model, packaging_capacity) KEY(id)
VALUES (2, 2, 'MAT002', 2, 'PK-B01', 20);
MERGE INTO packaging (id, material_id, material_code, supplier_id, packaging_model, packaging_capacity) KEY(id)
VALUES (3, 3, 'MAT003', 3, 'PK-C01', 5);

MERGE INTO inventory (id, material_id, material_code, material_name, quantity, low_storage_days, high_storage_days, low_storage_qty, high_storage_qty, location) KEY(id)
VALUES (1, 1, 'MAT001', '发动机缸体', 50, 7, 30, 20, 200, 'A-01-01');
MERGE INTO inventory (id, material_id, material_code, material_name, quantity, low_storage_days, high_storage_days, low_storage_qty, high_storage_qty, location) KEY(id)
VALUES (2, 2, 'MAT002', '刹车片', 100, 5, 20, 50, 500, 'A-02-01');
MERGE INTO inventory (id, material_id, material_code, material_name, quantity, low_storage_days, high_storage_days, low_storage_qty, high_storage_qty, location) KEY(id)
VALUES (3, 3, 'MAT003', '车灯总成', 15, 10, 45, 30, 150, 'B-01-01');
MERGE INTO inventory (id, material_id, material_code, material_name, quantity, low_storage_days, high_storage_days, low_storage_qty, high_storage_qty, location) KEY(id)
VALUES (4, 4, 'MAT004', '轮胎螺栓', 500, 3, 15, 100, 1000, 'C-01-01');
MERGE INTO inventory (id, material_id, material_code, material_name, quantity, low_storage_days, high_storage_days, low_storage_qty, high_storage_qty, location) KEY(id)
VALUES (5, 5, 'MAT005', '空调压缩机', 8, 14, 60, 20, 100, 'D-01-01');
