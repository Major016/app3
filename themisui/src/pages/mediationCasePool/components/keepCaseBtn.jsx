/* eslint-disable*/
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';

import { reloadComponent } from '@/utils';

import { caseLeave, queryLeaveCount } from '../service';

const dialogJson = ({ applyName, caseCount, sumAmount, medExpiryDate }) => {
  return {
    actionType: 'dialog',
    dialog: getMiddleSizeDialogSchema({
      title: '留案申请',
      showErrorMsg: false,
      showCloseButton: false,
      showLoading: false,
      body: {
        type: 'form',
        id: 'keepCaseForm',
        canAccessSuperData: false,
        labelWidth: 120,

        /** 配置默认数据 */
        data: {
          /** 申请人 */
          applyName,
          /** 案件总数 */
          caseCount,
          /** 调节总金额 */
          sumAmount,
          // 调解截止日期
          medExpiryDate,
        },

        /** 提交表单 */
        api: {
          method: 'post',
          url: caseLeave,
          data: {
            reason: '${reason}', // 结案说明
            medLeaveDate: '${medLeaveDate}', // 调解留案日期
            query: '${formValues}', // 页面查询条件
          },
          requestAdaptor(api) {
            const { reason, medLeaveDate, query = {} } = api?.data || {};
            return {
              ...api,
              data: { reason, medLeaveDate, ...query },
            };
          },
          adaptor(payload, res) {
            const isSuccess = res.code === 17000200;

            if (isSuccess) {
              // 刷新列表
              reloadComponent('mediationCasePoolPage');
            }

            return {
              status: isSuccess ? 0 : 1,
              msg: isSuccess ? '提交成功' : res.message,
            };
          },
        },

        body: [
          {
            type: 'group',
            body: [
              {
                type: 'input-text',
                name: 'applyName',
                label: '申请人',
                disabled: true,
              },
            ],
          },
          {
            type: 'group',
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
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'medExpiryDate',
                type: 'input-text',
                label: '调解截止日期',
                disabled: true,
                columnRatio: 6,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'medLeaveDate',
                label: '调解留案日期',
                required: true,
                type: 'ds-date-picker',
                showToday: false,
                format: 'YYYY-MM-DD',
                // minDate: '${medExpiryDate}', //填写的日期必须是大于“调解截止日期”。
                // validationErrors: {
                //   isRequired: '请选择调解留案日期',
                // },
                validateOnChange: true,
                validations: {
                  validationMedKeepDate: true,
                },
                columnRatio: 6,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'reason',
                type: 'textarea',
                label: '留案说明',
                showCounter: true,
                required: true,
                maxLength: 500,
                placeholder: '请输入留案说明',
                validationErrors: {
                  isRequired: '请输入结案说明',
                },
              },
            ],
          },
        ],
      },
      actions: [
        {
          type: 'button',
          actionType: 'cancel',
          label: '取消',
        },
        {
          type: 'button',
          label: '确定',
          primary: true,
          icon: 'remark',
          iconTooltip: {
            tooltipPlacement: 'top',
            content: '确定发起留案申请吗?',
            tooltipTheme: 'dark',
          },
          onEvent: {
            click: {
              actions: [
                {
                  actionType: 'custom',
                  script: async (_context, doAction, e) => {
                    // 否则提交表单
                    doAction({
                      actionType: 'confirm',
                      componentId: 'keepCaseForm',
                    });
                  },
                },
              ],
            },
          },
        },
      ],
    }),
  };
};

/** 单个/多个 留案 */
const keepCaseModal = (config = {}) => {
  const { applyName, medMoney, caseCount, medSerial, ...otherConFig } = config;

  return {
    type: 'button',
    label: '留案',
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
                    url: queryLeaveCount,
                    method: 'post',
                    data: '${formValues}',
                    adaptor: (payload, res) => {
                      const isSuccess = res.code === 17000200;
                      if (isSuccess) {
                        const {
                          applyName,
                          caseCount,
                          sumAmount,
                          medExpiryDate,
                        } = res.data || {};

                        doAction(
                          dialogJson({
                            applyName,
                            caseCount,
                            sumAmount,
                            medExpiryDate,
                          }),
                        );
                      }
                      return {
                        status: isSuccess ? 0 : 1,
                        msg: isSuccess ? '' : res.message,
                        data: { ...payload },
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
    ...otherConFig,
  };
};

export default keepCaseModal;
