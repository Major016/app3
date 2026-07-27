import { HTTP_CODE } from '@/constant/httpCode';

// 回收
const RecycleModal = {
  size: 'lg',
  title: '批次回收',
  className: 'recycleModal',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}batch/manual/recycle',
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
            label: '客户数',
            name: 'customerCount',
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
            type: 'input-text',
            label: '案件总额',
            name: 'totalUnpaidPrincipal',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '批次状态',
            name: 'batchStatus',
            columnRatio: 6,
          },
        ],
      },
      {
        type: 'tpl',
        tpl: '<h4 class="tplTishi">提示：</h4>',
      },
      {
        type: 'tpl',
        tpl: '<h4 class="tplTitle">确认对该“待委案”批次进行回收？</h4>',
      },
    ],
  },
};
export default RecycleModal;
