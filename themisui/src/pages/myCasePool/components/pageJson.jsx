/* eslint-disable  */
import { addRule } from '@dataseed/amis';
import { history } from 'umi';

import { setStorageKey } from '@/utils/index';

import {
  allotStatusMap,
  batchStatusOptions,
  caseStatusOptions,
} from '../constant';
import negotiateRepaymentModal from './negotiateRepaymentModal';

export const Form = (props) => {
  const { setFormValue } = props;

  addRule('validationsDec', (values, value) => {
    const list = value?.split('\n')?.map((i) => i?.trim());
    if (value && list.length > 500) {
      return {
        error: true,
        msg: `已输入条${list.length}, 超出最大限制500条`,
      };
    }
    return true;
  });

  return {
    title: '',
    submitText: '',
    mode: 'horizontal',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'batchNo1',
            type: 'input-text',
            clearable: true,
            label: '批次号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'orderNo',
            type: 'input-text',
            clearable: true,
            label: '订单号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            label: 'uid',
            clearable: true,
            type: 'textarea',
            minRows: 1,
            maxRows: 3,
            name: 'uids',
            placeholder: '支持一次性查询多条，每条数据一行',
            validateOnChange: true,
            validations: {
              validationsDec: true,
            },
          },
          {
            name: 'customerName',
            type: 'input-text',
            clearable: true,
            label: '客户姓名',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'caseProcess',
            type: 'nested-select',
            clearable: true,
            label: '案件进展',
            onlyLeaf: true,
            options: batchStatusOptions,
            columnRatio: 4,
          },
          {
            name: 'companyShortName',
            type: 'input-text',
            clearable: true,
            label: '公司简称',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'operatorName',
            type: 'input-text',
            clearable: true,
            label: '跟进人',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'allotStatus',
            type: 'select',
            clearable: true,
            label: '分配状态',
            options: allotStatusMap,
            columnRatio: 4,
          },
          {
            className: 'input-date-className',
            type: 'ds-date-range-picker',
            name: 'allotDate',
            showTime: true,
            label: '分配时间',
            format: 'YYYY-MM-DD HH:mm:ss',
            columnRatio: 4,
          },
          {
            name: 'caseStatus',
            type: 'select',
            clearable: true,
            label: '案件状态',
            options: caseStatusOptions,
            columnRatio: 4,
          },
          {
            name: 'transferSubject',
            type: 'select',
            clearable: true,
            label: '债权主体',
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'get',
              url: '${window:CONTEXT_PATH}law/transfer/subject/list',
            },
            columnRatio: 4,
          },
          {
            className: 'input-date-className',
            type: 'ds-date-range-picker',
            name: 'date',
            label: '委案到期日',
            format: 'YYYY-MM-DD',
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
                  setFormValue({});
                  doAction({
                    actionType: 'setValue',
                    componentId: 'myCasePool_ID',
                    args: {
                      value: {
                        formCaseApplyValue: {},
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
    onEvent: {
      change: {
        actions: [
          {
            actionType: 'custom',
            script: (context, doAction, e) => {
              const value = e.data;

              const formValues = {
                batchNo: value.batchNo1,
                orderNo: value.orderNo,
                customerName: value.customerName,
                caseProcess: value.caseProcess,
                companyShortName: value.companyShortName,
                operatorName: value.operatorName,
                allotStatus: value.allotStatus,
                allotStartDate: value?.allotDate
                  ? value?.allotDate[0]
                  : undefined,
                allotEndDate: value?.allotDate
                  ? value?.allotDate[1]
                  : undefined,
                caseStatus: value.caseStatus,
                transferSubject: value.transferSubject,
                entrustStartTime: value?.date ? value?.date[0] : undefined,
                entrustEndTime: value?.date ? value?.date[1] : undefined,
                uid: value?.uids
                  ? value?.uids?.split('\n')?.map((i) => i?.trim())
                  : undefined,
              };

              setFormValue({ ...formValues });
              doAction({
                actionType: 'setValue',
                componentId: 'myCasePool_ID',
                args: {
                  value: {
                    formCaseApplyValue: { ...formValues },
                  },
                },
              });
            },
          },
        ],
      },
    },
  };
};

export const Table = () => {
  return [
    {
      name: 'batchNo',
      label: '批次号',
      width: 160,
      type: 'tooltip-wrapper',
      content: '${batchNo}',
      innerStyle: {
        maxWidth: `160px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'orderNo',
      label: '订单号',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${orderNo}',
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
      name: 'uid',
      label: 'uid',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${uid}',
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
      name: 'cusNam',
      label: '客户姓名',
      width: 100,
    },
    {
      name: 'caseStatus',
      label: '案件状态',
      width: 100,
    },
    {
      name: 'companyShortName',
      label: '公司简称',
      width: 100,
    },
    {
      name: 'operatorName',
      label: '跟进人',
      width: 100,
    },
    {
      name: 'allotStatus',
      label: '分配状态',
      width: 100,
      type: 'mapping',
      map: allotStatusMap,
    },
    {
      name: 'allotDate',
      label: '分配时间',
      width: 150,
    },
    {
      name: 'caseProgress',
      label: '案件进展',
      width: 100,
    },
    {
      name: 'subMai',
      label: '债权主体',
      width: 100,
    },
    {
      name: 'bnkNam',
      label: '资方名称',
      width: 100,
    },
    {
      name: 'guaCmp',
      label: '担保公司',
      width: 100,
    },
    {
      name: 'prcAmt',
      label: '放款金额',
      width: 100,
    },
    {
      name: 'ovdDay',
      label: '逾期天数',
      width: 150,
    },
    {
      name: 'unpaidAmt',
      label: '委案总额',
      width: 100,
    },
    {
      name: 'lftRepPrc',
      label: '委案本金',
      width: 150,
    },
    {
      name: 'stgNum',
      label: '借款期限',
      width: 100,
    },
    {
      name: 'payOffCnt',
      label: '已还期数',
      width: 150,
    },
    {
      name: 'lftRepInt',
      label: '委案利息',
      width: 150,
    },
    {
      name: 'lftRepGuaFee',
      label: '委案担保费',
      width: 150,
    },
    {
      name: 'lftRepIts',
      label: '委案罚息',
      width: 150,
    },
    {
      name: 'lftRepLatFee',
      label: '委案滞纳金',
      width: 150,
    },
    {
      name: 'entrustEndDate',
      label: '委案到期日',
      width: 150,
    },
    {
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          onClick: (e, data) => {
            setStorageKey('detailOrderNo', data.data.orderNo);
            setStorageKey('whenceRoute', '/case-manage/my-case-pool');
            history.push(`/case-manage/my-case-pool/${data.data.orderNo}`);
          },
        },
        {
          visibleOn: "${NEGOTIATE_REPAYMENT && caseStatus === '委案中'}",
          type: 'button',
          label: '协商还款',
          level: 'link',
          actionType: 'dialog',
          dialog: negotiateRepaymentModal,
        },
      ],
      toggled: true,
    },
  ];
};
