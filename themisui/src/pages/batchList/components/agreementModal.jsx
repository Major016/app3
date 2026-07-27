import { HTTP_CODE } from '@/constant/httpCode';

// 生成协议
const AgreementModal = {
  size: 'lg',
  title: '生成协议',
  className: 'recycleModal',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}batch/debtContract?batchNo=${batchNo}',
      method: 'post',
      data: {
        batchNo: '${batchNo}',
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
            label: '公司简称',
            name: 'companyShortName',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '债权主体',
            name: 'transferSubject',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '委案成功客户',
            name: 'customerCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '委案成功笔数',
            name: 'caseCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '委案成功金额',
            name: 'totalUnpaidPrincipal',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '业务模式',
            name: 'lawsuitMode',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '受让主体',
            name: 'assignedSubject',
            columnRatio: 6,
          },
        ],
      },
      {
        type: 'tpl',
        tpl: '<h4 class="tplTitle">确认为该批次中委案成功的案件生成【债转协议】？</h4>',
      },
    ],
  },
};
export default AgreementModal;
