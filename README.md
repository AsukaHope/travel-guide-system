# 基于 Spring Boot 和 Vue 的旅游攻略系统


面向「攻略全生命周期」的旅游攻略系统：**结构化发布 → 多维检索 → 收藏评论 → 隐式反馈推荐 → 管理端审核**。

## 🌐 在线演示（GitHub Pages）

**👉 https://asukahope.github.io/travel-guide-system/**

> 这是前端**静态演示版**（部署在 `gh-pages` 分支）：内置真实后端导出的示例数据与纯前端模拟接口，**登录、推荐、搜索、收藏评论、发布攻略、管理员审核都能直接点着玩**，数据保存在你浏览器的 localStorage 中，无需部署后端。
> 体验账号：`demo / 123456`（普通用户，已预置行为数据可看个性化推荐）、`admin / admin123`（管理员）。
>
> 真实的前后端分离版本（Spring Boot + MySQL + Vue）请按下方「快速开始」在本机启动。

---

## 一、三个月阶段成果一览

| 阶段（任务书） | 时间节点 | 本仓库对应产出 |
|---|---|---|
| ① 完成开题 | 2027-01-10 前 | `docs/开题报告.md` |
| ② 系统分析和设计 | 2027-02-26 前 | `docs/需求规格说明书.md`、`docs/系统设计说明书.md`、`sql/` |
| ③ 初稿 | 2027-02-26 前 | 上述文档可直接作为论文需求/设计章节初稿 |
| ④ 编码和测试 | 2027-03-26 前 | `backend/`、`frontend/` 可运行 MVP |
| ⑤ 中期检查 | 2027-03-26 前 | 可运行演示 + 文档 + 数据库脚本 |

**MVP 已实现的功能：**

- 用户认证与权限：注册 / 登录 / JWT 鉴权 / 修改资料与密码 / 角色（用户、管理员）
- 景区：列表、详情（概况、开放时间、门票、交通、注意事项）、分类导航、特点标签筛选、后台维护
- 景区分类：地域 / 景区类型 / 适合人群 / 游玩季节 四个维度
- 特点标签：自然风光、人文历史、亲子游玩、摄影打卡、休闲度假、美食探店、徒步探险、网红夜景
- 攻略结构化发布：标题、目的地、关联景区、天数、季节、价位、预算区间、出行类型、时间段、标签、路线节点（名称/耗时/花费/贴士）、富文本正文
- 攻略浏览与搜索：关键词、目的地、景区、景区分类、标签、价位、时间段、季节、出行类型、天数、排序（最新/最热/收藏最多）、分页
- 不同价位参考攻略：经济型 / 舒适型 / 高端型
- 不同时间段参考攻略：一日游 / 周末游 / 长假游（配套季节、天数筛选）
- 收藏与评论：收藏/取消收藏、我的收藏、发表评论、评论列表、删除（作者或管理员）
- **个性化攻略推荐**：隐式反馈加权 → 标签偏好向量 → 余弦相似度 → 结合热度；冷启动回退热门；返回可解释的推荐理由
- 管理端：待审核攻略列表、审核通过/驳回、数据概览、评论管理（隐藏/恢复）、分类/标签/景区维护
- 其他：全局异常处理、参数校验、越权防护、Redis 热点攻略缓存（不可用时自动降级）

---

## 二、技术栈

| 端 | 技术 |
|---|---|
| 后端 | Java 21、Spring Boot 3.3.5、Spring Security 6、JWT（jjwt 0.12.6）、MyBatis-Plus 3.5.7、MySQL 8、Redis |
| 前端 | Vue 3.4（组合式 API）、Vue Router 4、Pinia 2、Element Plus 2.7、Axios 1、Vite 5 |
| 数据库 | MySQL 8.0，utf8mb4，共 11 张表 |

---

## 三、目录结构

```
travel-guide-system/
├── README.md
├── docs/
│   ├── 开题报告.md
│   ├── 需求规格说明书.md
│   ├── 系统设计说明书.md
│   ├── 测试报告.md              # 实际构建与 44 项接口冒烟测试结果
│   └── 接口契约.md              # 前后端开发契约（接口 + 数据模型）
├── scripts/
│   └── smoke-test.mjs           # 接口冒烟测试脚本（44 项断言）
├── sql/
│   ├── schema.sql               # 11 张表建表脚本（含外键、索引、注释）
│   └── data.sql                 # 分类/标签/景区等基础数据
├── backend/                     # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/travelguide/
│       │   ├── common/          # 统一响应、分页、异常处理
│       │   ├── config/          # Security、MyBatis-Plus、数据初始化
│       │   ├── controller/      # REST 接口
│       │   ├── dto/ vo/         # 请求/响应对象
│       │   ├── entity/          # 11 个实体
│       │   ├── mapper/          # MyBatis-Plus Mapper
│       │   ├── security/        # JWT 工具、过滤器、登录主体
│       │   └── service/         # 业务逻辑（含推荐模块）
│       └── resources/application.yml
└── frontend/                    # Vue 3 前端
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                 # 接口封装
        ├── layout/              # 主布局
        ├── router/              # 路由与守卫
        ├── stores/              # Pinia（用户登录态）
        ├── utils/               # 枚举映射
        └── views/               # 页面
```

---

## 四、快速开始

### 1. 准备数据库（MySQL 8）

```bash
mysql -uroot -p < sql/schema.sql
mysql -uroot -p < sql/data.sql
```

或使用 Navicat / DataGrip 依次执行这两个脚本。脚本会创建数据库 `travel_guide`、11 张表以及分类/标签/景区基础数据。

### 2. 配置并启动后端

修改 `backend/src/main/resources/application.yml` 中的数据库账号密码：

```yaml
spring:
  datasource:
    username: root
    password: 你的密码
```

然后启动（需要 JDK 21 与 Maven 3.9+）：

```bash
cd backend
mvn spring-boot:run
```

- 后端地址：`http://localhost:8080`
- 首次启动时 `DataInitializer` 会自动创建默认账号与示例攻略（幂等，可重复启动）
- Redis 为可选：本机没有启动 Redis 时，热点缓存会自动降级为直接查数据库，不影响功能

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

- 前端地址：`http://localhost:5173`
- 已配置 Vite 代理：`/api` → `http://localhost:8080`

### 4. 默认账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 演示用户 | `demo` | `123456` |

> 演示用户 `demo` 已预置少量收藏/浏览/评论行为，登录后首页「猜你喜欢」可直接看到个性化推荐与推荐理由。

---

## 五、个性化推荐设计（重点与难点）

采用**轻量、可解释、可落地**的方案，不引入深度学习或大规模分布式推荐：

1. **隐式反馈权重**：收藏 3、完整阅读 2、评论 2、普通浏览 1（同一攻略取最大权重）
2. **用户标签偏好向量**：用反馈过的攻略标签累计
3. **候选召回**：已发布、且用户尚未互动过的攻略
4. **内容相似度**：候选攻略标签向量与用户偏好向量的余弦相似度
5. **综合打分**：`score = 0.7 × 相似度 + 0.3 × 热度归一化`，热度 = 浏览量 + 收藏×3 + 评论×2
6. **冷启动**：未登录 / 无行为 / 无相似候选时，回退热门攻略
7. **可解释**：返回 `strategy`（PERSONALIZED / HOT）与 `reason`（如“根据你浏览、收藏过的【自然风光、摄影打卡】类攻略推荐”）

实现见 `backend/src/main/java/com/travelguide/service/RecommendService.java`，设计说明见 `docs/系统设计说明书.md`。

---

## 六、数据模型概览（11 张表）

| 表 | 说明 | 关系 |
|---|---|---|
| `sys_user` | 用户 | 1 → N `guide` |
| `category` | 景区分类（地域/类型/人群/季节） | 1 → N `scenic_spot` |
| `tag` | 特点标签 | M ↔ N（攻略、景区） |
| `scenic_spot` | 景区 | N ← 1 `category` |
| `scenic_spot_tag` | 景区-标签 | 中间表 |
| `guide` | 攻略 | N → 1 用户/景区；1 → N 路线节点 |
| `guide_tag` | 攻略-标签 | 中间表 |
| `route_node` | 路线节点 | N ← 1 `guide` |
| `favorite` | 收藏 | M ↔ N 用户↔攻略 |
| `browse_record` | 浏览行为（时长、完整阅读） | N ← 1 用户/攻略 |
| `comment` | 评论（支持一级回复） | N ← 1 用户/攻略 |

E-R 图、表结构说明、接口清单见 `docs/系统设计说明书.md` 与 `docs/接口契约.md`。

---

## 七、文档索引

- [`docs/开题报告.md`](docs/开题报告.md) —— 选题意义、文献综述、研究问题与边界、技术路线、推荐策略选型、可行性、进度安排
- [`docs/需求规格说明书.md`](docs/需求规格说明书.md) —— 角色、用例图、用例规约、功能需求、非功能需求、数据需求
- [`docs/系统设计说明书.md`](docs/系统设计说明书.md) —— 总体架构、E-R 图与表结构、接口设计、推荐算法设计、安全与测试设计
- [`docs/测试报告.md`](docs/测试报告.md) —— 实际测试环境、构建结果、44 项接口冒烟测试结果与局限说明
- [`docs/接口契约.md`](docs/接口契约.md) —— 前后端统一接口契约

### 如何运行冒烟测试

后端启动后（数据库为初始状态），在项目根目录执行：

```bash
node scripts/smoke-test.mjs
# 可用环境变量覆盖后端地址：API_BASE=http://127.0.0.1:8080 node scripts/smoke-test.mjs
```

---

## 八、后续可扩展（三个月之后）

- 富文本编辑器接入（当前为 HTML 文本域，可平滑替换为 wangEditor / TinyMCE）
- 图片上传（当前封面图为 URL；可接入对象存储）
- 消息通知（评论/审核结果）
- 推荐效果离线评估脚本（准确率/覆盖率/多样性）
- 协同过滤与内容相似度融合
- 部署到云服务器 / Docker Compose
