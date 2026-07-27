# customer — 客户域：客群、画像、人员

## 概述

| 项 | 值 |
|----|----|
| 包路径 | `src/pages/customer-group-management` + `src/pages/customer-portrait` + `src/pages/person-management` |
| Service | `src/services/person-service/` |
| 路由 | `src/router/customer-group-management.route.ts`、`portrait-characteristics.route.ts`、`person-management.route.ts`、`portrait-characteristics.route.ts` |

## 业务定位

围绕"客户/人员"维度提供：

- **客群管理**（customer-group-management）：客户标签、账户标签、案件类型调整。
- **客户画像**（customer-portrait）：综合特征视图。
- **人员管理**（person-management）：人员规则配置。

## 页面

```
pages/customer-group-management/
├── account-tag-adjustment.vue       # 账户标签调整
├── account-tag-query.vue            # 账户标签查询
├── customer-label-adjustment.vue    # 客户标签调整
├── customer-tag-query.vue           # 客户标签查询
├── label-creation.vue               # 标签新建
├── case-adjustment-type-setting.vue # 案件调整类型设置
└── case-type-adjustment.vue         # 案件类型调整

pages/customer-portrait/
└── portrait-characteristics.vue     # 画像特征

pages/person-management/
├── components/
├── constant.ts
└── person-management-rule-config.vue
```

## Service

`src/services/person-service/person-management.service.ts` — 人员规则查询、保存、校验。

## 注意

- 客户标签与案件标签是两套体系，对应不同 controller，编辑时务必看清。
- `customer-portrait` 与 `synthesize-query-manage` 中的画像类查询职责重叠，新增需求请优先在画像页扩展。
