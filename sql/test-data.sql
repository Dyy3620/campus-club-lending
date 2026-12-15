-- =====================================================================
--  社团物资驿站 —— 演示数据
--  依赖：先执行 schema.sql
--  执行方式：mysql -u root -p campus_club_lending < sql/test-data.sql
--
--  所有账号的登录密码均为：123456
--  管理员 tl（陶磊），普通用户 zhangsan（张三）、lisi（李四）
-- =====================================================================

USE campus_club_lending;

-- ---------------------------------------------------------------------
-- 用户（密码 123456 的 BCrypt 散列）
-- ---------------------------------------------------------------------
INSERT INTO t_user (id, username, password, real_name, phone, role, created_at)
VALUES (1, 'tl', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '陶磊', '13800000001', 'ADMIN', NOW() - INTERVAL 45 DAY),
       (2, 'zhangsan', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '张三', '13800000002', 'USER', NOW() - INTERVAL 40 DAY),
       (3, 'lisi', '$2a$10$AMPM6ZSCQnq.5NXFTwZXZuGiw6Bz7BKmrOeyY8wfh7.NToQLPYvjG', '李四', '13800000003', 'USER', NOW() - INTERVAL 35 DAY);

-- ---------------------------------------------------------------------
-- 物资分类
-- ---------------------------------------------------------------------
INSERT INTO t_category (id, name, icon, sort_order)
VALUES (1, '舞台设备', '🎪', 1),
       (2, '音响灯光', '🔊', 2),
       (3, '摄影摄像', '📷', 3),
       (4, '体育器材', '🏀', 4),
       (5, '志愿服务', '🦺', 5),
       (6, '会议办公', '📋', 6);

-- ---------------------------------------------------------------------
-- 社团物资
-- ---------------------------------------------------------------------
INSERT INTO t_equipment (id, name, category_id, description, location, total_stock, available_stock,
                         status, version, created_at, updated_at)
VALUES
(1, '双十五寸有源音响套装', 2,
 '适合礼堂、操场等中大型活动的扩声，含两只全频音箱、功放与航空箱，需两人搬运。',
 '大学生活动中心 A103 物资库', 6, 4, 'AVAILABLE', 0, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 1 DAY),
(2, '无线手持麦克风', 2,
 '一拖二无线麦克风，含 10 套接收器与 20 支手持麦，使用前请检查电池。',
 '大学生活动中心 A103 物资库', 20, 20, 'AVAILABLE', 0, NOW() - INTERVAL 28 DAY, NOW() - INTERVAL 1 DAY),
(3, 'LED 帕灯', 1,
 '可调色 LED 帕灯，适合舞台染色与氛围布置，含电源线与 DMX 串接线。',
 '大学生活动中心 A104 灯光间', 24, 24, 'AVAILABLE', 0, NOW() - INTERVAL 25 DAY, NOW() - INTERVAL 1 DAY),
(4, '舞台桁架背景架', 1,
 '6 米 × 3 米背景桁架，需配合舞台配重使用，搭建前请填写搭建方案。',
 '大学生活动中心 A104 灯光间', 4, 3, 'AVAILABLE', 0, NOW() - INTERVAL 22 DAY, NOW() - INTERVAL 1 DAY),
(5, '单反相机套机', 3,
 '含机身、标准变焦镜头、备用电池与 64G 存储卡，活动结束请及时导出并清空素材。',
 '团委办公室 201 器材柜', 8, 6, 'AVAILABLE', 0, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 1 DAY),
(6, '三轴手持稳定器', 3,
 '适配手机与微单，适合跟拍宣传短视频，含手机夹与延长杆。',
 '团委办公室 201 器材柜', 6, 6, 'AVAILABLE', 0, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 1 DAY),
(7, '折叠长桌', 6,
 '1.8 米折叠长桌，适用于招新市集、签到台与户外摊位，借用后请擦净归还。',
 '大学生活动中心 B105 仓库', 40, 32, 'AVAILABLE', 0, NOW() - INTERVAL 16 DAY, NOW() - INTERVAL 1 DAY),
(8, '折叠椅', 6,
 '黑色折叠椅，可叠放收纳，适合讲座、晚会观众席等场景。',
 '大学生活动中心 B105 仓库', 120, 120, 'AVAILABLE', 0, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 1 DAY),
(9, '训练用篮球', 4,
 '7 号标准篮球，适合院系训练与趣味运动会使用，归还前请检查是否漏气。',
 '体育馆器材室', 30, 20, 'AVAILABLE', 0, NOW() - INTERVAL 14 DAY, NOW() - INTERVAL 1 DAY),
(10, '羽毛球拍套装', 4,
 '每套含 2 支球拍与拍套，适合社团内部友谊赛，请勿用于室外水泥场地。',
 '体育馆器材室', 20, 20, 'AVAILABLE', 0, NOW() - INTERVAL 12 DAY, NOW() - INTERVAL 1 DAY),
(11, '志愿者马甲', 5,
 '红色志愿马甲，适合迎新、赛会与社区服务活动，按尺码整包借还。',
 '青年志愿者协会办公室', 60, 60, 'AVAILABLE', 0, NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 1 DAY),
(12, '移动扩音器', 5,
 '便携式扩音器，含腰挂、头戴麦克风与充电线，户外活动请提前充满电。',
 '青年志愿者协会办公室', 15, 15, 'AVAILABLE', 0, NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 1 DAY),
(13, '舞台红毯', 1,
 '10 米红地毯，当前正在清洗维护，暂不外借。',
 '大学生活动中心 A104 灯光间', 3, 3, 'MAINTENANCE', 0, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 1 DAY);

-- ---------------------------------------------------------------------
-- 借用申请（覆盖待审核、通过、拒绝、借用中、已归还、已取消与逾期）
-- ---------------------------------------------------------------------
INSERT INTO t_borrow_request (id, equipment_id, applicant_id, quantity, purpose, due_date, status,
                              reviewer_id, review_remark, reviewed_at, borrowed_at, returned_at,
                              created_at, updated_at, version)
VALUES
(1, 1, 2, 2, '迎新晚会主舞台扩声', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'APPROVED',
 1, '同意，请于活动前一天到物资库领取并试音。', NOW() - INTERVAL 1 DAY, NULL, NULL,
 NOW() - INTERVAL 1 DAY, NOW(), 0),
(2, 5, 3, 2, '社团纳新宣传拍摄', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'BORROWED',
 1, '已登记，请注意按期归还。', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 6 DAY, NULL,
 NOW() - INTERVAL 8 DAY, NOW(), 0),
(3, 7, 2, 8, '社团招新市集摊位', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'BORROWED',
 1, '同意，活动结束后请擦净桌面临时归还。', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 3 DAY, NULL,
 NOW() - INTERVAL 4 DAY, NOW(), 0),
(4, 2, 3, 4, '新生见面会主持', DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'PENDING',
 NULL, NULL, NULL, NULL, NULL,
 NOW(), NOW(), 0),
(5, 11, 2, 15, '校园清扫志愿活动', DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'RETURNED',
 1, '同意。', NOW() - INTERVAL 19 DAY, NOW() - INTERVAL 18 DAY, NOW() - INTERVAL 9 DAY,
 NOW() - INTERVAL 20 DAY, NOW(), 0),
(6, 3, 3, 6, '部门内部团建', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'REJECTED',
 1, '该时段已有晚会占用灯光，建议改借小功率帕灯。', NOW() - INTERVAL 3 DAY, NULL, NULL,
 NOW() - INTERVAL 3 DAY, NOW(), 0),
(7, 10, 2, 4, '羽毛球友谊赛', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'CANCELLED',
 NULL, NULL, NULL, NULL, NULL,
 NOW() - INTERVAL 2 DAY, NOW(), 0),
(8, 8, 3, 20, '社团文化节观众席', DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'RETURNED',
 1, '同意，请按包清点。', NOW() - INTERVAL 21 DAY, NOW() - INTERVAL 20 DAY, NOW() - INTERVAL 11 DAY,
 NOW() - INTERVAL 22 DAY, NOW(), 0),
(9, 6, 2, 1, '短视频拍摄', DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'PENDING',
 NULL, NULL, NULL, NULL, NULL,
 NOW() - INTERVAL 1 DAY, NOW(), 0),
(10, 4, 3, 1, '舞台背景搭建', DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'APPROVED',
 1, '同意，搭建方案已备案。', NOW() - INTERVAL 1 DAY, NULL, NULL,
 NOW() - INTERVAL 2 DAY, NOW(), 0),
(11, 9, 3, 10, '院系篮球训练赛', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'BORROWED',
 1, '同意，训练结束后请清点数量。', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 5 DAY, NULL,
 NOW() - INTERVAL 6 DAY, NOW(), 0),
(12, 12, 2, 2, '社区志愿服务宣讲', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'PENDING',
 NULL, NULL, NULL, NULL, NULL,
 NOW(), NOW(), 0);
