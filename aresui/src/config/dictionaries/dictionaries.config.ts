export const WORKORDER_STATUS = [
  {
    name: "待分配",
    code: 0
  },
  {
    name: "待处理",
    code: 1
  },
  {
    name: "处理中",
    code: 2
  },
  {
    name: "待审批",
    code: 7
  },
  {
    name: "已过期",
    code: 3
  },
  {
    name: "已完成",
    code: 4
  },
  {
    name: "已踢退",
    code: 5
  },
  {
    name: "已作废",
    code: 6
  }
];

export const stopCollectionStatusOptions = [
  {
    name: "是",
    code: "YES"
  },
  {
    name: "否",
    code: "NO"
  }
];

export const stopCollectionStatusEnum = stopCollectionStatusOptions.reduce(
  (obj, item) => {
    const { name, code } = item;
    obj[code] = name;
    return obj;
  },
  {}
);

export const customerStatusOptions = [
  {
    name: "委外中",
    code: "IN_THE_OUTSOURCING"
  },
  {
    name: "已留案",
    code: "LEAVE_A_CASE"
  },
  {
    name: "已回收",
    code: "RECOVERED"
  }
];
export const customerStatusEnum = customerStatusOptions.reduce((obj, item) => {
  const { name, code } = item;
  obj[code] = name;
  return obj;
}, {});

export const jobStatusOptions = [
  {
    name: "在职",
    code: "ONTHEJOB"
  },
  {
    name: "离职",
    code: "DIMISSION"
  }
];
