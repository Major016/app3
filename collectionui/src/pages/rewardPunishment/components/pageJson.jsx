import { addRule } from '@dataseed/amis';

const NUM = /^\d+(\.\d{1,2})?$/;

export const Form = () => {
  return {
    title: '',
    submitText: '',
    body: {
      type: 'group',
      mode: 'horizontal',
      body: [
        {
          columnRatio: 4,
          name: 'dealDate',
          type: 'input-date',
          label: '处理时间',
          format: 'YYYY-MM-DD',
        },
        {
          columnRatio: 4,
          name: 'realName',
          type: 'input-text',
          clearable: true,
          label: '用户姓名',
        },
        {
          columnRatio: 4,
          name: 'employeeNo',
          type: 'input-text',
          clearable: true,
          label: '员工工号',
        },
        {
          type: 'select',
          label: '业务线',
          name: 'tenantCode',
          clearable: true,
          columnRatio: 4,
          source: {
            method: 'get',
            url: '/collectionmeasure/badge/configure/get/user/tenantCode',
            adaptor: (payload) => {
              return payload?.map((item) => ({
                value: item?.value,
                label: item?.name,
              }));
            },
          },
        },
      ],
    },
    actions: [
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
      {
        type: 'reset',
        label: '重 置',
      },
    ],
  };
};

export const Table = (props) => {
  // const { typeOptions } = props;
  return [
    {
      width: 200,
      name: 'dealDate',
      label: '处理时间',
    },
    {
      name: 'tenantCodeDesc',
      label: '业务线',
    },
    {
      width: 200,
      name: 'employeeNo',
      label: '员工工号',
    },
    {
      width: 200,
      name: 'realName',
      label: '用户姓名',
    },
    {
      width: 200,
      name: 'dealTypeDesc',
      label: '处理类型',
    },
    {
      width: 200,
      name: 'countType',
      label: '计算类型',
      type: 'mapping',
      map: [
        {
          label: '奖励',
          value: 'ADD',
        },
        {
          label: '扣罚',
          value: 'REDUCE',
        },
      ],
    },
    {
      width: 200,
      name: 'amount',
      label: '数值',
    },
    {
      width: 200,
      name: 'remark',
      label: '备注',
      type: 'tooltip-wrapper',
      content: '${remark}',
      innerStyle: {
        maxWidth: `100px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      width: 200,
      name: 'operator',
      label: '操作人',
    },
    {
      width: 200,
      name: 'operatorTime',
      label: '操作时间',
    },
    {
      type: 'operation',
      label: '操作',
      width: 200,
      align: 'center',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '编辑',
          level: 'link',
          actionType: 'dialog',
          dialog: Modal({
            modalTitle: '编辑',
            apiUrl: '/collectionmeasure/behavior/update',
          }),
        },
      ],
      toggled: true,
    },
  ];
};

export const Modal = (props) => {
  const { modalTitle, apiUrl } = props;

  addRule('isAmount', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入大于0数值，支持小数点后两位',
      };
    } else if (!NUM.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式',
      };
    } else if (Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });

  return {
    title: `${modalTitle}`,
    body: {
      type: 'form',
      id: 'modal-form-id',
      canAccessSuperData: modalTitle !== '新增',
      initApi: {
        method: 'get',
        url: '/collectionmeasure/badge/configure/get/user/tenantCode',
        adaptor: (payload) => {
          const tenantCodeOptions = payload?.map((item) => ({
            value: item?.value,
            label: item?.name,
          }));
          return {
            ...payload,
            tenantCodeOptions,
          };
        },
      },
      horizontal: {
        left: 2,
        right: 10,
        offset: 2,
      },
      api: {
        url: apiUrl,
        method: 'post',
        data: {
          id: '${id}',
          dealDate: '${dealDate}',
          employeeNo: '${employeeNo}',
          dealType: '${dealType}',
          countType: '${countType}',
          amount: '${amount}',
          remark: '${remark}',
          tenantCode: '${tenantCode}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === 200 ? 0 : status,
            msg: res?.message,
          };
        },
      },
      body: [
        {
          type: 'select',
          label: '业务线',
          name: 'tenantCode',
          disabled: modalTitle === '编辑',
          required: true,
          source: '${tenantCodeOptions}',
          selectFirst: modalTitle === '新增',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'reset',
                  componentId: 'modal-form-id',
                },
                {
                  actionType: 'clearError',
                  componentId: 'modal-form-id',
                },
              ],
            },
          },
        },
        {
          required: true,
          name: 'dealDate',
          type: 'ds-date-picker',
          label: '处理时间',
          format: 'YYYY-MM-DD',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'setValue',
                  componentId: 'modal-form-id',
                  args: {
                    value: {
                      employeeNo: undefined,
                    },
                  },
                },
              ],
            },
          },
        },
        {
          required: true,
          type: 'select',
          name: 'employeeNo',
          label: '员工工号',
          searchable: true,
          clearable: true,
          autoClearSearchValue: true,
          labelField: 'descName',
          valueField: 'employeeNo',
          autoComplete: {
            sendOn: '${dealDate && tenantCode}',
            trackExpression: '${dealDate},${tenantCode}',
            method: 'get',
            url: '/collectionmeasure/behavior/queryUserInfo?',
            data: {
              employeeNo: '${term || employeeNo}',
              dealDate: '${dealDate}',
              tenantCode: '${tenantCode}',
            },
            adaptor: (payload) => {
              const temp = Array.isArray(payload)
                ? payload.map((item) =>
                    Object.assign(item, {
                      descName: `${item.employeeNo} ${item.realName} ${item.directorDeptName}`,
                    }),
                  )
                : [];
              return {
                status: 0,
                data: {
                  options: [...temp],
                },
              };
            },
          },
        },
        {
          required: true,
          clearable: true,
          type: 'select',
          name: 'dealType',
          label: '处理类型',
          labelField: 'paramName',
          valueField: 'paramCode',
          source: {
            method: 'get',
            url: '/collectionmeasure/constantConfig/queryConstantConfig',
            sendOn: '${tenantCode}',
            trackExpression: '${tenantCode}',
            data: {
              paramCode:
                '${tenantCode === "postLoan" ? "jlkfcllx" : "jlkfcllx_" + tenantCode}',
              tenantCode: '${tenantCode}',
            },
          },
        },
        {
          required: true,
          name: 'countType',
          value: 'REDUCE',
          type: 'radios',
          label: '计算类型',
          options: [
            {
              label: '奖励（+）',
              value: 'ADD',
            },
            {
              label: '扣罚（-）',
              value: 'REDUCE',
            },
          ],
        },
        {
          required: true,
          clearable: true,
          name: 'amount',
          type: 'input-text',
          label: '数值',
          placeholder: '请输入 > 0 数值，支持小数点后两位',
          validateOnChange: true,
          validations: {
            isAmount: true,
          },
        },
        {
          required: true,
          name: 'remark',
          type: 'textarea',
          label: '备注',
          clearable: true,
          showCounter: true,
          maxLength: 500,
          placeholder: '请输入',
        },
      ],
    },
  };
};
