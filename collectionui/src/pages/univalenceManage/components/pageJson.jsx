import { addRule } from '@dataseed/amis';

import { priceModeOptions } from '@/pages/feeTypeManage/constant';
import { supplierTypeOptions } from '@/pages/supplierManage/constant';

import { NUM_PRICE, POINT_PRICE, statusOptions } from '../constant';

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
            type: 'input-date-range',
            name: 'date1',
            label: '生效日',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            type: 'input-date-range',
            name: 'date2',
            label: '失效日',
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
      name: 'supplierCode',
      label: '供应商编码',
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
      name: 'priceMode',
      label: '单价模式',
      type: 'mapping',
      map: priceModeOptions,
    },
    {
      width: 110,
      name: 'queue',
      label: '队列',
    },
    {
      width: 110,
      name: 'point',
      label: '分值',
    },
    {
      width: 110,
      name: 'price',
      label: '单价',
    },
    {
      width: 110,
      name: 'valuationDimension',
      label: '计价维度',
    },
    {
      width: 110,
      name: 'effectiveTime',
      label: '生效日',
    },
    {
      width: 110,
      name: 'invainTime',
      label: '失效日',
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
      type: 'tooltip-wrapper',
      content: '${updatedAt}',
      innerStyle: {
        maxWidth: `110px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      width: 110,
      name: 'updatedBy',
      label: '操作人',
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
          dialog: EditModal({
            apiUrl: '/collectionmeasure/fee/price/update',
            modalTitle: '修改单价',
            method: 'put',
          }),
        },
      ],
    },
  ];
};

export const Modal = (props) => {
  const { apiUrl, modalTitle, method } = props;

  addRule('priceFn', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入单价，支持小数点后三位',
      };
    } else if (value && !NUM_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后三位',
      };
    } else if (Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });

  addRule('pointFn', (values, value) => {
    if (value && !POINT_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后四位',
      };
    }
    return true;
  });

  addRule('invainTimeFn', (values, value) => {
    let givenDate;
    let currentDate;

    if (value) {
      givenDate = new Date(value).toISOString().substring(0, 10);
      currentDate = new Date().toISOString().substring(0, 10);
    }

    if (!value) {
      return {
        error: true,
        msg: '请选择失效日',
      };
    } else if (givenDate < currentDate) {
      return {
        error: true,
        msg: '失效日不能小于当前日期',
      };
    }
    return true;
  });

  return {
    className: 'addUnitPriceModal',
    size: 'lg',
    title: modalTitle,
    body: {
      type: 'form',
      title: '内联模式',
      api: {
        url: apiUrl,
        method,
        data: {
          feeName: '${feeName}',
          feeCode: '${feeCode}',
          queue: '${queue}',
          point: '${point}',
          price: '${priceNum}',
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
                  label: '费用类型编号',
                  placeholder: '请选择',
                  searchable: true,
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
                  type: 'select',
                  name: 'priceMode',
                  label: '单价模式',
                  options: priceModeOptions,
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
                  validateOnChange: true,
                  validations: {
                    pointFn: true,
                  },
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  required: true,
                  type: 'input-text',
                  name: 'priceNum',
                  label: '单价',
                  placeholder: '请输入',
                  columnRatio: 6,
                  validateOnChange: true,
                  validations: {
                    priceFn: true,
                  },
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
                  type: 'input-date',
                  name: 'effectiveTime',
                  format: 'YYYY-MM-DD',
                  label: '生效日',
                  columnRatio: 6,
                  maxDate: '$invainTime',
                },
                {
                  required: true,
                  type: 'input-date',
                  name: 'invainTime',
                  format: 'YYYY-MM-DD',
                  label: '失效日',
                  columnRatio: 6,
                  minDate: '$effectiveTime',
                  validateOnChange: true,
                  validations: {
                    invainTimeFn: true,
                  },
                },
              ],
            },
          ],
        },
      ],
    },
  };
};

export const EditModal = (props) => {
  const { apiUrl, modalTitle, method } = props;

  addRule('priceFn', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入单价，支持小数点后三位',
      };
    } else if (value && !NUM_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后三位',
      };
    } else if (Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });

  addRule('pointFn', (values, value) => {
    if (value && !POINT_PRICE.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后四位',
      };
    }
    return true;
  });

  addRule('invainTimeFn', (values, value) => {
    let givenDate;
    let currentDate;

    if (value) {
      givenDate = new Date(value).toISOString().substring(0, 10);
      currentDate = new Date().toISOString().substring(0, 10);
    }

    if (!value) {
      return {
        error: true,
        msg: '请选择失效日',
      };
    } else if (givenDate < currentDate) {
      return {
        error: true,
        msg: '失效日不能小于当前日期',
      };
    }
    return true;
  });

  return {
    className: 'addUnitPriceModal',
    size: 'lg',
    title: modalTitle,
    body: {
      type: 'form',
      title: '内联模式',
      api: {
        url: apiUrl,
        method,
        data: {
          id: '${id}',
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
              const { data } = res;
              delete data.price;
              return {
                status: status === 200 ? 0 : status,
                data: {
                  ...data,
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
                  disabled: true,
                  required: true,
                  type: 'select',
                  name: 'feeCode',
                  label: '费用类型编号',
                  placeholder: '请选择',
                  searchable: true,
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
                  type: 'select',
                  name: 'priceMode',
                  label: '单价模式',
                  options: priceModeOptions,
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
                  validateOnChange: true,
                  validations: {
                    pointFn: true,
                  },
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
                  validateOnChange: true,
                  validations: {
                    priceFn: true,
                  },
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
                  type: 'input-date',
                  name: 'effectiveTime',
                  format: 'YYYY-MM-DD',
                  label: '生效日',
                  columnRatio: 6,
                  maxDate: '$invainTime',
                },
                {
                  required: true,
                  type: 'input-date',
                  name: 'invainTime',
                  format: 'YYYY-MM-DD',
                  label: '失效日',
                  columnRatio: 6,
                  minDate: '$effectiveTime',
                },
              ],
            },
          ],
        },
      ],
    },
  };
};
