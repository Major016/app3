/* eslint-disable  */
import BigNumber from 'bignumber.js';

import { HTTP_CODE } from '@/constant/httpCode';
import { TWO_FLOAT_NUMBER_VALIDATION } from '@/pages/repayFlow/constant';
import { momentDate } from '@/utils/moment';

import { ONE_TO_SIXTY_PERIODS } from '../constant';

const negotiateRepaymentModal = {
  id: 'nego_Modal_Id',
  debug: true,
  data: {
    orderNo: '${orderNo}',
    consultTotalAmt1: '',
    consultPeriods1: '',
    firstRepayDate1: '',
    isShow: false,
    inputTableSum: '',
    consultTotalAmt: '',
  },
  className: 'negotiateRepaymentModal',
  title: '新增协商还款',
  size: 'lg',
  body: [
    {
      id: 'form_validate',
      type: 'form',
      labelWidth: 158,
      body: [
        {
          type: 'group',
          body: [
            {
              clearable: true,
              required: true,
              type: 'input-text',
              label: '协商还款金额（元）',
              name: 'consultTotalAmt',
              columnRatio: 4,
              placeholder: '请输入数字，支持小数后两位',
              validateOnChange: true,
              validationErrors: {
                matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.message,
              },
              validations: {
                matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.reg,
              },
              onEvent: {
                blur: {
                  actions: [
                    {
                      outputVar: 'responseResult',
                      actionType: 'ajax',
                      args: {
                        api: {
                          sendOn: '${consultTotalAmt}',
                          url: '${window:CONTEXT_PATH}consult/autoCalculate',
                          method: 'post',
                          data: {
                            orderNo: '${orderNo}',
                            consultTotalAmt: '${consultTotalAmt}',
                          },
                          adaptor: (payload, res) => {
                            const status = Number(res?.code);
                            return {
                              data: {
                                ...res.data,
                                code: status === HTTP_CODE.SUCCESS ? 0 : 1,
                              },
                              status: status === HTTP_CODE.SUCCESS ? 0 : status,
                            };
                          },
                        },
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'form_validate',
                      args: {
                        value: {
                          exemptionAmt:
                            '${event.data.responseResult.exemptionAmt}',
                          consultAmtProportion:
                            '${event.data.responseResult.consultAmtProportion}',
                          consultAmtProportion1:
                            '${event.data.responseResult.consultAmtProportion|percent:2}',
                          consultFirstPayDateNumLimit:
                            '${event.data.responseResult.consultFirstPayDateNumLimit}',
                        },
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'nego_Modal_Id',
                      args: {
                        value: {
                          consultTotalAmt: '${consultTotalAmt}',
                          exemptionAmt:
                            '${event.data.responseResult.exemptionAmt}',
                          consultAmtProportion:
                            '${event.data.responseResult.consultAmtProportion}',
                          consultFirstPayDateNumLimit:
                            '${event.data.responseResult.consultFirstPayDateNumLimit}',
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
              label: '减免金额（元）',
              name: 'exemptionAmt',
              columnRatio: 4,
            },
            {
              required: true,
              type: 'input-date',
              format: 'YYYY-MM-DD',
              name: 'consultDate',
              label: '协商日期',
              columnRatio: 4,
              maxDate: 'today',
            },
            {
              disabled: true,
              type: 'input-text',
              label: '协商还款金额占本金比例',
              name: 'consultAmtProportion1',
              columnRatio: 4,
            },
            {
              clearable: true,
              required: true,
              type: 'input-text',
              label: '协商期数',
              name: 'consultPeriods',
              columnRatio: 4,
              placeholder: '请输入1-36的期数',
              validateOnChange: true,
              validationErrors: {
                matchRegexp1: ONE_TO_SIXTY_PERIODS.message,
              },
              validations: {
                matchRegexp1: ONE_TO_SIXTY_PERIODS.reg,
              },
            },
            {
              required: true,
              type: 'input-date',
              format: 'YYYY-MM-DD',
              name: 'firstRepayDate',
              label: '首期还款日',
              columnRatio: 4,
              maxDate: '+${consultFirstPayDateNumLimit}days',
            },
          ],
        },
        {
          type: 'flex',
          justify: 'flex-end',
          items: [
            {
              visibleOn:
                '${((consultTotalAmt1 !== consultTotalAmt) || (consultPeriods1 !== consultPeriods) || (firstRepayDate1 !== firstRepayDate)) && isShow}',
              className: 'tplClassName',
              type: 'tpl',
              tpl: '请重新试算',
            },
            {
              type: 'button',
              level: 'primary',
              label: '试 算',
              onEvent: {
                click: {
                  actions: [
                    {
                      componentId: 'form_validate',
                      outputVar: 'validateResult',
                      actionType: 'validate',
                    },
                  ],
                },
              },
            },
          ],
        },
      ],
      onEvent: {
        validateSucc: {
          actions: [
            {
              actionType: 'custom',
              script: (context, doAction, e) => {
                const { consultTotalAmt, consultPeriods } = e.data;

                const x = new BigNumber(consultTotalAmt);
                const y = new BigNumber(consultPeriods);
                const div = x.div(y);
                const arr = [];
                let pre = new BigNumber(0);

                const getNextMonthSameDay = (date, index) => {
                  const year = date.getFullYear();
                  const month = date.getMonth();
                  const day = date.getDate();
                  let new_year = year; // 初始化新的年份
                  let new_month = month + index; // 初始化新的月份
                  if (new_month > 12) {
                    // 如果当前大于12月，则年份转到下一年
                    new_month -= 12; // 月份减
                    new_year++; // 年份加
                  }
                  let new_date = new Date(new_year, new_month - 1, day); // 下个月的同一天
                  if (new_date.getMonth() + 1 != new_month) {
                    // 如果下个月没有这一天
                    new_date = new Date(new_year, new_month, 0); // 下个月的最后一天
                  }
                  return new_date;
                };

                for (let index = 1; index <= consultPeriods; index++) {
                  if (index === 1) {
                    pre = pre.plus(div.toFixed(2));
                    arr.push({
                      consultPeriods: index,
                      consultRepayDate: e.data.firstRepayDate,
                      consultAmt: Number(div.toFixed(2)),
                    });
                  } else if (index === Number(consultPeriods)) {
                    const date = getNextMonthSameDay(
                      new Date(e.data.firstRepayDate),
                      index,
                    );

                    const lastNum = x.minus(pre);
                    arr.push({
                      consultPeriods: index,
                      consultRepayDate: momentDate(date),
                      consultAmt: Number(lastNum.toFixed(2)),
                    });
                  } else {
                    const date = getNextMonthSameDay(
                      new Date(e.data.firstRepayDate),
                      index,
                    );

                    pre = pre.plus(div.toFixed(2));
                    arr.push({
                      consultPeriods: index,
                      consultRepayDate: momentDate(date),
                      consultAmt: Number(div.toFixed(2)),
                    });
                  }
                }

                const sum = arr?.reduce((total, item) => {
                  const x1 = new BigNumber(total);
                  const y1 = new BigNumber(
                    item.consultAmt ? item.consultAmt : 0,
                  );
                  return x1.plus(y1);
                }, 0);

                setTimeout(() => {
                  doAction({
                    actionType: 'setValue',
                    componentId: 'nego_Modal_Id',
                    args: {
                      value: {
                        inputTableSum: `${sum}`,
                      },
                    },
                  });
                  doAction({
                    actionType: 'setValue',
                    componentId: 'stageInfos_id',
                    args: {
                      value: arr,
                    },
                  });
                  doAction({
                    actionType: 'setValue',
                    componentId: 'nego_Modal_Id',
                    args: {
                      value: {
                        stageInfos: arr,
                      },
                    },
                  });
                  doAction({
                    actionType: 'setValue',
                    componentId: 'nego_Modal_Id',
                    args: {
                      value: {
                        consultTotalAmt1: e.data.consultTotalAmt,
                        consultPeriods1: e.data.consultPeriods,
                        firstRepayDate1: e.data.firstRepayDate,
                        isShow: true,
                      },
                    },
                  });
                }, 0);
              },
            },
          ],
        },
        change: {
          actions: [
            {
              actionType: 'setValue',
              componentId: 'nego_Modal_Id',
              args: {
                value: {
                  consultTotalAmt: '${consultTotalAmt}',
                  consultDate: '${consultDate}',
                  consultPeriods: '${consultPeriods}',
                  firstRepayDate: '${firstRepayDate}',
                },
              },
            },
          ],
        },
      },
    },
    {
      id: 'form_validate1',
      type: 'form',
      body: [
        {
          id: 'stageInfos_id',
          required: true,
          labelWidth: 1,
          type: 'input-table',
          name: 'stageInfos',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'custom',
                  script: (context, doAction, e) => {
                    const sum = e?.data?.value.reduce((total, item) => {
                      const x = new BigNumber(total);
                      const y = new BigNumber(
                        item.consultAmt ? item.consultAmt : 0,
                      );
                      return x.plus(y);
                    }, 0);

                    setTimeout(() => {
                      doAction({
                        actionType: 'setValue',
                        componentId: 'nego_Modal_Id',
                        args: {
                          value: {
                            inputTableSum: `${sum}`,
                          },
                        },
                      });
                    }, 0);
                  },
                },
              ],
            },
          },
          columns: [
            {
              width: '20%',
              label: '期数',
              name: 'consultPeriods',
            },
            {
              width: '40%',
              required: true,
              clearable: true,
              label: '协商应还日',
              name: 'consultRepayDate',
              type: 'input-date',
              format: 'YYYY-MM-DD',
            },
            {
              width: '40%',
              required: true,
              clearable: true,
              label: '应还金额',
              name: 'consultAmt',
              type: 'input-text',
              validateOnChange: true,
              validationErrors: {
                matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.message,
              },
              validations: {
                matchRegexp1: TWO_FLOAT_NUMBER_VALIDATION.reg,
              },
            },
          ],
        },
        {
          visibleOn: '${inputTableSum && (inputTableSum != consultTotalAmt)}',
          className: 'tplClassName',
          type: 'tpl',
          tpl: '应还金额总和不等于协商还款金额',
        },
      ],
    },
  ],
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取 消',
    },
    {
      level: 'primary',
      type: 'button',
      label: '保 存',
      onEvent: {
        click: {
          actions: [
            {
              expression:
                '${!consultTotalAmt || !consultDate || !consultPeriods || !firstRepayDate}',
              componentId: 'form_validate',
              outputVar: 'validateResult',
              actionType: 'validate',
            },
            {
              expression: '${!stageInfos.length}',
              componentId: 'form_validate1',
              outputVar: 'validateResult',
              actionType: 'validate',
            },
            {
              expression:
                '${(((consultTotalAmt1 === consultTotalAmt) && (consultPeriods1 === consultPeriods) && (firstRepayDate1 === firstRepayDate)) && isShow) && (stageInfos.length && inputTableSum == consultTotalAmt)}',
              actionType: 'ajax',
              args: {
                api: {
                  url: '${window:CONTEXT_PATH}consult/add',
                  method: 'post',
                  data: {
                    orderNo: '${orderNo}',
                    consultTotalAmt: '${consultTotalAmt}',
                    exemptionAmt: '${exemptionAmt}',
                    consultDate: '${consultDate}',
                    consultAmtProportion: '${consultAmtProportion}',
                    consultPeriods: '${consultPeriods}',
                    firstRepayDate: '${firstRepayDate}',
                    stageInfos: '${stageInfos}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    return {
                      data: {
                        ...res.data,
                        code: status === HTTP_CODE.SUCCESS,
                      },
                      status: status === HTTP_CODE.SUCCESS ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
              },
            },
            {
              actionType: 'closeDialog',
              componentId: 'nego_Modal_Id',
              expression: '${event.data.code}',
            },
            {
              actionType: 'reload',
              componentId: 'myCasePool_crud_id',
              expression: '${event.data.code}',
            },
          ],
        },
      },
    },
  ],
};

export default negotiateRepaymentModal;
