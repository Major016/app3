import { addRule } from '@dataseed/amis';

import { setComponentData } from '@/utils/amisFn';

import {
  billingFrequencyOptions,
  billingModeOptions,
  INDEXNAME,
  priceModeOptions,
  reconciliationFrequencyOptions,
  supplierTypeOptions,
} from '../constant';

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
            placeholder: '请输入',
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
            name: 'feeCode',
            type: 'input-text',
            clearable: true,
            label: '费用类型编号',
            columnRatio: 4,
          },
          {
            name: 'billingMode',
            type: 'select',
            clearable: true,
            options: billingModeOptions,
            label: '计费方式',
            placeholder: '请选择',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            name: 'updatedTime',
            clearable: true,
            label: '更新时间',
            format: 'YYYY-MM-DD',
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
      name: 'feeName',
      label: '费用类型',
    },
    {
      name: 'feeCode',
      label: '费用类型编号',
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
      type: 'mapping',
      map: supplierTypeOptions,
    },
    {
      name: 'billingMode',
      label: '计费方式',
      type: 'mapping',
      map: billingModeOptions,
    },
    {
      name: 'billingFrequency',
      label: '账单生成频率',
      type: 'mapping',
      map: billingFrequencyOptions,
    },
    {
      name: 'reconciliationFrequency',
      label: '对账单生成频率',
      type: 'mapping',
      map: reconciliationFrequencyOptions,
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
          actionType: 'dialog',
          dialog: Modal('edit'),
        },
      ],
    },
  ];
};

export const Modal = (type = 'add') => {
  const typeMap = {
    add: {
      title: '新增',
      url: '/collectionmeasure/fee/feeType/add',
      method: 'post',
    },
    edit: {
      title: '修改',
      url: '/collectionmeasure/fee/feeType/update',
      method: 'put',
    },
  };
  const { url, title, method } = typeMap[type];

  addRule('matchIndexName', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入',
      };
    } else if (!INDEXNAME.test(value)) {
      return {
        error: true,
        msg: '支持英文字母、数字、“-”、“_”',
      };
    }
    return true;
  });

  return {
    className: 'addFeeTypeModal',
    size: 'lg',
    title,
    showCloseButton: false,
    body: {
      type: 'form',
      title: '内联模式',
      id: 'fee_type_form',
      data: {
        // FIXME: 阻止编辑时修改feeCode触发initApi
        stopInitFetch: false,
        supplierTypeOptions: [],
      },
      labelWidth: 120,
      initApi:
        type === 'edit'
          ? {
              sendOn: '${!stopInitFetch}',
              method: 'get',
              url: '/collectionmeasure/fee/feeType/${feeCode}',
              adaptor(payload) {
                const { businessItem, businessItemName } = payload;
                return {
                  ...payload,
                  stopInitFetch: true,
                  businessItem,
                  businessItemInput: businessItemName,
                  initBusinessItemList: businessItem
                    ? [{ label: businessItemName, value: businessItem }]
                    : [],
                };
              },
            }
          : undefined,
      api: {
        url,
        method,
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
              type: 'input-text',
              name: 'feeName',
              label: '费用类型',
              placeholder: '请选择',
              showCounter: true,
              maxLength: 32,
              columnRatio: 6,
            },
            {
              required: true,
              disabled: type === 'edit',
              type: 'input-text',
              name: 'feeCode',
              label: '费用类型编号',
              validateOnChange: true,
              validations: {
                matchIndexName: true,
              },
              placeholder: '请输入',
              showCounter: true,
              maxLength: 20,
              columnRatio: 6,
            },
            {
              required: true,
              type: 'select',
              name: 'supplierShortName',
              label: '供应商简称',
              placeholder: '请选择',
              columnRatio: 6,
              source:
                type === 'edit'
                  ? {
                      method: 'get',
                      url: '/collectionmeasure/fee/supplier/supplierShortNames',
                      data: {
                        supplierShortName: '${supplierShortName}',
                      },
                      adaptor: (payload, res, api) => {
                        const { supplierShortName } = api.body;

                        const options = payload?.map((d) => ({
                          ...d,
                          label: d.supplierShortName,
                          value: d.supplierShortName,
                        }));

                        const fVal = options.find(
                          (v) => v.value === supplierShortName,
                        );

                        setComponentData('fee_type_form', {
                          supplierCode: fVal.supplierCode,
                          supplierTypeOptions: fVal.supplierTypes,
                        });
                        return {
                          status: 0,
                          data: {
                            options,
                          },
                        };
                      },
                    }
                  : undefined,

              autoComplete: {
                method: 'get',
                sendOn: '${term}',
                url: '/collectionmeasure/fee/supplier/supplierShortNames',
                data: {
                  supplierShortName: '${term}',
                },
                adaptor: (payload) => {
                  const options = payload?.map((d) => ({
                    ...d,
                    label: d.supplierShortName,
                    value: d.supplierShortName,
                  }));
                  return {
                    status: 0,
                    data: {
                      options,
                    },
                  };
                },
              },
              onEvent: {
                change: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'fee_type_form',
                      args: {
                        value: {
                          supplierCode:
                            '${event.data.selectedItems.supplierCode}',
                          supplierType:
                            '${event.data.selectedItems.supplierTypes[0].value}',
                          supplierTypeOptions:
                            '${event.data.selectedItems.supplierTypes}',
                        },
                      },
                    },
                  ],
                },
              },
            },
            {
              disabled: true,
              type: 'input-text',
              name: 'supplierCode',
              label: '供应商编码',
              placeholder: '请输入',
              columnRatio: 6,
            },
            {
              type: 'select',
              name: 'supplierType',
              label: '供应商类型',
              source: '${supplierTypeOptions}',
              placeholder: '请输入',
              columnRatio: 6,
            },
            {
              required: true,
              type: 'select',
              name: 'billingMode',
              label: '计费方式',
              placeholder: '请选择',
              options: billingModeOptions,
              columnRatio: 6,
            },
            {
              visibleOn: 'data.billingMode == "price"',
              required: true,
              type: 'select',
              name: 'priceMode',
              label: '单价模式',
              placeholder: '请选择',
              options: priceModeOptions,
              columnRatio: 6,
            },
            {
              visibleOn: 'data.billingMode == "price"',
              required: true,
              type: 'input-text',
              name: 'valuationDimension',
              label: '计价维度',
              placeholder: '请输入计价维度，如：接通分钟数',
              showCounter: true,
              maxLength: 50,
              columnRatio: 6,
            },
            {
              visibleOn:
                'data.priceMode == "score" || data.priceMode == "factor"',
              required: true,
              type: 'input-text',
              name: 'priceOption',
              label: '关联单价方案',
              placeholder: '请选择',
              labelRemark: '填入贷后业务指标的“方案code”',
              columnRatio: 6,
            },
            {
              required: true,
              type: 'select',
              name: 'billingFrequency',
              label: '账单生成频率',
              options: billingFrequencyOptions,
              placeholder: '请选择',
              columnRatio: 6,
            },
            {
              required: true,
              type: 'select',
              name: 'reconciliationFrequency',
              label: '对账单生成频率',
              options: reconciliationFrequencyOptions,
              placeholder: '请选择',
              columnRatio: 6,
            },
            {
              type: 'select',
              name: 'businessItem',
              label: '关联业务事项',
              placeholder: '请选择',
              labelRemark: '输入统一结算平台的“业务事项”',
              columnRatio: 6,
              autoComplete: {
                method: 'get',
                sendOn: '${term != ""}',
                url: '/collectionmeasure/fee/feeType/businessItems',
                data: {
                  feeName: '${term || businessItemInput}',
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
              source: '${initBusinessItemList}',
            },
          ],
        },
      ],
    },
  };
};
