/* eslint-disable no-template-curly-in-string */
/* eslint-disable */
import { setStorageKey } from '@/utils/index';
import { history } from 'umi';

/** 搜索字段 */
export const searchFields = {
  /** 批次号，精确查询 */
  batchNo: '${batchNo|default:undefined}',
  /** 订单号，精确查询 */
  orderNos: '${orderNos && SPLIT(orderNos, ",")|default:undefined}',
  /** uid */
  uid: '${uid && SPLIT(uid, ",")|default:undefined}',
  /** 用户名称，最大100个 */
  customerName: '${customerName|default:undefined}',
  /** 出让开始 */
  soldStartTime: '${soldTime[0]|default:undefined}',
  /** 出让结束时间 */
  soldEndTime: '${soldTime[1]|default:undefined}',
};
/** 是否没有搜索条件表达式 */
export const isNoSearchExp =
  '${!batchNo && !orderNos && !uid && !customerName && !soldTime}';

/** 搜索区域 */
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

/**
 * 列表展示
 */
export const columns = [
  {
    name: 'batchNo',
    label: '资产包批次号',
    type: 'typography',
    text: '${batchNo}',
    ellipsis: {
      width: 150,
    },
  },
  {
    name: 'orderNo',
    label: '订单号',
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
    width: 130,
  },
  {
    label: '出让时间',
    name: 'soldTime',
    width: 180,
  },
  {
    name: 'companyShortName',
    label: '公司简称',
    width: 120,
  },
  {
    name: 'subMai',
    label: '债权主体',
    width: 100,
  },
  {
    name: 'bnkNam',
    label: '资方名称',
    width: 150,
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
        type: 'button',
        level: 'link',
        label: '查看',
        blank: false,
        visibleOn: '${LOOK}',
        onClick: (e, data) => {
          setStorageKey('detailOrderNo', data.data.orderNo);
          setStorageKey('whenceRoute', '/asset-case-manage/my-case-pool');
          history.push(`/asset-case-manage/my-case-pool/${data.data.orderNo}`);
        },
      },
    ],
  },
];
