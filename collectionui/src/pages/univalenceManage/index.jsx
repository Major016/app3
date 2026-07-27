/* eslint-disable */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { Authorized } from '@dataseed/pro-components';
import importModal from './components/importModal';
import { Form, Modal, Table } from './components/pageJson';

const UnivalenceManage = (props) => {
  const { checkAuthority } = props;
  const { env } = useOutletContext();

  const ADD = checkAuthority('config-univalence-add'); // 新增按钮
  const EDIT = checkAuthority('config-univalence-edit'); // 编辑按钮
  const IMPORT = checkAuthority('config-univalence-import'); // 导入按钮

  return (
    <div className="univalenceManage">
      {amisRender(
        {
          type: 'page',
          data: {
            ADD,
            EDIT,
            IMPORT,
          },
          body: [
            {
              id: 'univalenceManage_crud_id',
              type: 'crud',
              updateAllRows: true,
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/fee/price/page',
                method: 'post',
                data: {
                  supplierType: '${supplierType}',
                  supplierCode: '${supplierCode}',
                  supplierShortName: '${supplierShortName}',
                  feeName: '${feeName}',
                  status: '${status}',
                  minEffectiveTime: "${date1 ? SPLIT(date1,',')[0] : ''}",
                  maxEffectiveTime: "${date1 ? SPLIT(date1,',')[1] : ''}",
                  minInvainTime: "${date2 ? SPLIT(date2,',')[0] : ''}",
                  maxInvainTime: "${date2 ? SPLIT(date2,',')[1] : ''}",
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
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              topToolbar: [
                {
                  visibleOn: '${ADD}',
                  type: 'button',
                  label: '新增',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: Modal({
                    apiUrl: '/collectionmeasure/fee/price/add',
                    modalTitle: '新增单价',
                    method: 'post',
                  }),
                },
                {
                  style: {
                    marginLeft: 10,
                  },
                  visibleOn: '${IMPORT}',
                  type: 'button',
                  label: '导入',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: importModal,
                },
              ],
              filter: Form(),
              headerToolbar: [],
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
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default Authorized.useAuthority('/collectionui/#/univalenceManage')(
  UnivalenceManage,
);
