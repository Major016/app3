# system-manage — 系统管理

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/system-manage` |
| Server | `src/config/server/management-service/` |
| Service | `src/services/management-service/` |
| Store | `store/modules/system-manage.store.ts` |
| 路由 | `src/router/system-manage.route.ts` |
| 通用组件 | `src/components/system-manage/` |

## 业务定位

运营 / 管理员配置系统的核心入口：

- 用户、角色、权限资源
- 公司、部门、机构配置
- 黑名单
- 经办号码、自研号码、手机号 / 代码维护
- 排班（workforce-manage）
- 系统参数、常量、日志
- 减免规则、扣款查询
- 人脸识别、租户配置、用户迁移、云手机账号

## 页面（部分）

```
pages/system-manage/
├── user-manage.vue                 # 用户管理
├── role-manage.vue                 # 角色管理
├── company-manage.vue              # 公司管理
├── workforce-manage.vue            # 排班
├── blacklist-manage.vue            # 黑名单
├── agent-number-manage.vue         # 经办号码
├── self-developed-number-manage.vue
├── tel-code-manage.vue             # 电话代码
├── area-code.vue                   # 区号
├── phone-account-manage.vue
├── phone-account-table.vue
├── phone-account-configlist.vue
├── phone-account-upload.vue
├── code-parameter.vue              # 代码参数
├── constant-manage.vue             # 常量管理
├── system-parameter-manage.vue     # 系统参数
├── system-log.vue                  # 系统日志
├── audit-search.vue                # 审计查询
├── outsourcing.vue                 # 委外配置
├── user-migration-manage.vue       # 用户迁移
├── message-demo.vue
├── cloud-phone-account-manage/
├── deduct-money-inquire/           # 扣款查询子目录
├── derate-apply-inquire/           # 减免申请查询
├── derate-rule-config/             # 减免规则
├── face-comparison-list/           # 人脸比对列表
└── tenant-configuration/           # 租户配置
```

## Service 列表（management-service 节选）

`src/services/management-service/`：

- `login.service.ts` / `user.service.ts` / `role.service.ts` — 登录 + 用户 + 角色
- `company.service.ts` / `department.service.ts` — 组织架构
- `blacklist-manage.service.ts`
- `agent-number.service.ts` / `self-number.service.ts` / `tel-code-manage.service.ts`
- `workforce-manage.service.ts`
- `system-param.service.ts` / `system-log.service.ts` / `constantconfig.service.ts`
- `derate-rule-config.service.ts` / `deduct-money-inquire-service.ts`
- `face.service.ts` / `tenant-config.service.ts` / `user-device.service.ts` / `user-migration-manage.service.ts`
- `outsource-settle.service.ts` / `code-prarmeter.service.ts`

## 权限模型

```mermaid
flowchart LR
    Login[登录 LoginService.getUserByToken] --> Store[store.userData]
    Login --> Resource[loginService.getAllResourcesByRoleId]
    Resource --> Menu[menuResourceResponses]
    Resource --> Control[controlResourceResponses]
    Menu --> Router[router/index.ts<br/>动态菜单守卫]
    Control --> Auth["@Auth(code) 装饰器 + v-auth 指令"]
```

- 启动时由 `core/bootstrap/store.init.ts` 拉取用户与资源，写入 Vuex。
- `@Auth(code)` 装饰器在 `core/decorator.ts` 中定义。
- 页面 / 按钮的权限通过 `controlResourceResponses` 数组匹配 controlCode。

## 注意

- 用户登录依赖 `face.controller.ts`（人脸登录）与 `login.controller.ts`，两套接口交替使用，请勿合并。
- `phone-account-*` 系列 4 个页面是同一业务的不同视图（管理、表格、配置、上传），共享 `services/management-service/agent-number.service.ts`。
- 减免规则页面与减免申请查询页面分别在 `derate-rule-config/` 与 `derate-apply-inquire/` 子目录中，注意区分。
