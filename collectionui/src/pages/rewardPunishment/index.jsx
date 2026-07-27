/* eslint-disable */
import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { Button } from 'antd';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';
import './index.less';

import { queryConstantConfig } from '../../service/rewardPunishmentService/index';
import { Form, Modal, Table } from './components/pageJson';

const RewardPunishment = (props) => {
  const { env } = useOutletContext();

  const { checkAuthority } = props;

  const ADD = checkAuthority('config-rewardPunishment-add'); // 新增按钮
  const DEL = checkAuthority('config-rewardPunishment-del'); // 删除按钮
  const EDIT = checkAuthority('config-rewardPunishment-edit'); // 编辑按钮
  const INPORT = checkAuthority('config-rewardPunishment-import'); // 导入按钮
  const [typeOptions, setTypeOptions] = useState([]);

  useEffect(() => {
    getTypeOptions();
  }, []);

  const getTypeOptions = async () => {
    const res = await queryConstantConfig({ paramCode: 'jlkfcllx' });
    const list = res?.data.map((item) => {
      return {
        label: item.paramName,
        value: item.paramCode,
      };
    });
    setTypeOptions(list);
  };

  return (
    <div className="rewardPunishment">
      {amisRender(
        {
          type: 'page',
          data: {
            typeOptions,
            ADD,
            DEL,
            EDIT,
            INPORT,
          },
          body: [
            {
              id: 'rewardPunishmentid',
              type: 'crud',
              updateAllRows: true,
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/behavior/list',
                method: 'get',
                data: {
                  dealDate: '${dealDate}',
                  realName: '${realName}',
                  employeeNo: '${employeeNo}',
                  tenantCode: '${tenantCode}',
                  pageNum: '${page}',
                  pageSize: '${perPage}',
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
                    msg: res?.message,
                  };
                },
              },
              filter: Form(),
              headerToolbar: [
                'bulkActions',
                {
                  visibleOn: '${ADD}',
                  label: '新增',
                  level: 'primary',
                  type: 'button',
                  actionType: 'dialog',
                  dialog: Modal({
                    modalTitle: '新增',
                    apiUrl: '/collectionmeasure/behavior/add',
                  }),
                },
                {
                  visibleOn: '${INPORT}',
                  label: '导入',
                  level: 'primary',
                  type: 'button',
                  actionType: 'dialog',
                  dialog: {
                    title: '导入',
                    body: [
                      {
                        type: 'flex',
                        alignItems: 'center',
                        items: [
                          {
                            style: {
                              margin: 0,
                            },
                            type: 'input-file',
                            name: 'file',
                            accept: '.xlsx',
                            receiver: {
                              url: '/collectionmeasure/behavior/import',
                              method: 'post',
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  status: status === 200 ? 0 : status,
                                  msg: res?.message,
                                  data: {},
                                };
                              },
                            },
                          },
                          {
                            name: 'mycustom',
                            children: () => (
                              <Button
                                type="link"
                                onClick={() => {
                                  window._qk_openUrl(
                                    `${location.origin}/collectionmeasure/behavior/download/奖惩导入模板.xlsx`,
                                  );
                                }}
                              >
                                下载导入模版
                              </Button>
                            ),
                          },
                        ],
                      },
                    ],
                    actions: [
                      {
                        type: 'button',
                        actionType: 'cancel',
                        label: '取消',
                      },
                    ],
                    onEvent: {
                      cancel: {
                        actions: [
                          {
                            actionType: 'reload',
                            componentId: 'rewardPunishmentid',
                          },
                        ],
                      },
                    },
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
              bulkActions: [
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
                        url: '/collectionmeasure/behavior/batchDelete',
                        method: 'post',
                        data: {
                          ids: "${SPLIT(ids,',')}",
                        },
                        adaptor: (payload, res) => {
                          const status = Number(res?.code);

                          return {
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
                    },
                  },
                },
              ],
              columns: Table({ typeOptions }),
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

export default Authorized.useAuthority('/collectionui/#/rewardPunishment')(
  RewardPunishment,
);
