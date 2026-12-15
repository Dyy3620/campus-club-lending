-- =====================================================================
--  社团物资驿站 —— 数据库建表脚本
--  MySQL 8.0+，字符集 utf8mb4
--  执行方式：mysql -u root -p < sql/schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS campus_club_lending;
CREATE DATABASE campus_club_lending
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE campus_club_lending;

-- ---------------------------------------------------------------------
-- 1. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE t_user
(
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(40)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    real_name  VARCHAR(40)  NOT NULL COMMENT '真实姓名',
    phone      VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
    created_at DATETIME(6)  NOT NULL COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '平台用户';

-- ---------------------------------------------------------------------
-- 2. 物资分类表
-- ---------------------------------------------------------------------
CREATE TABLE t_category
(
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name       VARCHAR(40) NOT NULL COMMENT '分类名称',
    icon       VARCHAR(16) DEFAULT NULL COMMENT '图标 emoji',
    sort_order INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '物资分类';

-- ---------------------------------------------------------------------
-- 3. 社团物资表（核心业务表）
-- ---------------------------------------------------------------------
CREATE TABLE t_equipment
(
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(80)   NOT NULL COMMENT '物资名称',
    category_id     BIGINT        NOT NULL COMMENT '分类 id',
    description     VARCHAR(1000) DEFAULT NULL COMMENT '物资说明',
    location        VARCHAR(120)  NOT NULL COMMENT '存放地点',
    total_stock     INT           NOT NULL COMMENT '库存总数',
    available_stock INT           NOT NULL COMMENT '当前可借数量',
    status          VARCHAR(16)   NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态 AVAILABLE/MAINTENANCE/RETIRED',
    version         BIGINT        NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    created_at      DATETIME(6)   NOT NULL COMMENT '创建时间',
    updated_at      DATETIME(6)   NOT NULL COMMENT '最后修改时间',
    PRIMARY KEY (id),
    KEY idx_equipment_category (category_id),
    KEY idx_equipment_status (status),
    KEY idx_equipment_created (created_at),
    CONSTRAINT fk_equipment_category FOREIGN KEY (category_id) REFERENCES t_category (id),
    CONSTRAINT ck_equipment_stock CHECK (total_stock >= 1 AND available_stock >= 0 AND available_stock <= total_stock)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '社团物资';

-- ---------------------------------------------------------------------
-- 4. 借用申请表（核心业务流转表）
-- ---------------------------------------------------------------------
CREATE TABLE t_borrow_request
(
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    equipment_id  BIGINT       NOT NULL COMMENT '物资 id',
    applicant_id  BIGINT       NOT NULL COMMENT '申请人 id',
    quantity      INT          NOT NULL COMMENT '借用数量',
    purpose       VARCHAR(300) NOT NULL COMMENT '借用用途',
    due_date      DATE         NOT NULL COMMENT '约定归还日期',
    status        VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/APPROVED/REJECTED/BORROWED/RETURNED/CANCELLED',
    reviewer_id   BIGINT       DEFAULT NULL COMMENT '审核人 id',
    review_remark VARCHAR(300) DEFAULT NULL COMMENT '审核意见',
    reviewed_at   DATETIME(6)  DEFAULT NULL COMMENT '审核时间',
    borrowed_at   DATETIME(6)  DEFAULT NULL COMMENT '借出时间',
    returned_at   DATETIME(6)  DEFAULT NULL COMMENT '归还时间',
    created_at    DATETIME(6)  NOT NULL COMMENT '申请时间',
    updated_at    DATETIME(6)  NOT NULL COMMENT '最后修改时间',
    version       BIGINT       NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    PRIMARY KEY (id),
    KEY idx_borrow_equipment (equipment_id),
    KEY idx_borrow_applicant (applicant_id),
    KEY idx_borrow_status (status),
    KEY idx_borrow_due (due_date),
    KEY idx_borrow_created (created_at),
    CONSTRAINT fk_borrow_equipment FOREIGN KEY (equipment_id) REFERENCES t_equipment (id),
    CONSTRAINT fk_borrow_applicant FOREIGN KEY (applicant_id) REFERENCES t_user (id),
    CONSTRAINT fk_borrow_reviewer FOREIGN KEY (reviewer_id) REFERENCES t_user (id),
    CONSTRAINT ck_borrow_quantity CHECK (quantity >= 1)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '物资借用申请';
