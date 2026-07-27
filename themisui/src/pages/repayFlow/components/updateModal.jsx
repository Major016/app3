import { HTTP_CODE } from '@/constant/httpCode';

import { PAIDOFFFLAG_OPTIONS, TWO_FLOAT_NUMBER_VALIDATION } from '../constant';

// 修改 & 删除
const updateModal = (type) => {
  const typeMap = {
    edit: {
      title: '修改还款流水',
      url: '${window:CONTEXT_PATH}repayment/edit',
      data: {
        '&': '$$',
        repayNo: '${repayNo}',
      },
    },
    delete: {
      title: '删除还款流水',
      url: '${window:CONTEXT_PATH}repayment/delete/${repayNo}',
    },
  };
  const { title, url, data } = typeMap[type];
  const isDelete = type === 'delete';

  return {
    className: 'repayFlowUpdateModal',
    size: 'lg',
    title,
    showCloseButton: false,
    body: [
      {
        type: 'form',
        title: '内联模式',
        columnCount: 2,
        labelWidth: 115,
        api: {
          url,
          method: 'post',
          data,
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status,
              msg: res.message,
            };
          },
        },
        body: [
          {
            disabled: true,
            type: 'input-text',
            name: 'uid',
            label: 'uid',
            placeholder: '请输入',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'orderNo',
            label: '订单号',
            placeholder: '请输入',
          },
          {
            required: true,
            disabled: isDelete,
            type: 'ds-date-picker',
            name: 'repayDate',
            label: '还款日期',
            placeholder: '请输入',
          },
          {
            required: true,
            disabled: isDelete,
            type: 'input-text',
            name: 'repayAmt',
            label: '还款总额（元）',
            placeholder: '请输入',
            validateOnChange: true,
            validationErrors: {
              matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.message,
            },
            validations: {
              matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.reg,
            },
          },
          {
            required: true,
            disabled: isDelete,
            type: 'input-text',
            name: 'governmentFee',
            label: '官费金额（元）',
            placeholder: '请输入',
            validateOnChange: true,
            validationErrors: {
              matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.message,
            },
            validations: {
              matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.reg,
            },
          },
          {
            required: true,
            disabled: isDelete,
            type: 'select',
            name: 'paidOffFlag',
            label: '是否结清',
            placeholder: '请选择',
            options: PAIDOFFFLAG_OPTIONS,
          },
        ],
      },
      ...(isDelete
        ? [
            {
              type: 'flex',
              items: [
                {
                  type: 'tpl',
                  className: 'modalConfirmText',
                  tpl: '请确认是否删除此笔还款流水？',
                },
              ],
            },
          ]
        : []),
    ],
  };
};

export default updateModal;
