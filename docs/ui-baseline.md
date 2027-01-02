# Foundry Boot 后台（脚手架） 界面功能基线（Phase 0）

> 生成时间：2027-01-02　｜　数据来源：运行库 `foundry` 的 `sys_menu` 表（62 条记录）
>
> 用途：Vue 迁移的功能对照清单。`sys_menu` 只维护一份，旧后台与 Vue 共用；菜单权限、角色授权以本表为准。

## 统计

| 类型 | 数量 | 说明 |
|------|------|------|
| 目录（M） | 2 | 一级/多级导航分组 |
| 菜单（C） | 14 | 对应旧后台页面，`url` 为 `/manage/...` |
| 按钮/权限点（F） | 46 | 页面内按钮与接口权限标识（`perms`） |
| 合计 | 62 | 隐藏菜单 0 个；带权限标识 60 个 |

## 菜单与权限清单

| 层级 | 类型 | 名称 | 权限标识 | 路由地址 | 图标 | 可见 | 刷新 | menuId |
|------|------|------|----------|----------|------|------|------|--------|
| 0 | 目录 | 系统管理 | — | — | fa fa-gear | 显示 | — | 1 |
| 1 | 菜单 | 　用户管理 | `system:user:view` | `/manage/system/user` | fa fa-user-o | 显示 | 不刷新 | 100 |
| 2 | 按钮 | 　　用户查询 | `system:user:list` | — | — | 显示 | 不刷新 | 1000 |
| 2 | 按钮 | 　　用户新增 | `system:user:add` | — | — | 显示 | 不刷新 | 1001 |
| 2 | 按钮 | 　　用户修改 | `system:user:edit` | — | — | 显示 | 不刷新 | 1002 |
| 2 | 按钮 | 　　用户删除 | `system:user:remove` | — | — | 显示 | 不刷新 | 1003 |
| 2 | 按钮 | 　　用户导出 | `system:user:export` | — | — | 显示 | 不刷新 | 1004 |
| 2 | 按钮 | 　　用户导入 | `system:user:import` | — | — | 显示 | 不刷新 | 1005 |
| 2 | 按钮 | 　　重置密码 | `system:user:resetPwd` | — | — | 显示 | 不刷新 | 1006 |
| 1 | 菜单 | 　角色管理 | `system:role:view` | `/manage/system/role` | fa fa-user-secret | 显示 | 不刷新 | 101 |
| 2 | 按钮 | 　　角色查询 | `system:role:list` | — | — | 显示 | 不刷新 | 1007 |
| 2 | 按钮 | 　　角色新增 | `system:role:add` | — | — | 显示 | 不刷新 | 1008 |
| 2 | 按钮 | 　　角色修改 | `system:role:edit` | — | — | 显示 | 不刷新 | 1009 |
| 2 | 按钮 | 　　角色删除 | `system:role:remove` | — | — | 显示 | 不刷新 | 1010 |
| 2 | 按钮 | 　　角色导出 | `system:role:export` | — | — | 显示 | 不刷新 | 1011 |
| 1 | 菜单 | 　菜单管理 | `system:menu:view` | `/manage/system/menu` | fa fa-th-list | 显示 | 不刷新 | 102 |
| 2 | 按钮 | 　　菜单查询 | `system:menu:list` | — | — | 显示 | 不刷新 | 1012 |
| 2 | 按钮 | 　　菜单新增 | `system:menu:add` | — | — | 显示 | 不刷新 | 1013 |
| 2 | 按钮 | 　　菜单修改 | `system:menu:edit` | — | — | 显示 | 不刷新 | 1014 |
| 2 | 按钮 | 　　菜单删除 | `system:menu:remove` | — | — | 显示 | 不刷新 | 1015 |
| 1 | 菜单 | 　部门管理 | `system:dept:view` | `/manage/system/dept` | fa fa-outdent | 显示 | 不刷新 | 103 |
| 2 | 按钮 | 　　部门查询 | `system:dept:list` | — | — | 显示 | 不刷新 | 1016 |
| 2 | 按钮 | 　　部门新增 | `system:dept:add` | — | — | 显示 | 不刷新 | 1017 |
| 2 | 按钮 | 　　部门修改 | `system:dept:edit` | — | — | 显示 | 不刷新 | 1018 |
| 2 | 按钮 | 　　部门删除 | `system:dept:remove` | — | — | 显示 | 不刷新 | 1019 |
| 1 | 菜单 | 　字典管理 | `system:dict:view` | `/manage/system/dict` | fa fa-bookmark-o | 显示 | 不刷新 | 105 |
| 2 | 按钮 | 　　字典查询 | `system:dict:list` | — | — | 显示 | 不刷新 | 1025 |
| 2 | 按钮 | 　　字典新增 | `system:dict:add` | — | — | 显示 | 不刷新 | 1026 |
| 2 | 按钮 | 　　字典修改 | `system:dict:edit` | — | — | 显示 | 不刷新 | 1027 |
| 2 | 按钮 | 　　字典删除 | `system:dict:remove` | — | — | 显示 | 不刷新 | 1028 |
| 2 | 按钮 | 　　字典导出 | `system:dict:export` | — | — | 显示 | 不刷新 | 1029 |
| 1 | 菜单 | 　参数设置 | `system:config:view` | `/manage/system/config` | fa fa-sun-o | 显示 | 不刷新 | 106 |
| 2 | 按钮 | 　　参数查询 | `system:config:list` | — | — | 显示 | 不刷新 | 1030 |
| 2 | 按钮 | 　　参数新增 | `system:config:add` | — | — | 显示 | 不刷新 | 1031 |
| 2 | 按钮 | 　　参数修改 | `system:config:edit` | — | — | 显示 | 不刷新 | 1032 |
| 2 | 按钮 | 　　参数删除 | `system:config:remove` | — | — | 显示 | 不刷新 | 1033 |
| 2 | 按钮 | 　　参数导出 | `system:config:export` | — | — | 显示 | 不刷新 | 1034 |
| 1 | 菜单 | 　通知公告 | `system:notice:view` | `/manage/system/notice` | fa fa-bullhorn | 显示 | 不刷新 | 107 |
| 2 | 按钮 | 　　公告查询 | `system:notice:list` | — | — | 显示 | 不刷新 | 1035 |
| 2 | 按钮 | 　　公告新增 | `system:notice:add` | — | — | 显示 | 不刷新 | 1036 |
| 2 | 按钮 | 　　公告修改 | `system:notice:edit` | — | — | 显示 | 不刷新 | 1037 |
| 2 | 按钮 | 　　公告删除 | `system:notice:remove` | — | — | 显示 | 不刷新 | 1038 |
| 1 | 菜单 | 　登录页配置 | `system:loginPage:view` | `/manage/system/loginPage` | fa fa-sign-in | 显示 | 不刷新 | 2085 |
| 2 | 按钮 | 　　登录页配置-修改 | `system:loginPage:edit` | — | — | 显示 | 不刷新 | 2086 |
| 1 | 菜单 | 　操作日志 | `monitor:operlog:view` | `/manage/monitor/operlog` | fa fa-address-book | 显示 | 不刷新 | 500 |
| 2 | 按钮 | 　　操作查询 | `monitor:operlog:list` | — | — | 显示 | 不刷新 | 1039 |
| 2 | 按钮 | 　　操作删除 | `monitor:operlog:remove` | — | — | 显示 | 不刷新 | 1040 |
| 2 | 按钮 | 　　详细信息 | `monitor:operlog:detail` | — | — | 显示 | 不刷新 | 1041 |
| 2 | 按钮 | 　　日志导出 | `monitor:operlog:export` | — | — | 显示 | 不刷新 | 1042 |
| 1 | 菜单 | 　登录日志 | `monitor:logininfor:view` | `/manage/monitor/logininfor` | fa fa-file-image-o | 显示 | 不刷新 | 501 |
| 2 | 按钮 | 　　登录查询 | `monitor:logininfor:list` | — | — | 显示 | 不刷新 | 1043 |
| 2 | 按钮 | 　　登录删除 | `monitor:logininfor:remove` | — | — | 显示 | 不刷新 | 1044 |
| 2 | 按钮 | 　　日志导出 | `monitor:logininfor:export` | — | — | 显示 | 不刷新 | 1045 |
| 2 | 按钮 | 　　账户解锁 | `monitor:logininfor:unlock` | — | — | 显示 | 不刷新 | 1046 |
| 0 | 目录 | 系统监控 | — | — | fa fa-video-camera | 显示 | — | 2 |
| 1 | 菜单 | 　在线用户 | `monitor:online:view` | `/manage/monitor/online` | fa fa-user-circle | 显示 | 不刷新 | 109 |
| 2 | 按钮 | 　　在线查询 | `monitor:online:list` | — | — | 显示 | 不刷新 | 1047 |
| 2 | 按钮 | 　　批量强退 | `monitor:online:batchForceLogout` | — | — | 显示 | 不刷新 | 1048 |
| 2 | 按钮 | 　　单条强退 | `monitor:online:forceLogout` | — | — | 显示 | 不刷新 | 1049 |
| 1 | 菜单 | 　数据监控 | `monitor:data:view` | `/manage/monitor/data` | fa fa-bug | 显示 | 不刷新 | 111 |
| 1 | 菜单 | 　服务监控 | `monitor:server:view` | `/manage/monitor/server` | fa fa-server | 显示 | 不刷新 | 112 |
| 1 | 菜单 | 　缓存监控 | `monitor:cache:view` | `/manage/monitor/cache` | fa fa-cube | 显示 | 不刷新 | 113 |

## 迁移对照约定

- **菜单类型**：`M` 目录只做分组；`C` 菜单对应旧后台页面（`url`）；`F` 按钮对应权限标识（`perms`），Vue 侧用权限指令按 `perms` 控制按钮显隐。
- **路由映射**：Vue 路由表直接采用 `url` 原值（形如 `/manage/system/user`）作为前端路由注册 key，不改 `sys_menu` 数据；新增菜单在旧后台「菜单管理」维护后两边同时生效。
- **未迁移兜底**：Vue 尚未实现的菜单，点击时整页跳转到旧后台 `url`（同源同会话，无需重新登录）。
- **按钮权限**：以 `perms` 为准；接口鉴权与菜单授权使用同一套权限点（bastion 系 `@PreAuthorize("@ss.hasPermi("...")")`，foundry 系 `@RequiresPermissions("...")`）。
- **菜单文案**：本表为默认中文；后台多语言翻译在 `sys_menu_i18n` 类表维护，Vue 侧通过 `/manage/api/menu/routers` 获取已翻译菜单名。
