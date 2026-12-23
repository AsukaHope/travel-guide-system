# 旅迹 · 旅游攻略系统前端

毕业设计《基于 Spring Boot 和 Vue 的旅游攻略系统》的可运行 Vue 3 前端（三个月 MVP）。

- 技术栈：Vue 3.4（组合式 API `<script setup>`，纯 JavaScript）+ Vite 5 + Vue Router 4 + Pinia 2 + Element Plus 2.7 + Axios 1
- 风格：清爽青绿的旅游攻略社区风格；不依赖任何外网图片、CDN 字体或外部脚本
- 接口：严格遵循 [接口契约](../docs/接口契约.md)，开发环境通过 Vite 将 `/api` 代理到 `http://localhost:8080`

## 一、启动步骤

> 请先启动后端，再启动前端。

1. 启动 MySQL、Redis，并启动 Spring Boot 后端（默认 `http://localhost:8080`）。
2. 进入前端目录并安装依赖、启动开发服务器：

```bash
cd frontend
npm install
npm run dev
```

3. 浏览器打开 <http://localhost:5173>。

要求：Node.js ≥ 18（推荐 20 LTS 及以上）与 npm。首次 `npm install` 需要访问 npm 仓库或可用的镜像源。

其他脚本：

```bash
npm run build     # 生产构建，产物在 dist/
npm run preview   # 本地预览构建产物
```

Vite 配置见 `vite.config.js`：端口 `5173`，`/api` → `http://localhost:8080`（`changeOrigin: true`）。Axios 实例的 `baseURL` 为 `/api`，因此生产部署时把 `dist/` 交给后端同域托管或由 Nginx 反向代理 `/api` 即可，无需改动代码。

## 二、默认账号（由后端 DataInitializer 创建）

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 演示用户 | `demo` | `123456` |

登录页提供「一键填入」演示账号按钮。管理员登录后默认进入管理后台，普通用户进入首页。

## 三、页面与功能

| 路由 | 页面 | 功能 |
|---|---|---|
| `/` | Home | 欢迎横幅与搜索（跳转攻略列表并带 `keyword`）、猜你喜欢（推荐理由）、热门攻略、热门景区、分类/标签快捷入口 |
| `/guides` | GuideList | 关键词、目的地、景区分类、标签、价位、时间段、季节、出行类型筛选，排序（最新/最热/收藏最多），分页；筛选条件同步到 URL |
| `/guide/:id` | GuideDetail | 标题/作者/封面、`v-html` 正文（渲染前轻量清洗）、标签、时间线路线节点、收藏/取消收藏、评论与一级回复、删除自己的评论；停留 15 秒或离开时上报浏览行为（未登录跳过） |
| `/guide/new`、`/guide/edit/:id` | GuideEdit | 发布/编辑攻略（共用）；景区下拉取前 100 个、标签多选、动态路线节点（`seq` 自动生成）、正文 HTML 编辑与预览；提交后提示「提交成功，等待管理员审核」并跳转我的攻略 |
| `/scenic`、`/scenic/:id` | ScenicList / ScenicDetail | 景区搜索与筛选、景区详情（开放时间/门票/交通/注意事项）、相关攻略 |
| `/login`、`/register` | Login / Register | ElForm 校验（用户名≥3、密码≥6 等），注册后自动登录 |
| `/profile` | Profile | 个人资料编辑（昵称/邮箱/手机/头像）与修改密码 |
| `/favorites` | MyFavorites | 我的收藏（分页、取消收藏） |
| `/my-guides` | MyGuides | 我发布的攻略、审核状态（PENDING 待审核 / PUBLISHED 已发布 / REJECTED 已驳回）、编辑、删除 |
| `/admin` | AdminDashboard | 6 个统计卡片（用户/攻略/待审核/已发布/评论/景区）、待审核提醒、快捷入口 |
| `/admin/audit` | AdminAudit | 攻略审核，默认「待审核」，可按状态筛选、查看详情、通过、驳回（确认） |
| `/admin/manage` | AdminManage | 评论管理（隐藏/恢复正常状态、分页）、分类增删改、标签增删改 |
| `*` | NotFound | 404 |

路由守卫：`requiresAuth` 未登录跳转 `/login?redirect=...`；`requiresAdmin` 校验 `role === 'ADMIN'`，无权限时提示并回到首页；已登录访问登录/注册页会回到首页。

## 四、目录结构

```
frontend/
├─ index.html
├─ package.json
├─ vite.config.js
├─ .gitignore
├─ README.md
└─ src/
   ├─ main.js                # 创建应用：pinia、router、ElementPlus(zhCn)、全局样式
   ├─ App.vue                # <router-view />
   ├─ api/                   # 按契约封装的接口（auth/user/category/tag/scenic/guide/recommend/admin/request）
   ├─ components/            # GuideCard、ScenicCard、CoverImage、LoadingCards、AdminNav、AuthShell
   ├─ layout/                # MainLayout（顶部导航 + 页脚 + 嵌套子路由）
   ├─ router/index.js        # 路由表 + 全局前置守卫
   ├─ stores/user.js         # Pinia：token / user / isLogin / isAdmin / loginAction / registerAction / fetchMe / logout
   ├─ styles/global.css      # 主题变量、基础排版、卡片、容器、富文本样式等
   ├─ utils/                 # enums.js（枚举映射与选项）、format.js、cover.js、sanitize.js、params.js
   └─ views/                 # 各页面
```

## 五、实现说明

- **登录态**：登录成功把 JWT 写入 `localStorage.tg_token`，用户信息写入 `localStorage.tg_user`；请求拦截器自动附加 `Authorization: Bearer <token>`。
- **统一响应**：响应拦截器解析 `{ code, message, data }`，`code === 200` 时只返回 `data`；其他 code 用 `ElMessage.error` 提示并 reject；HTTP 401（非登录/注册接口）会清空登录态并整页跳转 `/login?redirect=...`。
- **字段对齐契约**：如 `favoriteCount`、`commentCount`、`scenicSpotName`、`budgetLevel`、`timeType`、`favorited`、`routeNodes`、`authorNickname`、`tags: [{ id, name }]`、分页 `{ records, total, page, size, pages }`。评论、管理端等契约未细化到字段的返回值做了兼容性归一化（例如昵称/头像字段的多种可能）。
- **枚举**：所有取值与中文文案集中在 `src/utils/enums.js`，同时导出 label 函数与下拉选项数组。
- **封面图**：`coverImage` 为空或图片加载失败时，用「渐变 + emoji」占位（同一 seed 结果稳定），不依赖外网图片。头像图片加载失败或未填写时回退为昵称首字。
- **浏览行为上报**：进入详情后在本地计时；停留满 15 秒上报 `{ duration, isFullRead: true }`；提前离开或关闭页面时上报 `{ duration, isFullRead: false }`。每次进入最多上报一次，未登录不请求。上报失败不会打断阅读。
- **富文本**：正文按契约以 `v-html` 渲染；渲染前用 `src/utils/sanitize.js`（基于浏览器 DOMParser）移除脚本、内联事件属性与危险 URL 协议，预览同样经过清洗。正文编辑区目前为支持 HTML 的 textarea，后续可无缝替换为富文本编辑器。
- **管理后台**：评论管理支持隐藏/恢复评论；分类、标签支持新增、编辑、删除。`src/api/scenic.js` 已封装景区增删改接口，当前版本未在管理界面中开放景区维护（景区数据可由后端初始化或后续扩展）。
- **响应式**：顶部导航、卡片网格、筛选区、详情两栏、后台表格在窄屏下均有适配（横向滚动或堆叠）。
- **主题色**：主色 `#16a085`（辅以 `#1abc9c` 亮青与 `#ff7a45` 暖橙），已覆盖 Element Plus 的 `--el-color-primary` 系列变量。

## 六、常见问题

- **接口 404 / 跨域**：确认后端已启动在 `8080` 且接口前缀为 `/api`；前端只请求相对路径 `/api/...`，由 Vite 代理转发。
- **提示「无法连接服务器，请确认后端服务已启动」**：后端未启动或端口不一致。
- **页面刷新后登录失效**：JWT 过期或后端重启导致密钥变化；重新登录即可。
- **5173 端口被占用**：关闭占用端口的进程，或修改 `vite.config.js` 中的 `server.port` 后访问新端口。

---

## GitHub Pages 静态演示版（可选）

构建前端静态演示版（内置模拟数据，不需要后端）：

- PowerShell: `='true'; npm run build`
- Bash: `VITE_DEMO=true npm run build`

构建产物在 `dist/`，已发布到仓库的 `gh-pages` 分支：https://asukahope.github.io/travel-guide-system/
