/* eslint-disable no-template-curly-in-string */
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';
import { message } from 'antd';

import { getComponentData, reloadComponent, setComponentData } from '@/utils';

import { medStatusOptions } from '../constant';
import {
  apiCaseCheckCaseAndGetSumA,
  apiCaseClose,
  apiFileChunk,
  apiFileFinishChunk,
  apiFileStartChunk,
} from '../service';

const dialogJson = ({ isBatch, applyNameVal, caseCount, sumAmount }) => {
  return {
    actionType: 'dialog',
    dialog: getMiddleSizeDialogSchema({
      title: '结案申请',
      showErrorMsg: false,
      showCloseButton: false,
      showLoading: false,
      body: {
        type: 'form',
        id: 'closeCaseForm',
        canAccessSuperData: false,
        labelWidth: 120,

        /** 配置默认数据 */
        data: {
          /** 是否批量操作, 非批量则不走接口，从props读取数据 */
          isBatch,
          /** 申请人 */
          applyNameVal,
          /** 案件总数 */
          caseCount,
          /** 申请调节总金额 */
          sumAmount,
          /** 是否正在上传中 */
          isUploading: false,
          /** 存在上传不符合格式的文件 */
          isInvalid: false,
        },

        /** 提交表单 */
        api: {
          method: 'post',
          url: apiCaseClose,
          data: {
            fileIdEn: '${fileIdEn}', // 文件id
            medStatus: '${medStatusVal}', // 调解结果
            query: '${formValues}', // 页面查询条件
            remark: '${remark}', // 结案结果
            caseCount: '${caseCount}', // 案件数量
            sumAmount: '${sumAmount}', // 申请调解总金额
            medSerial: '${medSerial}', // 调解流水号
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
                name: 'applyNameVal',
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
                name: 'medStatusVal',
                type: 'radios',
                label: '调解结果',
                required: true,
                options: medStatusOptions,
                validationErrors: {
                  isRequired: '请选择调解结果',
                },
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'remark',
                type: 'textarea',
                label: '结案说明',
                showCounter: true,
                required: true,
                maxLength: 500,
                placeholder: '请输入结案说明',
                validationErrors: {
                  isRequired: '请输入结案说明',
                },
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'input-file',
                name: 'fileIdEn',
                label: '上传附件',
                accept: '.jpg,.png,.jpeg,.pdf,.zip,.JPG,.PNG,.JPEG,.PDF,.ZIP',
                maxSize: 1024 * 1024 * 20,
                maxLength: 1,
                useChunk: true,
                downloadUrl: false,
                description: '支持jpg、png、jpeg、pdf或zip格式文件',
                onEvent: {
                  /**
                   * 监听上传状态
                   * 当成功、失败、移除时会触发，设置isUploading为false
                   * 当上传文件不符合要求时记录，并在点确认时拦截
                   */
                  change: {
                    actions: [
                      {
                        actionType: 'custom',
                        script: (_context, doAction, e) => {
                          const state = e?.data?.file?.state;
                          const isInvalid = state === 'invalid';

                          /** 上传文件不符合要求时记录，并在点确认时拦截 */
                          doAction({
                            componentId: 'closeCaseForm',
                            actionType: 'setValue',
                            args: {
                              value: {
                                isInvalid,
                              },
                            },
                          });
                        },
                      },
                      {
                        componentId: 'closeCaseForm',
                        actionType: 'setValue',
                        args: {
                          value: {
                            isUploading: false,
                          },
                        },
                      },
                    ],
                  },
                },
                startChunkApi: {
                  url: apiFileStartChunk,
                  adaptor(payload = {}, res) {
                    const isSuccess = res.code === 17000200;

                    // 更新"是否正在上传"状态为true
                    setComponentData('closeCaseForm', {
                      isUploading: isSuccess,
                    });

                    return {
                      status: isSuccess ? 0 : 1,
                      data: { ...payload },
                    };
                  },
                },
                chunkApi: {
                  url: apiFileChunk,
                  adaptor(payload, res) {
                    const isSuccess = res.code === 17000200;

                    return {
                      status: isSuccess ? 0 : 1,
                      data: {
                        ...payload,
                      },
                    };
                  },
                },
                finishChunkApi: {
                  url: apiFileFinishChunk,
                  adaptor(payload, res) {
                    const isSuccess = res.code === 17000200;

                    return {
                      status: isSuccess ? 0 : 1,
                      data: {
                        ...payload,
                      },
                    };
                  },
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
            content: '确定发起结案申请吗?',
            tooltipTheme: 'dark',
          },
          onEvent: {
            click: {
              actions: [
                {
                  actionType: 'custom',
                  script: async (_context, doAction, e) => {
                    const isUploading = getComponentData(
                      'closeCaseForm',
                      'isUploading',
                    );
                    const isInvalid = e?.data?.isInvalid;

                    // 判断文件是否上传中并给出提示
                    if (isUploading) {
                      message.error('附件上传中，请稍后！');
                    } else if (isInvalid) {
                      message.error('当前上传附件格式或大小不符合要求！');
                    } else {
                      // 否则提交表单
                      doAction({
                        actionType: 'confirm',
                        componentId: 'closeCaseForm',
                      });
                    }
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

/** 单个/多个 结案 */
const closeCaseModal = (config = {}) => {
  const {
    isBatch = false,
    applyName,
    medMoney,
    caseCount,
    medSerial,
    ...otherConFig
  } = config;

  return {
    type: 'button',
    label: '结案',
    onEvent: {
      click: {
        actions: [
          isBatch
            ? {
                actionType: 'custom',
                script: async (_context, doAction, e) => {
                  doAction({
                    actionType: 'ajax',
                    args: {
                      api: {
                        url: apiCaseCheckCaseAndGetSumA,
                        method: 'post',
                        data: '${formValues}',
                        adaptor: (payload, res) => {
                          const isSuccess = res.code === 17000200;
                          if (isSuccess) {
                            const {
                              applyName: applyNameVal,
                              caseCount: caseCountVal,
                              sumAmount,
                            } = res.data || {};

                            doAction(
                              dialogJson({
                                isBatch,
                                applyNameVal,
                                caseCount: caseCountVal,
                                sumAmount,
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
              }
            : dialogJson({
                isBatch,
                applyNameVal: applyName,
                caseCount,
                sumAmount: medMoney,
              }),
        ],
      },
    },
    ...otherConFig,
  };
};

export default closeCaseModal;
