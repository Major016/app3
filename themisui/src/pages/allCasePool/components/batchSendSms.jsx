/* eslint-disable  */
/**
 * 批量发送短信
 */
import { HTTP_CODE } from '@/constant/httpCode';

const batchSendSms = {
  title: '发送短信',
  size: 'lg',
  standardMode: true,
  body: [
    {
      type: 'alert',
      title: '确认对批资产发送债转短信？',
      visibleOn: "${caseStatus === 'TO_SEND_TRANSFER_MSG' }",
      level: 'info',
      showIcon: true,
    },
    {
      type: 'alert',
      title: '确认对批次案件发送回购短信？',
      visibleOn: "${caseStatus === 'TO_SEND_BUY_BACK_MSG' }",
      level: 'info',
      showIcon: true,
    },
    {
      type: 'form',
      standardMode: true,
      static: true,
      api: {
        method: 'post',
        url: '${window:CONTEXT_PATH}case/all/manual/sms',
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
          tagStatus: '${formBatchRecycleValue.tagStatus}',
          remarkLike: '${formBatchRecycleValue.remarkLike}',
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
          standardMode: true,
          body: [
            {
              type: 'static',
              label: '批次号',
              name: 'batchNo',
            },
            {
              type: 'static',
              label: '债权主体',
              name: 'transferSubjectDesc',
            },
          ],
        },
        {
          type: 'group',
          standardMode: true,
          body: [
            {
              type: 'static',
              label: '客户数',
              name: 'uidCount',
            },
            {
              type: 'static',
              label: '案件笔数',
              name: 'caseCount',
            },
          ],
        },
        {
          type: 'group',
          standardMode: true,
          body: [
            /** 案件总额 存在时展示 */
            {
              type: 'static-number',
              label: '案件总额',
              name: 'lftRepPrcSum',
              kilobitSeparator: true,
              affix: '（元）',
              precision: 2,
              visibleOn: '${ISTYPE(lftRepPrcSum, "number")}',
            },
            /** 案件总额 不存在时展示 */
            {
              type: 'static',
              label: '案件总额',
              name: 'lftRepPrcSum',
              visibleOn: '${!ISTYPE(lftRepPrcSum, "number")}',
            },
          ],
        },
        {
          type: 'group',
          label: '短信模板编号',
          className: 'font-bold',
          body: [
            {
              type: 'each',
              name: 'smsTemplates',
              placeholder: '-',
              items: {
                type: 'group',
                withoutMarginBottom: true,
                body: [
                  {
                    type: 'static-tpl',
                    name: 'templateCode',
                    label: false,
                    tpl: '${templateCode || ""}（${templateName || ""}）',
                  },
                ],
              },
            },
          ],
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

export default batchSendSms;
