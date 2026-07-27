export const ERROR_CODE_LIST = [400, 403, 422, 500];

export const approvalTypeArr = [
  "CASE_STOP",
  "CASE_STOP_REMOVE",
  "CASE_STOP_MODIFY",
  "SMS_CASE_STOP_MODIFY",
  "SMS_CASE_STOP_REMOVE",
  "PHONE_CASE_STOP_MODIFY",
  "PHONE_CASE_STOP_REMOVE",
  "ADJUSTMENT_OUT",
  "TAG_USER",
  "CASE_ADJUSTMENT",
  "WORK_ORDER",
  "WORK_ORDER_COMPLAINT_FILE",
  "WORK_ORDER_CANCEL",
  "PRIVATE_SMS_TEMPLATE",
  "WORK_PHONE_SHUTDOWN_OR_RESTART",
  "OUTER_REDUCTION",
  "LAW_ENTRUST",
  "LAW_CONSULT_REPAYMENT_SINGLE",
  "LAW_CONSULT_REPAYMENT_TWO",
  "LAW_SUPPLEMENT_EVIDENCE_UPLOAD",
  "LAW_LEAVE_CASE",
  "NEGOTIATE_REPAYMENT",
  "CONTACT_ADD",
  "CLOUD_MOBILE_SHUTDOWN_OR_RESTART",

  // 停调
  "CASE_MEDIATE",
  'CASE_MEDIATE_REMOVE',
  'CASE_MEDIATE_MODIFY',
  "SMS_CASE_MEDIATE_MODIFY",
  "SMS_CASE_MEDIATE_REMOVE",
  "PHONE_CASE_MEDIATE_MODIFY",
  "PHONE_CASE_MEDIATE_REMOVE",
]; // 排除这些类型

/**
 * 请求类型
 */
export const requestType = {
  Delete: "DELETE",
  Get: "GET",
  Post: "POST",
  Put: "PUT"
};

export const CALL_ASSIST_TYPE = {
  NO_ASSIST: 'NO_ASSIST',
  SYNC_ASSIST: 'SYNC_ASSIST',
  OFFINE_ASSIST: 'OFFINE_ASSIST'
}

/**
 * 消息类型
 */
export const reminderType = {
  repayment: {
    name: "还款提醒",
    value: "REPAYMENT",
    code: 69
  },
  followUp: {
    name: "跟进提醒",
    value: "FLLOWUP"
  },
  repaired: {
    value: "REPAIRED",
    name: "修复提醒"
  },
  derate: {
    value: "DERATE",
    name: "减免审批提醒"
  },
  apply: {
    value: "APPLY",
    name: "还款审核提醒"
  },
  assistApprove: {
    value: "ASSIST_APPROVE",
    name: "协催审批提醒"
  },
  visitApprove: {
    value: "VISIT_APPROVE",
    name: "外访申请审批提醒"
  },
  leaveCase: {
    value: "LEAVE_CASE",
    name: "留案案件提醒"
  },
  circulation: {
    value: "CIRCULATION",
    name: "提前流转审批提醒"
  },
  forceTurn: {
    value: "FORCE_TURN",
    name: "强制流转案件提醒"
  },
  memoModify: {
    value: "MEMO_MODIFY",
    name: "修改备注提醒"
  },
  caseExpire: {
    value: "CASE_EXPIRE",
    name: "案件到期提醒"
  },
  verification: {
    value: "VERIFICATION",
    name: "核销审批提醒"
  },
  followUpExport: {
    value: "FOLLOWUP_EXPORT",
    name: "跟进记录导出提醒"
  },
  judicial: {
    value: "JUDICIAL",
    name: "司法审批提醒"
  },
  dowloadFile: {
    value: "DOWNLOAD_FILE",
    name: "文件下载提醒"
  },
  caseImport: {
    value: "CASE_IMPORT",
    name: "案件导入提醒"
  },
  strategy: {
    value: "STRATEGY",
    name: "策略分配提醒"
  }
};

export const dashboardRankType = {
  amount: 0,
  count: 1,
  radio: 2
};

export const dashboardTimeType = {
  year: 0,
  month: 1,
  week: 2
};

export const dashboardQueryType = {
  inner: 1,
  outer: 2
};

/**
 * 颜色标记颜色
 */
export const CaseMarkColor = [
  {
    name: "无色",
    value: "NONE"
  },
  {
    name: "红色",
    value: "RED",
    color: "#F5CBCD"
  },
  {
    name: "蓝色",
    value: "BLUE",
    color: "#C9DDEB"
  },
  {
    name: "绿色",
    value: "GREEN",
    color: "#CDEBD5"
  }
];

/**
 * 案件操作申请类型
 */
export const ApplyType = {
  /**
   * 协催
   */
  assist: {
    name: "协催",
    value: "ASSIT_COLLECTOR"
  },
  /**
   * 协催留案
   */
  assistLeave: {
    name: "协催留案",
    value: "ASSIST_LEAVE_CASE"
  },
  /**
   * 减免
   */
  derate: {
    name: "减免",
    value: "DERATE_CASE"
  },
  /**
   * 暂停催收
   */
  pause: {
    name: "暂停催收",
    value: "PAUSE_CASE"
  },
  /**
   * 委外调账
   */
  adjustment: {
    name: "委外调账",
    value: "ADJUSTMENT_OUT"
  },
  /**
   * 正常留案
   */
  leave: {
    name: "正常留案",
    value: "LEAVE_CASE"
  },
  /**
   * 核销
   */
  verify: {
    name: "核销",
    value: "VERIFY_DESTORY"
  },
  /**
   * 停催激活
   */
  active: {
    name: "停催激活",
    value: "PAUSE_CASE_ACTIVE"
  },
  robbery: {
    name: "抢案共享",
    value: "ROBCASE_SHARE"
  },
  /**
   * 流转
   */
  turn: {
    name: "流转",
    value: "TURN_CASE"
  },
  /**
   * 人工划扣
   */
  repay: {
    name: "人工划扣",
    value: "REPAY_AUTO"
  },
  /**
   * 案件回收
   */
  recycle: {
    name: "案件回收",
    value: "CASE_RECYLE"
  }
};

export enum MENU_CHANNEL {
  /**
   * 不代表任何如口,(公共查询可以使用)
   */
  NONE = -1,
  /**
   * 电催待催收
   */
  Tel_await,
  /**
   * 电催个人案件
   */
  Tel_personal,
  /**
   * 电催团队案件
   */
  Tel_team,
  /**
   * 电催归C
   */
  Tel_turn,
  /**
   * 电催已结清
   */
  Tel_settle,
  /**
   * 电催回收
   */
  Tel_recover,
  /**
   * 电催停催
   */
  Tel_closed,
  /**
   * 外访待分配
   */
  Visit_await,
  /**
   * 外访个人
   */
  Visit_personal,
  /**
   * 外访团队
   */
  Visit_team,
  /**
   * 外访归C
   */
  Visit_turn,
  /**
   * 外访结清
   */
  Visit_settle,
  /**
   * 外访回收
   */
  Visit_recover,
  /**
   * 外访停催
   */
  Visit_closed,
  /**
   * 法务待催收
   */
  Legal_await,
  /**
   * 法务个人案件
   */
  Legal_personal,
  /**
   * 法务团队案件
   */
  Legal_team,
  /**
   * 法务归C
   */
  Legal_turn,
  /**
   * 法务已结清
   */
  Legal_settle,
  /**
   * 法务回收
   */
  Legal_recover,
  /**
   * 法务停催
   */
  Legal_closed,
  /**
   * 外访协催待分配
   */
  Assist_visit_await,
  /**
   * 外访协催催收中
   */
  Assist_visit,
  /**
   * 电催协催待分配
   */
  Assist_tel_await,
  /**
   * 电催协催催收中
   */
  Assist_tel,
  /**
   * 法务协催催收中
   */
  Assist_legal,
  /**
   * 法务协催待分配
   */
  Assist_legal_await,
  /**
   * 法务协催个人催收
   */
  Assist_legal_personal,
  /**
   * 法务协催团队催收
   */
  Assist_legal_team,
  /**
   * 诉讼待分配
   */
  Lawsuit_await,
  /**
   * 诉讼催收中
   */
  Lawsuit,
  /**
   * 欺诈待分配
   */
  Fraudulent_await,
  /**
   * 欺诈催收中
   */
  Fraudulent,
  /**
   * 案件管理-导入中的
   */
  Case_imported,
  /**
   * 案件管理-待分配的
   */
  Case_await,
  /**
   * 案件管理-回收案件池
   */
  Case_recover,
  /**
   * 委外待分配
   */
  Outsource_await,
  /**
   * 委外催收中
   */
  Outsource,
  /**
   * 委外归C
   */
  Outsource_turn,
  /**
   * 委外结清
   */
  Outsource_settle,
  /**
   * 委外回收的
   */
  Outsource_recover,
  /**
   * 委外诉讼待分配
   */
  Outsource_lawsuit_await,
  /**
   * 委外诉讼
   */
  Outsource_lawsuit,
  /**
   * 委外对账
   */
  Outsource_checking,
  /**
   * 业务查询-案件查询
   */
  Query_case_query,
  /**
   * 信修案件
   */
  Letter_repair_case,
  /**
   * 抢案
   */
  Case_of_robbery,
  /**
   * 短信催收
   */
  Message_collection,
  /**
   * 车库管理
   */
  Car_management,
  /**
   * 库存车辆
   */
  Car_garage,
  /**
   * 库管审批
   */
  Car_warehouse_approval,
  /**
   * 案件流转查询
   */
  Case_return_query,
  /**
   * 回款明细报表
   */
  Repayment_report,
  /**
   * 还款确认
   */
  Repayment_confirmation,
  /**
   * 入库车辆报表
   */
  Warehousing_vehicle_report,
  /**
   * 佣金报表
   */
  Commission_report,
  /**
   * 绩效报表
   */
  Performance_report,
  /**
   * 客群管理
   */
  Customer_group,
  /**
   * 队列案件池
   */
  Queue_pool
}

/**
 * 当前案件业务类型
 */
export const CASE_CHANNEL = {
  /**
   * 电催
   */
  tel: "TEL",
  /**
   * 外访
   */
  visit: "VISIT",
  /**
   * 法催
   */
  legal: 'LEGAL',
  /**
   * 委外
   */
  OUTER: "OUT",
  /**
   * 核销
   */
  verify: "VERIFY",
  /**
   * 案件导入
   */
  import: "IMPORT",
  /**
   * 协催
   */
  assist: "ASSIST",
  /**
   * 电催协催
   */
  assist_tel: "ASSIST_TEL",
  /**
   * 外访协催
   */
  assist_visit: "ASSIST_VISIT",
  /**
   * 法务协催
   */
  assist_legal: "ASSIST_LEGAL",
  /**
   * 案件导入待分配
   */
  undistributed: "UNDISTRIBUTED",
  /**
   * 信用修复
   */
  CREDIT_REPAIR: "REPAIR",
  /**
   * 诉讼
   */
  law: "LAW",
  /**
   * 欺诈
   */
  fraud: "FRAUD",
  /**
   * 法务
   */
  LEGAL_URGE: "LEGAL_URGE"
};

/**
 * 停催类型
 */
export const CASE_HALT_CATEGORY = {
  /**
   * 案件停催
   */
  CASE_HALT: "CASE_HALT",
  /**
   * 电话停催
   */
  TEL_HALT: "TEL_HALT",
  /**
   * 信函停催
   */
  LETTER_HALT: "LETTER_HALT",
  /**
   * 短信停催
   */
  MESSAGE_HALT: "MESSAGE_HALT",
  // 电话激活
  TEL_ACTIVE: 'TEL_ACTIVE',
  // 短信激活
  MESSAGE_ACTIVE: 'MESSAGE_ACTIVE'
};

/**
 * 案件分配模式
 */
export const DISTRIBUTION_TYPE = [
  { name: "输入数量分配", value: "BY_CUSTOMIZE" },
  { name: "综合分配", value: "BY_INTEGRATE" },
  { name: "按金额平均分配", value: "BY_MONEY" },
  { name: "按数量平均分配", value: "BY_NUMBER" }
];
/**
 * 上传功能菜单类型
 */
export const importMenuType = {
  // 账户标签
  accountTag: 'accountTag',
  // 客户标签
  coustomerTag: 'coustomerTag',
  // 名单剔除
  listRemoved: 'listRemoved',
  // 待分配上传
  waitDistribution: 'waitDistribution'
};
// 代码参数类型
export const CODE_PARAMETERS = {
  // 客观码
  KG_CODE: 'KG_CODE',
  // 行动码
  XD_CODE: 'XD_CODE',
  // 修饰码
  XS_CODE: 'XS_CODE',
  // 渠道码
  QD_CODE: 'QD_CODE',
  // 留案原因码
  LA_CODE: 'LA_CODE'
};
/**
 * 页面按钮(新增、修改、日志...)
 */
export const OPERATION_TYPE = {
  // 默认
  DEFAULT: '',
  // 新增
  ADD: 'OPERATION_ADD',
  // 编辑
  edit: 'OPERATION_EDIT',
  // 查看
  SEE: 'OPERATION_SEE',
  // 账户剔除
  ACCOUNT: 'ACCOUNT_ELIMINATION',
  // 客户剔除
  CUSTOMER: 'CUSTOMER_ELIMINATION',
  // 审批日志查看
  APPROVAL: 'APPROVAL_LOG',
  // 剔除日志查看
  ELIMINATION: 'ELIMINATION_LOG',
};
/**
 * 软电话错误消息提示
 */
export const SOFTPHONE_ERROR_MESSAGE = {
  40: '没有更多可用的Licenses',
  41: '话机异常，请检查话机',
  42: '资源已回收',
  43: '',
  50: '未知的错误代码, 请求不能处理',
  51: '该座席未上线',
  52: '内部错误',
  53: '请求参数是无效的',
  54: '没有连接到交换机',
  55: '协议版本错误',
  56: '',
  57: '话机异常，请检查话机',
  58: '话机异常，请检查话机',
  59: '未在配置库中配置该分机',
  61: '请求中的分机无效',
  71: '无效的号码',
  93: '目标状态无效',
  96: '不能添加一个新的呼叫到会议中',
  415: '目标号码无效',
  527: '该工号已登录',
  565: '无效的状态',
  1008: '拒绝邀请',
  1019: '会话无应答',
  1141: '请求的对象不兼容',
  1161: '',
  10101: '与Genesys Server连接失败',
  10102: '目标号码为空或无效',
  10103: '通话未开始或已结束',
  10104: '座席签入失败',
  10105: '座席签出失败',
  10106: '座席状态改变失败',
  10107: '电话呼叫失败',
  10108: '电话接听失败',
  10109: '电话挂断失败',
  10110: '通话保持失败',
  10111: '通话取回失败',
  10112: '两步转接发起失败',
  10113: '两步转接完成失败',
  10114: '两步会议发起失败',
  10115: '两步会议完成失败',
  10116: '单步转接失败',
  10117: '电话盲转失败',
  10118: '单步会议失败',
  10119: '将会议一方置为耳聋模式失败',
  10120: '将会议一方取消耳聋模式失败',
  10121: '添加随路数据失败',
  10122: '删除随路数据失败',
  10123: '更新随路数据失败',
  10124: '打开静音失败',
  10125: '关闭静音失败',
  10126: '发送DTMF失败',
  10127: '发送用户事件失败',
  10128: '监听电话失败',
  10129: '取消监听电话失败',
  10130: '将会议一方踢出会议失败'
};
/**
 * 工作台类型
 */
export const WORK_TYPE = {
TEL_PERSON: '0', // 电催个人永久停催
TEL_TEAM: '1', //  电催团队永久停催
OUTER_PERSON: '2', // 委外个人手机拨号
OUTER_TEAM: '3', // 委外团队手机拨号
ALLS: '4', // 综合查询
INBOUND: '5', // Inbound查询手机拨号
TEL_SETTLE: '6', // 电催出催页面
TEL_ALL: '7', // 电催全部案件池
OUTER_ALL: '8', // 委外全部案件池
FORECAST: '9', // 预测外呼
OUTER_USER: '10', // 委外客户列表
OUTER_ALLOT: '11', // 委外待分配池
INFORMATION: '12', // 消息列表
};
/**
 * 催收类型
 */
 export const COLLECTION_TYPE = {
 // 委外
 OUTER: 'OUTER',
 // 电催
 TEL: 'tel'
 }

/**
 * 越权改造，新权限
 */
export const PEMISSION_TYPE ={
  // 电催个人
  TEL_PERSONAL: 'TEL_PERSONAL',
  // 电催团队
  TEL_TEAM: 'TEL_TEAM',
  // 电催全部：
  TEL_ALL: 'TEL_ALL',
  // 委外个人
  OUTER_PERSONAL: 'OUTER_PERSONAL',
  // 委外团队
  OUTER_TEAM: 'OUTER_TEAM',
  // 综合查询
  COMPREHENSIVE_QUERY: 'COMPREHENSIVE_QUERY',
  // 进线列表
  INBOUND_LIST: 'INBOUND_LIST',
  // 出催案件
  OUT_CASE: 'OUT_CASE',
  // 委外客户列表
  OUTER_CUSTOMER_LIST: 'OUTER_CUSTOMER_LIST',
  // 委外待分配池
  OUTER_WAIT_ALLOCATION_POOL: 'OUTER_WAIT_ALLOCATION_POOL',
}

/**
 * 呼叫类型
 */
  export const CALL_TYPE = {
  // 外呼
  OUT: '1',
  // 预测外呼
  FORECAST: '9',
  // AI转人工
  AI_MANUAL: '11'
  }

/**
 * 供应商类型
 */
export const AGENT_TYPE = {
  DUYAN: 'duyan', // 度言
  GENESYS: 'genesys', // 亿迅
  AOCHUANG: 'aochuang', // 奥创
  HECC:'hecc' // 自研呼叫中心
}

/**
 * 供应商类型名称
 */
 export const AGENT_TYPE_NAME = {
  duyan: '度言', // 度言
  genesys: '亿迅', // 亿迅
  hecc:'自研' // 自研呼叫中心
}

/**
 * 下催callType映射
 */
export const FOLLOWUP_CALL_TYPE = {
  0: '人工',
  1: '呼入',
  2: '一键外呼',
  3: '预测外呼',
  6: '客服转接',
  7: '自主拨号',
  10: '呼出(实时人案匹配)',
  11: 'AI在线转人工',
  20: '客服咨询',
}

export const CASE_STATUS_OPTIONS = [{
  code: "FILING",
  name: "已立案"
}, {
  code: "RESOLVED_APPLYING",
  name: "结案审批中"
}, {
  code: "RESOLVED",
  name: "已结案"
}, {
  code: "EXPIRED",
  name: "已过期"
}]
