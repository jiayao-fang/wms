-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(100) COMMENT '真实姓名',
    role VARCHAR(50) DEFAULT 'user' COMMENT '角色',
    status INT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    token VARCHAR(200) COMMENT '登录Token',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 物料表
CREATE TABLE IF NOT EXISTS material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_code VARCHAR(50) NOT NULL UNIQUE COMMENT '物料号',
    material_name VARCHAR(200) NOT NULL COMMENT '物料名称',
    supplier_id BIGINT COMMENT '供应商ID',
    unit VARCHAR(20) COMMENT '单位',
    category VARCHAR(50) COMMENT '分类',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 器具/包装表
CREATE TABLE IF NOT EXISTS packaging (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL COMMENT '物料ID',
    material_code VARCHAR(50) COMMENT '物料号',
    supplier_id BIGINT COMMENT '供应商ID',
    packaging_model VARCHAR(100) COMMENT '包装型号',
    packaging_capacity INT COMMENT '包装容量',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 供应商信息表
CREATE TABLE IF NOT EXISTS supplier (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商代码',
    supplier_name VARCHAR(200) NOT NULL COMMENT '供应商名称',
    contact_person VARCHAR(100) COMMENT '联系人',
    contact_phone VARCHAR(50) COMMENT '联系电话',
    address VARCHAR(500) COMMENT '地址',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_id BIGINT NOT NULL COMMENT '物料ID',
    material_code VARCHAR(50) COMMENT '物料号',
    material_name VARCHAR(200) COMMENT '物料名称',
    quantity INT DEFAULT 0 COMMENT '库存数量',
    low_storage_days INT COMMENT '低储天数',
    high_storage_days INT COMMENT '高储天数(满储天数)',
    low_storage_qty INT COMMENT '低储数量',
    high_storage_qty INT COMMENT '高储数量',
    location VARCHAR(100) COMMENT '库位',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 入库单
CREATE TABLE IF NOT EXISTS inbound_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    status INT DEFAULT 0 COMMENT '状态:0-未完成,1-部分完成,2-已完成',
    remark VARCHAR(500) COMMENT '备注',
    operator VARCHAR(50) COMMENT '操作员',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 入库单明细
CREATE TABLE IF NOT EXISTS inbound_order_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inbound_order_id BIGINT NOT NULL COMMENT '入库单ID',
    order_no VARCHAR(50) COMMENT '入库单号',
    material_code VARCHAR(50) COMMENT '零件号/物料号',
    material_name VARCHAR(200) COMMENT '物料名称',
    packaging_capacity INT COMMENT '包装容量',
    planned_qty INT COMMENT '计划入库数量',
    actual_qty INT DEFAULT 0 COMMENT '实际入库数量',
    status INT DEFAULT 0 COMMENT '状态:0-未完成,1-已完成',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 出库单
CREATE TABLE IF NOT EXISTS outbound_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    status INT DEFAULT 0 COMMENT '状态:0-未完成,1-部分完成,2-已完成',
    remark VARCHAR(500) COMMENT '备注',
    operator VARCHAR(50) COMMENT '操作员',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 出库单明细
CREATE TABLE IF NOT EXISTS outbound_order_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    outbound_order_id BIGINT NOT NULL COMMENT '出库单ID',
    order_no VARCHAR(50) COMMENT '出库单号',
    material_code VARCHAR(50) COMMENT '零件号/物料号',
    material_name VARCHAR(200) COMMENT '物料名称',
    packaging_code VARCHAR(50) COMMENT '包装号',
    planned_qty INT COMMENT '计划出库数量',
    actual_qty INT DEFAULT 0 COMMENT '实际出库数量',
    status INT DEFAULT 0 COMMENT '出库状态:0-未完成,1-已完成',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 条码表
CREATE TABLE IF NOT EXISTS barcode (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    material_code VARCHAR(50) COMMENT '物料号',
    barcode_no VARCHAR(100) NOT NULL UNIQUE COMMENT '条码号',
    status INT DEFAULT 0 COMMENT '出入库状态:0-未使用,1-已入库,2-已出库',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 需求单表
CREATE TABLE IF NOT EXISTS demand_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    demand_no VARCHAR(50) NOT NULL COMMENT '需求单号',
    material_code VARCHAR(50) COMMENT '物料号',
    material_name VARCHAR(200) COMMENT '物料名称',
    quantity INT COMMENT '需求数量',
    status INT DEFAULT 0 COMMENT '状态:0-待处理,1-已处理',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 看板表
CREATE TABLE IF NOT EXISTS kanban (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    kanban_no VARCHAR(50) NOT NULL UNIQUE COMMENT '看板编号',
    inbound_order_id BIGINT COMMENT '关联入库单ID',
    inbound_order_detail_id BIGINT COMMENT '关联入库单明细ID',
    package_no INT COMMENT '包裹序号（第几个包裹）',
    total_packages INT COMMENT '总包裹数',
    material_code VARCHAR(50) COMMENT '物料号/零件号',
    material_name VARCHAR(200) COMMENT '物料名称',
    supplier_id BIGINT COMMENT '供应商ID',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    supplier_code VARCHAR(50) COMMENT '供应商代码',
    quantity INT DEFAULT 0 COMMENT '本包裹数量',
    packaging_capacity INT COMMENT '包装容量',
    packaging_model VARCHAR(100) COMMENT '器具型号',
    location VARCHAR(100) COMMENT '库位',
    warehouse_area VARCHAR(100) COMMENT '库区',
    barcode VARCHAR(100) COMMENT '条码/托盘条码',
    kanban_type VARCHAR(50) COMMENT '看板类型',
    status INT DEFAULT 0 COMMENT '看板状态:0-空闲,1-已发运,2-已收货,3-已入库',
    print_status INT DEFAULT 0 COMMENT '打印状态:0-未打印,1-已打印',
    print_time DATETIME COMMENT '打印时间',
    inbound_date DATE COMMENT '入库日期',
    inbound_time TIME COMMENT '入库时间',
    estimated_arrival VARCHAR(50) COMMENT '预计到货时间',
    transfer_status VARCHAR(50) COMMENT '转包状态',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 为已存在的 kanban 表添加新字段（幂等）
ALTER TABLE kanban ADD COLUMN IF NOT EXISTS inbound_order_id BIGINT COMMENT '关联入库单ID';
ALTER TABLE kanban ADD COLUMN IF NOT EXISTS inbound_order_detail_id BIGINT COMMENT '关联入库单明细ID';
ALTER TABLE kanban ADD COLUMN IF NOT EXISTS package_no INT COMMENT '包裹序号（第几个包裹）';
ALTER TABLE kanban ADD COLUMN IF NOT EXISTS total_packages INT COMMENT '总包裹数';
