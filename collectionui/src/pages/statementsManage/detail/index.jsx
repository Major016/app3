import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useState } from 'react';
import { useOutletContext } from 'umi';

import { Form, Table } from './components/pageJson';

const Add = () => {
  const { env } = useOutletContext();
  const [changeDate, setChangeDate] = useState({});

  return (
    <div className="statementsManage-detail">
      {amisRender(
        {
          debug: true,
          type: 'page',
          id: 'pageID',
          data: { ...changeDate },
          body: [
            {
              type: 'service',
              api: {
                url: '/collectionmeasure/fee/finalStatement/${code}',
                method: 'get',
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  const newList = [res?.data?.statementAccountInfo].map(
                    (item) => {
                      return {
                        ...item,
                        period:
                          item?.cycleBeginTime && item?.cycleEndTime
                            ? `${item?.cycleBeginTime} ~ ${item?.cycleEndTime}`
                            : undefined,
                      };
                    },
                  );
                  return {
                    data: {
                      ...res.data,
                      ...res.data.baseInfo,
                      date: `${res?.data?.baseInfo?.settleBeginTime},${res?.data?.baseInfo?.settleEndTime}`,
                      statementAccountInfo: newList,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  type: 'form',
                  title: '',
                  submitText: '',
                  mode: 'horizontal',
                  body: [
                    {
                      source: '${statementAccountInfo}',
                      type: 'crud',
                      primaryField: 'id',
                      syncLocation: false,
                      autoFillHeight: { maxHeight: 400 },
                      alwaysShowPagination: true,
                      perPage: 20,
                      filter: Form({ setChangeDate, changeDate }),
                      headerToolbar: [],
                      bulkActions: [],
                      columns: Table({}),
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          value:
                            '${statementAccountInfo[0].statementStandard === 1 ? statementAccountInfo[0].statementAmount : statementAccountInfo[0].supplierStatementAmount}',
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
                          value: '${statementAccountInfo[0].accrualAmount}',
                          required: true,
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
                      type: 'input-table',
                      name: 'settleItems',
                      value: '${settleItems}',
                      label: '调整结算费项',
                      columns: [
                        {
                          disabled: true,
                          required: true,
                          clearable: true,
                          showCounter: true,
                          maxLength: 50,
                          label: '调整费项',
                          name: 'adjustItem',
                          type: 'input-text',
                        },
                        {
                          disabled: true,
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
                          disabled: true,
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
                          id: 'settleAmountId',
                          value: '${duizhangdanName}',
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
                      ],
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
