/* eslint-disable no-template-curly-in-string */

import { apiCaseCheckCaseAndGetSumB } from '../service';
import { divideCaseDialog } from './divideCaseDialog';

/** 手工分案 */
const manualDivisionCaseBtn = (config = {}) => {
  return {
    type: 'button',
    level: 'primary',
    label: '手工分案',
    onEvent: {
      click: {
        actions: [
          {
            actionType: 'custom',
            script: async (_context, doAction, e) => {
              doAction({
                actionType: 'ajax',
                args: {
                  api: {
                    url: apiCaseCheckCaseAndGetSumB,
                    method: 'post',
                    data: '${formValues}',
                    adaptor: (payload, res) => {
                      const isSuccess = res.code === 17000200;

                      /** 成功则唤起表单 */
                      if (isSuccess) {
                        const caseAllotCount = payload?.caseAllotCount;
                        if (caseAllotCount > 0) {
                          doAction({
                            actionType: 'dialog',
                            dialog: {
                              title: '换手确认',
                              showErrorMsg: false,
                              showCloseButton: false,
                              showLoading: false,
                              body: [
                                {
                                  type: 'alert',
                                  title: '',
                                  body: '所选案件中存在已分案案件，是否需要更换调解员？',
                                  level: 'info',
                                  showIcon: true,
                                },
                                {
                                  type: 'form',
                                  id: 'previewManualDivisionCaseForm',
                                  static: true,
                                  labelWidth: 120,
                                  data: {
                                    /** 已分配案件总数 */
                                    caseAllotCount: payload?.caseAllotCount,
                                    /** 案件总数 */
                                    caseCount: payload?.caseCount,
                                  },
                                  body: [
                                    {
                                      type: 'input-text',
                                      name: 'caseCount',
                                      label: '案件总数',
                                      columnRatio: 6,
                                    },
                                    {
                                      type: 'input-text',
                                      name: 'caseAllotCount',
                                      label: '已分配案件数',
                                      columnRatio: 6,
                                    },
                                  ],
                                },
                              ],
                              onEvent: {
                                confirm: {
                                  actions: [
                                    {
                                      actionType: 'custom',
                                      script: (context, doAction2, e2) => {
                                        doAction2(
                                          divideCaseDialog({
                                            ...payload,
                                          }),
                                        );
                                      },
                                    },
                                  ],
                                },
                              },
                            },
                          });
                        } else {
                          doAction(
                            divideCaseDialog({
                              ...payload,
                            }),
                          );
                        }
                      }

                      return {
                        status: isSuccess ? 0 : 1,
                        msg: isSuccess ? undefined : res.message,
                      };
                    },
                  },
                },
              });
            },
          },
        ],
      },
    },
    ...config,
  };
};

export default manualDivisionCaseBtn;
