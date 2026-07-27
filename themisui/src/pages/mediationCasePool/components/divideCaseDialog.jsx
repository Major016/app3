import { reloadComponent } from '@/utils';

import { allotType } from '../constant';
import { apiCaseDistribute } from '../service';
import { assignMediatorsPicker } from './assignMediatorsPicker';

export const divideCaseDialog = (payload = {}) => {
  return {
    actionType: 'dialog',
    dialog: {
      title: '手工分案',
      showErrorMsg: false,
      showCloseButton: false,
      showLoading: false,
      body: {
        type: 'form',
        id: 'manualDivisionCaseForm',
        labelWidth: 120,

        data: {
          /** 案件总数 */
          caseCount: payload?.caseCount,
          /** 调解总金额 */
          sumAmount: payload?.sumAmount,
          /** 调解中心 */
          medCenterCode: payload?.medCenterCode,
        },

        /** 提交表单 */
        api: {
          method: 'post',
          url: apiCaseDistribute,
          data: {
            distributionMde: '${distributionMde}', // 分配方式
            userIds: '${userIds|split}', // 分配人员
            query: '${formValues}', // 页面查询条件
            caseCount: '${caseCount}', // 案件数量
            sumAmount: '${sumAmount}', // 申请调解总金额
          },
          adaptor(payload2, res2) {
            const isSuccess2 = res2.code === 17000200;

            if (isSuccess2) {
              // 刷新列表
              reloadComponent('mediationCasePoolPage');
            }

            return {
              status: isSuccess2 ? 0 : 1,
              msg: isSuccess2 ? '提交成功' : res2.message,
            };
          },
        },

        body: [
          {
            type: 'input-number',
            name: 'caseCount',
            label: '案件总数',
            disabled: true,
          },
          {
            type: 'input-number',
            name: 'sumAmount',
            label: '申请调解总金额',
            suffix: '元',
            disabled: true,
            precision: 2,
          },
          {
            label: '分配方式',
            type: 'select',
            name: 'distributionMde',
            options: allotType,
            required: true,
            value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
          },
          /** 分配调解员 */
          assignMediatorsPicker({
            required: true,
          }),
        ],
      },
    },
  };
};
