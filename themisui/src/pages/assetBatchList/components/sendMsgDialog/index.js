/*
 * @Author: lushuaibing
 * @Date: 2024-11-06 11:24:15
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:26:53
 * @Description: 发送短信弹窗
 */
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';

import { sendSmsUrl } from '@/services/assetBatchList';

const sendMsgDialog = () => {
  return getMiddleSizeDialogSchema({
    title: '发送债转短信',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    body: [
      {
        type: 'alert',
        title: '确认对这批资产发送债转短信？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        api: {
          method: 'post',
          url: sendSmsUrl,
          data: {
            batchNo: '${batchNo}',
          },
          adaptor: () => ({
            status: 0,
            msg: '操作成功，发送结果请至”短信发送记录“查看',
          }),
        },
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '资产包批次号',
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
            body: [
              {
                type: 'static',
                label: '客户数',
                name: 'customerCount',
              },
              {
                type: 'static',
                label: '资产笔数',
                name: 'caseCount',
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
                name: 'totalUnpaidAmt',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(totalUnpaidAmt, "number")}',
              },
              /** 资产总额 不存在时展示 */
              {
                type: 'static',
                label: '资产总额',
                name: 'totalUnpaidAmt',
                visibleOn: '${!ISTYPE(totalUnpaidAmt, "number")}',
              },
              /** 债转本金总额 存在时展示 */
              {
                type: 'static-number',
                label: '债转本金总额',
                name: 'totalUnpaidPrincipal',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(totalUnpaidPrincipal, "number")}',
              },
              /** 债转本金总额 不存在时展示 */
              {
                type: 'static',
                label: '债转本金总额',
                name: 'totalUnpaidPrincipal',
                visibleOn: '${!ISTYPE(totalUnpaidPrincipal, "number")}',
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
  });
};

export default sendMsgDialog;
