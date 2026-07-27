/* eslint-disable */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { history, useOutletContext } from 'umi';

import { Authorized } from '@dataseed/pro-components';

import { Form, Table } from './components/pageJson';

const SupplierManage = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;

  const ADD = checkAuthority('config-add'); // 新增按钮
  const EDIT = checkAuthority('config-edit'); // 编辑按钮
  const LOOK = checkAuthority('config-look'); // 查看按钮

  return (
    <div className="supplierManage">
      {amisRender(
        {
          type: 'page',
          body: [
            {
              type: 'crud',
              updateAllRows: true,
              primaryField: 'supplierCode',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/fee/supplier/page',
                method: 'post',
                data: {
                  supplierFullName: '${supplierFullName}',
                  supplierShortName: '${supplierShortName}',
                  supplierType: '${supplierType}',
                  supplierStatus: '${supplierStatus}',
                  minRegisteredCapital: '${registeredCapital.min}',
                  maxRegisteredCapital: '${registeredCapital.max}',
                  minAdmissionDate:
                    "${admissionDate ? SPLIT(admissionDate,',')[0] + ' 00:00:00': ''}",
                  maxAdmissionDate:
                    "${admissionDate ? SPLIT(admissionDate,',')[1] + ' 23:59:59': ''}",
                  staff: '${staff}',
                  updatedBy: '${updatedBy}',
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
                  onClick: (e, data) => {
                    history.push(`/supplierManage/action?type=add`);
                  },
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
            LOOK,
          },
        },
        env,
      )}
    </div>
  );
};

export default Authorized.useAuthority('/collectionui/#/supplierManage')(
  SupplierManage,
);
