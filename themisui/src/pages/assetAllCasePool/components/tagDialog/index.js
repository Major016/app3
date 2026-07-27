/*
 * @Author: lushuaibing
 * @Date: 2024-11-04 13:39:01
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:27:32
 * @Description: 打标弹窗
 */
import { caseTagUrl } from '@/services/assetAllCasePoolService';
import { commonBatchParam, commonParam, TAG_TYPE } from '../../constant';

const tagDialog = (isBatch) => {
  return {
    title: '打标',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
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
          url: caseTagUrl,
          data: {
            ...(isBatch ? commonBatchParam : commonParam),
            tagType: '${tagType}',
            customerCount: '${tagInfo.customerCount}',
            caseCount: '${tagInfo.caseCount}',
            totalUnpaidAmt: '${tagInfo.totalUnpaidAmt}',
            totalUnpaidPrincipal: '${tagInfo.totalUnpaidPrincipal}',
            assignedSubject: '${tagInfo.assignedSubject|default:undefined}',
            batchNo: '${(tagInfo.batchNo || formValues.batchNo || batchNo)|default:undefined}',
          },
          adaptor: () => ({
            status: 0,
            msg: '操作成功',
          }),
        },
        body: [
          {
            type: 'static',
            label: '客户数',
            name: 'tagInfo.customerCount',
          },
          {
            type: 'static',
            label: '资产笔数',
            name: 'tagInfo.caseCount',
          },
          /** 资产总额存在时展示 */
          {
            type: 'static-number',
            label: '资产总额',
            name: 'tagInfo.totalUnpaidAmt',
            kilobitSeparator: true,
            affix: '（元）',
            precision: 2,
            visibleOn: '${ISTYPE(tagInfo.totalUnpaidAmt, "number")}',
          },
          /** 资产总额不存在时展示 */
          {
            type: 'static',
            label: '资产总额',
            name: 'tagInfo.totalUnpaidAmt',
            visibleOn: '${!ISTYPE(tagInfo.totalUnpaidAmt, "number")}',
          },
          /** 债转本金总额 存在时展示 */
          {
            type: 'static-number',
            label: '债转本金总额',
            name: 'tagInfo.totalUnpaidPrincipal',
            kilobitSeparator: true,
            affix: '（元）',
            precision: 2,
            visibleOn: '${ISTYPE(tagInfo.totalUnpaidPrincipal, "number")}',
          },
          /** 债转本金总额 不存在时展示 */
          {
            type: 'static',
            label: '债转本金总额',
            name: 'tagInfo.totalUnpaidPrincipal',
            visibleOn: '${!ISTYPE(tagInfo.totalUnpaidPrincipal, "number")}',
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
            label: '受让主体',
            name: 'tagInfo.assignedSubject',
            visibleOn: '${tagType === "SOLD"}',
          },
        ],
      },
    ],
  };
};

export default tagDialog;
