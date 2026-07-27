import { filterObjectToCompact, pickObject } from '../helper';
import { badgeConfigResultDialog } from './resultDialog';

export const badgeConfigRunDialog = () => {
  return {
    type: 'dialog',
    title: '【${badgeKey}】试跑',
    size: 'lg', // 大小
    actions: [], // 弹窗按钮
    body: {
      type: 'form',
      // mode: 'vertical',
      body: {
        type: 'flex',
        standardMode: true,
        gap: true,
        direction: 'column',
        alignItems: 'stretch',
        items: [
          {
            type: 'group',
            body: [
              {
                type: 'flex',
                justify: 'start',
                alignItems: 'baseline',
                gap: true,
                columnRatio: 4,
                items: [
                  {
                    type: 'ds-date-picker',
                    label: '方案日期',
                    name: 'measureDate',
                    maxDate: 'today',
                    showToday: false,
                    required: true,
                    className: 'flex-1',
                  },
                  {
                    type: 'remark',
                    content: '请确保该方案在该日有实跑数据！',
                    style: {
                      lineHeight: '32px',
                    },
                    className: 'flex-2',
                  },
                ],
              },
              {
                type: 'button',
                disabledOn: '${!measureDate}',
                label: '发起试跑',
                level: 'primary',
                actionType: 'ajax',
                columnRatio: 1,
                api: {
                  url: '/collectionmeasure/badge/configure/trial',
                  method: 'post',
                  data: {
                    badgeKey: '${badgeKey}',
                    tenantCode: '${tenantCode}',
                    measureDate: '${measureDate}',
                  },
                  adaptor: (payload, res) => {
                    return {
                      status: res?.code === 200 ? 0 : res?.code,
                      data: payload,
                      msg:
                        res?.code === 200
                          ? '发起成功！请等待试跑结果，稍后至本页面查询！'
                          : res?.message,
                    };
                  },
                },
              },
            ],
          },
          {
            type: 'wrapper',
            body: [
              {
                type: 'tpl',
                tpl: '<strong>试跑结果</strong>',
                style: {
                  fontSize: '16px',
                },
              },
              {
                type: 'remark',
                content: '试跑任务的明细结果只保留7天！',
              },
            ],
          },
          {
            type: 'crud',
            columnsTogglable: false,
            id: 'badgeConfigRunDialogCrud',
            perPage: 10,
            api: {
              url: '/collectionmeasure/badge/configure/trial/list',
              // url: '/apicenter/apiMockExec/forward/collectionmeasure/badge/configure/trial/list',
              method: 'post',
              data: {
                '&': '$$',
                pageNum: '${page}',
                pageSize: '${perPage}',
                tenantCode: '${tenantCode}',
                badgeKey: '${badgeKey}',
              },
              requestAdaptor: (req) => {
                const data = req.data || {};
                // 过滤掉空值
                const updateTime = data?.updateTime || [];
                const taskStatuses = data?.taskStatuses || [];
                const pickKeys = [
                  'pageNum',
                  'pageSize',
                  'tenantCode',
                  'badgeKey',
                ];
                req.data = filterObjectToCompact({
                  createdAtStart: updateTime?.[0] || undefined, // 创建时间开始
                  createdAtEnd: updateTime?.[1] || undefined, // 创建时间结束
                  taskStatuses:
                    taskStatuses.map((item) => item?.value) || undefined,
                  ...pickObject(data, pickKeys),
                });
                return req;
              },
              adaptor: (payload, res) => {
                return {
                  status: res?.code === 200 ? 0 : res?.code,
                  data: res?.data,
                  msg: res?.message,
                };
              },
            },
            footerToolbar: [
              {
                type: 'pagination',
                perPageAvailable: [10], // 每页条数可选
                layout: 'total,pager,perPage',
              },
            ],
            filter: {
              title: '', // 标题
              debug: false, // 调试
              body: [
                {
                  type: 'flex',
                  gap: true, // 间距
                  alignItems: 'baseline',
                  justify: 'start',
                  items: [
                    {
                      type: 'select',
                      label: '状态',
                      name: 'taskStatuses',
                      multiple: true,
                      clearable: true,
                      joinValues: false,
                      source: {
                        method: 'get',
                        url: '/collectionmeasure/constantConfig/queryEnum',
                        data: {
                          code: 'BadgeTaskStatusEnum',
                        },
                        adaptor: (payload) => {
                          return payload?.map((item) => ({
                            value: item?.value,
                            label: item?.name,
                          }));
                        },
                      },
                      className: 'flex-1',
                    },
                    {
                      type: 'ds-date-range-picker',
                      label: '创建时间',
                      labelWidth: 60,
                      placeholder: ['开始时间', '结束时间'],
                      showTime: true,
                      name: 'updateTime',
                      className: 'flex-1',
                      maxDate: 'today',
                    },
                    {
                      type: 'button',
                      label: '重置',
                      className: 'flex-3',
                      onEvent: {
                        click: {
                          actions: [
                            {
                              actionType: 'reset',
                              componentId: 'badgeConfigRunDialogCrud',
                            },
                          ],
                        },
                      },
                    },
                    {
                      type: 'button',
                      label: '查询',
                      level: 'primary',
                      className: 'flex-3',
                      onEvent: {
                        click: {
                          actions: [
                            {
                              actionType: 'reload',
                              componentId: 'badgeConfigRunDialogCrud',
                              data: {
                                taskStatuses: '${taskStatuses}',
                                updateTime: '${updateTime}',
                              },
                            },
                          ],
                        },
                      },
                    },
                  ],
                },
              ],
              actions: [],
            },
            columns: [
              {
                label: '试跑任务编号',
                name: 'taskId',
              },
              {
                name: 'measureDate',
                label: '方案日期',
              },
              {
                label: '状态',
                name: 'taskStatusDesc',
              },
              {
                name: 'failMsg',
                label: '失败原因',
              },
              {
                label: '创建时间',
                name: 'createdAt',
              },
              {
                label: '操作人',
                name: 'operatorName',
              },
              {
                type: 'operation',
                label: '操作',
                buttons: [
                  {
                    label: '查看',
                    type: 'button',
                    level: 'link',
                    disabledOn: '${createdAt | isExpiredFilter}',
                    visibleOn: '${taskStatus === 3}',
                    actionType: 'dialog',
                    dialog: badgeConfigResultDialog(),
                  },
                ],
              },
            ],
          },
        ],
      },
    },
  };
};
