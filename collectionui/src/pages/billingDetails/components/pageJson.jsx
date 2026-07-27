import { addRule } from '@dataseed/amis';
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';

import { supplierTypeOptions } from '@/pages/supplierManage/constant';
import { NUM_PRICE } from '@/pages/univalenceManage/constant';
import {
  addModal,
  editModal,
  feeCheckCancel,
} from '@/service/billingDetailsService';

import {
  billingModeOptions,
  NUM_PRICE_PRICE,
  QUEUE_REGEX,
  RULE_CODE,
  statusOptions,
} from '../constant';

export const Form = () => {
  return {
    id: 'form_id',
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            clearable: true,
            name: 'supplierCode',
            type: 'input-text',
            label: '供应商编码',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            name: 'supplierShortName',
            type: 'input-text',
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
            clearable: true,
            name: 'feeName',
            type: 'input-text',
            label: '费用类型',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            id: 'status_form_value_id',
            name: 'status',
            type: 'select',
            value: '${"status"|isShowValue}',
            label: '状态',
            placeholder: '请输入',
            options: statusOptions,
            columnRatio: 4,
          },
          {
            clearable: true,
            name: 'checkCode',
            type: 'input-text',
            label: '账单编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            name: 'batchNo',
            type: 'input-text',
            label: '批次编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            id: 'date1_form_value_id',
            type: 'ds-date-range-picker',
            name: 'date1',
            label: '发生时间',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
            value: '${"date1"|isShowValue}',
          },
          {
            clearable: true,
            type: 'ds-date-range-picker',
            name: 'date2',
            label: '更新时间',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            clearable: true,
            name: 'statementAccountCode',
            type: 'input-text',
            label: '对账单编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        label: '重 置',
        onEvent: {
          click: {
            actions: [
              {
                actionType: 'clear',
                componentId: 'form_id',
              },
              {
                actionType: 'setValue',
                componentId: 'date1_form_value_id',
                args: {
                  value: undefined,
                },
              },
              {
                actionType: 'setValue',
                componentId: 'status_form_value_id',
                args: {
                  value: undefined,
                },
              },
            ],
          },
        },
      },
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
    ],
  };
};

export const Table = () => {
  return [
    {
      name: 'checkCode',
      label: '账单编号',
      width: 110,
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${checkCode}',
          body: '${checkCode}',
          visibleOn: '${checkCode}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!checkCode}',
        },
      ],
    },
    {
      width: 110,
      name: 'batchNo',
      label: '批次号',
    },
    {
      width: 110,
      name: 'feeName',
      label: '费用类型',
    },
    {
      width: 110,
      name: 'feeCode',
      label: '费用类型编号',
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
      name: 'billingMode',
      label: '计费方式',
      type: 'mapping',
      map: billingModeOptions,
    },
    {
      width: 110,
      name: 'price',
      label: '单价',
    },
    {
      width: 110,
      name: 'chargingNum',
      label: '计费数',
    },
    {
      width: 110,
      name: 'commissionRatio',
      label: '佣金比例',
    },
    {
      width: 110,
      name: 'chargingAmount',
      label: '计费金额',
    },
    {
      width: 110,
      name: 'extraFee',
      label: '额外费用',
    },
    {
      width: 110,
      name: 'checkAmount',
      label: '账单金额',
    },
    {
      width: 110,
      name: 'businessNo',
      label: '关联业务单号',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${businessNo}',
          body: '${businessNo}',
          visibleOn: '${businessNo}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!businessNo}',
        },
      ],
    },
    {
      width: 110,
      name: 'uid',
      label: '客户编号',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${uid}',
          body: '${uid}',
          visibleOn: '${uid}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!uid}',
        },
      ],
    },
    {
      width: 110,
      name: 'staffName',
      label: '经办名称',
    },
    {
      width: 110,
      name: 'queue',
      label: '队列',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${queue}',
          body: '${queue}',
          visibleOn: '${queue}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!queue}',
        },
      ],
    },
    {
      width: 110,
      name: 'businessTime',
      label: '业务发生时间',
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
          type: 'tooltip-wrapper',
          content: '${businessTime}',
          body: '${businessTime}',
          visibleOn: '${businessTime}',
        },
        {
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
          visibleOn: '${!businessTime}',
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
      name: 'statementAccountCode',
      label: '对账单编号',
      width: 110,
      className: 'tooltipClass',
      type: 'container',
      body: [
        {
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
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn: "${EDIT && status === 1 && createdBy !== 'system'}",
          label: '修改',
          type: 'button',
          level: 'link',
          actionType: 'dialog',
          dialog: Modal('edit'),
        },
        {
          visibleOn: '${CANCELLATION && status === 1}',
          label: '作废',
          type: 'button',
          level: 'link',
          actionType: 'dialog',
          dialog: {
            title: '账单作废',
            showCloseButton: false,
            body: {
              type: 'form',
              api: {
                url: feeCheckCancel,
                method: 'post',
                data: {
                  id: '${id}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: status === 200 ? 0 : status,
                    msg: res.message,
                  };
                },
              },
              body: '确认作废此账单？',
            },
          },
        },
        {
          visibleOn:
            "${!(CANCELLATION && status === 1) && !(EDIT && status === 1 && createdBy !== 'system')}",
          type: 'tpl',
          tpl: '-',
          className: 'text-muted',
        },
      ],
    },
  ];
};

export const Modal = (type) => {
  addRule('roleCodeFn', (values, value) => {
    if (value && !RULE_CODE.test(value)) {
      return {
        error: true,
        msg: '请输入字母和数字',
      };
    }
    return true;
  });

  addRule('checkAmountFn', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入账单金额',
      };
    } else if (value && !NUM_PRICE_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后两位',
      };
    } else if (value && Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });

  addRule('priceFn', (values, value) => {
    if (value && !NUM_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后三位',
      };
    } else if (value && Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });
  return getMiddleSizeDialogSchema({
    title: "${id ? '修改账单' : '新增账单'}",
    showCloseButton: false,
    showErrorMsg: false,
    body: {
      type: 'form',
      title: '',
      api: {
        url: type === 'add' ? addModal : editModal,
        method: 'post',
        data: {
          id: '${id}',
          feeCode: '${feeCode}',
          bizScene: "${id ? bizScene : ''}",
          queue: '${queue}',
          roleCode: '${roleCode}',
          checkAmount: '${checkAmount}',
          price: '${price}',
          businessNo: '${businessNo}',
          businessTime: '${businessTime}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === 200 ? 0 : status,
            msg: res.message,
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
              menuTpl: {
                type: 'tooltip-wrapper',
                content: '${label}',
                body: '<div>${label}</div>',
              },
              autoComplete: {
                method: 'get',
                url: '/collectionmeasure/fee/feeTypes',
                data: {
                  feeName: '${term}',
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
              autoFill: {
                showSuggestion: false,
                fillMapping: {
                  supplierShortName: '${supplierShortName}',
                  supplierCode: '${supplierCode}',
                  billingMode: '${billingMode}',
                  feeName: '${feeName}',
                },
                api: {
                  url: '/collectionmeasure/fee/supplier/getSupplierByFeeCode',
                  data: {
                    feeCode: '${feeCode}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    return {
                      status: status === 200 ? 0 : status,
                      data: {
                        ...res.data,
                        price: '',
                      },
                      msg: res?.message,
                    };
                  },
                  silent: false,
                },
              },
              columnRatio: 6,
            },
            {
              disabled: true,
              type: 'input-text',
              name: 'feeName',
              label: '费用类型',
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
              name: 'supplierShortName',
              label: '供应商简称',
              placeholder: '请输入',
            },
            {
              disabled: true,
              type: 'input-text',
              name: 'supplierCode',
              label: '供应商编码',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              type: 'select',
              name: 'billingMode',
              label: '计费方式',
              placeholder: '请选择',
              columnRatio: 6,
              options: billingModeOptions,
            },
            {
              type: 'input-text',
              name: 'queue',
              label: '队列',
              placeholder: '请输入',
              columnRatio: 6,
              validateOnChange: true,
              validationErrors: {
                matchRegexp1: QUEUE_REGEX.msg,
              },
              validations: {
                matchRegexp1: QUEUE_REGEX.reg,
              },
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              columnRatio: 6,
              required: true,
              name: 'input-group-checkAmount',
              type: 'input-group',
              label: '账单金额',
              body: [
                {
                  required: true,
                  type: 'input-number',
                  name: 'checkAmount',
                  label: '账单金额',
                  placeholder: '请输入',
                  precision: 2,
                  min: 0.01,
                },
                {
                  type: 'button',
                  label: '元',
                },
              ],
            },
            {
              columnRatio: 6,
              name: 'input-group-price',
              type: 'input-group',
              label: '单价',
              body: [
                {
                  type: 'input-number',
                  name: 'price',
                  label: '单价',
                  precision: 3,
                  min: 0.001,
                  placeholder: '请输入',
                },
                {
                  type: 'button',
                  label: '元',
                },
              ],
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'input-text',
              name: 'businessNo',
              label: '关联业务单号',
              placeholder: '请输入',
              columnRatio: 6,
            },
            {
              required: true,
              type: 'ds-date-picker',
              showTime: true,
              name: 'businessTime',
              format: 'YYYY-MM-DD HH:mm:ss',
              label: '发生时间',
              columnRatio: 6,
            },
          ],
        },
      ],
    },
  });
};
