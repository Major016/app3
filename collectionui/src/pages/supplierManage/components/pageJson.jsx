import { addRule } from '@dataseed/amis';
import { history } from 'umi';

import { supplierStatusOptions, supplierTypeOptions } from '../constant';

addRule('capitalScopeFn', (values, value) => {
  const { min, max } = value || {};
  if (min && max && min !== 0 && max !== 0 && min > max) {
    return {
      error: true,
      msg: '最小值不能大于最大值',
    };
  }
  return true;
});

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
            name: 'supplierFullName',
            type: 'input-text',
            clearable: true,
            label: '供应商名称',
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
            name: 'supplierStatus',
            type: 'select',
            options: supplierStatusOptions,
            clearable: true,
            label: '供应商状态',
            placeholder: '请选择',
            columnRatio: 4,
          },
          {
            name: 'registeredCapital',
            type: 'combo',
            label: '注册资金',
            columnRatio: 4,
            className: 'registeredCapital-FormItem',
            validateOnChange: true,
            validations: {
              capitalScopeFn: true,
            },
            items: [
              {
                name: 'min',
                type: 'input-number',
                clearValueOnEmpty: true,
              },
              {
                type: 'tpl',
                tpl: '~',
              },
              {
                name: 'max',
                type: 'input-number',
                clearValueOnEmpty: true,
              },
            ],
          },
          {
            name: 'admissionDate',
            type: 'input-date-range',
            label: '准入日期',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            name: 'staff',
            type: 'input-text',
            clearable: true,
            label: '经办人',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'updatedBy',
            type: 'input-text',
            clearable: true,
            label: '操作人',
            placeholder: '请输入',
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

export const Table = () => {
  return [
    {
      name: 'supplierFullName',
      label: '供应商名称',
    },
    {
      name: 'supplierCode',
      label: '供应商编码',
    },
    {
      name: 'supplierShortName',
      label: '供应商简称',
    },
    {
      name: 'supplierType',
      label: '供应商类型',
    },
    {
      name: 'supplierStatus',
      label: '供应商状态',
      type: 'mapping',
      map: supplierStatusOptions,
    },
    {
      name: 'admissionDate',
      label: '准入日期',
    },
    {
      name: 'registeredCapital',
      label: '注册资金（万元）',
    },
    {
      name: 'staff',
      label: '经办人',
    },
    {
      name: 'updatedBy',
      label: '操作人',
    },
    {
      name: 'updatedAt',
      label: '更新时间',
    },
    {
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '修改',
          level: 'link',
          onClick(e, data) {
            const { supplierCode, id } = data.data;
            history.push(
              `/supplierManage/action?type=edit&supplierCode=${supplierCode}&id=${id}`,
            );
          },
        },
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '详情',
          level: 'link',
          onClick(e, data) {
            const { supplierCode } = data.data;
            history.push(
              `/supplierManage/action?type=view&supplierCode=${supplierCode}`,
            );
          },
        },
      ],
    },
  ];
};

export const Modal = () => {
  return {
    className: 'addUnitPriceModal',
    size: 'lg',
    title: '新增单价',
    body: {
      type: 'form',
      title: '内联模式',
      api: {
        url: '/collectionmeasure/fee/price/add',
        method: 'post',
        data: {
          feeCode: '${feeCode}',
          queue: '${queue}',
          point: '${point}',
          price: '${price}',
          effectiveTime: '${effectiveTime}',
          invainTime: '${invainTime}',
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
                  label: '费用类型',
                  placeholder: '请选择',
                  autoComplete: {
                    method: 'get',
                    url: '/collectionmeasure/fee/feeTypes',
                    data: {
                      employeeNo: '${term}',
                    },
                    adaptor: (payload) => {
                      const temp = Array.isArray(payload)
                        ? payload.map((item) =>
                            Object.assign(item, {
                              label: `${item.feeName}（${item.feeCode}）`,
                              value: item.feeCode,
                            }),
                          )
                        : [];
                      return {
                        status: 0,
                        data: {
                          options: [...temp],
                        },
                      };
                    },
                  },
                  columnRatio: 6,
                },
                {
                  disabled: true,
                  type: 'input-text',
                  name: 'feeCode',
                  label: '费用类型编号',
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
                  columnRatio: 6,
                },
                {
                  disabled: true,
                  type: 'input-text',
                  name: 'supplierCode',
                  label: '供应商编码',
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
                  name: 'priceMode',
                  label: '单价模式',
                  placeholder: '请输入',
                },
                {
                  disabled: true,
                  type: 'input-text',
                  name: 'valuationDimension',
                  label: '计价维度',
                  placeholder: '请输入',
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  type: 'input-text',
                  name: 'queue',
                  label: '队列',
                  placeholder: '请输入',
                  columnRatio: 6,
                },
                {
                  type: 'input-text',
                  name: 'point',
                  label: '分值',
                  placeholder: '请输入',
                  columnRatio: 6,
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  required: true,
                  type: 'input-text',
                  name: 'price',
                  label: '单价',
                  placeholder: '请输入',
                  columnRatio: 6,
                },
                {
                  type: 'tpl',
                  tpl: '元/（计价维度）',
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  required: true,
                  type: 'ds-date-picker',
                  name: 'effectiveTime',
                  format: 'YYYY-MM-DD',
                  label: '生效日',
                  columnRatio: 6,
                },
                {
                  required: true,
                  type: 'ds-date-picker',
                  name: 'invainTime',
                  format: 'YYYY-MM-DD',
                  label: '失效日',
                  columnRatio: 6,
                },
              ],
            },
          ],
        },
      ],
    },
  };
};
