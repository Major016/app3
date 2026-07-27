import { filterObjectToCompact, pickObject } from '../helper';

export const badgeConfigAddDialog = (props) => {
  return {
    type: 'dialog',
    title: props?.title || '',
    size: 'lg', // 大小
    showCloseButton: props?.type === 'detail', // 是否显示关闭按钮
    id: 'badgeConfigAddDialog',
    data: {
      '&': '$$',
      type: props?.type || '',
    },
    body: {
      type: 'form',
      id: 'badgeConfigAddForm',
      standardMode: true,
      canAccessSuperData: props?.canAccessSuperData ?? true,
      static: props?.isStatic || false,
      data: {
        isTimeChange: false, // 是否时间改变
        isValidTypeChange: false, // 是否有效期类型改变
      },
      initApi:
        props?.type === 'add'
          ? undefined
          : {
              method: 'get',
              url:
                props?.type === 'copy'
                  ? '/collectionmeasure/badge/configure/copy'
                  : '/collectionmeasure/badge/configure/detail',
              data: {
                badgeKey: '${badgeKey}',
                tenantCode: '${tenantCode}',
              },
              adaptor: (payload, res) => {
                const data = { ...payload };
                // 如果创建时间存在，则将创建时间转换为时间范围
                if (data.effectTime && data.expireTime) {
                  data.validDate = [data.effectTime, data.expireTime];
                }
                return {
                  ...data,
                };
              },
            },
      api: {
        method: 'post',
        url:
          props?.type === 'edit'
            ? '/collectionmeasure/badge/configure/update'
            : '/collectionmeasure/badge/configure/add',
        requestAdaptor: (req) => {
          const data = req.data || {};
          const validDate = data?.validDate || [];
          const pickKeys = [
            'tenantCode',
            'badgeKey',
            'badgeName',
            'badgeShowName',
            'badgeType',
            'badgeIconUrl',
            'achieveDesc',
            'planCode',
            'achieveSymbol',
            'achieveResult',
            'issueType',
          ];
          // 编辑时，若时间范围未改变，则不提交时间范围；若有效期类型未改变，并且时间也未改变，则不提交有效期类型
          const resData =
            !data?.isTimeChange && props.type === 'edit'
              ? {}
              : {
                  effectTime: validDate?.[0] || undefined,
                  expireTime: validDate?.[1] || undefined,
                };
          const resValidType =
            !data?.isValidTypeChange &&
            !data?.isTimeChange &&
            props.type === 'edit'
              ? undefined
              : data?.validType;
          req.data = filterObjectToCompact({
            ...resData,
            validType: resValidType,
            ...pickObject(data, pickKeys),
          });
          return req;
        },
        adaptor: (payload, res) => {
          return {
            status: res?.code === 200 ? 0 : res?.code,
            msg: res?.message,
          };
        },
      },
      body: {
        type: 'group-container',
        standardMode: true,
        items: [
          {
            header: {
              title: '基础信息',
            },
            body: [
              {
                type: 'group',
                body: [
                  {
                    type: 'select',
                    label: '业务线',
                    name: 'tenantCode',
                    required: true,
                    static: props?.type !== 'add',
                    columnRatio: 6,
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
                            actionType: 'setValue',
                            componentId: 'badgeConfigAddForm',
                            args: {
                              value: {
                                planCode: '',
                                achieveSymbol: '',
                                achieveResult: null,
                              },
                            },
                          },
                        ],
                      },
                    },
                  },
                  {
                    type: 'input-text',
                    label: '徽章代码',
                    placeholder: '请输入大小写字母、数字、半角符号',
                    validateOnChange: true,
                    static: props?.type === 'edit' || props?.type === 'detail',
                    name: 'badgeKey',
                    validations: {
                      alphaNumHalfWidthSymbols: true,
                    },
                    required: true,
                    maxLength: 100,
                    columnRatio: 6,
                  },
                ],
              },
              {
                type: 'group',
                body: [
                  {
                    type: 'input-text',
                    label: '徽章名称',
                    name: 'badgeName',
                    placeholder: '请输入',
                    required: true,
                    maxLength: 100,
                    columnRatio: 6,
                  },
                  {
                    type: 'input-text',
                    label: '徽章展示名',
                    placeholder: '请输入',
                    name: 'badgeShowName',
                    required: true,
                    maxLength: 100,
                    columnRatio: 6,
                  },
                ],
              },
              {
                type: 'group',
                body: [
                  {
                    type: 'select',
                    label: '徽章类型',
                    name: 'badgeType',
                    required: true,
                    source: {
                      method: 'get',
                      url: '/collectionmeasure/constantConfig/queryEnum',
                      data: {
                        code: 'BadgeTypeEnum',
                      },
                      adaptor: (payload) => {
                        return payload?.map((item) => ({
                          value: item?.value,
                          label: item?.name,
                        }));
                      },
                    },
                    columnRatio: 6,
                  },
                  props?.type === 'detail'
                    ? {
                        type: 'static-image',
                        label: '徽章图片',
                        src: '${badgeIconUrl}',
                        enlargeAble: true,
                        required: true,
                        labelRemark: '支持PNG、SVG格式图片',
                        visibleOn: '${badgeIconUrl}',
                        className: 'mr-1',
                      }
                    : {
                        type: 'input-image',
                        label: '徽章图片',
                        name: 'badgeIconUrl',
                        uploadMode: 'oss',
                        labelRemark: '支持PNG、SVG格式图片',
                        accept: '.png,.svg',
                        receiver: {
                          url: 'publicNext',
                          data: {
                            menu: 'collectionui/#/badgeConfig',
                            prefix: 'collectionmeasure',
                          },
                          adaptor: (payload, response) => {
                            return {
                              ...payload,
                              data: {
                                ...payload,
                              },
                            };
                          },
                        },
                        required: true,
                      },
                ],
              },
            ],
          },
          {
            header: {
              title: '规则信息',
            },
            body: [
              {
                type: 'group',
                body: [
                  {
                    required: true,
                    type: 'group',
                    gap: 'xs',
                    label: '有效期',
                    columnRatio: 6,
                    body: [
                      {
                        required: true,
                        type: 'select',
                        name: 'validType',
                        visibleOn: '${!(type == "detail" && validType == 2)}',
                        label: false,
                        columnRatio: 6,
                        source: {
                          method: 'get',
                          url: '/collectionmeasure/constantConfig/queryEnum',
                          data: {
                            code: 'ValidTypeEnum',
                          },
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
                                expression: '${type == "edit"}',
                                actionType: 'setValue',
                                componentId: 'badgeConfigAddForm',
                                args: {
                                  value: {
                                    isValidTypeChange: true,
                                  },
                                },
                              },
                            ],
                          },
                        },
                      },
                      {
                        type: 'ds-date-range-picker',
                        visibleOn: '${validType == 2}',
                        minDate: 'today',
                        name: 'validDate',
                        clearValueOnHidden: true,
                        label: false,
                        required: true,
                        columnRatio: 6,
                        onEvent:
                          props?.type === 'edit'
                            ? {
                                change: {
                                  actions: [
                                    {
                                      actionType: 'setValue',
                                      componentId: 'badgeConfigAddForm',
                                      args: {
                                        value: {
                                          isTimeChange: true,
                                        },
                                      },
                                    },
                                  ],
                                },
                              }
                            : undefined,
                      },
                    ],
                  },
                  {
                    type: 'input-text',
                    label: '达成描述',
                    name: 'achieveDesc',
                    placeholder: '请输入',
                    required: true,
                    maxLength: 100,
                    columnRatio: 6,
                  },
                ],
              },
              {
                type: 'group',
                body: [
                  {
                    required: true,
                    type: 'group',
                    gap: 'xs',
                    label: '达成条件',
                    body: [
                      {
                        type: 'select',
                        name: 'planCode',
                        required: true,
                        placeholder: '请选择方案',
                        columnRatio: 4,
                        label: false,
                        searchable: true,
                        source: {
                          method: 'get',
                          url: '/collectionmeasure/badge/configure/get/plan',
                          data: {
                            tenantCode: '${tenantCode}',
                          },
                          sendOn: '${tenantCode}',
                          trackExpression: '${tenantCode}',
                          adaptor: (payload) => {
                            return payload?.map((item) => ({
                              value: item?.value,
                              label: item?.name,
                            }));
                          },
                        },
                      },
                      {
                        type: 'select',
                        name: 'achieveSymbol',
                        required: true,
                        placeholder: '请选择运算符',
                        columnRatio: 4,
                        label: false,
                        source: {
                          method: 'get',
                          url: '/collectionmeasure/constantConfig/queryEnum',
                          data: {
                            code: 'BadgeOperatorEnum',
                          },
                          adaptor: (payload) => {
                            return payload?.map((item) => ({
                              value: item?.value,
                              label: item?.name,
                            }));
                          },
                        },
                      },
                      {
                        type: 'input-text',
                        name: 'achieveResult',
                        visibleOn:
                          '${achieveSymbol && achieveSymbol !== "STRING_EMPTY" && achieveSymbol !== "STRING_NOT_EMPTY" && achieveSymbol !== "STRING_EQUALS"}',
                        placeholder: '请输入',
                        maxLength: 100,
                        required: true,
                        clearValueOnHidden: true,
                        columnRatio: 4,
                        validateOnChange: true,
                        label: false,
                        validations: {
                          isNumber: true,
                        },
                      },
                      {
                        type: 'input-text',
                        name: 'achieveResult',
                        visibleOn:
                          '${achieveSymbol && achieveSymbol === "STRING_EQUALS"}',
                        placeholder: '请输入',
                        maxLength: 100,
                        required: true,
                        clearValueOnHidden: true,
                        columnRatio: 4,
                        label: false,
                      },
                    ],
                  },
                ],
              },
              {
                type: 'group',
                body: [
                  {
                    type: 'select',
                    label: '发放方式',
                    name: 'issueType',
                    required: true,
                    source: {
                      method: 'get',
                      url: '/collectionmeasure/constantConfig/queryEnum',
                      data: {
                        code: 'IssueTypeEnum',
                      },
                      adaptor: (payload) => {
                        return payload?.map((item) => ({
                          value: item?.value,
                          label: item?.name,
                        }));
                      },
                    },
                    columnRatio: 6,
                  },
                ],
              },
            ],
          },
        ],
      },
      onEvent: {
        submitSucc: {
          actions: [
            {
              actionType: 'close',
              componentId: 'badgeConfigAddDialog',
            },
            {
              actionType: 'query',
              message: 'badgeConfigPage',
            },
          ],
        },
      },
    },
    actions:
      props?.type === 'detail'
        ? []
        : [
            {
              type: 'action',
              label: '取消',
              actionType: 'close',
            },
            {
              type: 'button',
              label: '确认',
              level: 'primary',
              onEvent: {
                click: {
                  actions: [
                    {
                      actionType: 'validate',
                      componentId: 'badgeConfigAddForm',
                    },
                    {
                      expression: '${event.data.validateResult.responseData}',
                      actionType: 'dialog',
                      dialog: {
                        title: '提示',
                        id: 'confirmDialog',
                        body: {
                          type: 'tpl',
                          tpl: '确定保存${badgeKey}吗？',
                        },
                        actions: [
                          {
                            type: 'action',
                            label: '取消',
                            actionType: 'close',
                          },
                          {
                            type: 'action',
                            label: '确认',
                            level: 'primary',
                            onEvent: {
                              click: {
                                actions: [
                                  {
                                    actionType: 'close',
                                    componentId: 'confirmDialog',
                                  },
                                  {
                                    actionType: 'submit',
                                    componentId: 'badgeConfigAddForm',
                                  },
                                ],
                              },
                            },
                          },
                        ],
                      },
                    },
                  ],
                },
              },
            },
          ],
  };
};
