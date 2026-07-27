/* eslint-disable */
/**
 * 还款计划
 */
import { HTTP_CODE } from '@/constant/httpCode';

const PaymentPlan = (pageType) => {
  return {
    type: 'crud',
    loadDataOnce: true,
    api: {
      url: '${window:CONTEXT_PATH}asset/all/stage',
      method: 'get',
      data: {
        orderNo: '${orderNo}',
      },

      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          data: {
            items: payload,
            count: payload?.length,
          },
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
        };
      },
    },
    // footerToolbar: [
    //   'statistics',
    //   {
    //     type: 'pagination',
    //     layout: 'pager,perPage,go',
    //     perPageAvailable: [20, 50, 100, 200],
    //   },
    // ],
    columns: [
      {
        name: 'stgNo',
        label: '期数',
      },
      {
        name: 'stgPlnNo',
        label: '分期计划号',
      },
      {
        name: 'dueDte',
        label: '到期日',
      },
      {
        name: 'repDte',
        label: '当期最新还款日期',
      },
      {
        name: 'dedTyp',
        label: '当期最新还款方式',
      },
      {
        name: 'ovdStt',
        label: '当期逾期阶段',
      },
      {
        name: 'stgStt',
        label: '分期计划状态',
      },
      {
        name: 'prcAmt',
        label: '应还本金',
      },
      {
        name: 'schPayInt',
        label: '应还利息',
      },
      {
        name: 'schPayGurAmt',
        label: '应还担保费',
      },
      {
        name: 'itsFee',
        label: '应还罚息',
      },
      {
        name: 'latFee',
        label: '应还滞纳金',
      },
      {
        name: 'shdSum',
        label: '应还总额',
      },
      {
        name: 'repPrc',
        label: '已还本金',
      },
      {
        name: 'repFee',
        label: '已还利息',
      },
      {
        name: 'repWryFee',
        label: '已还担保费',
      },
      {
        name: 'repIts',
        label: '已还罚息',
      },
      {
        name: 'repLatFee',
        label: '已还滞纳金',
      },
      {
        name: 'repSum',
        label: '已还总额',
      },
      {
        name: 'lftPayPrc',
        label: '剩余本金',
      },
      {
        name: 'lftPayInt',
        label: '剩余利息',
      },
      {
        name: 'lftPayGurAmt',
        label: '剩余担保费',
      },
      {
        name: 'lftPayIts',
        label: '剩余罚息',
      },
      {
        name: 'lftPayLatFee',
        label: '剩余滞纳金',
      },
      {
        name: 'lftPaySum',
        label: '剩余总额',
      },
    ],
  };
};

export default PaymentPlan;
