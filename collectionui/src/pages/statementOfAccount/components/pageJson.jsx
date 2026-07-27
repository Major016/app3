import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';
import { message } from 'antd';

import FragmentUpload from '@/components/fragmentUpload';
import { billingModeOptions } from '@/pages/billingDetails/constant';
import { statementStandardOptions } from '@/pages/statementsManage/constant';
import { supplierTypeOptions } from '@/pages/supplierManage/constant';
import {
  statementAccountAddOrUpdate,
  statementAccountCancel,
  statementAccountHighLight,
  statementAccountReconciliations,
} from '@/service/statementOfAccountService';
import { createColumnEllipsisSchema } from '@/utils/amisHelper';

import {
  NUM_PRICE_TWO_0,
  reconciliationFrequencyOptions,
  statusOptions,
} from '../constant';
import { reconciliationDetail } from '../service';

/**
 * 表单
 */
export const Form = () => {
  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'supplierCode',
            type: 'input-text',
            clearable: true,
            label: '供应商编码',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'supplierShortName',
            type: 'input-text',
            clearable: true,
            label: '供应商简称',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'supplierType',
            type: 'select',
            clearable: true,
            options: supplierTypeOptions,
            label: '供应商类型',
            placeholder: '请选择',
            columnRatio: 4,
          },
          {
            name: 'feeName',
            type: 'input-text',
            clearable: true,
            label: '费用类型',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'status',
            type: 'select',
            clearable: true,
            label: '状态',
            placeholder: '请输入',
            options: statusOptions,
            columnRatio: 4,
          },
          {
            name: 'statementAccountCode',
            type: 'input-text',
            clearable: true,
            label: '对账单编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            label: '对账周期',
            name: 'date1',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            name: 'date2',
            label: '生成时间',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            name: 'date3',
            label: '对账时间',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            type: 'select',
            clearable: true,
            name: 'businessItem',
            label: '关联业务事项',
            placeholder: '请选择',
            autoComplete: {
              method: 'get',
              sendOn: '${term != ""}',
              url: '/collectionmeasure/fee/feeType/businessItems',
              data: {
                feeName: '${term}',
              },
              adaptor: (payload) => {
                const options =
                  payload?.fees?.map?.((item) => ({
                    ...item,
                    value: item.businessItemCode,
                    label: `${item.businessItemName}（${item.businessItemCode}）`,
                  })) || [];
                return {
                  status: 0,
                  data: {
                    options,
                  },
                };
              },
            },
            columnRatio: 4,
          },
        ],
      },
    ],
    actions: [
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
      {
        type: 'reset',
        label: '重 置',
      },
    ],
  };
};

/**
 * 列表
 */
export const Table = (props) => {
  const { setIsModalOpen, setIsDetailModal, setDetailModalData } = props;

  return [
    createColumnEllipsisSchema({
      width: 110,
      name: 'statementAccountCode',
      label: '对账单编号',
    }),
    {
      width: 110,
      name: 'batchNo',
      label: '对账单批次',
    },
    createColumnEllipsisSchema({
      width: 110,
      name: 'feeName',
      label: '费用类型',
    }),
    {
      width: 110,
      name: 'feeCode',
      label: '费用类型编号',
    },
    {
      width: 110,
      name: 'businessItemName',
      label: '关联业务事项',
    },
    {
      width: 110,
      name: 'supplierShortName',
      label: '供应商简称',
    },
    {
      width: 110,
      name: 'supplierTypeName',
      label: '供应商类型',
    },
    createColumnEllipsisSchema({
      width: 110,
      name: 'supplierCode',
      label: '供应商编码',
    }),
    {
      width: 110,
      name: 'billingMode',
      label: '计费方式',
      type: 'mapping',
      map: billingModeOptions,
    },
    {
      width: 110,
      name: 'reconciliationFrequency',
      label: '对账频率',
      type: 'mapping',
      map: reconciliationFrequencyOptions,
    },
    createColumnEllipsisSchema({
      width: 110,
      name: 'period',
      label: '对账周期',
    }),
    {
      width: 110,
      name: 'statementAmount',
      label: '对账单金额（元）',
    },
    {
      width: 110,
      name: 'supplierStatementAmount',
      label: '供应商对账单金额（元）',
    },
    {
      width: 110,
      name: 'accrualAmount',
      label: '计提金额（元）',
    },
    createColumnEllipsisSchema({
      width: 110,
      name: 'statementGenerateTime',
      label: '生成时间',
    }),
    createColumnEllipsisSchema({
      width: 110,
      name: 'statementApproveTime',
      label: '对账时间',
    }),
    {
      width: 110,
      name: 'status',
      label: '状态',
      type: 'mapping',
      map: statusOptions,
    },
    {
      width: 110,
      name: 'updatedBy',
      label: '更新人',
    },
    createColumnEllipsisSchema({
      width: 110,
      name: 'updatedAt',
      label: '更新时间',
    }),
    createColumnEllipsisSchema({
      width: 110,
      name: 'settleAccountCode',
      label: '结算单编号',
    }),
    {
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn:
            "${DETAIL && status !== '1' && status !== '2' && status !== '0'}",
          type: 'button',
          label: '对账详情',
          level: 'link',
          onClick: async (e, data) => {
            try {
              const res = await reconciliationDetail({
                statementAccountCode: data?.data?.statementAccountCode,
              });
              if (res.code === 200) {
                setIsModalOpen(true);
                setIsDetailModal(true);
                setDetailModalData(res.data);
              }
            } catch (error) {
              if (error?.message) {
                message.error(error.message);
              }
            }
          },
        },
        {
          visibleOn: "${MX && status !== '0'}",
          type: 'button',
          label: '明细',
          level: 'link',
          onClick: (e, data) => {
            window._qk_openUrl(
              `${window.location.origin}/collectionui/#/billingDetails?statementAccountCode=${data?.data?.statementAccountCode}`,
            );
          },
        },
        {
          visibleOn: "${CANCELLATION && status === '1'}",
          label: '作废',
          type: 'button',
          level: 'link',
          actionType: 'dialog',
          dialog: {
            title: '对账单作废',
            showCloseButton: false,
            body: {
              type: 'form',
              api: {
                url: statementAccountCancel,
                method: 'post',
                data: {
                  statementAccountCode: '${statementAccountCode}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: status === 200 ? 0 : status,
                    msg: res.message,
                  };
                },
              },
              body: '确认作废此对账单？',
            },
          },
        },
      ],
    },
  ];
};

/**
 * @description: 新增对账单 弹窗
 * @return {*}
 */
export const AddModal = getMiddleSizeDialogSchema({
  id: 'add_modal_id',
  size: 'lg',
  title: '新增对账单',
  showCloseButton: false,
  showErrorMsg: false,
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取 消',
    },
    {
      level: 'primary',
      type: 'button',
      label: '确 认',
      onEvent: {
        click: {
          actions: [
            {
              /**
               * @description: 校验表单
               * @return {*}
               */
              componentId: 'add_form_validate_id',
              actionType: 'validate',
            },
          ],
        },
      },
    },
  ],
  body: {
    id: 'add_form_validate_id',
    type: 'form',
    title: '',
    onEvent: {
      validateSucc: {
        actions: [
          {
            actionType: 'ajax',
            args: {
              api: {
                url: statementAccountAddOrUpdate,
                method: 'post',
                rejectedToFulfilled: true,
                data: {
                  batchNo: '${batchNo}',
                  feeCode: '${feeCode}',
                  cycleBeginTime:
                    "${datePeriod ? SPLIT(datePeriod,',')[0] : ''}",
                  cycleEndTime: "${datePeriod ? SPLIT(datePeriod,',')[1] : ''}",
                  check: true,
                },
                requestAdaptor(api) {
                  api.data.batchNo = api.data.batchNo.replace(/-/g, '');
                  return {
                    ...api,
                    data: { ...api.data },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: [200, 10000000].includes(status) ? 0 : status,
                    msg:
                      status === 200 || status !== 10000000
                        ? res.message
                        : undefined,
                    data: {
                      code: status,
                      errText: status !== 200 ? res.message : undefined,
                    },
                  };
                },
              },
            },
          },
          {
            /**
             * @description: 返回200 直接关闭当前弹窗
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'closeDialog',
            componentId: 'add_modal_id',
          },
          {
            /**
             * @description: 返回200 reload 列表
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'reload',
            componentId: 'crud_id',
          },
          {
            /**
             * @description: 返回 10000000  && errText不为空 打开二次弹窗
             * @return {*}
             */
            expression: "${event.data.code === 10000000 && errText !== ''}",
            actionType: 'dialog',
            dialog: {
              showCloseButton: false,
              id: 'add_two_confirm_modal',
              title: '提示',
              body: {
                type: 'tpl',
                tpl: '${errText|raw}',
              },
              actions: [
                {
                  type: 'button',
                  actionType: 'cancel',
                  label: '取 消',
                },
                {
                  level: 'primary',
                  type: 'button',
                  label: '确 认',
                  onEvent: {
                    click: {
                      debounce: {
                        wait: 500,
                      },
                      actions: [
                        {
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: statementAccountAddOrUpdate,
                              method: 'post',
                              data: {
                                batchNo: '${batchNo}',
                                feeCode: '${feeCode}',
                                cycleBeginTime:
                                  "${datePeriod ? SPLIT(datePeriod,',')[0] : ''}",
                                cycleEndTime:
                                  "${datePeriod ? SPLIT(datePeriod,',')[1] : ''}",
                                check: false,
                              },
                              requestAdaptor(api) {
                                api.data.batchNo = api.data.batchNo.replace(
                                  /-/g,
                                  '',
                                );
                                return {
                                  ...api,
                                  data: { ...api.data },
                                };
                              },
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  status: status === 200 ? 0 : status,
                                  msg: res.message,
                                  data: {
                                    code: status,
                                  },
                                };
                              },
                            },
                          },
                        },
                        {
                          /**
                           * @description: 二次弹窗 返回200 关闭父弹窗
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'add_modal_id',
                        },
                        {
                          /**
                           * @description: 关闭当前弹窗
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'add_two_confirm_modal',
                        },
                        {
                          /**
                           * @description: reload 列表
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'reload',
                          componentId: 'crud_id',
                        },
                      ],
                    },
                  },
                },
              ],
            },
          },
        ],
      },
    },
    body: [
      {
        type: 'service',
        api: {
          sendOn: '${feeCode}',
          url: '/collectionmeasure/fee/supplier/getSupplierByFeeCode?feeCode=${feeCode}',
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              status: status === 200 ? 0 : status,
              data: {
                ...res.data,
              },
              msg: res?.message,
            };
          },
        },
        body: [
          {
            type: 'group',
            body: [
              {
                required: true,
                type: 'select',
                name: 'feeCode',
                label: '费用类型编号',
                placeholder: '请选择',
                autoComplete: {
                  method: 'get',
                  url: '/collectionmeasure/fee/feeTypes',
                  data: {
                    feeName: '${term}',
                    type: '1',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    let temp = [];
                    if (status === 200 && Array.isArray(res.data)) {
                      temp = res?.data.map((item) =>
                        Object.assign(item, {
                          label: `${item.feeName}（${item.feeCode}）`,
                          value: item.feeCode,
                        }),
                      );
                    }
                    return {
                      status: status === 200 ? 0 : status,
                      data: {
                        options: [...temp],
                      },
                    };
                  },
                },
                columnRatio: 6,
              },
              {
                required: true,
                type: 'input-month',
                name: 'batchNo',
                format: 'YYYY-MM',
                label: '对账单批次',
                columnRatio: 6,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                disabled: true,
                type: 'input-text',
                name: 'feeName',
                label: '费用类型',
                placeholder: '请输入',
                columnRatio: 6,
              },
              {
                disabled: true,
                type: 'input-text',
                name: 'supplierShortName',
                label: '供应商简称',
                placeholder: '请输入',
                columnRatio: 6,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                disabled: true,
                type: 'input-text',
                name: 'supplierCode',
                label: '供应商编码',
                placeholder: '请输入',
                columnRatio: 6,
              },
              {
                required: true,
                type: 'input-date-range',
                name: 'datePeriod',
                label: '对账周期',
                format: 'YYYY-MM-DD',
                columnRatio: 6,
              },
            ],
          },
        ],
      },
    ],
  },
});

/**
 * 计提 弹窗
 */
export const countingModal = getMiddleSizeDialogSchema({
  id: 'jt_modal_id',
  title: '确认计提金额',
  showErrorMsg: false,
  showCloseButton: false,

  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取 消',
    },
    {
      level: 'primary',
      type: 'button',
      label: '确 认',
      onEvent: {
        click: {
          /**
           * @description: 校验表单
           * @return {*}
           */
          actions: [
            {
              componentId: 'form_validate_id',
              actionType: 'validate',
            },
          ],
        },
      },
    },
  ],
  body: {
    id: 'form_validate_id',
    data: {
      statementAmountSUM: '${selectedData|calculatedAmount:statementAmount}',
      accrualAmountSUM: '${selectedData|calculatedAmount:accrualAmount}',
      selectedData: '${selectedData}',
    },
    type: 'form',
    mode: 'horizontal',
    body: [
      {
        type: 'alert',
        title: '',
        body: '按“对账单批次”、“供应商编码”、“业务事项”汇总向统一结算平台同步计提金额，请确认！',
        level: 'info',
        className: 'pm-alert-mb',
      },
      {
        className: 'pm-form-item-mb',
        columnsTogglable: false,
        type: 'input-table',
        name: 'selectedData',
        label: false,
        needConfirm: false,
        extraFooterConfig: {
          type: 'tpl',
          align: 'left',
          tpl: '总对账单金额：<strong>${statementAmountSUM}</strong>(元)，计提总金额：<strong>${accrualAmountSUM}</strong>(元)',
          toolbarClassName: 'pm-flex-1 pm-panel-px',
        },
        onEvent: {
          change: {
            actions: [
              {
                componentId: 'form_validate_id',
                actionType: 'setValue',
                args: {
                  value: {
                    statementAmountSUM:
                      '${event.data.value|calculatedAmount:statementAmount}',
                    accrualAmountSUM:
                      '${event.data.value|calculatedAmount:accrualAmount}',
                  },
                },
              },
            ],
          },
        },
        columns: [
          createColumnEllipsisSchema({
            width: 68,
            name: 'statementAccountCode',
            label: '对账单编号',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'batchNo',
            label: '对账单批次',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'supplierShortName',
            label: '供应商简称',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'supplierCode',
            label: '供应商编码',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'feeName',
            label: '费用类型',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'feeCode',
            label: '费用类型编号',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'businessItemName',
            label: '业务事项',
            quickEdit: false,
          }),
          createColumnEllipsisSchema({
            width: 68,
            name: 'period',
            label: '对账周期',
            quickEdit: false,
          }),
          {
            width: 68,
            name: 'statementAmount',
            label: '对账单金额(元)',
            quickEdit: false,
          },
          {
            type: 'input-text',
            required: true,
            name: 'accrualAmount',
            label: '计提金额(元)',
            placeholder: '请输入数字，支持小数后两位',
            validateOnChange: true,
            validationErrors: {
              matchRegexp1: NUM_PRICE_TWO_0.mes,
            },
            validations: {
              matchRegexp1: NUM_PRICE_TWO_0.reg,
            },
          },
        ],
      },
    ],
    onEvent: {
      // 校验成功事件
      validateSucc: {
        actions: [
          {
            actionType: 'ajax',
            args: {
              api: {
                url: '/collectionmeasure/fee/statementAccount/accruals',
                method: 'post',
                rejectedToFulfilled: true,
                data: {
                  accruals: '${selectedData}',
                  check: true,
                },
                requestAdaptor(api) {
                  api.data.accruals = api.data?.accruals?.map((v) => {
                    return {
                      statementAccountCode: v.statementAccountCode,
                      accrualAmount: v.accrualAmount,
                      supplierCode: v.supplierCode,
                      batchNo: v.batchNo,
                      businessItem: v.businessItem,
                    };
                  });
                  return {
                    ...api,
                    data: { ...api.data },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: [200, 10000000].includes(status) ? 0 : status,
                    msg:
                      status === 200 || status !== 10000000
                        ? res.message
                        : undefined,
                    data: {
                      code: status,
                      errText: status !== 200 ? res.message : undefined,
                    },
                  };
                },
              },
            },
          },
          {
            /**
             * @description: code 返回 200 关闭弹窗
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'closeDialog',
            componentId: 'jt_modal_id',
          },
          {
            /**
             * @description: reload 列表
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'reload',
            componentId: 'crud_id',
          },
          {
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'setValue',
            componentId: 'statementOfAccount_id',
            args: {
              value: {
                selectedData: undefined,
              },
            },
          },
          {
            /**
             * @description: 清空勾选
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            componentId: 'crud_id',
            actionType: 'clearAll',
          },
          {
            /**
             * @description: code 返回 10000000 二次弹窗提示
             * @return {*}
             */
            expression: "${event.data.code === 10000000 && errText !== ''}",
            actionType: 'dialog',
            dialog: {
              showCloseButton: false,
              id: 'jt_two_confirm_modal',
              title: '计提确认',
              body: {
                type: 'tpl',
                tpl: '${errText|raw}',
              },
              actions: [
                {
                  type: 'button',
                  actionType: 'cancel',
                  label: '取 消',
                },
                {
                  /**
                   * @description: 自定义调用接口
                   * @return {*}
                   */
                  level: 'primary',
                  type: 'button',
                  label: '确 认',
                  onEvent: {
                    click: {
                      debounce: {
                        wait: 500,
                      },
                      actions: [
                        {
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: '/collectionmeasure/fee/statementAccount/accruals',
                              method: 'post',
                              data: {
                                accruals: '${selectedData}',
                                check: false,
                              },
                              requestAdaptor(api) {
                                api.data.accruals = api.data?.accruals?.map(
                                  (v) => {
                                    return {
                                      statementAccountCode:
                                        v.statementAccountCode,
                                      accrualAmount: v.accrualAmount,
                                      supplierCode: v.supplierCode,
                                      batchNo: v.batchNo,
                                      businessItem: v.businessItem,
                                    };
                                  },
                                );
                                return {
                                  ...api,
                                  data: { ...api.data },
                                };
                              },
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  status: status === 200 ? 0 : status,
                                  msg: res.message,
                                  data: {
                                    code: status,
                                  },
                                };
                              },
                            },
                          },
                        },
                        {
                          /**
                           * @description: 二次弹窗 接口成功后 关闭父级弹窗
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'jt_modal_id',
                        },
                        {
                          /**
                           * @description: 二次弹窗 接口成功后 关闭当前弹窗
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'jt_two_confirm_modal',
                        },
                        {
                          /**
                           * @description: reload 列表
                           * @return {*}
                           */
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'reload',
                          componentId: 'crud_id',
                        },
                        {
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'setValue',
                          componentId: 'statementOfAccount_id',
                          args: {
                            value: {
                              selectedData: undefined,
                            },
                          },
                        },
                        {
                          componentId: 'crud_id',
                          actionType: 'clearAll',
                        },
                      ],
                    },
                  },
                },
              ],
            },
          },
        ],
      },
    },
  },
});

/**
 * @description: 对账 弹窗
 * @return {*}
 */
export const reconciliationModal = getMiddleSizeDialogSchema({
  title: '对账',
  showErrorMsg: false,
  showCloseButton: false,
  body: {
    id: 'dz_modal_form_id',
    type: 'form',
    labelWidth: 120,
    data: {
      selectedData: '${selectedData|calculatedAmount:differenceRate}',
      statementAmountSUM: '${selectedData|calculatedAmount:statementAmount}',
      supplierStatementAmountSUM:
        '${selectedData|calculatedAmount:supplierStatementAmount}',
    },
    initApi: {
      method: 'get',
      url: statementAccountHighLight,
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          status: status === 200 ? 0 : status,
          msg: res?.message,
          data: {
            highlightValue: res.data,
          },
        };
      },
    },
    api: {
      url: statementAccountReconciliations,
      method: 'post',
      data: {
        reconciliationReqList: '${selectedData}',
        attachmentReq: '${attachmentReq}',
        remark: '${remark_value}',
      },
      requestAdaptor(api) {
        api.data.reconciliationReqList = api?.data?.reconciliationReqList?.map(
          (item) => {
            return {
              statementAccountCode: item.statementAccountCode,
              supplierStatementAmount: item.supplierStatementAmount,
              statementStandard: item.statementStandard,
              differenceRate: `${item.differenceRate}%`,
            };
          },
        );
        api.data.attachmentReq = api?.data?.attachmentReq?.map((item) => {
          return {
            fileName: item.fileName,
            ossUrl: item.ossUrl,
          };
        });
        return {
          ...api,
          data: { ...api.data },
        };
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          status: status === 200 ? 0 : status,
          msg: res?.message,
        };
      },
    },
    onEvent: {
      submitSucc: {
        actions: [
          {
            actionType: 'setValue',
            componentId: 'statementOfAccount_id',
            args: {
              value: {
                selectedData: undefined,
              },
            },
          },
        ],
      },
    },
    body: [
      {
        className: 'dz-form-input-table',
        columnsTogglable: false,
        type: 'input-table',
        name: 'selectedData',
        label: false,
        needConfirm: false,
        onEvent: {
          change: {
            actions: [
              {
                componentId: 'dz_modal_form_id',
                actionType: 'setValue',
                preventDefault: true,
                args: {
                  value: {
                    statementAmountSUM:
                      '${event.data.value|calculatedAmount:statementAmount}',
                    supplierStatementAmountSUM:
                      '${event.data.value|calculatedAmount:supplierStatementAmount}',
                    selectedData:
                      '${event.data.value|calculatedAmount:differenceRate}',
                  },
                },
              },
            ],
          },
        },
        extraFooterConfig: {
          type: 'tpl',
          align: 'left',
          tpl: '总对账单金额：<strong>${statementAmountSUM}</strong>(元)，总供应商对账单金额：<strong>${supplierStatementAmountSUM}</strong>(元)',
          toolbarClassName: 'pm-flex-1 pm-panel-px',
        },
        columns: [
          {
            width: 90,
            name: 'statementAccountCode',
            label: '对账单编号',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${statementAccountCode}',
                body: '${statementAccountCode}',
                visibleOn: '${statementAccountCode}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!statementAccountCode}',
              },
            ],
          },
          {
            width: 90,
            name: 'batchNo',
            label: '对账单批次',
            quickEdit: false,
          },
          {
            width: 90,
            name: 'supplierShortName',
            label: '供应商简称',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${supplierShortName}',
                body: '${supplierShortName}',
                visibleOn: '${supplierShortName}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!supplierShortName}',
              },
            ],
          },
          {
            width: 90,
            name: 'supplierTypeName',
            label: '供应商类型',
            quickEdit: false,
          },
          {
            width: 90,
            name: 'supplierCode',
            label: '供应商编码',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${supplierCode}',
                body: '${supplierCode}',
                visibleOn: '${supplierCode}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!supplierCode}',
              },
            ],
          },
          {
            width: 90,
            name: 'feeName',
            label: '费用类型',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${feeName}',
                body: '${feeName}',
                visibleOn: '${feeName}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!feeName}',
              },
            ],
          },
          {
            width: 90,
            name: 'feeCode',
            label: '费用类型编号',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${feeCode}',
                body: '${feeCode}',
                visibleOn: '${feeCode}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!feeCode}',
              },
            ],
          },
          {
            width: 90,
            name: 'businessItemName',
            label: '业务事项',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${businessItemName}',
                body: '${businessItemName}',
                visibleOn: '${businessItemName}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!businessItemName}',
              },
            ],
          },
          {
            width: 90,
            name: 'period',
            label: '对账周期',
            quickEdit: false,
            type: 'container',
            body: [
              {
                className: 'pm-ellipsis',
                type: 'tooltip-wrapper',
                content: '${period}',
                body: '${period}',
                visibleOn: '${period}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!period}',
              },
            ],
          },
          {
            name: 'statementAmount',
            label: '对账单金额(元)',
            quickEdit: false,
          },
          {
            type: 'input-text',
            required: true,
            name: 'supplierStatementAmount',
            label: '供应商对账单金额(元)',
            placeholder: '请输入供应商对账单金额',
            validateOnChange: true,
            validationErrors: {
              matchRegexp1: NUM_PRICE_TWO_0.mes,
            },
            validations: {
              matchRegexp1: NUM_PRICE_TWO_0.reg,
            },
          },
          {
            name: 'differenceRate',
            label: '差异率',
            quickEdit: false,
            type: 'container',
            body: [
              {
                type: 'tpl',
                tpl: '${{differenceRate:differenceRate,highlightValue:highlightValue}|highlightMap}',
              },
            ],
          },
          {
            fixed: 'right',
            required: true,
            name: 'statementStandard',
            label: '结算金额以谁为准(元)',
            type: 'radios',
            options: statementStandardOptions,
          },
        ],
      },
      {
        required: true,
        label: '供应商对账文件',
        type: 'custom',
        name: 'attachmentReq',
        asFormItem: true,
        description:
          '支持上传格式.zip、.xlsx、.xls、.csv、.pdf，单个文件大小不超过200M',
        component: ({ data, onChange, ...rest }) => {
          const formatValue = (ret = {}) => {
            const retSuccess = ret.fileList?.filter(
              (item) => item.status === 'done' && item.response?.status === 200,
            );
            const retFormat = retSuccess.map((item) => ({
              ...item,
              ...item.response.data,
            }));
            return retFormat;
          };
          return (
            <FragmentUpload
              acceptType={['.zip', '.xlsx', '.csv', '.xls', '.pdf']}
              value={data?.attachmentReq}
              uploadType={2}
              onChange={onChange}
              formatValue={formatValue}
            />
          );
        },
      },
      {
        type: 'textarea',
        name: 'remark_value',
        label: '备注',
        placeholder: '请输入',
        trimContents: true,
        showCounter: true,
        maxLength: 500,
      },
    ],
  },
});
