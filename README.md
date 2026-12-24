# 社团物资驿站（Campus Club Lending）

> 一个面向高校社团的物资借用与归还平台：把音响、相机、折叠桌椅、志愿马甲等物资集中登记，在线申请、审核、借出、归还，库存与状态每一步都有记录。

远程仓库：<https://github.com/Dyy3620/campus-club-lending>

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![Vue](https://img.shields.io/badge/Vue-3.5-42B883)
![Vite](https://img.shields.io/badge/Vite-8.4-646CFF)

## 一、项目简介

社团活动经常需要临时借用音响、灯光、摄影器材、桌椅和志愿者物资，但依靠微信群接龙、纸质登记本很容易出现“谁借走了”“还剩几件”“什么时候还”说不清的问题。

**社团物资驿站**将物资台账、借用申请、审核、借出、归还和逾期提醒集中到一个平台：

- 普通用户：注册登录、浏览物资、按分类/关键词/可借状态筛选、提交借用申请、查看进度、取消未领用的申请。
- 管理员：维护物资分类与库存、审核借用申请、登记借出与归还、查看运营数据看板。
- 库存规则：审核通过才预占库存；取消已通过申请或归还物资时自动释放库存。

本项目为《JavaEE 企业级开发》期末考试（考查课）项目，采用**前后端分离**架构，按 `backend/`、`frontend/`、`sql/` 组织。

## 二、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.1.3、Java 21、Spring Web、Spring Data JPA、Jakarta Validation、Spring Security Crypto（BCrypt） |
| 认证授权 | 轻量 JWT（HMAC-SHA256）+ 拦截器；用户/管理员两级角色 |
| 数据库 | MySQL 8.0.44（utf8mb4），H2 用于演示/测试兜底 |
| 构建 | Maven 3.9.9 |
| 前端 | Vue 3.5、Vue Router 5、Vite 8、Element Plus、Axios、ECharts 6 |
| 工具 | Git、GitHub、Playwright（本地页面自测） |

> **版本说明**：试卷要求写的是 Spring Boot 4.1.11，但 Maven 中央仓库当前没有 4.1.11，4.1.x 系列最新版本为 4.1.4。本项目采用 Spring Boot 4.1.3，仍满足“Spring Boot 4.x + Java 21 + MySQL 8 + Maven”的硬性技术栈要求。

## 三、核心功能

1. **用户注册 / 登录 / JWT 鉴权**
   - 注册时校验账号格式、手机号、两次密码一致性；
   - 密码 BCrypt 散列入库；
   - 登录返回 JWT，前端存入 `localStorage` 并通过 Axios 拦截器自动携带；
   - `/api/admin/**` 接口强制 ADMIN 角色，越权返回 403。
2. **物资台账**
   - 管理员新增、编辑、删除物资；
   - 维护分类、库存总数、可借数量、状态（可借用 / 维护中 / 已停用）；
   - 有借用记录的物资不允许物理删除，可改为“已停用”。
3. **物资大厅**
   - 关键词 + 分类 + 状态 + 仅看可借组合筛选；
   - 后端分页，前端分页器联动；
   - 列表卡片显示实时可借库存、存放地点与状态。
4. **完整借用闭环**
   - 用户提交申请（数量、用途、归还日期）；
   - 管理员审核通过/拒绝；通过后立即预占库存；
   - 管理员登记借出；
   - 管理员登记归还，库存自动释放；
   - 用户可取消待审核或待领用申请；
   - 超过归还日期的借用中申请自动标记“逾期 N 天”。
5. **我的借用**
   - 按状态筛选和历史分页；
   - 展示审核意见、归还日期、逾期情况。
6. **运营看板**
   - 物资分类占比、近 6 个月申请趋势、申请状态分布、借用热度 TOP5；
   - 指标卡：在册物资、库存总量、当前可借、待审核、待领用、借用中、逾期数量。

### 进阶加分项对应

| 加分方向 | 本项目实现 |
| --- | --- |
| RBAC 多角色权限与安全鉴权 | JWT 拦截器区分 USER/ADMIN，管理员接口防越权 |
| 高级多条件搜索与后端分页 | 关键词、分类、状态、可借筛选 + Spring Data 分页 |
| 数据可视化统计看板 | ECharts 四个图表 + 指标卡 |
| 特色业务创新 | 借用状态机 + 库存预占/释放 + 逾期计算 |
| 自动化测试 | 7 个 JUnit 5 单元测试（JWT、库存、审核、归还、取消、越权） |

## 四、工程结构

```text
campus-club-lending/
├── backend/                              # Spring Boot REST 后端
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/campus/club/
│       │   ├── common/                   # JWT、统一响应、分页、登录上下文
│       │   ├── config/                   # CORS、拦截器、演示数据初始化
│       │   ├── controller/               # REST 控制器与全局异常处理
│       │   ├── service/                  # 用户、物资、借用、统计业务
│       │   ├── repository/               # Spring Data JPA
│       │   ├── entity/                   # User/Category/Equipment/BorrowRequest
│       │   └── dto/                      # 请求与响应对象
│       └── main/resources/application*.yml
├── frontend/                             # Vue 3 + Vite 前端
│   ├── src/
│   │   ├── views/                        # 首页、大厅、详情、登录注册、我的借用
│   │   ├── views/admin/                  # 看板、物资管理、借用审核
│   │   ├── layouts/                      # 前台与后台布局
│   │   ├── components/                   # 物资卡片、认证外壳
│   │   ├── api/                          # Axios 与接口封装
│   │   ├── router/                       # 路由与登录/管理员守卫
│   │   └── store/                        # 本地登录状态
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── schema.sql                        # 建库建表
│   └── test-data.sql                     # 演示数据
├── docs/                                 # 实验报告、截图、架构图
├── run.cmd                               # Windows 一键启动
├── start-mysql.cmd                       # 单独启动 MySQL
├── stop-all.cmd                          # 停止后端/前端/MySQL
└── README.md
```

## 五、架构图

```mermaid
flowchart LR
    A["浏览器<br/>Vue 3 + Element Plus"] -->|"/api 请求 + JWT"| B["Vite / Axios 代理"]
    B --> C["Spring Boot 4 后端"]
    C --> D["JWT 拦截器 / RBAC"]
    D --> E["Controller"]
    E --> F["Service 业务层"]
    F --> G["Repository (JPA)"]
    G --> H[("MySQL 8")]
    C --> I["统计聚合"]
    I --> H
```

## 六、数据库设计

| 表 | 作用 | 关键字段 |
| --- | --- | --- |
| `t_user` | 用户与角色 | `username`、`password`(BCrypt)、`real_name`、`phone`、`role` |
| `t_category` | 物资分类 | `name`、`icon`、`sort_order` |
| `t_equipment` | 物资台账（核心） | `name`、`category_id`、`total_stock`、`available_stock`、`status`、`version` |
| `t_borrow_request` | 借用申请（核心流转） | `equipment_id`、`applicant_id`、`quantity`、`due_date`、`status`、`reviewer_id`、`borrowed_at`、`returned_at` |

状态流转：

```text
PENDING（待审核） ──通过──> APPROVED（待领用） ──借出──> BORROWED（借用中） ──归还──> RETURNED
   │                              │
   ├──拒绝──> REJECTED            └──取消──> CANCELLED（释放预占库存）
   └──取消──> CANCELLED
```

> `BORROWED` 且 `due_date < 今天` 时，接口会计算 `overdue=true` 与逾期天数，不额外改库。

## 七、启动方式

### 0. 环境要求

- JDK 21
- Maven 3.9+
- MySQL 8.0+
- Node.js 20+（推荐 22/24）与 npm

本机工具链位于 `D:\2\.toolchain`（JDK 21、Maven 3.9.9、MySQL 8.0.44），`run.cmd` 会自动识别；Linux/macOS 按下面手动步骤执行。

### 1. 初始化数据库

```sql
mysql -u root -p123456 < sql/schema.sql
mysql -u root -p123456 < sql/test-data.sql
```

也可只执行 `schema.sql`，后端首次启动会由 `DataInitializer` 在空库中生成演示数据。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
# 或者
mvn -DskipTests package
java -jar target/campus-club-lending.jar
```

后端地址：<http://localhost:8080>，健康检查：`GET /api/health`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：<http://localhost:5173>，Vite 会把 `/api` 代理到 `http://127.0.0.1:8080`。

### 4. Windows 一键启动

双击根目录 `run.cmd`：自动启动 MySQL → 检查/导入数据库 → 启动后端 → 启动 Vite → 打开浏览器。  
需要停止时双击 `stop-all.cmd`。

若 MySQL 不可用，`run.cmd` 会自动切换 Spring `demo` profile（H2 内存库），页面功能一致但重启后数据重置。后端也可以手动以演示模式启动：

```bash
java -jar target/campus-club-lending.jar --spring.profiles.active=demo
```

### 5. 默认账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `tl` | `123456` | ADMIN | 管理员，物资管理/审核/归还 |
| `zhangsan` | `123456` | USER | 普通用户，可申请借用 |
| `lisi` | `123456` | USER | 普通用户，可申请借用 |

## 八、接口一览

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 注册并返回 JWT |
| POST | `/api/auth/login` | 公开 | 登录并返回 JWT |
| GET | `/api/auth/me` | 登录 | 当前用户 |
| GET | `/api/equipment` | 公开 | 物资筛选 + 后端分页 |
| GET | `/api/equipment/latest` | 公开 | 首页最新可借物资 |
| GET | `/api/equipment/{id}` | 公开 | 物资详情 |
| GET | `/api/categories` | 公开 | 分类列表 |
| GET | `/api/stats/overview` | 公开 | 运营看板数据 |
| POST | `/api/borrow-requests` | 登录 | 提交借用申请 |
| GET | `/api/borrow-requests/my` | 登录 | 我的申请（状态 + 分页） |
| PUT | `/api/borrow-requests/{id}/cancel` | 本人/管理员 | 取消并释放预占库存 |
| GET | `/api/admin/equipment` | ADMIN | 物资管理列表 |
| POST/PUT/DELETE | `/api/admin/equipment[/{id}]` | ADMIN | 物资增删改 |
| GET | `/api/admin/borrow-requests` | ADMIN | 全部借用申请 |
| PUT | `/api/admin/borrow-requests/{id}/review` | ADMIN | 审核通过/拒绝 |
| PUT | `/api/admin/borrow-requests/{id}/pickup` | ADMIN | 登记借出 |
| PUT | `/api/admin/borrow-requests/{id}/return` | ADMIN | 登记归还 |

## 九、测试

```bash
cd backend
mvn test
```

当前测试覆盖：

- JWT 生成/解析/篡改校验；
- 审核通过预占库存并记录审核人；
- 归还后库存恢复；
- 取消已通过申请释放库存；
- 普通用户无法调用审核逻辑。

## 十、实验报告与截图

- 实验报告（Word）：[docs/实验报告-社团物资驿站-2026-12-23-v10-最终版.docx](docs/实验报告-社团物资驿站-2026-12-23-v10-最终版.docx)
- 实验报告（PDF）：[docs/实验报告-社团物资驿站-2026-12-23-v10-最终版.pdf](docs/实验报告-社团物资驿站-2026-12-23-v10-最终版.pdf)
- 报告截图与验证材料：[docs/screenshots/report-2026-12-23/](docs/screenshots/report-2026-12-23/)
- 架构图：[docs/screenshots/architecture.png](docs/screenshots/architecture.png)
- 功能截图：[docs/screenshots/](docs/screenshots/)
- 答辩提纲：[docs/答辩演示提纲.md](docs/答辩演示提纲.md)
- 远程仓库：<https://github.com/Dyy3620/campus-club-lending>

## 十一、已知说明

1. 本项目课程考查重点为业务闭环和工程规范，JWT 密钥、数据库密码使用课程演示配置，生产环境应改为环境变量/密钥管理。
2. 试卷中的 Spring Boot 4.1.11 尚未发布；本项目使用 Spring Boot 4.1.3，当前 4.1.x 最新版为 4.1.4（见上方版本说明）。
3. 前端构建体积主要来自 Element Plus 与 ECharts，演示环境不受影响；后续可按路由进一步拆包。
