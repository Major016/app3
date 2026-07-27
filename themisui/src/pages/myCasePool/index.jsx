import './index.less';

import { registerFilter, render as amisRender, toast } from '@dataseed/amis';
import { message } from 'antd';
import { useState } from 'react';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { myCaseExport, packageCaseMaterial } from '@/services/myCasePool';
import { removeEmptyValues } from '@/utils';
import { fileDownload } from '@/utils/fileDownload';

import caseApplyModal from './components/caseApplyModal';
import caseProgressImportModal from './components/caseProgressImportModal';
import manualAssignModal from './components/manualAssignModal';
import { Form, Table } from './components/pageJson';

const MyCasePool = () => {
  const { env } = useOutletContext();
  // 1176 手动分配
  // 1174:材料打包下载
  const checkAuth = useAuth();
  /**
   * 权限控制
   * LOOK 查看  814
   * EXPORT 导出  815
   * CASE_APPLY 留案申请  857
   * CASE_PROGRESS_IMPORT 案件进展导入  858
   * NEGOTIATE_REPAYMENT 协商还款  859
   * MATERIAL_DOWNLOAD 材料打包下载  1174
   * MANUAL_ALLOCATION  手动分配  1176
   */
  const [
    LOOK,
    EXPORT,
    CASE_APPLY,
    CASE_PROGRESS_IMPORT,
    NEGOTIATE_REPAYMENT,
    MANUAL_ALLOCATION,
    MATERIAL_DOWNLOAD,
  ] = checkAuth([814, 815, 857, 858, 859, 1176, 1174]);

  const [formValue, setFormValue] = useState({});

  const requestCaseExport = async (value) => {
    const params = {
      ...value,
      mode: 'my',
    };
    for (const item in params) {
      if (params[item] === '' || !params[item]) {
        params[item] = undefined;
      }
    }
    try {
      const res = await myCaseExport({ ...params });
      fileDownload(res);
    } catch (error) {
      console.log('error', error);
      message.error('导出失败！');
    }
  };

  /**
   * @description: 案件材料打包
   * @param {*} params 筛选条件
   * @return {*}
   */
  const packageMaterial = async (params) => {
    try {
      // 校验：批次号必填
      if (!params.batchNo) {
        toast.error('批次号为必填项，请填写批次号后重试');
        return;
      }

      // 调用打包接口
      await packageCaseMaterial(params);

      toast.success(
        '案件材料打包中，请稍后前往【综合管理——证据材料下载】进行下载',
      );
    } catch (error) {
      console.log(error);
      toast.error(error?.message || '材料打包下载失败！');
    }
  };

  registerFilter('caseApplyDisabledOn', (value) => {
    if (
      (value?.batchNo !== undefined && value?.batchNo !== '') ||
      (value?.orderNo !== undefined && value?.orderNo !== '') ||
      (value?.uid !== undefined && value?.uid !== '') ||
      (value?.customerName !== undefined && value?.customerName !== '') ||
      (value?.caseProcess !== undefined && value?.caseProcess !== '') ||
      (value?.companyShortName !== undefined &&
        value?.companyShortName !== '') ||
      (value?.operatorName !== undefined && value?.operatorName !== '') ||
      (value?.allotStatus !== undefined && value?.allotStatus !== '') ||
      (value?.allotStartDate !== undefined && value?.allotStartDate !== '') ||
      (value?.allotEndDate !== undefined && value?.allotEndDate !== '') ||
      (value?.caseStatus !== undefined && value?.caseStatus !== '') ||
      (value?.transferSubject !== undefined && value?.transferSubject !== '') ||
      (value?.entrustStartTime !== undefined &&
        value?.entrustStartTime !== '') ||
      (value?.entrustEndTime !== undefined && value?.entrustEndTime !== '')
    ) {
      return false;
    } else {
      return true;
    }
  });

  // 手动分配按钮禁用逻辑：仅当批次号为空时禁用按钮
  registerFilter('manualAssignDisabledOn', (value) => {
    return !value?.batchNo;
  });

  return (
    <div className="myCasePool">
      {amisRender(
        {
          id: 'myCasePool_ID',
          type: 'page',
          data: {
            LOOK,
            EXPORT,
            CASE_APPLY,
            CASE_PROGRESS_IMPORT,
            NEGOTIATE_REPAYMENT,
            MANUAL_ALLOCATION,
            MATERIAL_DOWNLOAD,
            selectedOrderNo: [],
          },
          body: [
            {
              id: 'myCasePool_crud_id',
              type: 'crud',
              primaryField: 'orderNo',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              headerToolbar: [
                {
                  disabledOn: '${formCaseApplyValue|caseApplyDisabledOn}',
                  visibleOn: '${CASE_APPLY}',
                  type: 'button',
                  align: 'right',
                  label: '留案申请',
                  level: 'primary',
                  actionType: 'ajax',
                  api: {
                    url: '${window:CONTEXT_PATH}case/my/leave/count',
                    method: 'post',
                    data: {
                      ...formValue,
                    },
                    requestAdaptor(api) {
                      for (const item in api.data) {
                        if (api.data[item] === '' || !api.data[item]) {
                          api.data[item] = undefined;
                        }
                      }
                      return {
                        ...api,
                        data: { ...api.data },
                      };
                    },
                  },
                  feedback: caseApplyModal,
                },
                {
                  visibleOn: '${EXPORT}',
                  align: 'right',
                  type: 'button',
                  label: '导出',
                  level: 'primary',
                  onClick: (e, data) => {
                    requestCaseExport(formValue);
                  },
                },
                {
                  visibleOn: '${CASE_PROGRESS_IMPORT}',
                  align: 'right',
                  type: 'button',
                  label: '案件进展导入',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: caseProgressImportModal,
                },
                // 手动分配按钮：当批次号为空时禁用
                {
                  align: 'right',
                  type: 'button',
                  label: '手动分配',
                  visibleOn: '${MANUAL_ALLOCATION}',
                  level: 'primary',
                  disabledOn: '${formCaseApplyValue|manualAssignDisabledOn}',
                  disabledTip: '批次号为空',
                  actionType: 'ajax',
                  api: {
                    url: '${window:CONTEXT_PATH}case/my/allot/count',
                    method: 'post',
                    data: {
                      ...formValue,
                    },
                    requestAdaptor(api) {
                      return {
                        ...api,
                        data: removeEmptyValues(api?.data || {}),
                      };
                    },
                  },
                  feedback: manualAssignModal(formValue),
                },
                {
                  align: 'right',
                  type: 'button',
                  label: '材料打包下载',
                  level: 'primary',
                  visibleOn: '${MATERIAL_DOWNLOAD}',
                  onClick: () => {
                    packageMaterial(formValue);
                  },
                },
                'bulkActions',
              ],
              bulkActions: [],
              api: {
                url: '${window:CONTEXT_PATH}case/list/my',
                method: 'post',
                data: {
                  batchNo: '${batchNo1}',
                  orderNo: '${orderNo}',
                  uids: '${uids}',
                  customerName: '${customerName}',
                  caseStatus: '${caseStatus}',
                  caseProcess: '${caseProcess}',
                  companyShortName: '${companyShortName}',
                  operatorName: '${operatorName}',
                  allotStatus: '${allotStatus}',
                  allotStartDate: "${allotDate ? SPLIT(allotDate,',')[0] : ''}",
                  allotEndDate: "${allotDate ? SPLIT(allotDate,',')[1] : ''}",
                  transferSubject: '${transferSubject}',
                  entrustStartTime: "${date ? SPLIT(date,',')[0] : ''}",
                  entrustEndTime: "${date ? SPLIT(date,',')[1] : ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                requestAdaptor(api) {
                  const { uids } = api.data;
                  if (uids) {
                    api.data.uid = uids.split('\n').map((i) => i?.trim());
                  }
                  delete api.data.uids;
                  for (const item in api.data) {
                    if (api.data[item] === '' || !api.data[item]) {
                      api.data[item] = undefined;
                    }
                  }
                  setFormValue({ ...formValue });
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
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              filter: Form({ formValue, setFormValue }),
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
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

export default MyCasePool;
