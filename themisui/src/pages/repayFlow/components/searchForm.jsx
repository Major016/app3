/* eslint-disable  */
import { STATUS_OPTIONS } from '../constant';

export const Form = (props) => {
  const { setFormValue } = props;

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
            name: 'repayNo',
            label: '还款流水号',
            type: 'input-text',
            clearable: true,
            placeholder: '请输入',
          },
          {
            name: 'batchNo',
            label: '批次号',
            type: 'input-text',
            clearable: true,
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'companyShortName',
            label: '公司简称',
            type: 'input-text',
            clearable: true,
            placeholder: '请输入',
            columnRatio: 4,
          },

          {
            name: 'uid',
            label: 'uid',
            type: 'input-text',
            clearable: true,
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'orderNo',
            label: '订单号',
            type: 'input-text',
            clearable: true,
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'repayDate',
            label: '还款日期',
            type: 'ds-date-range-picker',
            className: 'input-date-className',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            name: 'status',
            label: '状态',
            type: 'select',
            clearable: true,
            options: STATUS_OPTIONS,
            placeholder: '请选择',
            columnRatio: 4,
          },
          {
            className: 'input-date-className',
            type: 'ds-date-range-picker',
            name: 'createdAt',
            label: '创建时间',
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
                    componentId: 'repayFlowCrudID',
                    args: {
                      value: {
                        repayflowFormValue: {},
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
              const repayflowFormValue = {
                repayNo: value.repayNo,
                batchNo: value.batchNo,
                companyShortName: value.companyShortName,
                uid: value.uid,
                orderNo: value.orderNo,
                status: value.status,
                repayDateBegin: value?.repayDate
                  ? value?.repayDate[0] + ' 00:00:00'
                  : undefined,
                repayDateEnd: value?.repayDate
                  ? value?.repayDate[1] + ' 23:59:59'
                  : undefined,
                createdAtBegin: value?.createdAt
                  ? value?.createdAt[0] + ' 00:00:00'
                  : undefined,
                createdAtEnd: value?.createdAt
                  ? value?.createdAt[1] + ' 23:59:59'
                  : undefined,
              };

              setFormValue({ ...repayflowFormValue });
              doAction({
                actionType: 'setValue',
                componentId: 'repayFlowCrudID',
                args: {
                  value: {
                    repayflowFormValue: { ...repayflowFormValue },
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
