# Foundry Boot 项目长期记忆

## 项目定位与命名约定
- 已从「官网 CMS + 后台」精简为**纯多语言管理后台脚手架**：无 `foundry-portal` 模块、无 `cms_*` 代码/表/菜单（共 16 张 `sys_*` 表）。
- 根 Maven 坐标：`com.foundry:foundry-boot:1.0.0`；子模块 `foundry-core`、`foundry-manage`、`foundry-app`（parent 均为 `foundry-boot`）。
- `groupId` 与 Java 包名保持 `com.foundry`（组织命名空间，不随 artifactId 改）。
- 浏览器标签页标题统一为 **`Foundry-boot管理系统`**；登录/注册页底部版权统一为 `Copyright © 2026-2050 All Rights Reserved.`。
- 数据库名固定 **`foundry`**（不再用旧库 `web_admin`；本地 MySQL root 密码 `123456`）；SQL 脚本 `sql/foundry_schema.sql` + `sql/foundry_data.sql` 无 `drop table`，应用内置 Flyway（`db/migration/V1__init.sql`、`V2__bcrypt_password.sql`）。

## 安全与生产级约定（用户硬约束）
- **安全框架固定使用 Shiro，不迁移 Spring Security**（用户明确要求）。
- 仅引入 `spring-security-crypto` 裸 jar 用于 BCrypt 密码平滑升级（存量 MD5 登录成功自动升级写回，不刷新 `pwd_update_date`）；禁止引入 `spring-security-web/core/config`。
- 已落地生产级能力：CSRF 默认开启（`CSRF_ENABLED` 可关，POST/PUT/DELETE 校验 `X-CSRF-Token`）、IP 登录限流（`LoginRateLimiter`）、DataScope 标识符白名单、Actuator `/actuator/health`（Shiro anon）、`TraceIdFilter` + `logback-spring.xml`（默认 `./logs`，`FOUNDRY_LOG_PATH` 可配）、安全响应头、`GlobalExceptionHandler` 返回真实 404/500/405/403 状态码、prod profile 启动自检（`ProductionSecurityInitializer`）。
- **生产启动参数必须是 `--spring.profiles.active=druid,prod`**（不能只写 `prod`，否则覆盖默认 `druid` 导致数据源配置不加载）。

## 多语言与 Lombok 约定
- 后台多语言走**服务端 Thymeleaf `#{key}`**（`foundry-core/src/main/resources/i18n/messages[_en].properties`）+ JS 词典注入（`window.__I18N_DICT__` + `i18n-client.js` 的 `t('中文')`）；后端提示用 `MessageUtils.message`。旧的 `admin-i18n.js` 已删除。
- 新增语言三步：`application.yml` 的 `foundry.i18n.locales` 加项 + 新增 `messages_xx.properties` + `sys_menu_i18n` 录菜单翻译。
- POJO 样板 get/set 用 Lombok（无继承用 `@Data`，继承父类含特殊语义时谨慎使用 equals/hashCode）；自定义业务 getter/特殊命名（如 `pId`）保留。

## 工程操作注意事项
- Windows 下部分文件是 CRLF/GBK（如 `foundry.bat` 为 GBK）：Python 文本替换保留 `newline=''` 并加 `assert` 防止静默未替换。
- 验证命令：`mvn clean verify`；冒烟启停后台任务用 TaskStop 停进程，避免 jar 被占用导致 `mvn clean/repackage` 失败。
