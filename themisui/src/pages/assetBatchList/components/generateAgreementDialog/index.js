/*
 * @Author: lushuaibing
 * @Date: 2024-11-07 13:44:40
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:27:21
 * @Description: 生成协议弹窗
 */
import { generateAgreementUrl } from '@/services/assetBatchList';
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';

const generateAgreementDialog = () => {
  return getMiddleSizeDialogSchema({
    title: '生成协议',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    body: [
      {
        type: 'alert',
        title: '确定为该资产包生成【债转协议】？',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        api: {
          method: 'post',
          url: generateAgreementUrl,
          data: {
            batchNo: '${batchNo}',
          },
          adaptor: () => ({
            status: 0,
            msg: '操作成功，请至“协议管理”查看！',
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
            body: [
              {
                type: 'static',
                label: '公司简称',
                name: 'companyShortName',
              },
              {
                type: 'static',
                label: '受让主体',
                name: 'assignedSubject',
              },
            ],
          },
        ],
      },
    ],
  });
};

export default generateAgreementDialog;
