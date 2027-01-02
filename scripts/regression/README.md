# 回归脚本（Phase 0 基线）

仅使用 Python 3 标准库，无需安装第三方依赖。

| 脚本 | 用途 |
|------|------|
| `api_smoke.py` | `/manage/api/**` 预留接口 + 旧后台关键接口回归（15 项） |
| `page_crawl.py` | 旧后台页面巡检（登录后逐页检查 HTTP 200 / HTML / 未跳登录页） |

## 前置：启动服务（自动化登录需关闭验证码）

```bash
# bastion / bastion-boot
SERVER_PORT=18082 BASTION_CAPTCHA_ENABLED=false java -jar bastion-starter/target/bastion-starter.jar

# foundry / foundry-boot
SERVER_PORT=18083 java -jar foundry-starter/target/foundry-starter.jar --shiro.user.captchaEnabled=false
```

默认账号 `admin / 123456`，可用 `--username` / `--password` 覆盖。

## 用法

```bash
# 预留接口 + 旧接口回归
python scripts/regression/api_smoke.py --base-url http://127.0.0.1:18082

# 旧后台页面巡检（基础页面）
python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082

# 追加 CMS 与前台官网页面（bastion / foundry）
python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082 --with-cms --portal
```

退出码：`0` 全部通过；`1` 存在失败项；`2` 登录失败（请检查服务状态、账号或验证码开关）。
