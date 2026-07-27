/* eslint-disable */
/** 搜索区域 */
import { setStorageKey } from '@/utils/index';
import { history } from 'umi';
import { getQueryObjectFun, isQueryObjectEmpty } from './utils';

export const search = [
  {
    type: 'group',
    body: [
      {
        type: 'input-text',
        name: 'batchNo',
        clearable: true,
        label: '资产包批次号',
        placeholder: '输入资产包批次号',
        columnRatio: 4,
      },
      {
        type: 'input-tag',
        name: 'orderNos',
        label: '订单号',
        placeholder: '支持一次性查询多条，每条数据一行',
        clearable: true,
        columnRatio: 4,
        separator: ' ',
        enableBatchAdd: true,
        maxTagCount: 1,
        max: 500,
        overflowTagPopover: {
          title: '',
          placement: 'bottom',
        },
      },
      {
        clearable: true,
        type: 'input-tag',
        name: 'uid',
        label: 'uid',
        placeholder: '支持一次性查询多条，每条数据一行',
        separator: ' ',
        enableBatchAdd: true,
        maxTagCount: 1,
        max: 500,
        overflowTagPopover: {
          title: '',
          placement: 'bottom',
        },
        clearable: true,
        columnRatio: 4,
      },
      {
        type: 'input-text',
        name: 'customerName',
        label: '客户姓名',
        clearable: true,
        placeholder: '输入客户姓名',
        columnRatio: 4,
      },
      {
        type: 'ds-date-range-picker',
        name: 'soldTime',
        label: '出让时间',
        clearable: true,
        showTime: true,
        columnRatio: 4,
      },
    ],
  },
];

export const filter = {
  title: '',
  onEvent: {
    change: {
      actions: [
        {
          actionType: 'custom',
          script: (context, doAction, e) => {
            const value = e.data;
            const formValues = getQueryObjectFun(value);
            const isNoSearch = isQueryObjectEmpty(formValues);
            console.log(formValues, 'value', isNoSearch);
            doAction({
              componentId: 'rootPage',
              actionType: 'setValue',
              args: {
                value: {
                  formValues: { ...formValues },
                  isNoSearch,
                },
              },
            });
          },
        },
      ],
    },
  },
  body: [
    {
      type: 'group',
      mode: 'horizontal',
      body: [
        {
          type: 'select',
          name: 'transferSubject',
          label: '债权主体',
          placeholder: '请选择',
          clearable: true,
          labelField: 'name',
          valueField: 'code',
          source: {
            method: 'get',
            url: '${window:CONTEXT_PATH}law/transfer/subject/list',
          },
          columnRatio: 4,
        },
        {
          type: 'input-tag',
          name: 'orderNos',
          label: '订单号',
          placeholder: '支持一次性查询多条，每条数据一行',
          clearable: true,
          columnRatio: 4,
          separator: ' ',
          enableBatchAdd: true,
          maxTagCount: 1,
          max: 500,
          overflowTagPopover: {
            title: '',
            placement: 'bottom',
          },
        },
        {
          clearable: true,
          type: 'input-tag',
          name: 'uid',
          label: 'uid',
          placeholder: '支持一次性查询多条，每条数据一行',
          separator: ' ',
          enableBatchAdd: true,
          maxTagCount: 1,
          max: 500,
          overflowTagPopover: {
            title: '',
            placement: 'bottom',
          },
          columnRatio: 4,
        },

        {
          type: 'input-text',
          name: 'customerName',
          label: '客户姓名',
          placeholder: '输入客户姓名',
          clearable: true,
          columnRatio: 4,
        },
      ],
    },
  ],
  actions: [
    {
      type: 'reset',
      label: '重 置',
      onEvent: {
        click: {
          actions: [
            {
              actionType: 'custom',
              script: (context, doAction, e) => {
                doAction({
                  actionType: 'setValue',
                  componentId: 'rootPage',
                  args: {
                    value: {
                      isNoSearch: true,
                      formValues: {},
                    },
                  },
                });
              },
            },
          ],
        },
      },
    },
    {
      type: 'submit',
      level: 'primary',
      label: '查 询',
    },
  ],
};

/**
 * 列表展示
 */
export const columns = [
  {
    name: 'orderNo',
    label: '订单号',
    type: 'typography',
    text: '${orderNo}',
    ellipsis: {
      width: 120,
    },
  },
  {
    name: 'uid',
    label: 'uid',
    type: 'typography',
    text: '${uid}',
    ellipsis: {
      width: 150,
    },
  },
  {
    name: 'cusNam',
    label: '客户姓名',
  },
  {
    name: 'caseStatusDesc',
    label: '案件状态',
  },
  {
    name: 'subMai',
    label: '债权主体',
  },
  {
    name: 'bnkNam',
    label: '资方名称',
    type: 'typography',
    text: '${bnkNam}',
    ellipsis: {
      width: 100,
    },
  },
  {
    name: 'guaCmp',
    label: '担保公司',
    type: 'typography',
    text: '${guaCmp}',
    ellipsis: {
      width: 150,
    },
  },
  {
    name: 'prcAmt',
    label: '放款金额',
  },
  {
    name: 'ovdDay',
    label: '逾期天数',
  },
  {
    name: 'stgNum',
    label: '借款期限',
  },
  {
    name: 'payOffCnt',
    label: '已还期数',
  },
  {
    name: 'unpaidAmt',
    label: '剩余总额',
  },
  {
    name: 'lftRepPrc',
    label: '剩余本金',
  },
  {
    name: 'lftRepInt',
    label: '剩余利息',
  },
  {
    name: 'lftRepGuaFee',
    label: '剩余担保费',
  },
  {
    name: 'lftRepIts',
    label: '剩余罚息',
  },
  {
    name: 'lftRepLatFee',
    label: '剩余滞纳金',
  },
  {
    type: 'operation',
    label: '操作',
    width: 80,
    buttons: [
      {
        visibleOn: '${LOOK}',
        type: 'button',
        label: '查看',
        level: 'link',
        onClick: (e, data) => {
          setStorageKey('detailOrderNo', data.data.orderNo);
          setStorageKey('whenceRoute', '/asset-case-manage/wait-case-pool');
          history.push(
            `/asset-case-manage/wait-case-pool/${data.data.orderNo}`,
          );
        },
      },
    ],
  },
];
