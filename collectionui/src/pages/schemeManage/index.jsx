/* eslint-disable */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { queryConstantConfig } from '@/service/rewardPunishmentService';

import { Form, Modal, Table } from './components/pageJson';

const ProjectManage = (props) => {
  const { env } = useOutletContext();

  const [jobTagOptions, setJobTagOptions] = useState([]);
  const [sceneOptions, setSceneOptions] = useState([]);

  const { checkAuthority } = props;

  const DEL = checkAuthority('config-scheme-del'); // 删除按钮
  const ADD = checkAuthority('config-scheme-add'); // 新增按钮
  const EDIT = checkAuthority('config-scheme-edit'); // 编辑按钮
  const LOOK = checkAuthority('config-scheme-look'); // 查看按钮
  const COPY = checkAuthority('config-scheme-copy'); // 复制按钮
  const TRYRUN = checkAuthority('config-scheme-tryrun'); // 试用运行按钮
  const REALRUN = checkAuthority('config-scheme-realrun'); // 正式运行按钮

  useEffect(() => {
    getSelectOptions();
    getJobTagOptions();
  }, []);

  const getSelectOptions = async () => {
    const res = await queryConstantConfig({ paramCode: 'useScene' });
    setSceneOptions(handleOptions(res.data));
  };

  const getJobTagOptions = async () => {
    const res = await queryConstantConfig({ paramCode: 'jlb' });
    setJobTagOptions(handleOptions(res.data));
  };

  const handleOptions = (data) => {
    const list = data.map((item) => {
      return {
        label: item.paramName,
        value: item.paramCode,
      };
    });
    return list;
  };

  registerFilter('sendmailBtn', (value) => {
    if (value !== undefined) {
      const isShow = value?.every((v) => v.status === 'SUCCESS');
      return !isShow;
    }
    return true;
  });

  return (
    <div className="schemeManage">
      {amisRender(
        {
          type: 'page',
          id: 'schemeManageId',
          data: {
            DEL,
            ADD,
            EDIT,
            LOOK,
            COPY,
            TRYRUN,
            REALRUN,
            modalTitle: 'add',
          },
          body: [
            {
              type: 'crud',
              primaryField: 'id',
              updateAllRows: true,
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/plan/list',
                method: 'post',
                data: {
                  planName: '${planNameForm}',
                  scene: '${sceneForm}',
                  status: '${statusForm}',
                  tenantCode: '${tenantCodeForm}',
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
              topToolbar: [
                {
                  visibleOn: '${ADD}',
                  label: '新增',
                  level: 'primary',
                  type: 'button',
                  actionType: 'dialog',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'setValue',
                          componentId: 'schemeManageId',
                          args: {
                            value: {
                              modalTitle: 'add',
                            },
                          },
                        },
                      ],
                    },
                  },
                  dialog: Modal({
                    modalTitle: '新增',
                    apiUrl: '/collectionmeasure/plan/add',
                  }),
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
              columns: Table({ sceneOptions, jobTagOptions }),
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

export default Authorized.useAuthority('/collectionui/#/schemeManage')(
  ProjectManage,
);
