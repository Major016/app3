import './index.less';

import { addRule, render as amisRender } from '@dataseed/amis';
import BigNumber from 'bignumber.js';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { setComponentData } from '@/utils/amisFn';
import { getStorageKey } from '@/utils/index';

import { REGEX } from '../constant';
import { Form, Table } from './components/pageJson';

const Add = () => {
  const { env } = useOutletContext();
  const editJson = JSON.parse(getStorageKey('editJson'));
  const [changeDate, setChangeDate] = useState({});

  /**
   * 金额校验
   */
  addRule('adjustAmountValidations', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '这是必填项',
      };
    } else if (!REGEX.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持负数、小数点后2位',
      };
    }
    return true;
  });

  useEffect(() => {
    setComponentData('pageID', {
      duizhangdanName:
        editJson?.statementAccountInfo?.statementStandard === 1
          ? editJson?.statementAccountInfo?.statementAmount
          : editJson?.statementAccountInfo?.supplierStatementAmount,
      jitiprice: editJson?.statementAccountInfo?.accrualAmount,
      settleAmount: editJson?.baseInfo?.settleAmount,
      crudRadioList: editJson?.statementAccountInfo
        ? [editJson?.statementAccountInfo]
        : [],
      statementAccountCodes:
        editJson?.statementAccountInfo?.statementAccountCode,
    });

    setChangeDate({
      ...changeDate,
      date: [
        editJson?.baseInfo?.settleBeginTime,
        editJson?.baseInfo?.settleEndTime,
      ],
      ...editJson,
      ...editJson?.baseInfo,
      crudRadioList: editJson?.statementAccountInfo
        ? [editJson?.statementAccountInfo]
        : [],
      duizhangdanName:
        editJson?.statementAccountInfo?.statementStandard === 1
          ? editJson?.statementAccountInfo?.statementAmount
          : editJson?.statementAccountInfo?.supplierStatementAmount,
      jitiprice: editJson?.statementAccountInfo?.accrualAmount,
      settleAmount: editJson?.baseInfo?.settleAmount,
      statementAccountCodes:
        editJson?.statementAccountInfo?.statementAccountCode,
    });
  }, []);

  return (
    <div className="statementsManage-edit">
      {amisRender(
        {
          type: 'page',
          id: 'pageID',
          data: {
            ...changeDate,
          },
          body: [
            {
              type: 'form',
              title: '',
              submitText: '',
              mode: 'horizontal',
              body: [
                {
                  name: 'crudRadioList',
                  type: 'crud',
                  primaryField: 'statementAccountCode',
                  syncLocation: false,
                  autoFillHeight: { maxHeight: 400 },
                  alwaysShowPagination: true,
                  pickerMode: true,
                  multiple: false,
                  keepItemSelectionOnPageChange: true,
                  perPage: 20,
                  api: {
                    url: '/collectionmeasure/fee/statementAccount/page/settleAccountCode',
                    method: 'post',
                    data: {
                      status: '5',
                      feeCode: '${feeCode}',
                      settleAccountCode: '${settleAccountCode}',
                      cycleBeginTime: "${date ? SPLIT(date,',')[0] : ''}",
                      cycleEndTime: "${date ? SPLIT(date,',')[1] : ''}",
                      pageNum: '${page}',
                      pageSize: '${perPage}',
                      modulated: '${modulated}',
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      const newList = res?.data?.list.map((item) => {
                        return {
                          ...item,
                          period: `${item.cycleBeginTime} ~ ${item.cycleEndTime}`,
                        };
                      });

                      return {
                        data: {
                          items: newList,
                          total: res?.data?.total,
                          modulated: true,
                        },
                        status: status === 200 ? 0 : status,
                        msg: res?.message,
                      };
                    },
                  },
                  filter: Form({ setChangeDate, changeDate }),
                  headerToolbar: [],
                  bulkActions: [],
                  columns: Table({}),
                  onEvent: {
                    selectedChange: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            const sum = e?.data?.settleItems?.reduce(
                              (total, item) => {
                                const x = new BigNumber(total);
                                const y = new BigNumber(
                                  item?.adjustAmount &&
                                  !isNaN(item?.adjustAmount)
                                    ? item.adjustAmount
                                    : 0,
                                );
                                return x.plus(y);
                              },
                              0,
                            );

                            const amount =
                              e?.data?.newItems[0]?.statementStandard === 1
                                ? e.data.newItems[0]?.statementAmount
                                : e.data.newItems[0]?.supplierStatementAmount;

                            const z = new BigNumber(amount || 0);

                            setChangeDate({
                              ...changeDate,
                              settleAmount: Number(z.plus(sum || 0)),
                              duizhangdanName: amount,
                              jitiprice: e.data.newItems[0]?.accrualAmount,
                              statementAccountCodes:
                                e.data.newItems[0]?.statementAccountCode,
                            });
                            setComponentData('pageID', {
                              settleAmount: Number(z.plus(sum || 0)),
                              duizhangdanName: amount,
                              jitiprice: e.data.newItems[0]?.accrualAmount,
                              statementAccountCodes:
                                e.data.newItems[0]?.statementAccountCode,
                            });
                          },
                        },
                      ],
                    },
                  },
                },
                {
                  type: 'group',
                  body: [
                    {
                      value: '${duizhangdanName}',
                      required: true,
                      disabled: true,
                      labelWidth: 110,
                      clearable: true,
                      type: 'input-text',
                      name: 'duizhangdanName',
                      label: '对账单金额汇总',
                      suffix: '元',
                    },
                    {
                      value: '${jitiprice}',
                      disabled: true,
                      labelWidth: 110,
                      clearable: true,
                      name: 'jitiprice',
                      type: 'input-text',
                      label: '计提金额汇总',
                      suffix: '元',
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      style: {
                        color: 'red',
                      },
                      type: 'tpl',
                      tpl: '注：对账单金额汇总区分“以甲方为准”及“以供应商为准”',
                    },
                  ],
                },
                {
                  style: {
                    marginLeft: 118,
                    marginBottom: 10,
                  },
                  level: 'primary',
                  type: 'button',
                  label: '新增',
                  target: 'settleItems',
                  actionType: 'add',
                },
                {
                  type: 'input-table',
                  name: 'settleItems',
                  value: '${settleItems}',
                  label: '调整结算费项',
                  needConfirm: false,
                  removable: true,
                  deleteBtnLabel: '删除',
                  deleteBtnIcon: false,
                  onEvent: {
                    change: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            const arr = e.data.value;

                            const sum = arr.reduce((total, item) => {
                              const x = new BigNumber(total);
                              const y = new BigNumber(
                                item?.adjustAmount && !isNaN(item?.adjustAmount)
                                  ? item.adjustAmount
                                  : 0,
                              );
                              return x.plus(y);
                            }, 0);

                            const z = new BigNumber(
                              e?.data?.duizhangdanName
                                ? e?.data?.duizhangdanName
                                : 0,
                            );
                            setChangeDate({
                              ...changeDate,
                              settleAmount: Number(z.plus(sum)),
                            });

                            setComponentData('pageID', {
                              settleAmount: Number(z.plus(sum)),
                            });
                          },
                        },
                      ],
                    },
                    delete: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            const arr = e?.data?.value;
                            arr.splice(e?.data?.index, 1);
                            console.log('arr', arr);
                            const sum = arr.reduce((total, item) => {
                              const x = new BigNumber(total);
                              const y = new BigNumber(
                                item?.adjustAmount && !isNaN(item?.adjustAmount)
                                  ? item.adjustAmount
                                  : 0,
                              );
                              return x.plus(y);
                            }, 0);

                            const z = new BigNumber(
                              e?.data?.duizhangdanName
                                ? e?.data?.duizhangdanName
                                : 0,
                            );
                            console.log('z', Number(z.plus(sum || 0)));

                            setChangeDate({
                              ...changeDate,
                              settleAmount: Number(z.plus(sum || 0)),
                            });

                            setComponentData('pageID', {
                              settleAmount: Number(z.plus(sum || 0)),
                            });
                          },
                        },
                      ],
                    },
                  },
                  columns: [
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 50,
                      label: '调整费项',
                      name: 'adjustItem',
                      type: 'input-text',
                    },
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 16,
                      label: '调整金额（元）',
                      name: 'adjustAmount',
                      type: 'input-text',
                      validateOnChange: true,
                      validations: {
                        adjustAmountValidations: true,
                      },
                    },
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 50,
                      label: '调整原因',
                      name: 'remark',
                      type: 'input-text',
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      value: '${settleAmount}',
                      required: true,
                      disabled: true,
                      clearable: true,
                      type: 'input-text',
                      name: 'settleAmount',
                      label: '结算单金额',
                      columnRatio: 6,
                      suffix: '元',
                    },
                    {
                      style: {
                        display: 'inline-block',
                        color: 'red',
                        marginTop: 5,
                      },
                      type: 'tpl',
                      tpl: '注：结算单金额 = 对账单金额汇总 + 调整金额（汇总）',
                    },
                  ],
                },
              ],
              actions: [
                {
                  type: 'button-toolbar',
                  buttons: [
                    {
                      type: 'action',
                      label: '返回',
                      onClick: (e, data) => {
                        window._qk_openUrl(
                          `${window.location.origin}/collectionui/#/statementsManage`,
                        );
                      },
                    },
                    {
                      label: '保存',
                      primary: true,
                      type: 'submit',
                      actionType: 'ajax',
                      api: {
                        url: '/collectionmeasure/fee/finalStatement/add',
                        method: 'post',
                        data: {
                          settleAccountCode: '${code}',
                          type: '1',
                          finalStatementBasicInfo: {
                            feeCode: '${feeCode}',
                            settleBeginTime:
                              "${date ? SPLIT(date,',')[0] : ''}",
                            settleEndTime: "${date ? SPLIT(date,',')[1] : ''}",
                            settleAmount: '${settleAmount}',
                            statementAccountCodes: ['${statementAccountCodes}'],
                            settleItems: '${settleItems}',
                          },
                        },
                        requestAdaptor(api) {
                          for (const item in api.data) {
                            if (api.data[item] === '') {
                              api.data[item] = undefined;
                            }
                          }
                          return {
                            ...api,
                            data: { ...api.data },
                          };
                        },
                        adaptor: (payload, res) => {
                          const status = Number(res?.code);
                          if (status === 200) {
                            window._qk_openUrl(
                              `${window.location.origin}/collectionui/#/statementsManage`,
                            );
                          }
                          return {
                            status: status === 200 ? 0 : status,
                            msg: res?.message,
                          };
                        },
                      },
                    },
                  ],
                },
              ],
            },
          ],
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default Add;
