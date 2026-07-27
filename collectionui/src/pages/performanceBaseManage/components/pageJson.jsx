import { addRule } from '@dataseed/amis';

const naturalNumberReg = /^(0|[1-9]\d*)$/;
const secondDotReg = /^\d+(\.\d{1,2})?$/;

export const Form = () => {
  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            columnRatio: 4,
            name: 'difficultyDegree',
            type: 'input-text',
            clearable: true,
            label: '难度系数',
          },
          {
            columnRatio: 4,
            id: 'queueNameSearchSelectId',
            type: 'select',
            name: 'queueName',
            label: '队列名称',
            clearable: true,
            multiple: true,
            searchable: true,
            source: {
              method: 'get',
              url: '/collectionmeasure/performanceBase/queryBaseQueueList',
              sendOn: '${tenantCode}',
              trackExpression: '${tenantCode}',
              data: {
                tenantCode: '${tenantCode}',
              },
              adaptor: (payload) =>
                payload.map((item) => ({
                  value: item,
                  label: item,
                })),
            },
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
    ],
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

export const Table = () => {
  return [
    {
      name: 'queueName',
      label: '队列名称',
    },
    {
      name: 'tenantCodeDesc',
      label: '业务线',
    },
    {
      name: 'difficultyDegree',
      label: '难度系数',
    },
    {
      name: 'operator',
      label: '操作人',
    },
    {
      name: 'operatorTime',
      label: '操作时间',
    },
    {
      width: 200,
      type: 'operation',
      label: '操作',
      align: 'center',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          actionType: 'dialog',
          dialog: Modal({
            modalTitle: '查看',
            apiUrl: '/collectionmeasure/performanceBase/details',
          }),
        },
      ],
      toggled: true,
    },
  ];
};

export const Modal = (props) => {
  const { modalTitle, apiUrl } = props;
  const isView = modalTitle === '查看';
  const isEdit = modalTitle === '编辑';
  const isAdd = modalTitle === '新增';

  if (isAdd) {
    addRule('isNaturalNumber', (values, value) => {
      if (
        value === '' ||
        value === undefined ||
        !naturalNumberReg.test(value)
      ) {
        return {
          error: true,
          msg: '请输入大于或等于0的正整数',
        };
      }
      return true;
    });

    addRule('isSecondDot', (values, value) => {
      if (value === '' || value === undefined || !secondDotReg.test(value)) {
        return {
          error: true,
          msg: '请输入≥0的数字，支持两位小数',
        };
      }
      return true;
    });
  }
  if (isEdit) {
    addRule('isNaturalNumber', (values, value) => {
      if (value?.trim?.() === '' || value === undefined) return true;
      if (!naturalNumberReg.test(value)) {
        return {
          error: true,
          msg: '请输入大于或等于0的正整数',
        };
      }
      return true;
    });

    addRule('isSecondDot', (values, value) => {
      if (value?.trim?.() === '' || value === undefined) return true;
      if (!secondDotReg.test(value)) {
        return {
          error: true,
          msg: '请输入≥0的数字，支持两位小数',
        };
      }
      return true;
    });
  }

  return {
    title: `${modalTitle}`,
    body: {
      type: 'form',
      id: 'modal-form-id',
      horizontal: {
        left: 2,
        right: 10,
        offset: 2,
      },
      initApi: isView
        ? {
            method: 'get',
            url: '/collectionmeasure/performanceBase/details?id=${id}',
            adaptor(payload) {
              const { cityBaseList } = payload;
              return {
                ...payload,
                cityBases: cityBaseList,
              };
            },
          }
        : undefined,
      api: {
        url: apiUrl,
        method: 'post',
        data: {
          ids: '${SPLIT(ids,",")}',
          queueNames: '${queueNames}',
          difficultyDegree: '${difficultyDegree}',
          cityBases: '${cityBases}',
          tenantCode: '${tenantCode}',
        },
        requestAdaptor(api) {
          const { queueNames, cityBases = [] } = api.data;
          const newQueueNames = queueNames?.split(',');
          let newCityBases = [...cityBases];
          if (isEdit) {
            newCityBases = newCityBases.filter(
              (item) => item?.base !== undefined && item?.base?.trim?.() !== '',
            );
          }
          return {
            ...api,
            data: {
              ...api.data,
              queueNames: newQueueNames,
              cityBases: newCityBases,
            },
          };
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            data: {
              items: res?.data?.list,
            },
            status: status === 200 ? 0 : status,
            msg: res?.message,
          };
        },
      },
      data: {
        ...(isAdd ? {} : { difficultyDegree: undefined }),
      },
      body: [
        {
          type: 'select',
          label: '业务线',
          name: isAdd ? 'tenantCode' : 'tenantCodeDesc',
          static: !!isView || !!isEdit,
          required: !!isAdd,
          selectFirst: isAdd,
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
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'clear',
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
        isAdd
          ? {
              required: true,
              type: 'select',
              name: 'queueNames',
              label: '队列名称',
              multiple: true,
              searchable: true,
              source: {
                method: 'get',
                url: '/collectionmeasure/performanceBase/queryQueueList',
                sendOn: '${tenantCode}',
                trackExpression: '${tenantCode}',
                data: {
                  tenantCode: '${tenantCode}',
                },
                adaptor: (payload) =>
                  (payload || []).map((item) => ({
                    value: item,
                    label: item,
                  })),
              },
            }
          : {
              type: 'control',
              label: '队列名称',
              body: {
                type: 'tpl',
                className: ['relative', 'top-1'],
                tpl: isEdit
                  ? "${JOIN(ARRAYMAP(selectedItems, item => item.queueName), ',')}"
                  : '${queueName}',
              },
            },
        {
          disabled: !!isView,
          required: !!isAdd,
          name: 'difficultyDegree',
          type: 'input-text',
          label: '难度系数',
          placeholder: '请输入大于或等于0的正整数',
          validateOnChange: true,
          validations: {
            isNaturalNumber: true,
          },
        },
        {
          type: 'service',
          api:
            isAdd || isEdit
              ? {
                  method: 'get',
                  url: '/collectionmeasure/constantConfig/queryConstantConfig',
                  sendOn: '${tenantCode}',
                  trackExpression: '${tenantCode}',
                  data: {
                    paramCode:
                      '${tenantCode === "postLoan" ? "workPlace" : "workPlace_" + tenantCode}',
                  },
                  adaptor: (payload) => {
                    const cityBases = (payload || []).map((item) => ({
                      city: item?.paramCode,
                      base: undefined,
                    }));
                    return {
                      data: {
                        cityBases,
                      },
                    };
                  },
                }
              : undefined,
          body: {
            disabled: !!isView,
            required: modalTitle === '新增',
            type: 'input-table',
            name: 'cityBases',
            label: '绩效基数',
            columns: [
              {
                label: '城市',
                name: 'city',
                width: '80px',
              },
              {
                disabled: !!isView,
                label: '基数',
                name: 'base',
                type: 'input-text',
                placeholder: '请输入≥0的数字，支持两位小数',
                required: modalTitle === '新增',
                validateOnChange: true,
                validations: {
                  isSecondDot: true,
                },
                validationErrors: {
                  isSecondDot: '请输入≥0的数字，支持两位小数',
                },
              },
            ],
          },
        },
      ],
      onEvent: {
        submitSucc: {
          actions: [
            {
              actionType: 'reload',
              componentId: 'queueNameSearchSelectId',
            },
          ],
        },
      },
    },
    actions: isView
      ? [
          {
            type: 'button',
            actionType: 'close',
            label: '关闭',
          },
        ]
      : undefined,
  };
};
