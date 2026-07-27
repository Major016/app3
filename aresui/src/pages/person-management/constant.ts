export const FORMDATAINIT = {
  ruleName: "",
  ruleConfigType: "",
  status: "",
  replaceConfigStatus: "CLOSE",
  bpmCode:"",
  bpmSecondCategory: "",
  bpmThirdCategory: "",
  ruleDescription:"",
  itemDetails: [
      {
          itemCode: "PERSON_INFO_ORG",
          itemName: "组织机构",
          configMode: "predefined",
          itemGroup:'PERSON',
          status: false,
          index:1,
          configValue: {
              value: null
          },
      },
      {
          itemCode: "PERSON_INFO_TYPE",
          itemName: "人员类型",
          configMode: "predefined",
          itemGroup:'PERSON',
          status: false,
          index:2,
          configValue: {
              value: null
          },
          
      },
      {
          itemCode: "PERSON_INFO_MODEL",
          itemName: "模块",
          configMode: "predefined",
          itemGroup:'PERSON',
          status: false,
          index:3,
          configValue: {
              value: null
          },
      },
      {
          itemCode: "PERSON_INFO_ADMIN",
          itemName: "是否管理员",
          itemGroup:'PERSON',
          status: false,
          index:4,
          configMode: "predefined",
          configValue: {
              value: 'CLOSE'
          },
      },
      {
          itemCode: "PERSON_INFO_ASSIST",
          itemName: "座席辅助类型",
          itemGroup:'PERSON',
          status: false,
          index:5,
          configMode: "predefined",
          configValue: {
              value: 'NO_ASSIST'
          },
      },
      {
          itemCode: "PERSON_INFO_CASE_SWITCH",
          itemName: "分案开关",
          itemGroup:'PERSON',
          status: false,
          index:6,
          configMode: "predefined",
          configValue: {
              value: 'CLOSE'
          },
      },
      {
          itemCode: "PERSON_INFO_CASE_COEFFICIENT",
          itemName: "分案系数",
          itemGroup:'PERSON',
          status: false,
          index:7,
          configMode: "predefined",
          configValue: {
              value: '0'
          },
      },
      {
          itemCode: "PERSON_INFO_ROLE",
          itemName: "角色",
          configMode: "predefined",
          itemGroup:'PERSON',
          status: false,
          index:8,
          configValue: {
              value: [],
              operationType: null
          },
      },
      {
          itemCode: "PERSON_INFO_CASE_ADJUST",
          itemName: "案件调整",
          configMode: "predefined",
          itemGroup:'OTHER',
          status: false,
          index:9,
          configValue: {
              value: null,
          },
          
      },
      {
          itemCode: "PERSON_INFO_RULE_ADJUST",
          itemName: "规则码资源调整",
          configMode: "predefined",
          itemGroup:'OTHER',
          status: false,
          index:10,
          configValue: {
              value: [],
              operationType: null,
          },
      },
      {
          itemCode: "PERSON_INFO_AGENT_ADJUST",
          itemName: "座席号调整",
          configMode: "predefined",
          itemGroup:'OTHER',
          status: false,
          index:11,
          configValue: {
              value: null,
              operationType: null,
          },
      },
      {
          itemCode: "PERSON_INFO_SCHEDULE_ADJUST",
          itemName: "班表调整",
          configMode: "predefined",
          itemGroup:'OTHER',
          status: false,
          index:12,
          configValue: {
              value: null,
          },
      },
      {
          itemCode: "PERSON_INFO_MOBILE_ADJUST",
          itemName: "手机账号移除",
          configMode: "predefined",
          itemGroup:'OTHER',
          status: false,
          index:13,
          configValue: {
              value: null,
          },
      },
      {
          itemCode: "REPLACE_ORG_SWITCH",
          itemName: "组织机构继承",
          itemGroup:'REPLACE',
          status: false,
          index:14,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_PERSON_TYPE_SWITCH",
          itemName: "人员类型继承",
          itemGroup:'REPLACE',
          status: false,
          index:15,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_ADMIN_SWITCH",
          itemName: "管理员继承",
          itemGroup:'REPLACE',
          status: false,
          index:16,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_MODLE_SWITCH",
          itemName: "模块继承",
          itemGroup:'REPLACE',
          status: false,
          index:17,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_CASE_SWITCH",
          itemName: "分案开关继承",
          itemGroup:'REPLACE',
          status: false,
          index:18,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_CASE_PROPORTION",
          itemName: "分案系数继承",
          itemGroup:'REPLACE',
          status: false,
          index:19,
          configValue: {
              code: 'PERSON',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_ROLE",
          itemName: "角色信息继承",
          itemGroup:'REPLACE',
          status: false,
          index:20,
          configValue: {
              code: 'ROLE',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_RULE_CODE",
          itemName: "规则码继承",
          itemGroup:'REPLACE',
          status: false,
          index:21,
          configValue: {
              code: 'ROLE',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_CASE",
          itemName: "案件继承",
          itemGroup:'REPLACE',
          status: false,
          index:22,
          configValue: {
              code: 'ROLE',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_MONTH_ALLOCATED_AMOUNT",
          itemName: "月度累计金额覆盖",
          itemGroup:'REPLACE',
          status: false,
          index:23,
          configValue: {
              code: 'ROLE',
              value: '',
          },
      },
      {
          itemCode: "REPLACE_SCHEDULE_ADJUST",
          itemName: "替补人班表调整",
          configMode: "customize",
          itemGroup:'REPLACE',
          status: false,
          index:24,
          configValue: {
              code: 'ACTION',
              value: '',
          },
      },
      {
          itemCode: "",
          itemName: "班表调整场景",
          configMode: "customize",
          itemGroup:'SCHEDULE',
          status: false,
          index: 25,
          configValue: {
              min: "", 
              max: ""
          },
      },
  ],
};

export const STATUSCONFIG = [
  {
    name: "启用",
    code: "OPEN"
  },
  {
    name: "停用",
    code: "CLOSE"
  }
];

export const TYPECONFIG = [
  {
    name: "人员信息调整",
    code: "PERSON"
  },
  {
    name: "排班信息调整",
    code: "SCHEDULE"
  }
];

export const SUBSTITUTIONCONFIG = [
  {
    name: "是",
    code: "OPEN"
  },
  {
    name: "否",
    code: "CLOSE"
  }
];

export const DEFINDEFINITIONCONFIG = [
  {
    name: "配置预定义",
    code: "predefined"
  },
  { name: "配置自定义", code: "customize" }
];

export const ISSWITCH = [
  {
    name: "开启",
    code: "OPEN"
  },
  {
    name: "关闭",
    code: "CLOSE"
  }
];

export const ISADMINISTRATOR = [
  {
    name: "是",
    code: true
  },
  {
    name: "否",
    code: false
  }
];

export const ISSEACONFIG = [
  {
    name: "不参与",
    code: "NO_ASSIST"
  },
  {
    name: "实时辅助",
    code: "SYNC_ASSIST"
  },
  {
    name: "离线辅助",
    code: "OFFINE_ASSIST"
  }
];

export const CASECONFIG = [
  {
    name: "案件次日均撒",
    code: "NEXT_DAY_AVERAGE"
  },
  {
    name: "案件次日均撒（电催）",
    code: "NEXT_DAY_AVERAGE_TEL"
  },
  {
    name: "案件次日均撒（委外）",
    code: "NEXT_DAY_AVERAGE_OUTER"
  }
];

export const REGULARCODECONFIG = [
  {
    name: "默认移除",
    code: "REMOVE"
  },
  {
    name: "自定义添加",
    code: "CUSTOMIZE_ADD"
  },
  {
    name: "预添加",
    code: "PRE_ADD"
  }
];

export const SEATNUMBERCONFIG = [
  {
    name: "坐席号移除",
    code: "REMOVE"
  },
  {
    name: "坐席号分配",
    code: "ADD"
  }
];

export const DIMISSIONCONFIG = [
  {
    name: "离职调整",
    code: "DIMISSION"
  },
  {
    name: "自定义调整",
    code: "SCHEDULE"
  }
];

export const SCHEDULECONFIG = [
  {
    name: "单人换班",
    code: "SCHEDULE_SINGLE_SHIFT"
  },
  {
    name: "多人换班",
    code: "SCHEDULE_MULTIPLE_SHIFT"
  },
  {
    name: "加班申请",
    code: "SCHEDULE_OVERTIME_APPLICATION"
  },
  {
    name: "请假申请",
    code: "SCHEDULE_LEAVE_APPLICATION"
  },
  {
    name: "加班取消",
    code: "SCHEDULE_OVERTIME_CANCEL"
  },
  {
    name: "请假取消",
    code: "SCHEDULE_LEAVE_CANCEL"
  }
];

export const BPMCODECONFIG = [
  {
    name: "人员信息变更流程",
    code: "PERSON_BPM"
  },
  {
    name: "班表状态调整流程",
    code: "SCHEDULE_BPM"
  },
  {
    name: "空流程",
    code: "BLANK_BPM"
  }
];

export const BPMCODECONFIGOBJ = {
  PERSON_BPM:'人员信息变更流程',
  SCHEDULE_BPM:'班表状态调整流程',
  BLANK_BPM:'空流程'
}

export const EXECUTESTATUS = [
  {
    name: "待执行",
    code: "INIT"
  },
  {
    name: "执行中",
    code: "RUNNING"
  },
  {
    name: "部分执行",
    code: "PART_DONE"
  },
  {
    name: "执行失败",
    code: "FAIL"
  },
  {
    name: "执行成功",
    code: "SUCCESS"
  }
]

export const BPMRESULT = [
  {
    name: "通过",
    code: "PASS"
  },
  {
    name: "拒绝",
    code: "REFUSED"
  },
]

export const ROLECONFIG = [
  {
    name: "追加",
    code: "ADD"
  },
  {
    name: "覆盖",
    code: "COVER"
  },
  {
    name: "删除",
    code: "DELETE"
  },
]