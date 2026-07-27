/* eslint-disable */
/**
 * 封包弹窗
 */

import { HTTP_CODE } from '@/constant/httpCode';
import { getLargeSizeDialogSchema } from '@dataseed/amis-utils';
const soldDialog = () => {
  return getLargeSizeDialogSchema({
    title: '封包',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    data: {
      batchNo: '${batchNo}',
      transferSubjectDesc: '${transferSubjectDesc}',
      customerCount: '${customerCount}',
      caseCount: '${caseCount}',
      totalUnpaidAmt: '${totalUnpaidAmt}',
      totalUnpaidPrincipal: '${totalUnpaidPrincipal}',
    },
    body: [
      {
        type: 'alert',
        title: '确定封包并对资产包中案件打【待出让】标签？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        id: 'soldForm',
        api: {
          url: '${window:CONTEXT_PATH}asset/batch/packet',
          method: 'post',
          data: {
            batchNo: '${batchNo}',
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
                type: 'static',
                label: '资产包批次号',
                name: 'batchNo',
              },
              {
                type: 'static',
                label: '债权主体',
                name: 'transferSubjectDesc',
              },
              {
                type: 'static',
                label: '客户数',
                name: 'customerCount',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '资产笔数',
                name: 'caseCount',
                columnRatio: 4,
              },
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
            name: 'remark',
            type: 'textarea',
            label: '备注',
            placeholder: '输入备注',
            maxLength: 100,
            required: true,
            showCounter: true,
          },
        ],
      },
    ],
  });
};

export default soldDialog;
