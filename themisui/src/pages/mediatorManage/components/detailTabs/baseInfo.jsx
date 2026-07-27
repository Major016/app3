export const baseInfo = (config = {}) => {
  return {
    type: 'wrapper',
    size: 'none',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'deptName',
            type: 'input-text',
            label: '组织机构',
          },
          {
            name: 'userName',
            type: 'input-text',
            label: '用户名',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'realName',
            type: 'input-text',
            label: '姓名',
          },
          {
            name: 'employeeNumber',
            type: 'input-text',
            label: '工号',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'jobMarket',
            type: 'input-text',
            label: '职场',
          },
          {
            name: 'userEmail',
            type: 'input-text',
            label: '邮箱',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'userStatusDesc',
            type: 'input-text',
            label: '状态',
          },
          {
            name: 'isAdminDesc',
            type: 'input-text',
            label: '是否管理员',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'businessTypeDesc',
            type: 'input-text',
            label: '业务类型',
          },

          // 业务类型调解-展示字段
          {
            name: 'hangingNetFlagDesc',
            type: 'input-text',
            label: '是否挂网',
            visibleOn: '${businessType === "MEDIATION"}',
          },

          // 业务类型催收-展示字段
          {
            name: 'userTypeDesc',
            type: 'input-text',
            label: '人员类型',
            visibleOn: '${businessType === "COLLECTION"}',
          },
        ],
      },
      {
        type: 'group',
        body: [
          // 业务类型调解-展示字段
          {
            name: 'expertiseAreasDesc',
            type: 'input-text',
            label: '擅长领域',
            visibleOn: '${businessType === "MEDIATION"}',
            columnRatio: 6,
          },

          // 业务类型催收-展示字段
          {
            name: 'callAssistTypeDesc',
            type: 'input-text',
            label: '坐席辅助类型',
            visibleOn: '${businessType === "COLLECTION"}',
          },
          {
            name: 'entryTime',
            type: 'input-text',
            label: '入职时间',
            visibleOn: '${businessType === "COLLECTION"}',
          },
        ],
      },
    ],
    ...config,
  };
};
