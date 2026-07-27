import { HTTP_CODE } from '@/constant/httpCode';

const caseApplyModal = {
  className: 'caseApplyModal',
  title: '留案申请',
  size: 'lg',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}case/my/leave',
      method: 'post',
      data: {
        batchNo: '${formCaseApplyValue.batchNo}',
        orderNo: '${formCaseApplyValue.orderNo}',
        uid: '${formCaseApplyValue.uid}',
        customerName: '${formCaseApplyValue.customerName}',
        caseStatus: '${formCaseApplyValue.caseStatus}',
        caseProcess: '${formCaseApplyValue.caseProcess}',
        companyShortName: '${formCaseApplyValue.companyShortName}',
        operatorName: '${formCaseApplyValue.operatorName}',
        allotStatus: '${formCaseApplyValue.allotStatus}',
        allotStartDate: '${formCaseApplyValue.allotStartDate}',
        allotEndDate: '${formCaseApplyValue.allotEndDate}',
        transferSubject: '${formCaseApplyValue.transferSubject}',
        entrustStartTime: '${formCaseApplyValue.entrustStartTime}',
        entrustEndTime: '${formCaseApplyValue.entrustEndTime}',
        entrustDate: '${entrustDate}',
        reason: '${reason}',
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
            label: '批次号',
            name: 'batchNo',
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
            label: '案件笔数',
            name: 'caseCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            label: '案件总额',
            type: 'input-text',
            name: 'lftRepPrcSum',
            columnRatio: 6,
            suffix: '元',
          },
          {
            className: 'entrustDate',
            clearable: true,
            required: true,
            label: '留案到期日',
            type: 'ds-date-picker',
            name: 'entrustDate',
            minDate: 'now',
            maxDate: '+1years',
            columnRatio: 6,
          },
          {
            clearable: true,
            required: true,
            type: 'textarea',
            label: '留案原因',
            name: 'reason',
            columnRatio: 12,
            showCounter: true,
            maxLength: 500,
            description:
              '注：请按户发起留案申请，即发起申请时需包含所选客户下所有“委案中”的案件',
          },
        ],
      },
      {
        type: 'html',
        html: `<h4 class='tplTitle'>确认对所选案件发起留案申请？</h4>`,
      },
    ],
  },
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取消',
    },
    {
      reload: 'none',
      type: 'button',
      actionType: 'confirm',
      label: '保存',
      primary: true,
    },
  ],
};

export default caseApplyModal;
