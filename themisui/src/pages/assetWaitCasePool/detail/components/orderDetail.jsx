/* eslint-disable */
/**
 * 订单详情
 */
import { HTTP_CODE } from '@/constant/httpCode';
const OrderDetail = () => {
  return {
    type: 'form',
    static: true,
    labelWidth: 150,
    initApi: {
      method: 'get',
      url: '${window:CONTEXT_PATH}asset/wait/detail',
      data: {
        orderNo: '${orderNo}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
          data: {
            ...res.data,
          },
        };
      },
    },
    body: [
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'batchNo',
            label: '资产包批次号',
          },
          {
            type: 'input-text',
            name: 'fndOrdNo',
            label: '资方订单号',
          },
          {
            type: 'input-text',
            name: 'bnkNam',
            label: '资方名称',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'guaCmp',
            label: '担保机构',
          },
          {
            type: 'input-text',
            name: 'subMai',
            label: '债权主体',
          },
          {
            type: 'input-text',
            name: 'prcAmt',
            label: '放款金额',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'fstItsDte',
            label: '放款日期',
          },
          {
            type: 'input-text',
            name: 'stgNum',
            label: '借款期限',
          },
          {
            type: 'input-text',
            name: 'yerFeeRat',
            label: '综合利率',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'repayment',
            label: '还款方式',
          },
          {
            type: 'input-text',
            name: 'crdNo',
            label: '收款银行卡号',
          },
          {
            type: 'input-text',
            name: 'crdBnkNam',
            label: '收款银行卡开户行',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'fstOvdDte',
            label: '首逾日期',
          },
          {
            type: 'input-text',
            name: 'ovdDay',
            label: '逾期天数',
          },
          {
            type: 'input-text',
            name: 'payOffCnt',
            label: '已还期数',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'lstRepTim',
            label: '最后一次还款时间',
          },
          {
            type: 'input-text',
            name: 'unpaidAmt',
            label: '出让总额',
          },
          {
            type: 'input-text',
            name: 'lftRepPrc',
            label: '出让本金',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'lftRepInt',
            label: '出让利息',
          },
          {
            type: 'input-text',
            name: 'lftRepIts',
            label: '出让罚息', // 名称
          },
          {
            type: 'input-text',
            name: 'lftRepGuaFee',
            label: '出让担保费',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'lftRepLatFee',
            label: '出让滞纳金',
          },
          {
            type: 'input-text',
            name: 'actAmt',
            label: '实际代偿金额', // 名称
          },
          {
            type: 'input-text',
            name: 'repBnkDte',
            label: '最后一次代偿日期',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'companyShortName',
            label: '公司简称',
          },
        ],
      },
    ],
  };
};

export default OrderDetail;
