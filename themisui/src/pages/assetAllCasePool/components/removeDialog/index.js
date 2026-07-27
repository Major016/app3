/*
 * @Author: lushuaibing
 * @Date: 2024-11-04 13:39:01
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:29:33
 * @Description: 剔除弹窗
 */
import { eliminateUrl } from '@/services/assetAllCasePoolService';
import {
  caseStatusOptions,
  commonBatchParam,
  commonParam,
} from '../../constant';

const removeDialog = (isBatch) => {
  const field = isBatch ? 'formValues.caseStatus' : 'caseStatus';
  return {
    title: '剔除',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    body: [
      {
        type: 'alert',
        visibleOn: `\${ARRAYSOME(['INIT', 'WAIT_PACKET', '初始化', '待封包'], item => item === ${field})}`,
        title: '确认对资产进行剔除？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'alert',
        visibleOn: `\${ARRAYSOME(['PACKET', '已封包'], item => item === ${field})}`,
        title: '确认对资产进行剔除，并打【待出让撤销】标签？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        api: {
          method: 'post',
          url: eliminateUrl,
          data: {
            ...(isBatch ? commonBatchParam : commonParam),
            customerCount: '${removeInfo.customerCount}',
            caseCount: '${removeInfo.caseCount}',
            totalUnpaidAmt: '${removeInfo.totalUnpaidAmt}',
            totalUnpaidPrincipal: '${removeInfo.totalUnpaidPrincipal}',
            batchNo: '${(removeInfo.batchNo || formValues.batchNo || batchNo)|default:undefined}',
          },
          adaptor: () => ({
            status: 0,
            msg: '剔除成功',
          }),
        },
        body: [
          {
            type: 'select',
            static: true,
            label: '案件状态',
            name: 'removeInfo.caseStatus',
            options: caseStatusOptions,
          },
          {
            type: 'static',
            label: '客户数',
            name: 'removeInfo.customerCount',
          },
          {
            type: 'static',
            label: '资产笔数',
            name: 'removeInfo.caseCount',
          },
          /** 资产总额 存在时展示 */
          {
            type: 'static-number',
            label: '资产总额',
            name: 'removeInfo.totalUnpaidAmt',
            kilobitSeparator: true,
            affix: '（元）',
            precision: 2,
            visibleOn: '${ISTYPE(removeInfo.totalUnpaidAmt, "number")}',
          },
          /** 资产总额 不存在时展示 */
          {
            type: 'static',
            label: '资产总额',
            name: 'removeInfo.totalUnpaidAmt',
            visibleOn: '${!ISTYPE(removeInfo.totalUnpaidAmt, "number")}',
          },
          /** 债转本金总额 存在时展示 */
          {
            type: 'static-number',
            label: '债转本金总额',
            name: 'removeInfo.totalUnpaidPrincipal',
            kilobitSeparator: true,
            affix: '（元）',
            precision: 2,
            visibleOn: '${ISTYPE(removeInfo.totalUnpaidPrincipal, "number")}',
          },
          /** 债转本金总额 不存在时展示 */
          {
            type: 'static',
            label: '债转本金总额',
            name: 'removeInfo.totalUnpaidPrincipal',
            visibleOn: '${!ISTYPE(removeInfo.totalUnpaidPrincipal, "number")}',
          },
        ],
      },
    ],
  };
};

export default removeDialog;
