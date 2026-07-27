const INPUT_TEXT_DEFAULT_CONFIG = {
  trimContents: '去除首尾空格',
  placeholder: '请输入',
  clearable: true,
  maxLength: 100,
  showCounter: true,
};

const PLAN_STATUS_LIST = [
  { value: 'ONLINE', label: '上线' },
  { value: 'OFFLINE', label: '下线' },
  { value: 'TESTING', label: '验证中' },
  { value: 'BLANK', label: '空跑中' },
];

export default {
  type: 'page',
  body: [
    {
      type: 'button',
      label: '新建经营计划',
      actionType: 'url',
      url: 'https://www.baidu.com',
    },
    {
      type: 'button',
      label: '用户手册',
      actionType: 'url',
      url: 'http://wiki.caijj.net/pages/viewpage.action?pageId=178570954',
    },
    {
      type: 'service',
      data: {
        bizSceenList: [],
      },
      api: {
        method: 'get',
        url: '/campaignopr/authpp/platform/customerbiz/V2/bizScene',
        adaptor: function (payload, response) {
          return {
            bizSceenList: payload.map((item) => ({
              label: item.namePath,
              value: item.code,
            })),
          };
        },
      },
      body: {
        type: 'crud',
        data: {
          // 查询域
          planId: '',
          planName: '',
          planBusinessScene: '',
          planCode: '',
          planStatus: '',
          planUpdator: '',
          // 接口域
          dataSource: [],
          total: 0,
        },
        syncLocation: false,
        itemBadge: {
          text: '${badgeText}',
          mode: 'ribbon',
          position: 'top-left',
          level: '${badgeLevel}',
          visibleOn: 'this.badgeText',
        },
        api: {
          method: 'post',
          url: '/campaignopr/campaignconf/canvas/plan/version/list',
          data: {
            businessKey: '${planCode}',
            currentPage: 1,
            id: '${planId}',
            pageSize: 20,
            planName: '${planName}',
            planStatus: '${planStatus}',
            platformCode: 'customerbiz',
            sceneCode: '${planBusinessScene}',
            updatedBy: '${planUpdator}',
          },
          adaptor: function (payload, response) {
            const { total, data = [] } = payload;
            return {
              total,
              dataSource: data.map((item) => {
                const {
                  id,
                  businessKey,
                  sceneCode,
                  planVersion,
                  updatedBy,
                  ...rest
                } = item;
                return {
                  ...rest,
                  planId: id,
                  planBusinessScene: sceneCode,
                  officialVersion: planVersion,
                  planUpdator: updatedBy,
                };
              }),
            };
          },
        },
        messages: {
          failed: '获取数据失败',
        },
        source: '${dataSource}',
        autoGenerateFilter: true,
        // headerToolbar: [{}],
        footerToolbar: [
          'switch-per-page',
          'pagination',
          {
            type: 'tpl',
            tpl: '共${total}条',
          },
        ],
        columns: [
          {
            name: 'planId',
            label: 'ID',
            fixed: 'left',
            copyable: true,
            remark: '这是经营计划ID',
            searchable: {
              type: 'input-text',
              name: 'planId',
              label: 'ID',
              ...INPUT_TEXT_DEFAULT_CONFIG,
              placeholder: '请输入经营计划ID',
            },
          },
          {
            name: 'planName',
            label: '名称',
            searchable: {
              type: 'input-text',
              name: 'planName',
              label: '名称',
              ...INPUT_TEXT_DEFAULT_CONFIG,
              placeholder: '请输入经营计划名称',
            },
          },
          {
            name: 'planBusinessScene',
            label: '业务场景',
            searchable: {
              type: 'select',
              name: 'planBusinessScene',
              label: '业务场景',
              placeholder: '请选择业务场景',
              source: '${bizSceenList}',
            },
          },
          {
            name: 'planCode',
            label: '编号',
            searchable: {
              type: 'service',
              api: {
                method: 'get',
                url: '/campaignopr/campaignconf/platform/business/key',
                data: {
                  platformCode: 'customerbiz' /*这个是dynamic segment*/,
                },
                adaptor: function (payload, response) {
                  return {
                    orderList: payload.map((item) => ({
                      label: item,
                      value: item,
                    })),
                  };
                },
              },
              data: {
                orderList: [],
              },
              body: {
                type: 'select',
                name: 'planCode',
                label: '编号',
                placeholder: '请输入经营计划编号',
                source: '${orderList}',
              },
            },
          },
          {
            name: 'officialVersion',
            label: '正式版本',
          },
          {
            name: 'planStatus',
            label: '状态',
            searchable: {
              type: 'select',
              name: 'planStatus',
              label: '状态',
              placeholder: '请选择经营计划状态',
              options: PLAN_STATUS_LIST,
            },
          },
          {
            name: 'planUpdator',
            label: '更新人',
            searchable: {
              type: 'service',
              api: {
                method: 'get',
                url: '/campaignopr/campaignconf/plan/create/list',
                data: {
                  platformCode: 'customerbiz',
                  productVersion: 'V2',
                },
                adaptor: function (payload, response) {
                  return {
                    updatorList: payload.map((item) => ({
                      label: item,
                      value: item,
                    })),
                  };
                },
              },
              data: {
                updatorList: [],
              },
              body: {
                type: 'select',
                name: 'planUpdator',
                label: '更新人',
                placeholder: '请选择更新人',
                source: '${updatorList}',
              },
            },
          },
          {
            type: 'operation',
            label: '操作',
            fixed: 'right',
            buttons: [
              {
                label: '下线',
                type: 'button',
                level: 'link',
                actionType: 'dialog',
                dialog: {
                  title: '下线',
                  body: {
                    type: 'form',
                    body: [
                      {
                        type: 'input-text',
                        name: 'rightsCode',
                        label: '权益code',
                      },
                      {
                        type: 'input-text',
                        name: 'templateName',
                        label: '权益模板名称',
                      },
                      {
                        type: 'input-text',
                        name: 'type',
                        label: '权益类型',
                      },
                      {
                        type: 'input-text',
                        name: 'remaining',
                        label: '剩余库存',
                      },
                      {
                        type: 'input-text',
                        name: 'validity',
                        label: '有效期',
                      },
                      {
                        type: 'input-text',
                        name: 'createdAt',
                        label: '创建时间',
                      },
                    ],
                  },
                },
              },
              {
                label: '删除',
                type: 'button',
                level: 'link',
                actionType: 'ajax',
                // className: 'text-danger',
                confirmText: '确认要删除?',
                api: 'delete/${rightsCode}',
              },
            ],
          },
        ],
      },
    },
  ],
};
