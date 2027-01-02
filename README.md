<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">铸基 Foundry Boot v1.0.0</h1>
<h4 align="center">基于 Spring Boot 与 Apache Shiro 的多语言企业级管理后台脚手架</h4>

## 系统截图

> 以下图片均为本地真实运行环境截图（Bootstrap 5.3.9 / Font Awesome 6.7.2，管理后台为默认浅色主题），原始文件位于 `docs/images/`，每张图下方附对应页面说明。

<p align="center">
  <img src="docs/images/admin-dashboard-light.png" alt="管理后台首页 · 浅色主题" width="92%">
</p>
<p align="center">管理后台首页 · 干净浅色主题（默认）</p>

<p align="center">
  <img src="docs/images/admin-dashboard-dark.png" alt="管理后台首页 · 深色主题" width="45%">
  <img src="docs/images/admin-topnav-light.png" alt="顶部横向菜单模式" width="45%">
</p>
<p align="center">深色科技风主题（顶栏太阳按钮切换） / 顶部横向菜单模式</p>

<p align="center">
  <img src="docs/images/admin-login.png" alt="后台登录页" width="45%">
  <img src="docs/images/admin-users.png" alt="用户管理列表" width="45%">
</p>
<p align="center">后台登录页 / 用户管理列表</p>

<p align="center">
  <img src="docs/images/admin-dict.png" alt="字典管理" width="45%">
  <img src="docs/images/admin-server.png" alt="服务监控" width="45%">
</p>
<p align="center">字典管理 / 服务监控</p>

<p align="center">
  <img src="docs/images/admin-menu.png" alt="菜单管理" width="45%">
  <img src="docs/images/admin-profile.png" alt="个人资料" width="45%">
</p>
<p align="center">菜单管理 / 个人资料</p>

## 系统简介

铸基（Foundry Boot）是一套面向二次开发的**管理后台脚手架**，基于 Spring Boot 4.2.1 构建，内置用户、角色、部门、菜单、字典、参数、通知公告、登录与操作日志、在线会话与系统监控等基础能力，提供细粒度权限控制、数据范围隔离与完整的多语言支持。

仓库仅包含后台管理端，业务模块可按脚手架约定直接扩展。

## 近期更新（2027-01-01）

| 类别 | 更新内容 |
|------|----------|
| 运行时 | 保持 **JDK 21 LTS**（虚拟线程），与 `foundry` 一致；`bastion-boot` 使用 JDK 25 LTS |
| 前端 A 层 | jQuery 3.8.0、jQuery Validation 1.22.1、Layui 2.14.0、bootstrap-table 1.28.0、ECharts 6.1.0、Summernote 0.10.2、Select2 4.2.0 |
| 前端 B 层 | Bootstrap 3.4.1 → **5.3.9**、Font Awesome 4.7.0 → **6.7.2 LTS**，模板/JS/CSS 批量迁移 `data-bs-*` 与 BS5 类名，图标选择器升级为 1390 个 FA6 图标 |
| 兼容层 | 新增 `bootstrap3-compat.css` 与 `bootstrap5-bridge.js`，修复登录左右分栏、表单栅格、侧栏菜单折叠、顶部横向菜单与 tab 栏重叠等布局问题；`bootstrap5-bridge.js` 1.2.0 将 bootstrap-table 1.28 默认的 Bootstrap Icons 工具栏按钮改为 Font Awesome 6，`bootstrap3-compat.css` 补齐 262 条 glyphicon 内容定义，修复表格树工具栏等残留图标空白 |
| 后端 | Lombok 统一 **1.18.48**，POJO 全面 `@Data`、日志全面 `@Slf4j`；**MyBatis-Plus 3.5.19** 分页全面替换 PageHelper，全部业务 Mapper 继承 `BaseMapper`，单主键实体补 `@TableId` |
| 多语言 | 修复 28 处 `th:text` 写在容器标签上覆盖子元素的问题（其中 21 处使列表页搜索条件的 `input` / `select` 被替换成纯文本），恢复筛选控件与错误页按钮显示 |
| 界面主题 | 管理后台精简为**两套主题**：干净浅色（默认）+ 现有深色科技风；顶栏新增月亮/太阳按钮一键切换并持久化（`localStorage` 键 `admin-theme`），iframe 内容页自动同步；移除旧 15 套皮肤切换页与 `skins.css`；`docs/images/` 后台截图按浅色默认主题重采，并新增深色 / 顶部横向菜单对照图 |
| 主题 | 修复服务监控 / 个人中心等原生表格在深色主题下白底灰字的问题：BS5 给 `.table` 单元格注入 `background-color: var(--bs-table-bg)`（白色），深色主题未覆盖导致对比度失效；tech CSS 统一透明化单元格背景，深浅两套主题均已校验（170 页巡检 0 失败） |
| 清理 | 删除无模板、无调用的 `SysRoleController#selectMenuTree` 端点（原请求返回 500）；修复用户新增 / 编辑 / 授权页按钮区 `offset-sm-5 col-sm-10`（5+10 超出 12 列栅格）导致的 383px 横向溢出 |
| 文档 | `docs/images/` 扩充为整套真实运行截图（后台 9 张，含浅色 / 深色 / 顶部横向菜单对照），README 同步技术栈、分页架构、双主题与回归结论 |
| 模块 | 模块目录与 `artifactId` 统一加 `boot` 前缀：`foundry-app` / `foundry-core` / `foundry-manage` → `foundry-boot-starter` / `foundry-boot-core` / `foundry-boot-manage`，与 `foundry` 仓库保持同构命名；可执行 JAR（`foundry-boot-starter.jar`）、日志文件名、Docker/脚本/README 同步更新 |
| 认证 | RememberMe Cookie 更名为 `foundry-boot-rememberMe`（与 `foundry` 隔离，避免同域 localhost 互相覆盖）；本地密钥文件迁至 `~/.foundry-boot/remember-me.key`；`CustomCookieRememberMeManager` 捕获 `CryptoException` 后仅记一行 WARN 并清除无效 Cookie |
| 前端分离接口 | 新增 `/manage/api/**` 只增不改接口（`auth/info`、`auth/csrf`、`menu/routers`、`dict/{type}`、`dict/batch`）与仅作用于该包的 `ApiExceptionAdvice`；未登录 / 无权限 / CSRF 失败返回标准 401 / 403 JSON；旧后台模板、旧接口与 `sys_menu` 数据全部保留；登录页支持 `?redirect=` 站内回跳 |
| 基线 | 新增 Phase 0 基线：`docs/ui-baseline.md`（`sys_menu` 菜单 / 权限清单）、`docs/api-baseline.md`（既有 JSON 接口 / 页面视图 / `/manage/api/**` 清单）与 `scripts/regression/` 回归脚本（接口冒烟 + 旧页面巡检，仅依赖 Python 标准库） |

## Phase 0 基线文件与回归脚本

| 文件 | 说明 |
|------|------|
| `docs/ui-baseline.md` | 界面功能基线：运行库 `sys_menu` 导出的目录 / 菜单 / 按钮权限清单，作为 Vue 迁移的功能对照清单 |
| `docs/api-baseline.md` | 接口基线：既有 JSON 接口、Thymeleaf 页面视图与 `/manage/api/**` 新增接口清单，作为契约冻结与回归依据 |
| `scripts/regression/api_smoke.py` | 预留接口 + 旧接口回归冒烟（15 项，仅用 Python 标准库） |
| `scripts/regression/page_crawl.py` | 旧后台页面巡检（登录后逐页校验 HTTP 200 / HTML / 未跳登录页） |

```bash
# 启动服务时需关闭验证码（bastion 系：BASTION_CAPTCHA_ENABLED=false；foundry 系：--shiro.user.captchaEnabled=false）
python scripts/regression/api_smoke.py --base-url http://127.0.0.1:18082
python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082 --with-cms --portal
```

## 前端分离预留接口（/manage/api）

为后续 Vue 等独立前端预留的同源接口层，**只新增不修改**：旧后台 Thymeleaf 页面与原有 `/manage/**` 接口全部保留并继续可用，两者共用同一会话（Cookie）、同一 `sys_menu` 菜单与权限点。

| 接口 | 方法 | 说明 |
|------|------|------|
| `/manage/api/auth/info` | GET | 当前登录用户、角色、权限码（`permissions`，管理员为 `*:*:*`）、界面配置（标题/页脚/标签页/菜单风格）、密码过期与锁屏状态 |
| `/manage/api/auth/csrf` | GET | 当前会话 CSRF 令牌（`X-CSRF-Token`），与旧页面共用 |
| `/manage/api/menu/routers` | GET | 当前用户菜单树（`selectMenusByUser`，含多语言翻译），菜单 `url` 仍为 `/manage/...` |
| `/manage/api/dict/{dictType}` | GET | 按类型取字典数据（带缓存） |
| `/manage/api/dict/batch?types=a,b` | GET | 批量取字典数据 |

约定：

- 返回结构沿用 `AjaxResult`：成功 `{"code":0,"msg":"操作成功","data":...}`（与旧接口一致）；业务异常 HTTP 200 + `code:500`。
- `/manage/api/**` 未登录 → HTTP 401 `{"code":401,...}`（旧路径仍按原逻辑跳转登录页）；无权限 → HTTP 403；CSRF 校验失败（开启 CSRF 校验时）→ HTTP 403；参数校验失败 → HTTP 400。
- 仅作用于 `/manage/api/**` 的 `ApiExceptionAdvice` 位于 `web.controller.api` 包，旧 `GlobalExceptionHandler` 行为不变。
- 登录页支持 `?redirect=/ui/...` 登录后回跳（仅站内绝对路径），未传时保持原 `/manage/index`。
- 前端独立部署时，Nginx 同源反代即可（`/manage/**` 与 `/manage/api/**` 转发到后端，`/ui/**` 指向 Vue 构建产物并做 `index.html` 回退），无需改认证与 CORS。

## 技术选型

| 层次 | 技术 |
|------|------|
| 核心框架 | Spring Boot 4.2.1 / Spring Framework 7 / Tomcat 11（Java 21 LTS，虚拟线程） |
| 安全框架 | Apache Shiro 3.0.2（原生 Jakarta EE / Spring Boot 4 支持，Session + RememberMe + 验证码 + 踢出/在线会话控制） |
| 模板引擎 | Thymeleaf（含 Shiro 方言） |
| 持久层 | MyBatis 3.5.19（`mybatis-spring-boot-starter` 4.1.0）+ MyBatis-Plus 3.5.19（`mybatis-plus-spring-boot4-starter`，分页 / `BaseMapper` / `LambdaQueryWrapper`）+ Druid 连接池 |
| 数据库 | MySQL 8.0+ |
| 缓存 | Ehcache（Shiro 权限/会话，经 EhcacheCacheManager 桥接 Shiro 3 CacheManager 接口）；Redis Starter 已内置，供业务扩展 |
| 对象映射 | Lombok 1.18.48（`@Data` / `@Slf4j`） |

## 前端技术栈升级（2026-12-31）

后台前端已完成 **A 层（低风险库）+ B 层（Bootstrap 5 / Font Awesome 6）** 全面升级，所有静态资源均为本地化部署，无外网 CDN 依赖。

### A 层：基础库升级

| 库 | 升级前 | 升级后 | 说明 |
|----|--------|--------|------|
| jQuery | 3.7.1 | **3.8.0** | 3.x 最新安全补丁（修复 ReDoS），保留 jQuery 插件生态 |
| jQuery Validation | 1.21.0 | **1.22.1** | 兼容 jQuery 4 验证体系，自定义中文消息与扩展规则保留 |
| Layui | 2.8.18 | **2.14.0** | 修复 table/tree/layer XSS 与原型污染 |
| bootstrap-table | 1.24.1 | **1.28.0** | 主库、中文语言包、mobile/export 及全部在用扩展同步升级 |
| ECharts | 4.2.1 | **6.1.0** | 统一 `echarts.min.js`，监控图表能力升级 |
| Summernote | 0.8.18 | **0.10.2** | 采用 `summernote-bs5` 构建，修复粘贴/拖放脚本执行风险 |
| Select2 | 4.0.13 | **4.2.0** | 安全与无障碍修复，主题样式做兼容适配 |

### B 层：Bootstrap 5 与 Font Awesome 6 迁移

| 项目 | 升级前 | 升级后 |
|------|--------|--------|
| Bootstrap CSS / JS | 3.4.1（jQuery 插件） | **5.3.9**（原生组件 + 内置 Popper `bootstrap.bundle.min.js`） |
| Font Awesome | 4.7.0 | **6.7.2 LTS**（`all.min.css` + `v4-font-face` + `v4-shims`；命中 v4 映射的图标保留官方 `.fa` 写法，其余迁移为 `.fa-solid`） |
| 模板与自研 JS | `data-toggle` / `pull-right` / `col-xs-*` / `input-group-addon` | 批量迁移至 `data-bs-*` / `float-end` / `col-*` / `input-group-text` 等 BS5 原生写法 |
| 图标选择器 | 451 个 FA4 图标 | **1390 个 FA6 图标**，新增按名称实时搜索 |
| jQuery 废弃 API | `$.isArray` / `$.trim` / `.bind()` | 替换为 `Array.isArray` / `String.prototype.trim` / `.on()` |

为保护既有后台业务与第三方插件（bootstrap-select、bootstrap-datetimepicker、bootstrap-fileinput、bootstrap-table-tree 等）不因一次性重写而失效，提供两个显式兼容层：

- `css/bootstrap3-compat.css`：在 Bootstrap 5 之上恢复 BS3 `.row` 块级 clearfix + float 栅格（消除查询区与表格大片空白、页签栏按钮错位），并补齐组件类名、链接下划线与 metisMenu `.collapse.in` 折叠兼容。
- `js/bootstrap5-bridge.js`：将遗留 `data-*` 自动映射为 `data-bs-*`，为 jQuery 恢复 `$.fn.modal/tab/collapse/dropdown/tooltip/popover` 代理方法，并补回 bootstrap-table 1.28 移除的全局 `TABLE_EVENTS` 常量。

### BS5 布局兼容修复（回归验证）

- **登录分栏**：BS5 `.row` 自带 `flex-wrap: wrap`，与登录主题 `52% + 48%` 再加 `40px` 间距冲突导致两列换行；`login-theme.css` 显式设置 `flex-wrap: nowrap` 与 `flex: 1 1 0`，恢复品牌文字在左、登录卡片在右。
- **表单栅格**：BS5 移除 `form-horizontal` 且 `col-*` 改为 flex，导致 `.form-group` 内标签与输入框上下堆叠、说明文字粘连；compat 层恢复 `.form-horizontal .form-group [class*="col-"]{float:left}`，并将 `col-sm-offset-*` 批量迁移为 `offset-sm-*`。
- **侧栏菜单**：BS5 `.nav` 默认 flex 与 `metisMenu` 的 `.collapse.in` 不兼容，compat 层恢复 `#side-menu` 块级布局及 `.collapse.in{display:block}`，修复菜单点击后快速收缩。
- **链接下划线**：BS5 默认给 `<a>` 添加下划线，compat 层恢复 BS3 默认无下划线、hover 显示下划线的行为。
- **顶部横向菜单与 tab 栏**：BS5 响应式工具类 `.d-sm-block`（`display:block!important`）覆盖了 `index-topnav.html` 的 `.navbar-toolbar{display:flex}`，导致一级菜单纵向堆叠并溢出到下方页签栏，与 tab 与左右滚动按钮重叠；现改为 `display:flex!important` 并限制 `#navMenu` 高度 50px，同时统一页签胶囊样式与 `*-tech.css?v=20261231` 缓存参数。
- **i18n 词典顺序**（`foundry-boot`）：将 `window.__I18N_DICT__` 与 `i18n-client.js` 前移至 `<head>`，修复角色新增等页面顶层校验规则在脚本加载前调用 `t()` 的 `ReferenceError`。

**全页面回归（2026-12-31 终版）**：四项目共 93 个页面（全部菜单页、表单页、监控页、门户页与图标选择器）逐一通过宽度溢出（0px）、表单标签/控件并排、链接下划线（0）、FA6 字体加载与 JS 零异常检查；`docs/images/` 与登录分栏、门户配置、个人资料等截图已按最终效果更新。回归用例：构建与单测 4/4、HTTP 46/46、登录/菜单/布局 52/52、逐级菜单点击切换 70/70、顶部横向菜单与 tab 专项 46/46、功能与边界（查询/CSRF/layer 弹窗）24/24。

> 弹窗内核 `layer 3.7.0` 与多标签 iframe 架构保持稳定，避免高风险交互重构；`docs/images/` 中的系统截图均采集自升级后的真实运行环境。

## Lombok 与 MyBatis-Plus 支持（2026-12-31）

- **Lombok 1.18.48**：四项目统一版本；实体/VO/DTO 使用 `@Data`（继承基类时配 `@EqualsAndHashCode(callSuper = true)`），日志统一 `@Slf4j`；`@Builder` 仅用于代码内构造的 DTO，避免破坏 MyBatis/Jackson 依赖的无参构造。
- **MyBatis-Plus 3.5.19 分页**：已彻底移除 PageHelper（依赖、配置与全部 API 调用），分页改由 `MybatisPlusInterceptor` + `PaginationInnerInterceptor`（MySQL 方言，`maxLimit=500`）承担；`PageUtils` 构建 MP `Page`（排序经 `SqlUtil` 校验后转为 `OrderItem`），`PageParamInterceptor` 将线程上下文 `Page` 注入查询参数，`BaseController.getDataTable` 从 `Page.total` 取总数。`pageSize` 上限 500、页码下限 1，非法 `orderByColumn` 以业务异常拒绝。
- **Mapper 全部继承 BaseMapper**：本项目 **15 个业务 Mapper** 全部继承 `BaseMapper<Entity>`，**11 个单主键实体**标注 `@TableId`（复合主键关联表除外）；新代码可直接使用 `selectById` / `selectList` / `insert` / `updateById` / `deleteById` 与 `LambdaQueryWrapper`，无需编写 XML。
- **兼容性**：存量 **15 个 Mapper XML / 128 条 SQL / 15 处 `startPage()`** 调用零改动，分页、排序、条件过滤与注入防护行为均已回归验证。

新功能推荐写法（无需 XML）：

```java
// 实体：@Data + @TableName("biz_xxx") + 主键 @TableId(value = "id", type = IdType.AUTO)
// Mapper：public interface BizXxxMapper extends BaseMapper<BizXxx> {}

Page<BizXxx> page = new Page<>(1, 10);
bizXxxMapper.selectPage(page, Wrappers.<BizXxx>lambdaQuery()
        .like(BizXxx::getName, keyword)
        .orderByDesc(BizXxx::getCreateTime));
```

## 内置功能

1. 用户管理：账号维护、密码重置、角色授权、个人信息与头像
2. 部门管理：组织机构树形管理，支撑数据权限
3. 菜单管理：系统菜单、操作权限、按钮权限标识配置，支持菜单多语言
4. 角色管理：角色菜单权限分配与五级数据范围划分
5. 字典管理：字典类型与字典数据维护
6. 参数管理：系统动态参数配置
7. 通知公告：公告发布与已读状态跟踪
8. 登录页配置：后台可视化配置登录页品牌、标语与能力列表（按语言）
9. 操作日志 / 登录日志：正常与异常操作审计
10. 在线用户：活跃会话监控与强制下线
11. 服务监控、缓存监控、连接池监控：CPU/内存/磁盘/JVM、缓存与 Druid 状态

## 模块结构

```
foundry-boot (com.foundry:foundry-boot，父 POM)
├── foundry-boot-core      核心底座：通用工具 + 框架层(Shiro/AOP/配置/i18n) + 系统业务(domain/mapper/service)
├── foundry-boot-manage    后台管理：后台 Controller + 后台模板 + 静态资源
└── foundry-boot-starter   启动入口：唯一启动类 + 全局配置，聚合 foundry-boot-manage
```

依赖关系：`foundry-boot-starter → foundry-boot-manage → foundry-boot-core`，MySQL 驱动仅打包在 `foundry-boot-starter`。`groupId` 与 Java 包名沿用 `com.foundry`，模块目录与 `artifactId` 统一采用 `foundry-boot-*` 命名。

## 快速开始

### 环境要求

- JDK 21 LTS（已在 `21.0.13.1` 完成 `mvn clean verify` 全量构建、单元测试与启动/页面回归验证）、Maven 3.6+、MySQL 8.0+（Redis 非必需）

### 初始化数据库

```bash
mysql -uroot -p -e "CREATE DATABASE foundry DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p foundry < sql/foundry_schema.sql
mysql -uroot -p foundry < sql/foundry_data.sql
```

`sql/foundry_schema.sql` 为 16 张系统表（含 `sys_menu_i18n`）；`sql/foundry_data.sql` 为空白初始化数据（菜单权限、字典、参数与登录页配置）。也可不手工执行，直接启动应用由 Flyway 自动建库表（需先创建空数据库 `foundry`）。

### 配置与启动

数据库与监控口令通过环境变量注入，生产务必设置 `DB_PASSWORD`、`DRUID_PASSWORD`、`DRUID_ALLOW` 与固定 `SHIRO_CIPHER_KEY`（128 位 AES Base64 密钥，避免重启后 RememberMe Cookie 失效），详见 `.env.example`。

```bash
export DB_URL="jdbc:mysql://localhost:3306/foundry?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true"
export DB_USER=root
export DB_PASSWORD=your_strong_password
export DRUID_USERNAME=foundry
export DRUID_PASSWORD=your_strong_password
export SHIRO_CIPHER_KEY=your_base64_128bit_aes_key

mvn clean package -DskipTests
java -jar foundry-boot-starter/target/foundry-boot-starter.jar
```

默认账号：`admin / 123456`（生产请立即修改）。

| 方式 | 命令 / 入口 |
|------|-------------|
| 可执行 JAR | `java -jar foundry-boot-starter/target/foundry-boot-starter.jar` |
| Linux 脚本 | `./foundry.sh {start\|stop\|restart\|status}` |
| Windows 脚本 | `foundry.bat` |
| Docker Compose | `./install.sh init` 或 `docker compose up -d --build` |

应用根路径 `/` 自动转发至后台登录页 `/manage/login`。

## 多语言

后台界面、菜单名称、后端校验与异常提示均支持服务端多语言，默认简体中文，内置英文。

- **语言识别顺序**：`?lang=zh|en` > Session > Cookie `foundry_lang` > 浏览器 `Accept-Language` > 网关国家地区请求头 > 服务器默认 Locale > 默认语言。
- **切换方式**：登录页与后台顶栏的语言切换器；显式选择会写入 Session 与 Cookie，跨页面保持。
- **实现方式**：Thymeleaf 模板统一使用 `#{key}` 从 `foundry-boot-core/src/main/resources/i18n/messages[_xx].properties` 读取文案；菜单名称由 `sys_menu_i18n` 表按当前语言在服务端替换；后台 Java 提示通过 `MessageUtils.message(key)` 读取；未命中翻译时回退中文。
- **登录页文案**：在后台「系统管理 → 参数设置」中按 `login.<字段>.<lang>` 配置，未配置时回退 `LoginPageService` 内置默认值。

### 新增一种语言（如日语 ja）

1. `foundry-boot-starter/src/main/resources/application.yml` 的 `foundry.i18n.locales` 追加一项（`code: ja`、`tag: ja-JP`、`label: 日本語`）；
2. 新增 `foundry-boot-core/src/main/resources/i18n/messages_ja.properties`，复制 `messages_en.properties` 并翻译；
3. 在 `sys_menu_i18n` 中录入该语言的菜单翻译（`lang='ja'`）。

无需改动 Java 代码或表结构，语言切换器与语言识别自动生效。

### 业务模块 i18n 约定

- 新增模板中的静态文案一律使用 `th:text="#{key}"` / `th:placeholder="#{key}"` 等，并同步补充 `messages.properties` 与 `messages_en.properties`；
- 后端返回给前端的提示消息使用 `MessageUtils.message("key")`，禁止硬编码中文；
- 菜单新增项同步录入 `sys_menu_i18n`，保证英文界面菜单完整。

## 数据权限

`@DataScope` 注解结合 AOP 切面实现五级数据范围：全部、自定义、本部门、本部门及以下、仅本人。超级管理员不受限制。

## 安全基线（保留 Shiro 认证体系）

| 加固项 | 实现 | 配置项 |
|--------|------|--------|
| 密码哈希 | BCrypt 存储；存量 MD5 密码登录成功时自动升级为 BCrypt 写回（不刷新 `pwd_update_date`） | 自动生效；需 `password` 列为 `varchar(100)`（Flyway V2） |
| 登录限流 | 账号失败 5 次锁定 10 分钟 + 单 IP 窗口限流（默认 10 分钟 30 次，内存实现，多实例可叠加网关限流） | `user.password.maxRetryCount` / `LOGIN_MAX_ATTEMPTS_PER_IP` |
| XSS 过滤 | 后台写入请求参数清洗 | `xss.enabled` / `xss.excludes` / `xss.urlPatterns` |
| CSRF 防护 | 默认开启，POST/PUT/DELETE 校验 `X-CSRF-Token`（恒定时间比较），前端 Ajax 由公共 JS 自动携带 | `CSRF_ENABLED`（默认 `true`） / `CSRF_WHITES` |
| 数据权限 SQL 拼接 | 表别名与字段名强制 `[A-Za-z_][A-Za-z0-9_]*` 白名单校验 | 内置强制 |
| 异常与状态码 | 未知异常返回统一提示；404 返回真实 HTTP 404（页面与 Ajax 分离）；405/403 返回对应状态码 | `foundry.security.expose-exception-detail`（默认 `false`） |
| 安全响应头 | `X-Content-Type-Options`、`X-Frame-Options: SAMEORIGIN`、`Referrer-Policy`、`Permissions-Policy` | HTTPS 下可设 `FOUNDRY_HSTS_ENABLED=true` 开启 HSTS |
| Druid 监控台 | 默认仅本机访问，独立账号口令 | `DRUID_ALLOW` / `DRUID_USERNAME` / `DRUID_PASSWORD` |
| 重复提交 / 优雅停机 | `RepeatSubmitInterceptor` + `ShutdownManager` | 内置 |

## 生产级工程能力

- **Flyway 数据库版本迁移**：`foundry-boot-starter/src/main/resources/db/migration/V1__init.sql`（全新空库建 16 张系统表与初始化数据）与 `V2__bcrypt_password.sql`（密码列扩容至 `varchar(100)`）。启动自动执行；对已有非空库配置 `baseline-on-migrate=true`、`baseline-version=1`，只会补跑 V2 增量。手动脚本 `sql/foundry_schema.sql` / `sql/foundry_data.sql` 已去掉 `drop table`，改为 `create table if not exists` 并在末尾恢复 `FOREIGN_KEY_CHECKS=1`。
- **生产 profile 启动自检（fail-fast）**：激活 `prod` 时，`ProductionSecurityInitializer` 在 Bean/数据源创建前校验 `DB_PASSWORD`（非空且非弱口令）和 `SHIRO_CIPHER_KEY`（非空固定密钥），不合规立即以非零退出码退出。
  ```bash
  # 注意必须带上 druid（否则会覆盖默认 spring.profiles.active=druid 导致数据源配置不加载）
  export DB_PASSWORD='your_strong_password'
  export SHIRO_CIPHER_KEY='your_base64_128bit_aes_key'
  java -jar foundry-boot-starter/target/foundry-boot-starter.jar --spring.profiles.active=druid,prod
  ```
- **Actuator 健康检查**：仅暴露 `/actuator/health`（匿名可访问供容器探活，`show-details: never`）。
- **TraceId 与日志**：`TraceIdFilter` 为每个请求生成/透传 `X-Request-Id` 写入日志 MDC；`logback-spring.xml` 日志目录由 `FOUNDRY_LOG_PATH` 配置（默认 `./logs`），INFO/ERROR/审计分文件并按天滚动（含磁盘容量上限）。
- **单元测试**：9 个测试类 / 19 个用例，覆盖密码哈希升级、IP 限流、DataScope 白名单、CSRF 校验、生产配置自检、i18n 词条完整性、Lombok POJO 行为、RememberMe 密钥存储与 MyBatis-Plus 能力。执行 `mvn clean verify` 即可构建并运行测试。
- **容器化加固**：Dockerfile 非 root 用户运行、内置 `HEALTHCHECK` 探测 `/actuator/health`、JVM OOM 退出参数。

## 验证与测试

最近一次完整验证（2026-12-31，JDK 21 LTS `21.0.13.1`）：

| 用例组 | 覆盖内容 | 结果 |
|--------|----------|------|
| 构建与单元测试 | `mvn -o -B clean verify`（9 个测试类 / 19 个用例，含 `LombokPojoBehaviorTest`、`MybatisPlusCapabilityTest`） | 通过 |
| 启动冒烟 | fat jar 启动，日志 `Started FoundryApplication`，`/actuator/health` 返回 `UP` | 通过 |
| HTTP 与分页 | 健康检查、库版本特征、FA6 `wOF2` 字体魔数、列表接口真实分页（`total`/`rows`） | 46/46 + 35/35（四项目合计） |
| 登录与菜单 | 登录、验证码、CSRF、表单校验、左右分栏、菜单展开/折叠、无下划线 | 52/52（四项目合计） |
| 全页面巡检 | 本项目 16 个页面（全部菜单页、表单页、监控页与图标选择器）宽度溢出、表单对齐、FA6 字体、JS 零异常 | 16/16（BAD=0） |
| 逐级菜单点击 | 真实点击切换 12 个功能菜单 | 70/70（四项目合计） |
| 顶部横向菜单与 tab | 单行 flex、不溢出、多 tab 切换、滚动按钮边界 | 46/46（四项目合计） |
| 功能与边界 | 表格加载、查询边界、CSRF、layer 弹窗、`pageNum`/`pageSize` 边界、排序注入拒绝 | 24/24 + 38/38（四项目合计） |

快速验证命令：

```bash
mvn -o -B clean verify                       # 编译 + 单元测试
java -jar foundry-boot-starter/target/foundry-boot-starter.jar # 启动后访问 http://127.0.0.1:8080/actuator/health
```

## 环境变量速查

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `FOUNDRY_UPLOAD_PATH` / `FOUNDRY_LOG_PATH` | `./uploadPath` / `./logs` | 上传与日志根目录 |
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | 见 `application-druid.yml`（库 `foundry`） | 数据库连接（prod 必设强口令） |
| `FLYWAY_ENABLED` | `true` | Flyway 迁移开关（生产手工管控迁移时可设 `false`） |
| `CSRF_ENABLED` | `true` | CSRF 校验开关 |
| `LOGIN_MAX_ATTEMPTS_PER_IP` | `30` | 单 IP 窗口内最大登录失败次数 |
| `FOUNDRY_HSTS_ENABLED` | `false` | HTTPS 环境 HSTS 开关 |
| `DRUID_STAT_VIEW_ENABLED` / `DRUID_ALLOW` | `true` / `127.0.0.1` | Druid 监控台开关与 IP 白名单 |
| `DRUID_USERNAME` / `DRUID_PASSWORD` | `foundry` / 见配置 | Druid 登录凭据（生产必改） |
| `SHIRO_CIPHER_KEY` | 空（自动生成并持久化到本地） | RememberMe AES 密钥（未设置时在 `~/.foundry-boot/remember-me.key` 生成并复用，可用 `SHIRO_CIPHER_KEY_FILE` 指定路径，避免重启后 Cookie 解密报 `Tag mismatch`；prod 必须显式设置，`openssl rand -base64 16` 生成） |
| `THYMELEAF_CACHE` | `true` | 模板缓存开关，开发可设 `false` |

## 许可

本项目采用 [MIT License](LICENSE) 开源，版权归 `itorac`（2026）所有；完整的归属说明、项目来源与第三方组件许可清单见 [NOTICE](NOTICE)。

**授权范围**：可自由使用、复制、修改、合并、发布、分发、再授权及商业销售（包括闭源商业产品），无需支付许可费用。

**分发义务**：在分发本软件或其实质性部分（含修改后版本）时，须保留 `LICENSE` 中的版权声明与 MIT 许可正文，建议一并保留 `NOTICE`。

**免责声明**：软件按「现状」提供，不附带任何明示或暗示的担保（含适销性、特定用途适用性与不侵权保证），作者或版权持有人不承担由此产生的索赔与损害责任。

**贡献许可**：向本项目提交的源码、文档、Issue 与 Pull Request，默认以相同的 MIT 许可授权给项目及公众，除非另有书面声明。

**商标与名称**：MIT 许可不授予使用项目名称、标识或作者姓名进行背书与宣传的权利。

- 项目仓库：<https://github.com/itorac/foundry-boot>
- Maven 元数据：`pom.xml` 已声明 `<inceptionYear>`、`<url>`、`<licenses>`、`<developers>`、`<scm>`，发布至仓库时会自动携带 MIT 许可信息。
- 第三方依赖：Spring Boot、Apache Shiro、MyBatis、MyBatis-Plus、Druid、Ehcache、jQuery、Bootstrap 等依赖各自遵循其原始许可（多为 Apache-2.0 / MIT），详见 `NOTICE` 及各依赖随附许可；本项目 MIT 许可不覆盖第三方组件。
- 项目来源：`foundry-boot` 由 `itorac` 独立创作与维护；其演进版本 `bastion-boot` 见 <https://github.com/itorac/bastion-boot>。
- 如需更换版权主体，同步修改 `LICENSE`、`NOTICE`、`README.md` 与 `pom.xml` 四处。
