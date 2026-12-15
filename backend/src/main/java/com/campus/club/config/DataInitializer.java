package com.campus.club.config;

import com.campus.club.entity.BorrowRequest;
import com.campus.club.entity.BorrowStatus;
import com.campus.club.entity.Category;
import com.campus.club.entity.Equipment;
import com.campus.club.entity.EquipmentStatus;
import com.campus.club.entity.User;
import com.campus.club.repository.BorrowRequestRepository;
import com.campus.club.repository.CategoryRepository;
import com.campus.club.repository.EquipmentRepository;
import com.campus.club.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 演示数据初始化：数据库为空时自动生成一套账号、物资和借用申请。
 * 若已经存在用户（例如通过 sql/test-data.sql 导入），则跳过。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final EquipmentRepository equipmentRepository;
    private final BorrowRequestRepository borrowRequestRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           EquipmentRepository equipmentRepository,
                           BorrowRequestRepository borrowRequestRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.equipmentRepository = equipmentRepository;
        this.borrowRequestRepository = borrowRequestRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = user("tl", "陶磊", "13800000001", "ADMIN", 45);
        User zhangsan = user("zhangsan", "张三", "13800000002", "USER", 40);
        User lisi = user("lisi", "李四", "13800000003", "USER", 35);

        Category stage = category("舞台设备", "🎪", 1);
        Category sound = category("音响灯光", "🔊", 2);
        Category camera = category("摄影摄像", "📷", 3);
        Category sport = category("体育器材", "🏀", 4);
        Category volunteer = category("志愿服务", "🦺", 5);
        Category office = category("会议办公", "📋", 6);

        Equipment soundSet = equipment("双十五寸有源音响套装", sound, 6,
                "大学生活动中心 A103 物资库",
                "适合礼堂、操场等中大型活动的扩声，含两只全频音箱、功放与航空箱，需两人搬运。", 30);
        Equipment mic = equipment("无线手持麦克风", sound, 20,
                "大学生活动中心 A103 物资库",
                "一拖二无线麦克风，含 10 套接收器与 20 支手持麦，使用前请检查电池。", 28);
        Equipment parLight = equipment("LED 帕灯", stage, 24,
                "大学生活动中心 A104 灯光间",
                "可调色 LED 帕灯，适合舞台染色与氛围布置，含电源线与 DMX 串接线。", 25);
        Equipment truss = equipment("舞台桁架背景架", stage, 4,
                "大学生活动中心 A104 灯光间",
                "6 米 × 3 米背景桁架，需配合舞台配重使用，搭建前请填写搭建方案。", 22);
        Equipment cameraSet = equipment("单反相机套机", camera, 8,
                "团委办公室 201 器材柜",
                "含机身、标准变焦镜头、备用电池与 64G 存储卡，活动结束请及时导出并清空素材。", 20);
        Equipment gimbal = equipment("三轴手持稳定器", camera, 6,
                "团委办公室 201 器材柜",
                "适配手机与微单，适合跟拍宣传短视频，含手机夹与延长杆。", 18);
        Equipment table = equipment("折叠长桌", office, 40,
                "大学生活动中心 B105 仓库",
                "1.8 米折叠长桌，适用于招新市集、签到台与户外摊位，借用后请擦净归还。", 16);
        Equipment chair = equipment("折叠椅", office, 120,
                "大学生活动中心 B105 仓库",
                "黑色折叠椅，可叠放收纳，适合讲座、晚会观众席等场景。", 15);
        Equipment basketball = equipment("训练用篮球", sport, 30,
                "体育馆器材室",
                "7 号标准篮球，适合院系训练与趣味运动会使用，归还前请检查是否漏气。", 14);
        Equipment badminton = equipment("羽毛球拍套装", sport, 20,
                "体育馆器材室",
                "每套含 2 支球拍与拍套，适合社团内部友谊赛，请勿用于室外水泥场地。", 12);
        Equipment vest = equipment("志愿者马甲", volunteer, 60,
                "青年志愿者协会办公室",
                "红色志愿马甲，适合迎新、赛会与社区服务活动，按尺码整包借还。", 10);
        Equipment amplifier = equipment("移动扩音器", volunteer, 15,
                "青年志愿者协会办公室",
                "便携式扩音器，含腰挂、头戴麦克风与充电线，户外活动请提前充满电。", 8);
        Equipment carpet = equipment("舞台红毯", stage, 3,
                "大学生活动中心 A104 灯光间",
                "10 米红地毯，当前正在清洗维护，暂不外借。", EquipmentStatus.MAINTENANCE, 6);

        BorrowRequest r1 = request(soundSet, zhangsan, 2, "迎新晚会主舞台扩声", BorrowStatus.APPROVED,
                5, 1, "同意，请于活动前一天到物资库领取并试音。", 1, null, null);
        BorrowRequest r2 = request(cameraSet, lisi, 2, "社团纳新宣传拍摄", BorrowStatus.BORROWED,
                -2, 8, "已登记，请注意按期归还。", 7, 6, null);
        BorrowRequest r3 = request(table, zhangsan, 8, "社团招新市集摊位", BorrowStatus.BORROWED,
                3, 4, "同意，活动结束后请擦净桌面临时归还。", 4, 3, null);
        BorrowRequest r4 = request(mic, lisi, 4, "新生见面会主持", BorrowStatus.PENDING,
                6, 0, null, null, null, null);
        BorrowRequest r5 = request(vest, zhangsan, 15, "校园清扫志愿活动", BorrowStatus.RETURNED,
                -8, 20, "同意。", 19, 18, 9);
        BorrowRequest r6 = request(parLight, lisi, 6, "部门内部团建", BorrowStatus.REJECTED,
                7, 3, "该时段已有晚会占用灯光，建议改借小功率帕灯。", 3, null, null);
        BorrowRequest r7 = request(badminton, zhangsan, 4, "羽毛球友谊赛", BorrowStatus.CANCELLED,
                2, 2, null, null, null, null);
        BorrowRequest r8 = request(chair, lisi, 20, "社团文化节观众席", BorrowStatus.RETURNED,
                -10, 22, "同意，请按包清点。", 21, 20, 11);
        BorrowRequest r9 = request(gimbal, zhangsan, 1, "短视频拍摄", BorrowStatus.PENDING,
                4, 1, null, null, null, null);
        BorrowRequest r10 = request(truss, lisi, 1, "舞台背景搭建", BorrowStatus.APPROVED,
                2, 2, "同意，搭建方案已备案。", 1, null, null);
        BorrowRequest r11 = request(basketball, lisi, 10, "院系篮球训练赛", BorrowStatus.BORROWED,
                5, 6, "同意，训练结束后请清点数量。", 6, 5, null);
        BorrowRequest r12 = request(amplifier, zhangsan, 2, "社区志愿服务宣讲", BorrowStatus.PENDING,
                3, 0, null, null, null, null);

        // 保留引用，便于调试时查看初始化数据；业务计算全部来自数据库。
        System.out.println("Seeded equipment=" + equipmentRepository.count()
                + ", borrowRequests=" + borrowRequestRepository.count()
                + ", examples=" + r1.getId() + "," + r2.getId() + "," + r3.getId() + "," + r4.getId()
                + "," + r5.getId() + "," + r6.getId() + "," + r7.getId() + "," + r8.getId()
                + "," + r9.getId() + "," + r10.getId() + "," + r11.getId() + "," + r12.getId()
                + ", carpetStatus=" + carpet.getStatus().getLabel());
    }

    private User user(String username, String realName, String phone, String role, int daysAgo) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return userRepository.save(user);
    }

    private Category category(String name, String icon, int sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setSortOrder(sortOrder);
        return categoryRepository.save(category);
    }

    private Equipment equipment(String name, Category category, int totalStock, String location,
                                String description, int createdDaysAgo) {
        return equipment(name, category, totalStock, location, description,
                EquipmentStatus.AVAILABLE, createdDaysAgo);
    }

    private Equipment equipment(String name, Category category, int totalStock, String location,
                                String description, EquipmentStatus status, int createdDaysAgo) {
        Equipment equipment = new Equipment();
        equipment.setName(name);
        equipment.setCategory(category);
        equipment.setTotalStock(totalStock);
        equipment.setAvailableStock(totalStock);
        equipment.setLocation(location);
        equipment.setDescription(description);
        equipment.setStatus(status);
        equipment.setCreatedAt(LocalDateTime.now().minusDays(createdDaysAgo));
        return equipmentRepository.save(equipment);
    }

    private BorrowRequest request(Equipment equipment, User applicant, int quantity, String purpose,
                                  BorrowStatus status, int dueOffsetDays, int createdDaysAgo,
                                  String remark, Integer reviewedDaysAgo, Integer borrowedDaysAgo,
                                  Integer returnedDaysAgo) {
        LocalDateTime now = LocalDateTime.now();
        BorrowRequest request = new BorrowRequest();
        request.setEquipment(equipment);
        request.setApplicant(applicant);
        request.setQuantity(quantity);
        request.setPurpose(purpose);
        request.setDueDate(LocalDate.now().plusDays(dueOffsetDays));
        request.setStatus(status);
        request.setCreatedAt(now.minusDays(createdDaysAgo));
        request.setUpdatedAt(now);
        if (remark != null) {
            request.setReviewRemark(remark);
        }
        if (reviewedDaysAgo != null) {
            request.setReviewer(adminUser());
            request.setReviewedAt(now.minusDays(reviewedDaysAgo));
        }
        if (borrowedDaysAgo != null) {
            request.setBorrowedAt(now.minusDays(borrowedDaysAgo));
        }
        if (returnedDaysAgo != null) {
            request.setReturnedAt(now.minusDays(returnedDaysAgo));
        }
        if (status == BorrowStatus.APPROVED || status == BorrowStatus.BORROWED) {
            equipment.setAvailableStock(equipment.getAvailableStock() - quantity);
            equipmentRepository.save(equipment);
        }
        return borrowRequestRepository.save(request);
    }

    private User adminUser() {
        return userRepository.findByUsername("tl").orElseThrow();
    }
}
