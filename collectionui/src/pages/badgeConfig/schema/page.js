import { filterObjectToCompact, pickObject } from '../helper';
import { badgeConfigAddDialog } from './addDialog';
import { badgeConfigRunDialog } from './runDialog';

export const PageSchema = {
  type: 'page',
  body: {
    debug: true,
    type: 'crud',
    id: 'badgeConfigPage',
    perPage: 20, // 每页条数
    columnsTogglable: false, // 列表列头可拖动删掉
    api: {
      url: '/collectionmeasure/badge/configure/list',
      // url: '/apicenter/apiMockExec/forward/collectionmeasure/badge/configure/list',
      method: 'post',
      data: {
        '&': '$$',
        pageNum: '${page}',
        pageSize: '${perPage}',
      },
      requestAdaptor: (req) => {
        const data = req.data || {};
        // 过滤掉空值
        const pickKeys = [
          'badgeKey', // 勋章代码
          'badgeName', // 勋章名称
          'badgeShowName', // 勋章展示名
          'tenantCodes', // 业务线
          'badgeType', // 勋章类型
          'statuses', // 状态
          'issueType', // 发放方式
          'pageNum', // 页码
          'pageSize', // 每页条数
        ];
        req.data = filterObjectToCompact({
          ...pickObject(data, pickKeys),
        });
        return req;
      },
      adaptor: (payload, res) => {
        return {
          status: res?.code === 200 ? 0 : res?.code,
          msg: res?.message,
          data: res?.data,
        };
      },
    },
    topToolbar: [
      {
        visibleOn: '${ADD}',
        type: 'button',
        level: 'primary',
        label: '新建徽章',
        actionType: 'dialog',
        dialog: badgeConfigAddDialog({
          title: '新建徽章',
          canAccessSuperData: false,
          type: 'add',
        }),
      },
    ],
    footerToolbar: [
      {
        type: 'pagination',
        layout: 'total,pager,perPage',
      },
    ],
    filterFormAdvanceSearchAble: true,
    filter: {
      debug: false, // 调试
      title: '', // 标题
      body: [
        {
          label: '徽章代码',
          name: 'badgeKey',
          placeholder: '请输入',
          type: 'input-text',
        },
        {
          label: '徽章名称',
          name: 'badgeName',
          placeholder: '请输入',
          type: 'input-text',
        },
        {
          label: '徽章展示名',
          name: 'badgeShowName',
          placeholder: '请输入',
          type: 'input-text',
        },
        {
          label: '业务线',
          name: 'tenantCodes',
          multiple: true,
          joinValues: false,
          extractValue: true,
          type: 'select',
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
        {
          label: '徽章类型',
          name: 'badgeType',
          clearable: true,
          type: 'select',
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
        },
        {
          label: '状态',
          name: 'statuses',
          clearable: true,
          multiple: true,
          joinValues: false,
          extractValue: true,
          type: 'select',
          source: {
            method: 'get',
            url: '/collectionmeasure/constantConfig/queryEnum',
            data: {
              code: 'BadgeBaseStatusEnum',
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
          label: '发放方式',
          name: 'issueType',
          clearable: true,
          type: 'select',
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
        },
      ],
      actions: [
        {
          type: 'reset',
          label: '重 置',
        },
        {
          type: 'submit',
          level: 'primary',
          label: '查 询',
        },
      ],
    },
    columns: [
      {
        label: '徽章代码',
        name: 'badgeKey',
      },
      {
        label: '徽章名称',
        name: 'badgeName',
      },
      {
        label: '徽章展示名',
        name: 'badgeShowName',
      },
      {
        label: '业务线',
        name: 'tenantCodeDesc',
      },
      {
        label: '徽章类型',
        name: 'badgeTypeDesc',
      },
      {
        label: '状态',
        type: 'flex',
        alignItems: 'flex-start',
        justify: 'flex-start',
        items: [
          {
            type: 'tag',
            displayMode: 'bordered',
            label: '${statusDesc}',
            color: '${status | badgeConfigStatusFilter}',
          },
        ],
      },
      {
        label: '有效期',
        name: 'expirationDateDesc',
      },
      {
        label: '更新时间',
        name: 'updatedAt',
      },
      {
        label: '更新人',
        name: 'updatedBy',
      },
      {
        type: 'operation',
        label: '操作',
        buttons: [
          {
            visibleOn: '${DETAIL}',
            label: '详情',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: badgeConfigAddDialog({
              title: '徽章详情',
              isStatic: true,
              type: 'detail',
            }),
          },
          {
            visibleOn: '${EDIT}',
            label: '编辑',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: badgeConfigAddDialog({
              title: '徽章编辑',
              type: 'edit',
            }),
          },
          {
            visibleOn: '${(RUN && status != 2) || (END_RUN && status == 2)}',
            label: '${status == 2 ? "结束运行" : "运行"}',
            type: 'button',
            level: 'link',
            actionType: 'ajax',
            confirmText:
              '确定${status == 2 ? "结束运行" : "运行"}${badgeKey}吗？',
            confirmTitle: '提示',
            api: {
              url: '/collectionmeasure/badge/configure/whetherWorking',
              method: 'get',
              data: {
                badgeKey: '${badgeKey}',
                tenantCode: '${tenantCode}',
                whetherWorking: '${status === 2 ? 0 : 1}',
              },
              adaptor: (payload, res) => {
                return {
                  status: res?.code === 200 ? 0 : res?.code,
                  msg: res?.message,
                };
              },
            },
          },
          {
            visibleOn: '${COPY}',
            label: '复制',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: badgeConfigAddDialog({
              title: '新建徽章',
              type: 'copy',
            }),
          },
          {
            visibleOn: '${TRIAL_RUN}',
            label: '试跑',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: badgeConfigRunDialog(),
          },
        ],
      },
    ],
  },
};
