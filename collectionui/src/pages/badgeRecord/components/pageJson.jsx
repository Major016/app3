import dayjs from 'dayjs';

export default {
  type: 'page',
  initApi: {
    method: 'get',
    url: '/infraopr/employees',
    adaptor: (payload) => {
      const mapResult = (payload || []).reduce((acc, item) => {
        acc[item.username] = `${item?.commonName}(${item?.username})`;
        return acc;
      }, {});
      return {
        data: {
          mapResult,
        },
      };
    },
  },
  body: [
    {
      type: 'crud',
      id: 'badge-record-crud',
      primaryField: 'achieveNo',
      syncLocation: false,
      alwaysShowPagination: true,
      pageField: 'pageNum',
      perPageField: 'pageSize',
      api: {
        url: '/collectionmeasure/badge/list',
        method: 'post',
        sendOn: '${mapResult}',
        trackExpression: '${mapResult}',
        data: {
          '&': '$$',
          createdAtStart: '${createdAt ? createdAt[0]: undefined}',
          createdAtEnd: '${createdAt ? createdAt[1]: undefined}',
          grantDateStart: '${grantDate ? grantDate[0]: undefined}',
          grantDateEnd: '${grantDate ? grantDate[1] : undefined}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            data: {
              items: res?.data?.list,
              total: res?.data?.total,
            },
            status: status === 200 ? 0 : status,
            msg: res?.message,
          };
        },
      },
      filter: {
        title: '',
        submitText: '',
        body: [
          {
            type: 'group',
            mode: 'horizontal',
            body: [
              {
                name: 'achieveNo',
                type: 'input-text',
                clearable: true,
                label: '徽章流水号',
                placeholder: '请输入',
                columnRatio: 4,
              },
              {
                name: 'tenantCodes',
                type: 'select',
                clearable: true,
                multiple: true,
                joinValues: false,
                extractValue: true,
                label: '业务线',
                placeholder: '请选择',
                source: {
                  method: 'get',
                  url: '/collectionmeasure/badge/configure/get/user/tenantCode',
                },
                labelField: 'name',
                columnRatio: 4,
              },
              {
                name: 'userNames',
                type: 'input-tag',
                clearable: true,
                label: '用户',
                placeholder: '请输入',
                separator: '\n',
                joinValues: false,
                extractValue: true,
                enableBatchAdd: true,
                maxTagCount: 2,
                max: 100,
                labelRemark: '批量查询至多100条，换行分隔',
                columnRatio: 4,
              },
              {
                name: 'badgeKey',
                type: 'input-text',
                clearable: true,
                label: '徽章代码',
                placeholder: '请输入',
                columnRatio: 4,
              },
              {
                name: 'statuses',
                type: 'select',
                clearable: true,
                multiple: true,
                joinValues: false,
                extractValue: true,
                label: '状态',
                placeholder: '请选择',
                labelField: 'name',
                source: {
                  method: 'get',
                  url: '/collectionmeasure/constantConfig/queryEnum?code=BadgeAchieveRecordStatusEnum',
                },
                columnRatio: 4,
              },
              {
                type: 'ds-date-range-picker',
                name: 'createdAt',
                clearable: true,
                label: '达成时间',
                format: 'YYYY-MM-DD HH:mm:ss',
                value: [
                  dayjs()
                    .subtract(29, 'day')
                    .startOf('date')
                    .format('YYYY-MM-DD HH:mm:ss'),
                  dayjs().endOf('date').format('YYYY-MM-DD HH:mm:ss'),
                ],
                showTime: true,
                columnRatio: 4,
              },
              {
                type: 'ds-date-range-picker',
                name: 'grantDate',
                clearable: true,
                label: '发放时间',
                format: 'YYYY-MM-DD HH:mm:ss',
                showTime: true,
                columnRatio: 4,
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
      },
      topToolbar: [
        {
          visibleOn: '${MANUAL_DISTRIBUTION}',
          type: 'button',
          label: '手工发放',
          level: 'primary',
          actionType: 'dialog',
          dialog: {
            title: '手工发放徽章',
            showCloseButton: false,
            actions: [
              {
                type: 'button',
                actionType: 'cancel',
                label: '取消',
              },
              {
                type: 'button',
                level: 'primary',
                actionType: 'confirm',
                label: '确认',
              },
            ],
            body: [
              {
                type: 'form',
                api: {
                  method: 'post',
                  url: '/collectionmeasure/badge/manual/grant',
                  data: {
                    tenantCode: '${munualTenantCode}',
                    badgeKey: '${munualBadgeKey}',
                    userNames: '${munualUserNames}',
                  },
                  adaptor: (payload, res) => {
                    return {
                      ...payload,
                      status: res?.code === 200 ? 0 : res?.code,
                      msg: res.message,
                    };
                  },
                  messages: {
                    success: '操作成功！',
                  },
                },
                body: [
                  {
                    type: 'select',
                    name: 'munualTenantCode',
                    placeholder: '请选择',
                    label: '业务线',
                    required: true,
                    labelField: 'name',
                    source: {
                      method: 'get',
                      url: '/collectionmeasure/badge/configure/get/user/tenantCode',
                    },
                    autoFill: {
                      munualBadgeKey: undefined,
                    },
                  },
                  {
                    type: 'select',
                    name: 'munualBadgeKey',
                    placeholder: '请选择',
                    label: '徽章名称',
                    required: true,
                    searchable: true,
                    source: {
                      method: 'get',
                      url: '/collectionmeasure/badge/configure/get/badge?tenantCode=${munualTenantCode}',
                      data: {
                        tenantCode: '${munualTenantCode}',
                      },
                      sendOn: '${munualTenantCode}',
                      adaptor: (payload) => {
                        return payload?.map((item) => ({
                          value: item?.value,
                          label: `${item?.name}(${item?.value})`,
                        }));
                      },
                    },
                  },
                  {
                    type: 'select',
                    name: 'munualUserNames',
                    required: true,
                    clearable: true,
                    searchable: true,
                    multiple: true,
                    max: 20,
                    placeholder: '请选择',
                    label: '用户名',
                    joinValues: false,
                    extractValue: true,
                    source: {
                      method: 'get',
                      url: '/infraopr/employees',
                      adaptor: (payload) => {
                        return payload?.map((item) => ({
                          value: item?.username,
                          label: `${item?.commonName}(${item?.username})`,
                        }));
                      },
                    },
                  },
                ],
              },
            ],
          },
        },
      ],
      columns: [
        {
          name: 'achieveNo',
          label: '徽章流水号',
        },
        {
          name: 'tenantCodeDesc',
          label: '业务线',
        },
        {
          name: 'userName',
          label: '用户',
          type: 'mapping',
          source: '${mapResult}',
        },
        {
          name: 'badgeKey',
          label: '徽章代码',
        },
        {
          name: 'badgeName',
          label: '徽章名称',
        },
        {
          name: 'badgeStatusDesc',
          label: '状态',
        },
        {
          name: 'createdAt',
          label: '达成时间',
        },
        {
          name: 'grantDate',
          label: '发放时间',
        },
        {
          name: 'grantAuditor',
          label: '发放审核人',
        },
        {
          name: 'receiveDate',
          label: '领取时间',
        },
        {
          type: 'operation',
          label: '操作',
          fixed: 'right',
          buttons: [
            {
              visibleOn: '${REVIEW && status === 1}',
              type: 'button',
              label: '审核通过',
              level: 'link',
              actionType: 'dialog',
              dialog: {
                title: '提示',
                id: 'review-pass-dialog',
                showCloseButton: false,
                body: [
                  {
                    type: 'flex',
                    gap: true,
                    alignItems: 'baseline',
                    items: [
                      {
                        type: 'icon',
                        className: 'text-lg',
                        icon: 'alert-warning',
                      },
                      {
                        type: 'html',
                        html: '确认通过【${userName}】的【${badgeName}】吗？',
                      },
                    ],
                  },
                ],
                actions: [
                  {
                    type: 'button',
                    actionType: 'cancel',
                    label: '取消',
                  },
                  {
                    type: 'button',
                    label: '确认',
                    primary: true,
                    onEvent: {
                      click: {
                        actions: [
                          {
                            actionType: 'ajax',
                            api: {
                              url: '/collectionmeasure/badge/manual/grant/approve?achieveNo=${achieveNo}&approveStatus=1',
                              method: 'post',
                              adaptor: (payload, rep) => {
                                return {
                                  ...payload,
                                  status: rep.code === 200 ? 0 : rep.code,
                                  msg: rep.message,
                                  data: {
                                    canCloseDialog: rep.code === 200,
                                  },
                                };
                              },
                              messages: {
                                success: '操作成功！',
                                failed: '操作失败！',
                              },
                            },
                          },
                          {
                            actionType: 'cancel',
                            componentId: 'review-pass-dialog',
                          },
                          {
                            expression: '${canCloseDialog}',
                            actionType: 'reload',
                            componentId: 'badge-record-crud',
                          },
                        ],
                      },
                    },
                  },
                ],
              },
            },
            {
              visibleOn: '${REVIEW && status === 1}',
              type: 'button',
              label: '审核拒绝',
              level: 'link',
              actionType: 'dialog',
              dialog: {
                title: '提示',
                id: 'review-reject-dialog',
                showCloseButton: false,
                body: [
                  {
                    type: 'flex',
                    standardMode: true,
                    gap: true,
                    alignItems: 'baseline',
                    items: [
                      {
                        type: 'icon',
                        className: 'text-lg',
                        icon: 'alert-warning',
                      },
                      {
                        type: 'html',
                        html: '确认拒绝【${userName}】的【${badgeName}】吗？',
                      },
                    ],
                  },
                ],
                actions: [
                  {
                    type: 'button',
                    actionType: 'cancel',
                    label: '取消',
                  },
                  {
                    type: 'button',
                    label: '确认',
                    primary: true,
                    onEvent: {
                      click: {
                        actions: [
                          {
                            actionType: 'ajax',
                            api: {
                              url: '/collectionmeasure/badge/manual/grant/approve?achieveNo=${achieveNo}&approveStatus=0',
                              method: 'post',
                              adaptor: (payload, rep) => {
                                return {
                                  ...payload,
                                  status: rep.code === 200 ? 0 : rep.code,
                                  msg: rep.message,
                                  data: {
                                    canCloseDialog: rep.code === 200,
                                  },
                                };
                              },
                              messages: {
                                success: '操作成功！',
                                failed: '操作失败！',
                              },
                            },
                          },
                          {
                            actionType: 'cancel',
                            componentId: 'review-reject-dialog',
                          },
                          {
                            expression: '${canCloseDialog}',
                            actionType: 'reload',
                            componentId: 'badge-record-crud',
                          },
                        ],
                      },
                    },
                  },
                ],
              },
            },
            {
              visibleOn: '${RECYCLE && (status === 2 || status === 3)}',
              type: 'button',
              label: '回收',
              level: 'link',
              actionType: 'dialog',
              dialog: {
                title: '提示',
                id: 'recycle-dialog',
                showCloseButton: false,
                body: [
                  {
                    type: 'flex',
                    gap: true,
                    alignItems: 'baseline',
                    items: [
                      {
                        type: 'icon',
                        className: 'text-lg',
                        icon: 'alert-warning',
                      },
                      {
                        type: 'html',
                        html: '确认回收【${userName}】的【${badgeName}】吗？',
                      },
                    ],
                  },
                ],
                actions: [
                  {
                    type: 'button',
                    actionType: 'cancel',
                    label: '取消',
                  },
                  {
                    type: 'button',
                    label: '确认',
                    primary: true,
                    onEvent: {
                      click: {
                        actions: [
                          {
                            actionType: 'ajax',
                            api: {
                              url: '/collectionmeasure/badge/recycle',
                              method: 'get',
                              data: {
                                achieveNo: '${achieveNo}',
                              },
                              adaptor: (payload, res) => {
                                console.log('debug **** 1111', payload, res);
                                return {
                                  ...payload,
                                  status: res.code === 200 ? 0 : res.code,
                                  msg: res.message,
                                  data: {
                                    canCloseDialog: res.code === 200,
                                  },
                                };
                              },
                              messages: {
                                success: '操作成功！',
                                failed: '操作失败！',
                              },
                            },
                          },
                          {
                            actionType: 'cancel',
                            componentId: 'recycle-dialog',
                          },
                          {
                            expression: '${canCloseDialog}',
                            actionType: 'reload',
                            componentId: 'badge-record-crud',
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
      ],
    },
  ],
};
