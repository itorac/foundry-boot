# Foundry Boot 后台（脚手架） 接口基线（Phase 0）

> 生成时间：2027-01-02　｜　数据来源：`foundry-boot-manage` 模块控制器源码扫描（`web/controller`）
>
> 用途：冻结既有接口契约，作为后续 Vue 迁移与回归的对照基线。**既有 JSON 接口与 Thymeleaf 视图页面只增不删、不改签名；新增前端分离接口统一放在 `/manage/api/**`。**

## 概览

| 类别 | 数量 | 说明 |
|------|------|------|
| 既有 JSON 接口 | 96 | 旧后台页面异步请求使用（`@ResponseBody` / `@RestController`），签名与返回结构冻结 |
| 页面视图（Thymeleaf） | 63 | 旧后台页面映射，保留可用，Vue 迁移期间不删除 |
| 前端分离接口（Phase 1 新增） | 6 | `/manage/api/**`，供 Vue 等独立前端调用，只增不改 |

**通用约定**

- 成功响应：`{"code":0,"msg":"操作成功","data":...}`（`AjaxResult`，注意 `code` 为 `0` 而非 200）；分页列表：`{"total":n,"rows":[...],"code":0,"msg":"..."}`（`TableDataInfo`）。
- 既有接口以 `POST` 表单参数（`application/x-www-form-urlencoded`）提交为主，分页参数 `pageNum` / `pageSize` / `orderByColumn` / `isAsc`；路径前缀统一 `/manage/**`（门户页面与 `/inquiry/submit` 除外）。
- 权限：bastion 系用 `@PreAuthorize("@ss.hasPermi('...')")`，foundry 系用 `@RequiresPermissions("...")`，权限标识与 `sys_menu.perms` 同源。
- 既有路径行为保持不变：未登录时页面请求 302 跳转 `/manage/login`、Ajax 请求返回旧格式 JSON；`/manage/api/**` 未登录返回 HTTP 401 JSON、无权限 403、参数错误 400、未知路径 404。

## 一、既有 JSON 接口（冻结，96 条）

| 方法 | 路径 | 返回类型 | 权限标识 | 处理方法 | 控制器 |
|------|------|----------|----------|----------|--------|
| POST | `/manage/common/upload` | `AjaxResult` | — | `uploadFile` | `common/CommonController` (foundry-boot-manage) |
| POST | `/manage/common/uploads` | `AjaxResult` | — | `uploadFiles` | `common/CommonController` (foundry-boot-manage) |
| POST | `/manage/monitor/cache/clearCacheName` | `AjaxResult` | — | `clearCacheName` | `monitor/CacheController` (foundry-boot-manage) |
| POST | `/manage/monitor/cache/clearCacheKey` | `AjaxResult` | — | `clearCacheKey` | `monitor/CacheController` (foundry-boot-manage) |
| GET | `/manage/monitor/cache/clearAll` | `AjaxResult` | — | `clearAll` | `monitor/CacheController` (foundry-boot-manage) |
| POST | `/manage/monitor/logininfor/list` | `TableDataInfo` | — | `list` | `monitor/SysLogininforController` (foundry-boot-manage) |
| POST | `/manage/monitor/logininfor/export` | `AjaxResult` | — | `export` | `monitor/SysLogininforController` (foundry-boot-manage) |
| POST | `/manage/monitor/logininfor/remove` | `AjaxResult` | — | `remove` | `monitor/SysLogininforController` (foundry-boot-manage) |
| POST | `/manage/monitor/logininfor/clean` | `AjaxResult` | — | `clean` | `monitor/SysLogininforController` (foundry-boot-manage) |
| POST | `/manage/monitor/logininfor/unlock` | `AjaxResult` | — | `unlock` | `monitor/SysLogininforController` (foundry-boot-manage) |
| POST | `/manage/monitor/operlog/list` | `TableDataInfo` | — | `list` | `monitor/SysOperlogController` (foundry-boot-manage) |
| POST | `/manage/monitor/operlog/export` | `AjaxResult` | — | `export` | `monitor/SysOperlogController` (foundry-boot-manage) |
| POST | `/manage/monitor/operlog/remove` | `AjaxResult` | — | `remove` | `monitor/SysOperlogController` (foundry-boot-manage) |
| POST | `/manage/monitor/operlog/clean` | `AjaxResult` | — | `clean` | `monitor/SysOperlogController` (foundry-boot-manage) |
| POST | `/manage/monitor/online/list` | `TableDataInfo` | — | `list` | `monitor/SysUserOnlineController` (foundry-boot-manage) |
| POST | `/manage/monitor/online/batchForceLogout` | `AjaxResult` | — | `batchForceLogout` | `monitor/SysUserOnlineController` (foundry-boot-manage) |
| POST | `/manage/system/config/list` | `TableDataInfo` | — | `list` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/config/export` | `AjaxResult` | — | `export` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/config/add` | `AjaxResult` | — | `addSave` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/config/edit` | `AjaxResult` | — | `editSave` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/config/remove` | `AjaxResult` | — | `remove` | `system/SysConfigController` (foundry-boot-manage) |
| GET | `/manage/system/config/refreshCache` | `AjaxResult` | — | `refreshCache` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/config/checkConfigKeyUnique` | `boolean` | — | `checkConfigKeyUnique` | `system/SysConfigController` (foundry-boot-manage) |
| POST | `/manage/system/dept/list` | `List<SysDept>` | — | `list` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dept/add` | `AjaxResult` | — | `addSave` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dept/edit` | `AjaxResult` | — | `editSave` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dept/updateSort` | `AjaxResult` | — | `updateSort` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dept/remove/{deptId}` | `AjaxResult` | — | `remove` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dept/checkDeptNameUnique` | `boolean` | — | `checkDeptNameUnique` | `system/SysDeptController` (foundry-boot-manage) |
| GET | `/manage/system/dept/treeData/{excludeId}` | `List<Ztree>` | — | `treeDataExcludeChild` | `system/SysDeptController` (foundry-boot-manage) |
| POST | `/manage/system/dict/data/list` | `TableDataInfo` | `system:dict:list` | `list` | `system/SysDictDataController` (foundry-boot-manage) |
| POST | `/manage/system/dict/data/export` | `AjaxResult` | — | `export` | `system/SysDictDataController` (foundry-boot-manage) |
| POST | `/manage/system/dict/data/add` | `AjaxResult` | — | `addSave` | `system/SysDictDataController` (foundry-boot-manage) |
| POST | `/manage/system/dict/data/edit` | `AjaxResult` | — | `editSave` | `system/SysDictDataController` (foundry-boot-manage) |
| POST | `/manage/system/dict/data/remove` | `AjaxResult` | — | `remove` | `system/SysDictDataController` (foundry-boot-manage) |
| POST | `/manage/system/dict/list` | `TableDataInfo` | `system:dict:list` | `list` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/system/dict/export` | `AjaxResult` | — | `export` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/system/dict/add` | `AjaxResult` | — | `addSave` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/system/dict/edit` | `AjaxResult` | — | `editSave` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/system/dict/remove` | `AjaxResult` | — | `remove` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/refreshCache` | `AjaxResult` | — | `refreshCache` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/system/dict/checkDictTypeUnique` | `boolean` | — | `checkDictTypeUnique` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/treeData` | `List<Ztree>` | — | `treeData` | `system/SysDictTypeController` (foundry-boot-manage) |
| POST | `/manage/unlockscreen` | `AjaxResult` | — | `unlockscreen` | `system/SysIndexController` (foundry-boot-manage) |
| POST | `/manage/login` | `AjaxResult` | — | `ajaxLogin` | `system/SysLoginController` (foundry-boot-manage) |
| POST | `/manage/system/loginPage/save` | `AjaxResult` | `system:loginPage:edit` | `save` | `system/SysLoginPageController` (foundry-boot-manage) |
| POST | `/manage/system/menu/list` | `List<SysMenu>` | — | `list` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/menu/remove/{menuId}` | `AjaxResult` | — | `remove` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/menu/add` | `AjaxResult` | — | `addSave` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/menu/edit` | `AjaxResult` | — | `editSave` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/menu/updateSort` | `AjaxResult` | — | `updateSort` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/menu/checkMenuNameUnique` | `boolean` | — | `checkMenuNameUnique` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/roleMenuTreeData` | `List<Ztree>` | — | `roleMenuTreeData` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/menuTreeData` | `List<Ztree>` | — | `menuTreeData` | `system/SysMenuController` (foundry-boot-manage) |
| POST | `/manage/system/notice/list` | `TableDataInfo` | — | `list` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/add` | `AjaxResult` | — | `addSave` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/edit` | `AjaxResult` | — | `editSave` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/notice/listTop` | `AjaxResult` | — | `listTop` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/markRead` | `AjaxResult` | — | `markRead` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/markReadAll` | `AjaxResult` | — | `markReadAll` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/readUsers/list` | `TableDataInfo` | — | `readUsersList` | `system/SysNoticeController` (foundry-boot-manage) |
| POST | `/manage/system/notice/remove` | `AjaxResult` | — | `remove` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/user/profile/checkPassword` | `boolean` | — | `checkPassword` | `system/SysProfileController` (foundry-boot-manage) |
| POST | `/manage/system/user/profile/resetPwd` | `AjaxResult` | — | `resetPwd` | `system/SysProfileController` (foundry-boot-manage) |
| POST | `/manage/system/user/profile/update` | `AjaxResult` | — | `update` | `system/SysProfileController` (foundry-boot-manage) |
| POST | `/manage/system/user/profile/updateAvatar` | `AjaxResult` | — | `updateAvatar` | `system/SysProfileController` (foundry-boot-manage) |
| POST | `/manage/register` | `AjaxResult` | — | `ajaxRegister` | `system/SysRegisterController` (foundry-boot-manage) |
| POST | `/manage/system/role/list` | `TableDataInfo` | — | `list` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/export` | `AjaxResult` | — | `export` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/add` | `AjaxResult` | — | `addSave` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/edit` | `AjaxResult` | — | `editSave` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authDataScope` | `AjaxResult` | — | `authDataScopeSave` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/remove` | `AjaxResult` | — | `remove` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/checkRoleNameUnique` | `boolean` | — | `checkRoleNameUnique` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/checkRoleKeyUnique` | `boolean` | — | `checkRoleKeyUnique` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/changeStatus` | `AjaxResult` | — | `changeStatus` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authUser/allocatedList` | `TableDataInfo` | — | `allocatedList` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authUser/cancel` | `AjaxResult` | — | `cancelAuthUser` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authUser/cancelAll` | `AjaxResult` | — | `cancelAuthUserAll` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authUser/unallocatedList` | `TableDataInfo` | — | `unallocatedList` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/role/authUser/selectAll` | `AjaxResult` | — | `selectAuthUserAll` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/deptTreeData` | `List<Ztree>` | — | `deptTreeData` | `system/SysRoleController` (foundry-boot-manage) |
| POST | `/manage/system/user/list` | `TableDataInfo` | — | `list` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/export` | `AjaxResult` | — | `export` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/importData` | `AjaxResult` | — | `importData` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/importTemplate` | `AjaxResult` | — | `importTemplate` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/add` | `AjaxResult` | — | `addSave` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/edit` | `AjaxResult` | — | `editSave` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/resetPwd` | `AjaxResult` | — | `resetPwdSave` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/authRole/insertAuthRole` | `AjaxResult` | — | `insertAuthRole` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/remove` | `AjaxResult` | — | `remove` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/checkLoginNameUnique` | `boolean` | — | `checkLoginNameUnique` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/checkPhoneUnique` | `boolean` | — | `checkPhoneUnique` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/checkEmailUnique` | `boolean` | — | `checkEmailUnique` | `system/SysUserController` (foundry-boot-manage) |
| POST | `/manage/system/user/changeStatus` | `AjaxResult` | — | `changeStatus` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/deptTreeData` | `List<Ztree>` | — | `deptTreeData` | `system/SysUserController` (foundry-boot-manage) |

## 二、前端分离接口 `/manage/api/**`（6 条）

| 方法 | 路径 | 返回类型 | 权限标识 | 处理方法 | 控制器 |
|------|------|----------|----------|----------|--------|
| ANY | `/manage/api/**` | `ResponseEntity<AjaxResult>` | — | `notFound` | `api/ApiFallbackController` (foundry-boot-manage) |
| GET | `/manage/api/auth/info` | `AjaxResult` | — | `info` | `api/system/ApiAuthController` (foundry-boot-manage) |
| GET | `/manage/api/auth/csrf` | `AjaxResult` | — | `csrf` | `api/system/ApiAuthController` (foundry-boot-manage) |
| GET | `/manage/api/dict/{dictType}` | `AjaxResult` | — | `dictType` | `api/system/ApiDictController` (foundry-boot-manage) |
| GET | `/manage/api/dict/batch` | `AjaxResult` | — | `batch` | `api/system/ApiDictController` (foundry-boot-manage) |
| GET | `/manage/api/menu/routers` | `AjaxResult` | — | `routers` | `api/system/ApiMenuController` (foundry-boot-manage) |

## 三、页面视图 Thymeleaf（保留，63 条）

| 方法 | 路径 | 返回类型 | 权限标识 | 处理方法 | 控制器 |
|------|------|----------|----------|----------|--------|
| GET | `/manage/common/download` | `void` | — | `fileDownload` | `common/CommonController` (foundry-boot-manage) |
| GET | `/manage/common/download/resource` | `void` | — | `resourceDownload` | `common/CommonController` (foundry-boot-manage) |
| GET | `/manage/monitor/cache` | `String` | — | `cache` | `monitor/CacheController` (foundry-boot-manage) |
| POST | `/manage/monitor/cache/getNames` | `String` | — | `getCacheNames` | `monitor/CacheController` (foundry-boot-manage) |
| POST | `/manage/monitor/cache/getKeys` | `String` | — | `getCacheKeys` | `monitor/CacheController` (foundry-boot-manage) |
| POST | `/manage/monitor/cache/getValue` | `String` | — | `getCacheValue` | `monitor/CacheController` (foundry-boot-manage) |
| GET | `/manage/monitor/data` | `String` | — | `index` | `monitor/DruidController` (foundry-boot-manage) |
| GET | `/manage/monitor/server` | `String` | — | `server` | `monitor/ServerController` (foundry-boot-manage) |
| GET | `/manage/monitor/logininfor` | `String` | — | `logininfor` | `monitor/SysLogininforController` (foundry-boot-manage) |
| GET | `/manage/monitor/operlog` | `String` | — | `operlog` | `monitor/SysOperlogController` (foundry-boot-manage) |
| GET | `/manage/monitor/operlog/detail/{operId}` | `String` | — | `detail` | `monitor/SysOperlogController` (foundry-boot-manage) |
| GET | `/manage/monitor/online` | `String` | — | `online` | `monitor/SysUserOnlineController` (foundry-boot-manage) |
| GET | `/manage/captcha/captchaImage` | `ModelAndView` | — | `getKaptchaImage` | `system/SysCaptchaController` (foundry-boot-manage) |
| GET | `/manage/system/config` | `String` | — | `config` | `system/SysConfigController` (foundry-boot-manage) |
| GET | `/manage/system/config/add` | `String` | — | `add` | `system/SysConfigController` (foundry-boot-manage) |
| GET | `/manage/system/config/edit/{configId}` | `String` | — | `edit` | `system/SysConfigController` (foundry-boot-manage) |
| GET | `/manage/system/dept` | `String` | — | `dept` | `system/SysDeptController` (foundry-boot-manage) |
| GET | `/manage/system/dept/add/{parentId}` | `String` | — | `add` | `system/SysDeptController` (foundry-boot-manage) |
| GET | `/manage/system/dept/edit/{deptId}` | `String` | — | `edit` | `system/SysDeptController` (foundry-boot-manage) |
| GET | `/manage/system/dept/selectDeptTree/{deptId}<br>/manage/system/dept/selectDeptTree/{deptId}/{excludeId}` | `String` | — | `selectDeptTree` | `system/SysDeptController` (foundry-boot-manage) |
| GET | `/manage/system/dict/data` | `String` | — | `dictData` | `system/SysDictDataController` (foundry-boot-manage) |
| GET | `/manage/system/dict/data/add/{dictType}` | `String` | — | `add` | `system/SysDictDataController` (foundry-boot-manage) |
| GET | `/manage/system/dict/data/edit/{dictCode}` | `String` | — | `edit` | `system/SysDictDataController` (foundry-boot-manage) |
| GET | `/manage/system/dict` | `String` | — | `dictType` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/add` | `String` | — | `add` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/edit/{dictId}` | `String` | — | `edit` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/detail/{dictId}` | `String` | — | `detail` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/system/dict/selectDictTree/{columnId}/{dictType}` | `String` | — | `selectDictTree` | `system/SysDictTypeController` (foundry-boot-manage) |
| GET | `/manage/index` | `String` | — | `index` | `system/SysIndexController` (foundry-boot-manage) |
| GET | `/manage/lockscreen` | `String` | — | `lockscreen` | `system/SysIndexController` (foundry-boot-manage) |
| GET | `/manage/system/menuStyle/{style}` | `void` | — | `menuStyle` | `system/SysIndexController` (foundry-boot-manage) |
| GET | `/manage/system/main` | `String` | — | `main` | `system/SysIndexController` (foundry-boot-manage) |
| GET | `/manage/login` | `String` | — | `login` | `system/SysLoginController` (foundry-boot-manage) |
| GET | `/manage/unauth` | `String` | — | `unauth` | `system/SysLoginController` (foundry-boot-manage) |
| GET | `/manage/system/loginPage` | `String` | `system:loginPage:view` | `page` | `system/SysLoginPageController` (foundry-boot-manage) |
| GET | `/manage/system/menu` | `String` | — | `menu` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/add/{parentId}` | `String` | — | `add` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/edit/{menuId}` | `String` | — | `edit` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/icon` | `String` | — | `icon` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/menu/selectMenuTree/{menuId}` | `String` | — | `selectMenuTree` | `system/SysMenuController` (foundry-boot-manage) |
| GET | `/manage/system/notice` | `String` | — | `notice` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/notice/add` | `String` | — | `add` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/notice/edit/{noticeId}` | `String` | — | `edit` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/notice/view/{noticeId}` | `String` | — | `view` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/notice/readUsers/{noticeId}` | `String` | — | `readUsers` | `system/SysNoticeController` (foundry-boot-manage) |
| GET | `/manage/system/user/profile` | `String` | — | `profile` | `system/SysProfileController` (foundry-boot-manage) |
| GET | `/manage/system/user/profile/resetPwd` | `String` | — | `resetPwd` | `system/SysProfileController` (foundry-boot-manage) |
| GET | `/manage/system/user/profile/avatar` | `String` | — | `avatar` | `system/SysProfileController` (foundry-boot-manage) |
| GET | `/manage/register` | `String` | — | `register` | `system/SysRegisterController` (foundry-boot-manage) |
| GET | `/manage/system/role` | `String` | — | `role` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/add` | `String` | — | `add` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/edit/{roleId}` | `String` | — | `edit` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/authDataScope/{roleId}` | `String` | — | `authDataScope` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/authUser/{roleId}` | `String` | — | `authUser` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/authUser/selectUser/{roleId}` | `String` | — | `selectUser` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/role/view/{roleId}` | `String` | — | `view` | `system/SysRoleController` (foundry-boot-manage) |
| GET | `/manage/system/user` | `String` | — | `user` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/add` | `String` | — | `add` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/edit/{userId}` | `String` | — | `edit` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/view/{userId}` | `String` | — | `view` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/resetPwd/{userId}` | `String` | — | `resetPwd` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/authRole/{userId}` | `String` | — | `authRole` | `system/SysUserController` (foundry-boot-manage) |
| GET | `/manage/system/user/selectDeptTree/{deptId}` | `String` | — | `selectDeptTree` | `system/SysUserController` (foundry-boot-manage) |
