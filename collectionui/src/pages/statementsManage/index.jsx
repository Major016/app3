/* eslint-disable */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { bigSumFn } from '@/utils/bignumber';
import { formatNumber } from '@/utils/formatNumber';
import { Authorized } from '@dataseed/pro-components';
import { Form, submitStatementModal, Table } from './components/pageJson';

/**
 * @description: 提交按钮控制
 * @return {*}
 */
registerFilter('tjBtn', (value) => {
  if (value !== undefined) {
    const isShow = value?.every((v) => v.status === '1');
    return !isShow;
  }
  return true;
});

/**
 * @description: 计算金额
 * @return {*}
 */
registerFilter('calculatedSettleAmount', (arr, type) => {
  switch (type) {
    // 结算单金额
    case 'settleAmount':
      return formatNumber(bigSumFn(arr, 'settleAmount').toFixed(2));
    default:
      break;
  }
});

const StatementsManage = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;

  const ADD = checkAuthority('config-statements-add'); // 新增按钮
  const EDIT = checkAuthority('config-statements-edit'); // 编辑按钮
  const DETAIL = checkAuthority('config-statements-detail'); // 详情按钮
  const SUBMIT = checkAuthority('config-statements-submit'); // 提交按钮
  return (
    <div className="statementsManage">
      {amisRender(
        {
          type: 'page',
          id: 'statementsManage_id',
          data: { ADD, EDIT, DETAIL, SUBMIT },
          body: [
            {
              id: 'crud_id',
              type: 'crud',
              className: ' pm-crud',
              updateAllRows: true,
              columnsTogglable: false,
              primaryField: 'settleAccountCode',
              keepItemSelectionOnPageChange: true,
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/fee/finalStatement/page',
                method: 'post',
                data: {
                  supplierType: '${supplierType}',
                  businessItem: '${businessItem}',
                  supplierCode: '${supplierCode}',
                  supplierShortName: '${supplierShortName}',
                  feeName: '${feeName}',
                  settleAccountCode: '${settleAccountCode}',
                  status: '${status}',
                  settleBeginTime: "${date1 ? SPLIT(date1,',')[0] : ''}",
                  settleEndTime: "${date1 ? SPLIT(date1,',')[1] : ''}",
                  minSettleGenerateTime:
                    "${date2 ? SPLIT(date2,',')[0] + ' 00:00:00': ''}",
                  maxSettleGenerateTime:
                    "${date2 ? SPLIT(date2,',')[1] + ' 23:59:59': ''}",
                  minStatementTime:
                    "${date3 ? SPLIT(date3,',')[0] + ' 00:00:00': ''}",
                  maxStatementTime:
                    "${date3 ? SPLIT(date3,',')[1] + ' 23:59:59': ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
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
                  const newList = res?.data?.list.map((item) => {
                    return {
                      ...item,
                      period: `${item.settleBeginTime} ~ ${item.settleEndTime}`,
                    };
                  });
                  return {
                    data: {
                      items: newList,
                      total: res?.data?.total,
                      extraField: res?.data?.extraField,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              topToolbar: [
                {
                  visibleOn: '${ADD}',
                  align: 'right',
                  type: 'button',
                  label: '新增',
                  level: 'primary',
                  onClick: () => {
                    window._qk_openUrl(
                      `${window.location.origin}/collectionui/#/statementsManage/add`,
                    );
                  },
                },
              ],
              onEvent: {
                selectedChange: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'statementsManage_id',
                      args: {
                        value: {
                          selectedData: '${event.data.newItems}',
                        },
                      },
                    },
                  ],
                },
              },
              filter: Form(),
              headerToolbar: ['bulkActions'],
              bulkActions: [
                {
                  visibleOn: '${SUBMIT}',
                  tooltipPlacement: 'top',
                  disabledOn: '${selectedData|tjBtn}',
                  disabledTip: '请选择【待结算】状态结算单发起结算！',
                  type: 'button',
                  level: 'primary',
                  label: '提交',
                  actionType: 'dialog',
                  dialog: submitStatementModal,
                },
              ],
              footerToolbar: [
                {
                  type: 'tpl',
                  align: 'left',
                  tpl: '总结算单金额：<strong>${extraField.settleAmountSum}</strong>（元）',
                  toolbarClassName: 'pm-flex-1 pm-panel-px',
                },
                {
                  type: 'pagination',
                  layout: 'total,pager,perPage,go',
                  mode: 'normal',
                  showPageInput: true,
                  disabled: false,
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              columns: Table({}),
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

export default Authorized.useAuthority('/collectionui/#/statementsManage')(
  StatementsManage,
);
