/* eslint-disable  */
import { addRule } from '@dataseed/amis';
import { history } from 'umi';

import { clearUrlParams, setStorageKey } from '@/utils/index';

import { CASESTATUS_OPTIONS } from '../constant';

export const Form = (props) => {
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
    id: 'form_ID',
    data: {
      isMultiple: false,
      multipleData: '',
    },
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'orderNo_form',
            type: 'input-text',
            clearable: true,
            label: '订单号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            label: 'uid',
            clearable: true,
            minRows: 1,
            maxRows: 3,
            type: 'textarea',
            name: 'uids_form',
            placeholder: '支持一次性查询多条，每条数据一行',
            validateOnChange: true,
            validations: {
              validationsDec: true,
            },
          },
          {
            name: 'customerName_form',
            type: 'input-text',
            clearable: true,
            label: '客户姓名',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'caseStatus_form',
            type: 'select',
            clearable: true,
            label: '案件状态',
            options: CASESTATUS_OPTIONS,
            columnRatio: 4,
          },
          {
            name: 'transferSubject_form',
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
            name: 'remarkLike_form',
            type: 'input-text',
            clearable: true,
            label: '备注',
            maxLength: 50,
            placeholder: '请输入',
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
                  clearUrlParams();
                  doAction({
                    actionType: 'setValue',
                    componentId: 'waitCasePool_ID',
                    args: {
                      value: {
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
    onEvent: {
      change: {
        actions: [
          {
            actionType: 'custom',
            script: (context, doAction, e) => {
              const value = e.data;
              const formValues = {
                orderNo: value.orderNo_form,
                uid: value?.uids_form
                  ? value?.uids_form?.split('\n')?.map((i) => i?.trim())
                  : undefined,
                customerName: value.customerName_form,
                caseStatus: value.caseStatus_form,
                transferSubject: value.transferSubject_form,
                remarkLike: value.remarkLike_form,
              };

              doAction({
                actionType: 'setValue',
                componentId: 'waitCasePool_ID',
                args: {
                  value: {
                    formValues,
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
      name: 'orderNo',
      label: '订单号',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${orderNo}',
      className: 'tooltipClass',
    },
    {
      name: 'uid',
      label: 'uid',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${uid}',
      className: 'tooltipClass',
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
      type: 'tooltip-wrapper',
      content: '${guaCmp}',
      className: 'tooltipClass',
    },
    {
      name: 'remark',
      label: '备注',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${remark}',
      className: 'tooltipClass',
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
            setStorageKey('whenceRoute', '/case-manage/wait-case-pool');
            history.push(`/case-manage/wait-case-pool/${data.data.orderNo}`);
          },
        },
      ],
      toggled: true,
    },
  ];
};
