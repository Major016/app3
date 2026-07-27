const CompanyManage = () => import('~/pages/system-manage/company-manage.vue')
const RoleManage = () => import('~/pages/system-manage/role-manage.vue')
const UserManage = () => import('~/pages/system-manage/user-manage.vue')
const PhoneAccountManage = () => import('~/pages/system-manage/phone-account-manage.vue')
const WorkforceManage = () => import('~/pages/system-manage/workforce-manage.vue')
const AuditSearch = () => import('~/pages/system-manage/audit-search.vue')
const FaceComparisonList = () => import('~/pages/system-manage/face-comparison-list/index.vue')
const SystemParameterManage = () => import('~/pages/system-manage/system-parameter-manage.vue')
const SystemLog = () => import('~/pages/system-manage/system-log.vue')
const Outsourcing = () => import('~/pages/system-manage/outsourcing.vue')
const AreaCode = () => import('~/pages/system-manage/area-code.vue')
const CodeParameter = () => import('~/pages/system-manage/code-parameter.vue')
const MessageDemo = () => import('~/pages/system-manage/message-demo.vue')
const AgentNumberManage = () => import('~/pages/system-manage/agent-number-manage.vue')
const SelfDevelopedNumberManage = () => import('~/pages/system-manage/self-developed-number-manage.vue')
const ConstantManage = () => import('~/pages/system-manage/constant-manage.vue')
const BlacklistManage = () => import('~/pages/system-manage/blacklist-manage.vue')
const TelCodeManage = () => import('~/pages/system-manage/tel-code-manage.vue')
const UserMigrationManage = () => import('~/pages/system-manage/user-migration-manage.vue')
const DerateRuleConfig = () => import("~/pages/system-manage/derate-rule-config/index.vue")
const DerateApplyInquire = () => import("~/pages/system-manage/derate-apply-inquire/index.vue")
const DeductMoneyInquire = () => import("~/pages/system-manage/deduct-money-inquire/index.vue")
const CloudPhoneAccountManage = () =>import("~/pages/system-manage/cloud-phone-account-manage/index.vue" );
const TenantConfiguration = () =>import("~/pages/system-manage/tenant-configuration/index.vue" );

export default [
  {
    path: '/system-manage/deduct-money-inquire',
    name: 'deduct-money-inquire',
    component: DeductMoneyInquire,
  },
  {
    // 减免规则配置
    path: '/system-manage/derate-apply-inquire',
    name: 'derate-apply-inquireg',
    component: DerateApplyInquire
  },
  {
    // 减免规则配置
    path: '/system-manage/derate-rule-config',
    name: 'derate-rule-config',
    component: DerateRuleConfig
  },
  {
    // 租户配置页面
    path: '/system-manage/tenant-configuration',
    name: 'tenant-configuration',
    component: TenantConfiguration
  },
  {
    // 公司管理
    path: '/system-manage/company-manage',
    name: 'company-manage',
    component: CompanyManage
  },
  {
    // 角色管理
    path: '/system-manage/role-manage',
    name: 'role-manage',
    component: RoleManage
  },
  {
    // 工作手机账号管理
    path: '/system-manage/phone-account-manage',
    name: 'phone-account-manage',
    component: PhoneAccountManage
  },
  {
    // 云手机账号管理
    path: "/system-manage/cloud-phone-account-manage",
    name: "cloud-phone-account-manage",
    component: CloudPhoneAccountManage
  },
  {
    // 用户机构管理
    path: '/system-manage/user-manage',
    name: 'user-manage',
    component: UserManage
  },
  {
    // 排班管理
    path: '/system-manage/workforce-manage',
    name: 'workforce-manage',
    component: WorkforceManage
  },
  {
    // 稽核查询
    path: '/system-manage/audit-search',
    name: 'audit-search',
    component: AuditSearch
  },
  {
    // 稽核查询
    path: '/system-manage/faceComparisonList',
    name: 'faceComparisonList',
    component: FaceComparisonList
  },
  {
    // 系统参数管理
    path: '/system-manage/system-parameter-manage',
    name: 'system-parameter-manage',
    component: SystemParameterManage
  },
  {
    // 系统日志
    path: '/system-manage/system-log',
    name: 'system-log',
    component: SystemLog
  },{
    // 外包机构管理
    path: '/system-manage/outsourcing',
    name: 'outsourcing',
    component: Outsourcing
  },{
    // 地区码配置
    path: '/system-manage/area-code',
    name: 'area-code',
    component: AreaCode
  },{
    // 代码参数配置
    path: '/system-manage/code-parameter',
    name: 'code-parameter',
    component: CodeParameter
  },{
    // 短信模板配置
    path: '/system-manage/message-demo',
    name: 'message-demo',
    component: MessageDemo
  },
  {
    // 自研坐席号配置
    path: '/system-manage/self-developed-number-manage',
    name: 'self-developed-number-manage',
    component: SelfDevelopedNumberManage
  },
   {
    // 坐席号配置
    path: '/system-manage/agent-number-manage',
    name: 'agent-number-manage',
    component:  AgentNumberManage
  },
   {
    // 常量配置管理
    path: '/system-manage/constant-manage',
    name: 'constant-manage',
    component: ConstantManage,
    meta: { keepAlive: true,isBack: true},
  }, {
    // 红警名单管理
    path: '/system-manage/blacklist-manage',
    name: 'blacklist-manage',
    component: BlacklistManage
  }, {
    // 电话码管理
    path: '/system-manage/tel-code-manage',
    name: 'tel-code-manage',
    component: TelCodeManage
  }, {
    // 用户递补规则管理
    path: '/system-manage/user-migration-manage',
    name: 'user-migration-manage',
    component: UserMigrationManage
  }
]
