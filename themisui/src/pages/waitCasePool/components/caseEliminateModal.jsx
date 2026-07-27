import { HTTP_CODE } from '@/constant/httpCode';

const caseEliminateModal = {
  className: 'caseEliminateModal',
  title: '案件剔除',
  size: 'lg',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}case/wait/manual/eliminate',
      method: 'post',
      data: {
        orderNo: '${formValues.orderNo}',
        uid: '${formValues.uid}',
        customerName: '${formValues.customerName}',
        caseStatus: '${formValues.caseStatus}',
        transferSubject: '${formValues.transferSubject}',
        remarkLike: '${formValues.remarkLike}',
        remark: '${remark}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
        };
      },
    },
    body: [
      {
        type: 'group',
        body: [
          {
            disabled: true,
            type: 'input-text',
            label: '案件笔数',
            name: 'caseCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '客户数',
            name: 'uidCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件总额',
            name: 'lftRepPrcSum',
            columnRatio: 6,
            suffix: '元',
          },
          {
            type: 'textarea',
            label: '备注',
            showCounter: true,
            maxLength: 200,
            name: 'remark',
            columnRatio: 12,
          },
        ],
      },
      {
        type: 'tpl',
        tpl: '<h4 class="tplTitle0">提示：</h4>',
      },
      {
        type: 'tpl',
        tpl: '<h4 class="tplTitle1">请再次确认是否将上述选择的案件剔除？</h4>',
      },
    ],
  },
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取 消',
    },
    {
      reload: 'none',
      type: 'button',
      actionType: 'confirm',
      label: '确 认',
      primary: true,
    },
  ],
};

export default caseEliminateModal;
