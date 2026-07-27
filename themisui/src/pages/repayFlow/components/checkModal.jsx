import { HTTP_CODE } from '@/constant/httpCode';

// 核对
const checkModal = (isBatch) => {
  return {
    className: 'repayFlowCheckModal',
    size: 'lg',
    title: '核对还款流水',
    showCloseButton: false,
    data: {
      '&': '$$',
      repayNos: '${ids}',
      isBatch,
    },
    body: [
      {
        type: 'form',
        id: 'form_check',
        columnCount: 2,
        title: '内联模式',
        labelWidth: 105,
        api: {
          url: '${window:CONTEXT_PATH}repayment/check',
          method: 'post',
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status,
              msg: res.message,
            };
          },
        },
        data: {
          repayNos: '${isBatch ? ${repayNos|split} : [repayNo]}',
          companyShortName:
            '${isBatch ? selectedItems[0].companyShortName : ${companyShortName}}',
          // 批次号去重
          batchTotalNum:
            '${isBatch ? ${selectedItems|unique:batchNo}.length : 1}',
          // 案件笔数 订单号去重
          caseTotalNum:
            '${isBatch ? ${selectedItems|unique:orderNo}.length : 1}',
          // uid 去重
          customerTotalNum:
            '${isBatch ? ${selectedItems|unique:uid}.length : 1}',
          // 所选数量
          repaymentRecords: '${isBatch ? ${selectedItems}.length : 1}',
          // 还款总额相加
          repayTotalAmt:
            '${isBatch ? ${selectedItems|sum:repayAmt} : ${repayAmt}}',
        },
        body: [
          {
            type: 'hidden',
            name: 'status',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'companyShortName',
            label: '公司简称',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'batchTotalNum',
            label: '涉及批次数',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'caseTotalNum',
            label: '案件笔数',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'customerTotalNum',
            label: '客户数',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'repaymentRecords',
            label: '流水条数',
          },
          {
            disabled: true,
            type: 'input-text',
            name: 'repayTotalAmt',
            label: '还款总额（元）',
          },
        ],
        onEvent: {
          // FIXME: 提交后批量操作不会自动禁用
          submitSucc: {
            actions: [
              {
                actionType: 'clearAll',
                componentId: 'repayFlowCrudID',
              },
            ],
          },
        },
      },
      {
        type: 'flex',
        items: [
          {
            type: 'tpl',
            className: 'modalConfirmText',
            tpl: '请确认是否对以上数据进行核对操作？',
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
        actionType: 'confirm',
        label: '核对通过',
        primary: true,
        onEvent: getCheckStatusEvent('VERIFIED_SUCCESS'),
      },
      {
        type: 'button',
        actionType: 'confirm',
        label: '核对不通过',
        primary: true,
        onEvent: getCheckStatusEvent('VERIFIED_FAIL'),
      },
    ],
  };
};

export default checkModal;

function getCheckStatusEvent(status) {
  return {
    click: {
      actions: [
        {
          actionType: 'setValue',
          componentId: 'form_check',
          args: {
            value: {
              status,
            },
          },
        },
      ],
    },
  };
}
