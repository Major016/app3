/* eslint-disable */
import { HTTP_CODE } from '@/constant/httpCode';
const Detail = () => {
  return {
    type: 'form',
    columnCount: 3,
    title: '',
    mode: 'horizontal',
    static: true,
    initApi: {
      method: 'get',
      url: '${window:CONTEXT_PATH}asset/wait/base',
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
        label: '姓名',
        type: 'static',
        name: '${cusNam}',
      },
      {
        label: 'uid',
        type: 'static',
        name: '${uid}',
      },
      {
        label: '性别',
        type: 'static',
        name: '${sexTyp}',
      },
      {
        label: '民族',
        type: 'static',
        name: '${minZu}',
      },
      {
        label: '订单号',
        type: 'static',
        name: '${orderNo}',
      },
      {
        label: '手机号',
        type: 'static',
        name: '${regMob}',
      },
      {
        label: '证件号码',
        type: 'static',
        name: '${idtNo}',
      },
      {
        label: '证件地址',
        type: 'static',
        name: '${idtAdr}',
      },
    ],
    actions: [],
  };
};

export default Detail;
