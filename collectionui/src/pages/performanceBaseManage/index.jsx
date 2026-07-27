/* eslint-disable */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { useOutletContext } from 'umi';

import { Form, Modal, Table } from './components/pageJson';

const PerformanceBaseManage = (props) => {
  const { env } = useOutletContext();

  const { checkAuthority } = props;

  const ADD = checkAuthority('config-batch-add'); // 新增按钮
  const DEL = checkAuthority('config-batch-delete'); // 删除按钮
  const EDIT = checkAuthority('config-batch-edit'); // 编辑按钮
  const LOOK = checkAuthority('config-look'); // 查看按钮

  return (
    <div className="performanceBaseManage">
      {amisRender(
        {
          type: 'page',
          data: {
            ADD,
            DEL,
            EDIT,
            LOOK,
          },
          body: [
            {
              id: 'performanceBaseManageId',
              type: 'crud',
              updateAllRows: true,
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/performanceBase/list',
                method: 'get',
                data: {
                  difficultyDegree: '${difficultyDegree}',
                  queueName: '${queueName}',
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                  tenantCode: '${tenantCode}',
                },
                requestAdaptor(api) {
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
                      count: res?.data?.total,
                      total: res?.data?.total,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.data?.message,
                  };
                },
              },
              filter: Form(),
              headerToolbar: [
                {
                  visibleOn: '${ADD}',
                  label: '批量新增',
                  level: 'primary',
                  type: 'button',
                  actionType: 'dialog',
                  dialog: Modal({
                    modalTitle: '新增',
                    apiUrl: '/collectionmeasure/performanceBase/batchAdd',
                  }),
                },
                'bulkActions',
              ],
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              bulkActions: [
                {
                  visibleOn: '${EDIT}',
                  label: '批量编辑',
                  level: 'primary',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (ins, doAction, event, action) => {
                            const selectedItems = event.data.selectedItems;
                            const itemOne =
                              selectedItems && selectedItems.length > 0
                                ? selectedItems[0]?.tenantCode
                                : undefined;
                            const notCanClick = selectedItems.some(
                              (item) => item.tenantCode !== itemOne,
                            );
                            if (notCanClick) {
                              // 不能点击 toast提示
                              doAction({
                                actionType: 'toast',
                                args: {
                                  msg: '请选择同一业务线的数据',
                                  msgType: 'error',
                                },
                              });
                            } else {
                              doAction({
                                actionType: 'dialog',
                                dialog: Modal({
                                  modalTitle: '编辑',
                                  apiUrl:
                                    '/collectionmeasure/performanceBase/batchUpdate',
                                }),
                              });
                            }
                          },
                        },
                      ],
                    },
                  },
                },
                {
                  visibleOn: '${DEL}',
                  label: '批量删除',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: {
                    title: '批量删除',
                    body: {
                      type: 'form',
                      api: {
                        url: '/collectionmeasure/performanceBase/batchDelete',
                        method: 'post',
                        data: {
                          ids: "${SPLIT(ids,',')}",
                        },
                        requestAdaptor(api) {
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
                            },
                            status: status === 200 ? 0 : status,
                            msg: res?.message,
                          };
                        },
                      },
                      body: [
                        {
                          type: 'tpl',
                          tpl: '您确认要删除该数据吗?',
                        },
                      ],
                      onEvent: {
                        submitSucc: {
                          actions: [
                            {
                              actionType: 'reload',
                              componentId: 'queueNameSearchSelectId',
                            },
                          ],
                        },
                      },
                    },
                  },
                },
              ],
              columns: Table(),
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

export default Authorized.useAuthority('/collectionui/#/performanceBaseManage')(
  PerformanceBaseManage,
);
