import { message } from 'antd';

import { supplierTypeOptions } from '@/pages/supplierManage/constant';
import { setStorageKey } from '@/utils/index';

import { statusOptions } from '../constant';
import { finalStatement } from '../service';
/**
 * @description:表单
 * @return {*}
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
            name: 'settleAccountCode',
            type: 'input-text',
            clearable: true,
            label: '结算单编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            name: 'date1',
            label: '结算周期',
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
            label: '结算时间',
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
 * @description: 列表
 * @return {*}
 */
export const Table = () => {
  return [
    {
      width: 110,
      name: 'settleAccountCode',
      label: '结算单编号',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${settleAccountCode}',
          body: '${settleAccountCode}',
          visibleOn: '${settleAccountCode}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!settleAccountCode}',
        },
      ],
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
    {
      width: 110,
      name: 'supplierCode',
      label: '供应商编码',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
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
      width: 110,
      name: 'feeName',
      label: '费用类型',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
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
      width: 110,
      name: 'feeCode',
      label: '费用类型编号',
    },
    {
      width: 110,
      name: 'batchNo',
      label: '结算批次',
    },
    {
      width: 110,
      name: 'businessItemName',
      label: '关联业务事项',
    },
    {
      width: 110,
      name: 'period',
      label: '结算周期',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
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
      width: 110,
      name: 'settleAmount',
      label: '结算单金额（元）',
    },
    {
      width: 110,
      name: 'settleGenerateTime',
      label: '生成时间',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${settleGenerateTime}',
          body: '${settleGenerateTime}',
          visibleOn: '${settleGenerateTime}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!settleGenerateTime}',
        },
      ],
    },
    {
      width: 110,
      name: 'statementTime',
      label: '结算时间',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${statementTime}',
          body: '${statementTime}',
          visibleOn: '${statementTime}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!statementTime}',
        },
      ],
    },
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
    {
      width: 110,
      name: 'updatedAt',
      label: '更新时间',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${updatedAt}',
          body: '${updatedAt}',
          visibleOn: '${updatedAt}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!updatedAt}',
        },
      ],
    },
    {
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn: "${EDIT && status === '1'}",
          type: 'button',
          label: '编辑',
          level: 'link',
          onClick: async (e, data) => {
            try {
              const res = await finalStatement({
                code: data?.data?.settleAccountCode,
              });
              if (res.code === 200) {
                setStorageKey('editJson', JSON.stringify(res.data));
                window._qk_openUrl(
                  `${window.location.origin}/collectionui/#/statementsManage/edit?code=${data?.data?.settleAccountCode}`,
                );
              }
            } catch (error) {
              if (error?.message) {
                message.error(error?.message);
              }
            }
          },
        },
        {
          visibleOn: "${DETAIL && status === '2'}",
          type: 'button',
          label: '结算详情',
          level: 'link',
          onClick: async (e, data) => {
            try {
              const res = await finalStatement({
                code: data?.data?.settleAccountCode,
              });
              if (res.code === 200) {
                setStorageKey('editJson', JSON.stringify(res.data));
                window._qk_openUrl(
                  `${window.location.origin}/collectionui/#/statementsManage/detail?code=${data?.data?.settleAccountCode}`,
                );
              }
            } catch (error) {
              if (error?.message) {
                message.error(error?.message);
              }
            }
          },
        },
      ],
    },
  ];
};

/**
 * @description:计提 弹窗
 * @return {*}
 */
export const submitStatementModal = {
  id: 'submit_statement_modal_id',
  size: 'lg',
  title: '提交结算单',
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
    type: 'form',
    mode: 'horizontal',
    data: {
      selectedData: '${selectedData}',
      settleAmountSUM: '${selectedData|calculatedSettleAmount:settleAmount}',
    },
    onEvent: {
      /**
       * @description:校验成功事件
       * @return {*}
       */
      validateSucc: {
        actions: [
          {
            actionType: 'ajax',
            args: {
              api: {
                url: '/collectionmeasure/fee/finalStatement/settleAccounts',
                method: 'post',
                rejectedToFulfilled: true,
                data: {
                  settleAccountReqList: '${selectedData}',
                  check: true,
                },
                requestAdaptor(api) {
                  api.data.settleAccountReqList =
                    api.data?.settleAccountReqList?.map((v) => {
                      return {
                        settleAccountCode: v.settleAccountCode,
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
             * @description:code 返回 200 关闭弹窗
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'closeDialog',
            componentId: 'submit_statement_modal_id',
          },
          {
            /**
             * @description:reload 列表
             * @return {*}
             */
            expression: '${event.data.code && event.data.code === 200}',
            actionType: 'reload',
            componentId: 'crud_id',
          },
          {
            actionType: 'setValue',
            componentId: 'statementsManage_id',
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
              id: 'two_confirm_modal',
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
                  /**
                   * @description:自定义调用接口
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
                              url: '/collectionmeasure/fee/finalStatement/settleAccounts',
                              method: 'post',
                              data: {
                                settleAccountReqList: '${selectedData}',
                                check: false,
                              },
                              requestAdaptor(api) {
                                api.data.settleAccountReqList =
                                  api.data?.settleAccountReqList?.map((v) => {
                                    return {
                                      settleAccountCode: v.settleAccountCode,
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
                          //  二次弹窗 接口成功后 关闭父级弹窗
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'submit_statement_modal_id',
                        },
                        {
                          //  二次弹窗 接口成功后 关闭当前弹窗
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'closeDialog',
                          componentId: 'two_confirm_modal',
                        },
                        {
                          //  reload 列表
                          expression:
                            '${event.data.code && event.data.code === 200}',
                          actionType: 'reload',
                          componentId: 'crud_id',
                        },
                        {
                          actionType: 'setValue',
                          componentId: 'statementsManage_id',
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
                          expression:
                            '${event.data.code && event.data.code === 200}',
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

    body: [
      {
        type: 'alert',
        title: '',
        body: '按“结算批次”、“供应商编码”、“业务事项”汇总向统一结算平台发起计提，请确认！',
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
          tpl: '<strong>总结算单金额：${settleAmountSUM}(元)</strong>',
          toolbarClassName: 'pm-flex-1 pm-panel-px',
        },
        columns: [
          {
            width: 70,
            name: 'settleAccountCode',
            label: '结算单编号',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
                type: 'tooltip-wrapper',
                content: '${settleAccountCode}',
                body: '${settleAccountCode}',
                visibleOn: '${settleAccountCode}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!settleAccountCode}',
              },
            ],
          },
          {
            width: 70,
            name: 'batchNo',
            label: '结算批次',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
                type: 'tooltip-wrapper',
                content: '${batchNo}',
                body: '${batchNo}',
                visibleOn: '${batchNo}',
              },
              {
                type: 'tpl',
                tpl: '-',
                className: 'text-muted',
                visibleOn: '${!batchNo}',
              },
            ],
          },
          {
            width: 70,
            name: 'supplierShortName',
            label: '供应商简称',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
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
            width: 70,
            name: 'supplierCode',
            label: '供应商编码',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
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
            name: 'feeName',
            label: '费用类型',
            quickEdit: false,
          },
          {
            name: 'feeCode',
            label: '费用类型编号',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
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
            width: 70,
            name: 'businessItemName',
            label: '业务事项',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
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
            width: 70,
            name: 'period',
            label: '结算周期',
            quickEdit: false,
            className: 'tooltipClass',
            type: 'container',
            body: [
              {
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
            quickEdit: false,
            name: 'settleAmount',
            label: '结算单金额（元）',
            placeholder: '请输入数字，支持小数后两位',
          },
        ],
      },
    ],
  },
};
