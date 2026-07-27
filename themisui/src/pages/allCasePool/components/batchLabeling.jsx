/* eslint-disable  */
/**
 * 批量打标
 */
import { HTTP_CODE } from '@/constant/httpCode';

/**
 * 打标类型
 */
const TAG_TYPE = [
  {
    value: 'LITIGATION',
    label: '诉讼中',
  },
  {
    value: 'LITIGATION_REVERT',
    label: '诉讼撤诉',
  },
];

const batchRecycle = {
  title: '打标',
  size: 'md',
  body: [
    {
      type: 'alert',
      title: '确认对资产进行打标？',
      level: 'info',
      showIcon: true,
    },
    {
      type: 'form',
      api: {
        method: 'post',
        url: '${window:CONTEXT_PATH}case/all/manual/tag',
        data: {
          batchNo: '${formBatchRecycleValue.batchNo}',
          orderNo: '${formBatchRecycleValue.orderNo}',
          uid: '${formBatchRecycleValue.uid}',
          customerName: '${formBatchRecycleValue.customerName}',
          caseStatus: '${formBatchRecycleValue.caseStatus}',
          caseProcess: '${formBatchRecycleValue.caseProcess}',
          companyShortName: '${formBatchRecycleValue.companyShortName}',
          transferSubject: '${formBatchRecycleValue.transferSubject}',
          entrustStartTime: '${formBatchRecycleValue.entrustStartTime}',
          entrustEndTime: '${formBatchRecycleValue.entrustEndTime}',
          remarkLike: '${formBatchRecycleValue.remarkLike}',
          tagStatus: '${formBatchRecycleValue.tagStatus}',
          tagType: '${tagType}',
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
          type: 'static',
          label: '客户数',
          name: 'uidCount',
        },
        {
          type: 'static',
          label: '资产笔数',
          name: 'caseCount',
        },
        {
          type: 'static-number',
          label: '资产总额',
          name: 'lftRepPrcSum',
          kilobitSeparator: true,
          affix: '（元）',
          precision: 2,
        },
        {
          type: 'select',
          label: '打标类型',
          required: true,
          name: 'tagType',
          options: TAG_TYPE,
        },
        {
          type: 'static',
          label: '公司全称',
          name: 'companyFullName',
          visibleOn: '${tagType === "LITIGATION"}',
        },
      ],
    },
  ],
  // actions: [
  //   {
  //     type: 'button',
  //     actionType: 'cancel',
  //     label: '取消',
  //   },
  //   {
  //     reload: 'none',
  //     type: 'button',
  //     actionType: 'confirm',
  //     label: '保存',
  //     primary: true,
  //   },
  // ],
};

export default batchRecycle;
