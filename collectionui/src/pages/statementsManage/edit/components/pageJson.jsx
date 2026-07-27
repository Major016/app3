import { billingModeOptions } from '@/pages/billingDetails/constant';
import { statusOptions } from '@/pages/statementOfAccount/constant';

import { statementStandardOptions } from '../../constant';

export const Form = (props) => {
  const { changeDate, setChangeDate } = props;

  return {
    id: 'form_validate',
    title: '',
    submitText: '',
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
            mode: 'horizontal',
            body: [
              {
                disabled: true,
                value: '${settleAccountCode}',
                name: 'settleAccountCode',
                type: 'input-text',
                clearable: true,
                label: '结算单编号',
                placeholder: '系统自动生成',
                columnRatio: 4,
              },
              {
                required: true,
                type: 'select',
                name: 'feeCode',
                value: '${feeCode}',
                clearable: true,
                label: '费用类型编号',
                placeholder: '请选择',
                searchable: true,
                autoComplete: {
                  method: 'post',
                  url: '/collectionmeasure/fee/feeType/page',
                  data: {
                    feeCode: '${term}',
                    pageNum: 1,
                    pageSize: 20,
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    let temp = [];
                    if (status === 200 && Array.isArray(res.data.list)) {
                      temp = res?.data.list.map((item) =>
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
                onEvent: {
                  change: {
                    actions: [
                      {
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          setChangeDate({
                            ...changeDate,
                            feeCode: e.data.feeCode,
                          });
                        },
                      },
                    ],
                  },
                },
                columnRatio: 4,
              },
              {
                disabled: true,
                name: 'supplierShortName',
                type: 'input-text',
                clearable: true,
                label: '供应商简称',
                placeholder: '请输入',
                columnRatio: 4,
              },
              {
                disabled: true,
                name: 'feeName',
                type: 'input-text',
                clearable: true,
                label: '费用类型',
                placeholder: '请输入',
                columnRatio: 4,
              },
              {
                required: true,
                type: 'input-date-range',
                value: '${date}',
                name: 'date',
                label: '结算周期',
                format: 'YYYY-MM-DD',
                columnRatio: 4,
                onEvent: {
                  change: {
                    actions: [
                      {
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          setChangeDate({
                            ...changeDate,
                            date: e.data.date,
                          });
                        },
                      },
                    ],
                  },
                },
              },
            ],
          },
        ],
      },
    ],
    actions: [
      {
        type: 'submit',
        level: 'primary',
        label: '查询对账单',
      },
    ],
  };
};

export const Table = () => {
  return [
    {
      width: 110,
      name: 'statementAccountCode',
      label: '对账单编号',
      type: 'tooltip-wrapper',
      content: '${statementAccountCode}',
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
      name: 'batchNo',
      label: '对账单批次',
    },
    {
      width: 110,
      name: 'supplierCode',
      label: '供应商编号',
    },
    {
      width: 110,
      name: 'supplierShortName',
      label: '供应商简称',
    },
    {
      width: 110,
      name: 'feeName',
      label: '费用类型',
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
      name: 'period',
      label: '对账周期',
      type: 'tooltip-wrapper',
      content: '${period}',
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
    {
      width: 110,
      name: 'statementStandard',
      label: '结算金额',
      type: 'mapping',
      map: statementStandardOptions,
    },
    {
      width: 110,
      name: 'statementGenerateTime',
      label: '生成时间',
      type: 'tooltip-wrapper',
      content: '${statementGenerateTime}',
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
      name: 'statementApproveTime',
      label: '对账时间',
      type: 'tooltip-wrapper',
      content: '${statementApproveTime}',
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
  ];
};
