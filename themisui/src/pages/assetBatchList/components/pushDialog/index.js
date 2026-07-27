/*
 * @Author: lushuaibing
 * @Date: 2024-11-06 11:25:11
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:41:09
 * @Description: 材料推送弹窗
 */
import { pushUrl } from '@/services/assetBatchList';
import { generateSpace, getMiddleSizeDialogSchema } from '@dataseed/amis-utils';
const pushDialog = () => {
  return getMiddleSizeDialogSchema({
    title: '材料推送',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    body: [
      generateSpace({
        type: 'alert',
        body: '<b style="line-height: 1.375rem;font-size: 14px;">确认推送材料？确认后将打包资产包中所有案件材料，并推送至【${companyShortName || ""}】SFTP服务器！</b>',
        level: 'info',
        showIcon: true,
      }, {
        className: {
          padding: {
            left: 'md',
            right: 'md',
            bottom: 'md',
            top: 'md',
          }
        }
      }),
      {
        type: 'form',
        api: {
          method: 'post',
          url: pushUrl,
          data: {
            batchNo: '${batchNo}',
          },
          adaptor: () => ({ status: 0, msg: '操作成功' }),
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
                type: 'static-mapping',
                label: '材料是否推送',
                className: 'font-bold',
                labelClassName: 'font-bold text-black',
                name: 'sftpSend',
                map: {
                  1: '是',
                  0: '否',
                },
              },
            ],
          },
        ],
      },
    ],
  });
};
export default pushDialog;
