/*
 * @Author: lushuaibing
 * @Date: 2024-11-04 13:39:01
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:27:37
 * @Description: 发送短信弹窗
 */
import { batchSendMsgUrl, sendMsgUrl } from '@/services/assetAllCasePoolService';
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';
import { commonBatchParam, commonParam } from '../../constant';

const sendMsgDialog = (isBatch) => {
  return getMiddleSizeDialogSchema({
    title: '发送债转短信',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    body: [
      {
        type: 'alert',
        title: '确认发送债转短信？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        api: {
          method: 'post',
          url: isBatch ? batchSendMsgUrl : sendMsgUrl,
          data: {
            ...(isBatch ? commonBatchParam : commonParam),
            customerCount: '${msgInfo.customerCount}',
            caseCount: '${msgInfo.caseCount}',
            totalUnpaidAmt: '${msgInfo.totalUnpaidAmt}',
            totalUnpaidPrincipal: '${msgInfo.totalUnpaidPrincipal}',
            batchNo: '${(msgInfo.batchNo || formValues.batchNo || batchNo)|default:undefined}',
            orderNo: '${(msgInfo.orderNo || orderNo)|default:undefined}',
            smsTemplates: '${msgInfo.smsTemplates}',
            transferSubject: '${msgInfo.transferSubject}'
          },
          adaptor: () => ({ status: 0, msg: '操作成功，发送结果请至”短信发送记录“查看！' }),
        },
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '资产包批次号',
                name: 'msgInfo.batchNo',
              },
              {
                type: 'static',
                label: '债权主体',
                name: 'msgInfo.transferSubjectDesc',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '客户数',
                name: 'msgInfo.customerCount',
              },
              {
                type: 'static',
                label: '资产笔数',
                name: 'msgInfo.caseCount',
              },
            ],
          },
          {
            type: 'group',
            body: [
              /** 资产总额 存在时展示 */
              {
                type: 'static-number',
                label: '资产总额',
                name: 'msgInfo.totalUnpaidAmt',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(msgInfo.totalUnpaidAmt, "number")}',
              },
              /** 资产总额 不存在时展示 */
              {
                type: 'static',
                label: '资产总额',
                name: 'msgInfo.totalUnpaidAmt',
                visibleOn: '${!ISTYPE(msgInfo.totalUnpaidAmt, "number")}',
              },
              /** 债转本金总额 存在时展示 */
              {
                type: 'static-number',
                label: '债转本金总额',
                name: 'msgInfo.totalUnpaidPrincipal',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(msgInfo.totalUnpaidPrincipal, "number")}',
              },
              /** 债转本金总额 不存在时展示 */
              {
                type: 'static',
                label: '债转本金总额',
                name: 'msgInfo.totalUnpaidPrincipal',
                visibleOn: '${!ISTYPE(msgInfo.totalUnpaidPrincipal, "number")}',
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
                name: 'msgInfo.smsTemplates',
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
  });
};

export default sendMsgDialog;
