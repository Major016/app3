/* eslint-disable */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { Authorized } from '@dataseed/pro-components';

import { queryConstantConfig } from '@/service/rewardPunishmentService';
import {
  constantConfigQueryConstantConfig,
  queueObjectList,
} from '@/service/targetManageService/index.js';

import { Modal, PageForm, PageTable } from './components/pageJson';

const TargetManage = (props) => {
  const { env } = useOutletContext();

  const { checkAuthority } = props;

  const ADD = checkAuthority('config-target-add'); // 新增按钮
  const EDIT = checkAuthority('config-target-edit'); // 编辑按钮
  const LOOK = checkAuthority('config-target-look'); // 查看按钮
  const COPY = checkAuthority('config-target-copy'); // 复制按钮

  const [sceneOptions, setSceneOptions] = useState([]);
  const [queueData, setQueueData] = useState([]);
  const [queueValue, setQueueValue] = useState('');
  const [jlbOps, setJlbOps] = useState([]);
  const [jlbValue, setJlbValue] = useState([]);
  /**
   * 绩效标识枚举值
   */
  const [specialTagOps, setSpecialTagOps] = useState([]);
  /**
   * 绩效标识枚举值的key
   */
  const [specialTagValue, setSpecialTagValue] = useState([]);

  useEffect(() => {
    getSelectOptions();
    // reqQueueList();
    // reqConstantConfigQueryConstantConfig();
    // getSpecialTagOps();
  }, []);

  const reqConstantConfigQueryConstantConfig = async () => {
    const res = await constantConfigQueryConstantConfig({ paramCode: 'jlb' });
    if (res.code === 200 && Array.isArray(res?.data)) {
      const data = handleOptions(res.data);
      setJlbOps(data);
      setJlbValue(data?.map((v) => v?.value)?.join());
    }
  };

  /**
   * 获取绩效标识枚举值
   */
  const getSpecialTagOps = async () => {
    const res = await constantConfigQueryConstantConfig({ paramCode: 'spTag' });
    if (res.code === 200 && Array.isArray(res?.data)) {
      /**
       * 将接口返回数据格式化为select组件所需数据结构，
       * 并将value筛选出来，用以全选时，数据映射使用
       */
      const data = handleOptions(res.data);
      setSpecialTagOps(data);
      setSpecialTagValue(data?.map((v) => v?.value)?.join());
    }
  };

  const reqQueueList = async () => {
    const res = await queueObjectList();
    if (res.code === 200 && res?.data?.queueList?.length) {
      const list = res?.data?.queueList.map((item) => {
        return {
          label: item.queueName,
          value: item.queueCode,
        };
      });
      setQueueData(list);
      setQueueValue(list?.map((v) => v?.value)?.join());
    }
  };

  const getSelectOptions = async () => {
    const res = await queryConstantConfig({ paramCode: 'useScene' });
    setSceneOptions(handleOptions(res.data));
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

  registerFilter('indexNameEcho', (value) => {
    if (value.includes("'")) {
      return '';
    } else {
      return value;
    }
  });

  return (
    <div className="targetManage">
      {amisRender(
        {
          id: 'targetManageId',
          type: 'page',
          data: {
            ADD,
            EDIT,
            LOOK,
            COPY,
            modalTitle: 'add',
            queueData,
            queueValue,
            // jlbOps,
            // jlbValue,
            // specialTagOps,
            // specialTagValue,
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
                url: '/collectionmeasure/indexinfo/list',
                method: 'post',
                data: {
                  scene: '${sceneForm}',
                  indexSource: '${indexSourceForm}',
                  indexType: '${indexTypeForm}',
                  indexName: '${indexNameForm}',
                  indexCode: '${indexCodeForm}',
                  status: '${statusForm}',
                  tenantCode: '${tenantCodeForm}',
                  pageNum: '${page}',
                  pageSize: '${perPage}',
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
              filter: PageForm({ sceneOptions }),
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
                          componentId: 'targetManageId',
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
                    apiUrl: '/collectionmeasure/indexinfo/add',
                    method: 'post',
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
              columns: PageTable({ sceneOptions }),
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

export default Authorized.useAuthority('/collectionui/#/targetManage')(
  TargetManage,
);
