/* eslint-disable */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { Button, message } from 'antd';
import { useCallback, useState } from 'react';
import { useOutletContext } from 'umi';

import {
  comparisonAdd,
  comparisonEdit,
} from '@/service/compatableManageService';

import CompatableModal, {
  PageForm,
  PageTable,
} from './components/pageJson.jsx';

const CompatableManage = (props) => {
  const { env } = useOutletContext();

  const { checkAuthority } = props;

  const ADD = checkAuthority('config-compatable-add'); // 新增按钮
  const DEL = checkAuthority('config-compatable-del'); // 删除按钮
  const EDIT = checkAuthority('config-compatable-edit'); // 编辑按钮
  const LOOK = checkAuthority('config-compatable-look'); // 查看按钮
  const COPY = checkAuthority('config-compatable-copy'); // 复制按钮

  const [compatableModalVisible, setCompatableModalVisible] = useState(false);
  const [echoData, setEchoData] = useState({});
  const [titleType, setTitleType] = useState('ADD'); // ADD EDIT DEL COPY
  const [comparisonCode, setComparisonCode] = useState('');
  const [reloadList, setreloadList] = useState('');

  const listComparisonAdd = useCallback(async (params) => {
    try {
      const Key = (Math.random() + new Date().getTime())
        .toString(32)
        .slice(0, 8);
      const res = await comparisonAdd({ ...params });
      if (res.code === 200) {
        message.success(res.message);
        setreloadList(Key);
        handleClickCancel();
      }
    } catch (error) {
      message.error(error.message);
    }
  }, []);

  const listComparisonEdit = useCallback(async (params) => {
    try {
      const Key = (Math.random() + new Date().getTime())
        .toString(32)
        .slice(0, 8);
      const res = await comparisonEdit({ ...params });
      if (res.code === 200) {
        message.success(res.message);
        setreloadList(Key);
        handleClickCancel();
      }
    } catch (error) {
      message.error(error.message);
    }
  }, []);

  const handleClickAdd = useCallback(() => {
    setComparisonCode('');
    setTitleType('ADD');
    setCompatableModalVisible(true);
    setEchoData({});
  }, []);

  const handleClickEdit = useCallback((editdata, Code) => {
    setComparisonCode(Code);
    setTitleType('EDIT');
    setEchoData(editdata);
    setCompatableModalVisible(true);
  }, []);

  const handleClickCopy = useCallback((editdata, Code) => {
    setComparisonCode(Code);
    setTitleType('COPY');
    setEchoData(editdata);
    setCompatableModalVisible(true);
  }, []);

  const handleClickLook = useCallback((editdata, Code) => {
    setComparisonCode(Code);
    setTitleType('LOOK');
    setEchoData(editdata);
    setCompatableModalVisible(true);
  }, []);

  const handleClickOk = useCallback(
    (modalValues, coefficientData) => {
      const ratios = coefficientData.map((item) => {
        return {
          ...item,
          isAll: item.key === 'default' ? item.isAll : undefined,
          details:
            item?.details && item?.details?.length !== 0
              ? item.details
              : undefined,
        };
      });

      const tenantCode = modalValues.tenantCode;
      const comparisonName = modalValues.comparisonName;
      const tenantCodeOptions = modalValues?.tenantCodeOptions || [];
      const tenantOptions = tenantCodeOptions.map((item) => {
        return {
          label: item.label + '_',
          value: item.value,
        };
      });
      const isInTenant = tenantOptions.map((item) => item.label);
      const tenantMap = tenantOptions.reduce((acc, item) => {
        acc[item.value] = item.label;
        return acc;
      }, {});
      const isHas = isInTenant.some((item) => comparisonName.startsWith(item));
      const comparisonNameParam =
        comparisonName && isHas
          ? comparisonName
          : tenantMap[tenantCode] + comparisonName;
      const isArr = ratios.some((v) => v.details === undefined);
      if (isArr) return message.error('系数详情存在为空情况');

      const params = {
        comparisonCode,
        ...modalValues,
        ratios,
        comparisonName: comparisonNameParam,
      };

      switch (titleType) {
        case 'ADD':
          listComparisonAdd(params);
          break;
        case 'EDIT':
          listComparisonEdit(params);
          break;
        case 'COPY':
          listComparisonAdd(params);
          break;
        default:
          break;
      }
    },
    [titleType, comparisonCode],
  );

  const handleClickCancel = useCallback(() => {
    setCompatableModalVisible(false);
  }, []);

  return (
    <div className="compatableManage">
      {amisRender(
        {
          type: 'page',
          id: 'pageID',
          data: {
            reloadList,
            ADD,
            DEL,
            EDIT,
            LOOK,
            COPY,
          },
          body: [
            {
              type: 'crud',
              updateAllRows: true,
              primaryField: 'comparisonCode',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/comparison/list?reloadList=${reloadList}',
                method: 'get',
                data: {
                  comparisonName: '${comparisonName}',
                  tenantCode: '${tenantCode}',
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
              topToolbar: [
                {
                  visibleOn: '${ADD}',
                  name: 'buttonAdd',
                  children: () => {
                    return (
                      <Button type="primary" onClick={handleClickAdd}>
                        新增
                      </Button>
                    );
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
              filter: PageForm(),
              columns: PageTable({
                compatableModalVisible,
                handleClickEdit,
                handleClickCancel,
                handleClickCopy,
                handleClickLook,
              }),
            },
            {
              name: 'CompatableModal',
              children: () => {
                return (
                  <>
                    {compatableModalVisible ? (
                      <CompatableModal
                        titleType={titleType}
                        echoData={echoData}
                        compatableModalVisible={compatableModalVisible}
                        handleClickOk={handleClickOk}
                        handleClickCancel={handleClickCancel}
                      />
                    ) : null}
                  </>
                );
              },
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

export default Authorized.useAuthority('/collectionui/#/compatableManage')(
  CompatableManage,
);
