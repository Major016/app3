/* eslint-disable */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { useOutletContext } from 'umi';

import { Form, Modal, Table } from './components/pageJson';

const FeeTypeManage = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;

  const ADD = checkAuthority('config-add'); // 新增按钮
  const EDIT = checkAuthority('config-edit'); // 编辑按钮

  return (
    <div className="feeTypeManage">
      {amisRender(
        {
          type: 'page',
          body: [
            {
              type: 'crud',
              updateAllRows: true,
              primaryField: 'feeCode',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/fee/feeType/page',
                method: 'post',
                data: {
                  supplierCode: '${supplierCode}',
                  supplierShortName: '${supplierShortName}',
                  supplierType: '${supplierType}',
                  feeName: '${feeName}',
                  feeCode: '${feeCode}',
                  billingMode: '${billingMode}',
                  minUpdatedTime:
                    "${updatedTime ? SPLIT(updatedTime,',')[0] + ' 00:00:00': ''}",
                  maxUpdatedTime:
                    "${updatedTime ? SPLIT(updatedTime,',')[1] + ' 23:59:59': ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    data: {
                      items: res?.data?.list,
                      total: res?.data?.total,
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
                  dialog: Modal(),
                },
              ],
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              bulkActions: [],
              columns: Table({}),
            },
          ],
        },
        {
          data: {
            ADD,
            EDIT,
          },
        },
        env,
      )}
    </div>
  );
};

export default Authorized.useAuthority('/collectionui/#/feeTypeManage')(
  FeeTypeManage,
);
