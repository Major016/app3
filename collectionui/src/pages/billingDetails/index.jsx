/* eslint-disable */
import '@dataseed/amis/lib/themes/antd.css';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { getBasicListSchemaV2 } from '@dataseed/amis-utils';
import { Authorized } from '@dataseed/pro-components';
import { useOutletContext } from 'umi';

import { feeCheckPage } from '@/service/billingDetailsService';

import { Form, Modal, Table } from './components/pageJson';

const BillingDetails = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;
  // 账单详情-新增按钮
  const ADD = checkAuthority('config-billingdetails-add');
  // 账单详情-编辑按钮
  const EDIT = checkAuthority('config-billingdetails-edit');
  // 账单详情-取消按钮
  const CANCELLATION = checkAuthority('config-billingdetails-cancellation');

  registerFilter('isShowValue', (value) => {
    const url = location.href;
    if (url.includes('statementAccountCode')) {
      return '';
    } else if (value === 'status') {
      return '1';
    } else if (value === 'date1') {
      const nowTimes = new Date(Date.now());
      const oldTimes = new Date(new Date().setDate(new Date().getDate() - 6));

      const getDate = (time, state) => {
        if (time) {
          const val = new Date(time);
          const Y = val.getFullYear();
          const M =
            val.getMonth() + 1 < 10
              ? `0${val.getMonth() + 1}`
              : val.getMonth() + 1;
          const D = val.getDate() < 10 ? `0${val.getDate()}` : val.getDate();
          return state === 'old' ? `${Y}-${M}-${D}` : `${Y}-${M}-${D}`;
        }
      };
      const oldDate = getDate(oldTimes, 'old');
      const nowDate = getDate(nowTimes, 'now');
      return [oldDate, nowDate];
    }
  });

  return (
    <div>
      {amisRender(
        {
          id: 'billingDetailsId',
          type: 'page',
          data: {
            ADD,
            EDIT,
            CANCELLATION,
          },
          body: [
            getBasicListSchemaV2({
              id: 'crud_list_id',
              autoFillHeight: { maxHeight: 800 },
              perPage: 20,
              api: {
                url: feeCheckPage,
                method: 'post',
                data: {
                  supplierType: '${supplierType}',
                  supplierCode: '${supplierCode}',
                  supplierShortName: '${supplierShortName}',
                  feeName: '${feeName}',
                  status: '${status}',
                  checkCode: '${checkCode}',
                  batchNo: '${batchNo}',
                  statementAccountCode: '${statementAccountCode}',
                  minBusinessTime:
                    "${date1 ? SPLIT(date1,',')[0] + ' 00:00:00': ''}",
                  maxBusinessTime:
                    "${date1 ? SPLIT(date1,',')[1] + ' 23:59:59': ''}",
                  minCheckUpdatedTime:
                    "${date2 ? SPLIT(date2,',')[0] + ' 00:00:00': ''}",
                  maxCheckUpdatedTime:
                    "${date2 ? SPLIT(date2,',')[1] + ' 23:59:59': ''}",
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
                  return {
                    data: {
                      items: res?.data?.list,
                      total: res?.data?.total,
                      extraField: res.data.extraField,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              filter: Form(),
              topToolbar: [
                {
                  visibleOn: '${ADD}',
                  type: 'button',
                  label: '新增',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: Modal('add'),
                },
              ],
              headerToolbar: [],
              footerToolbar: [
                {
                  type: 'tpl',
                  align: 'left',
                  tpl: '总计费数：<strong>${extraField.chargingNumSum}</strong>，总计费金额：<strong>${extraField.chargingAmountSum}</strong>（元），总账单金额：<strong>${extraField.checkAmountSum}</strong>（元）',
                  toolbarClassName: 'pm-flex-1 pm-panel-px',
                },
                {
                  type: 'pagination',
                  layout: 'total,pager,perPage,go',
                  mode: 'normal',
                  maxButtons: 4,
                  perPageAvailable: [20, 50, 100, 200],

                  showPageInput: true,
                  disabled: false,
                },
              ],
              bulkActions: [],
              columns: Table(),
            }),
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
/** eslint-disable-next-line */
export default Authorized.useAuthority('/collectionui/#/billingDetails')(
  BillingDetails,
);
