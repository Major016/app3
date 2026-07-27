export const beisenInfo = (config = {}) => {
  return {
    type: 'wrapper',
    size: 'none',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.userUid',
            type: 'input-text',
            label: 'user_id',
          },
          {
            name: 'innerssoUser.userName',
            type: 'input-text',
            label: '用户名',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.fullName',
            type: 'input-text',
            label: '姓名',
          },
          {
            name: 'innerssoUser.empNo',
            type: 'input-text',
            label: '工号',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.sexDesc',
            type: 'input-text',
            label: '性别',
          },
          {
            name: 'innerssoUser.email',
            type: 'input-text',
            label: '邮箱',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.city',
            type: 'input-text',
            label: '工作城市',
          },
          {
            name: 'innerssoUser.activeDesc',
            type: 'input-text',
            label: '状态',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.entryTime',
            type: 'input-text',
            label: '入职时间',
          },
          {
            name: 'innerssoUser.dept',
            type: 'input-text',
            label: '部门',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'innerssoUser.secondEntryDesc',
            type: 'input-text',
            label: '是否第二次入职',
          },
          {
            name: 'innerssoUser.resignationTime',
            type: 'input-text',
            label: '离职日期',
          },
        ],
      },
    ],
    ...config,
  };
};
