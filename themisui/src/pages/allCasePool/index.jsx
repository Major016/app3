/* eslint-disable  */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { message } from 'antd';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { fileDownload } from '@/utils/fileDownload';

import batchLabeling from './components/batchLabeling';
import batchRecycle from './components/batchRecycle';
import batchSendSms from './components/batchSendSms';
import { Form, Table } from './components/pageJson';
import { allCaseExport } from './service';

const AllCasePool = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();
  const query = new URLSearchParams(window.location.search);

  const [LOOK, EXPORT, SENDTEXT, BATCH_RECOVERY, MARKING] = checkAuth([
    829, 830, 851, 861, 888,
  ]);

  const [formValue, setFormValue] = useState({});

  useEffect(() => {
    if (query.get('batchNo_form')) {
      setFormValue({ batchNo: query.get('batchNo_form') });
    }
  }, query.get('batchNo_form'));

  const requestCaseExport = async (value) => {
    const params = {
      ...value,
      mode: 'all',
    };
    for (const item in params) {
      if (params[item] === '' || !params[item]) {
        params[item] = undefined;
      }
    }
    try {
      const res = await allCaseExport({ ...params });
      fileDownload(res);
    } catch (error) {
      console.log('error', error);
      message.error('导出失败！');
    }
  };

  registerFilter('batchRecycleDisabledOn', (value) => {
    if (
      (value?.tagStatus !== undefined && value?.tagStatus !== '') ||
      (value?.batchNo !== undefined && value?.batchNo !== '') ||
      (value?.orderNo !== undefined && value?.orderNo !== '') ||
      (value?.uid !== undefined && value?.uid !== '') ||
      (value?.customerName !== undefined && value?.customerName !== '') ||
      (value?.caseProcess !== undefined && value?.caseProcess !== '') ||
      (value?.companyShortName !== undefined &&
        value?.companyShortName !== '') ||
      (value?.caseStatus !== undefined && value?.caseStatus !== '') ||
      (value?.transferSubject !== undefined && value?.transferSubject !== '') ||
      (value?.entrustStartTime !== undefined &&
        value?.entrustStartTime !== '') ||
      (value?.entrustEndTime !== undefined && value?.entrustEndTime !== '') ||
      (value?.remarkLike !== undefined && value?.remarkLike !== '')
    ) {
      return false;
    } else {
      return true;
    }
  });

  return (
    <div className="allCasePool">
      {amisRender(
        {
          id: 'allCasePool_ID',
          type: 'page',
          data: {
            LOOK,
            EXPORT,
            SENDTEXT,
            BATCH_RECOVERY,
            MARKING,
            formBatchRecycleValue: {
              batchNo: query.get('batchNo_form')
                ? query.get('batchNo_form')
                : '',
            },
          },
          body: [
            {
              type: 'crud',
              primaryField: 'orderNo',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              headerToolbar: [
                'bulkActions',
                {
                  disabledOn: '${formBatchRecycleValue|batchRecycleDisabledOn}',
                  visibleOn: '${BATCH_RECOVERY}',
                  align: 'right',
                  type: 'button',
                  label: '案件回收',
                  level: 'primary',
                  actionType: 'ajax',
                  api: {
                    url: '${window:CONTEXT_PATH}case/all/manual/recycle/count',
                    method: 'post',
                    data: {
                      ...formValue,
                    },
                    adaptor: (payload, res) => {
                      const { data } = res;
                      const status = Number(res?.code);

                      if (data.lawsuitModeDesc === '债转诉讼') {
                        const list = data?.smsTemplates?.map((item) => {
                          return {
                            ...item,
                            smsTemplate: `${item.smsTemplateCode}（${item.smsTemplateName}）`,
                          };
                        });
                        data.smsTemplates = list;
                      }
                      return {
                        data: {
                          ...data,
                        },
                        status: status === HTTP_CODE.SUCCESS ? 0 : status,
                        msg:
                          status === HTTP_CODE.SUCCESS
                            ? undefined
                            : res?.message,
                      };
                    },
                  },
                  feedback: batchRecycle,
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
                  align: 'right',
                  disabledOn: '${formBatchRecycleValue|batchRecycleDisabledOn}',
                  visibleOn: '${MARKING}',
                  type: 'button',
                  label: '打标',
                  level: 'primary',
                  actionType: 'dialog',
                  actionType: 'ajax',
                  api: {
                    method: 'post',
                    url: '${window:CONTEXT_PATH}case/all/manual/tag/count',
                    data: {
                      ...formValue,
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      return {
                        status: status === HTTP_CODE.SUCCESS ? 0 : status,
                        msg: status === HTTP_CODE.SUCCESS ? '' : res?.message,
                        data: {
                          ...res.data,
                        },
                      };
                    },
                  },
                  feedback: batchLabeling,
                },
                {
                  align: 'right',
                  disabledOn: '${formBatchRecycleValue|batchRecycleDisabledOn}',
                  visibleOn: '${SENDTEXT}',
                  type: 'button',
                  label: '发送短信',
                  level: 'primary',
                  actionType: 'dialog',
                  actionType: 'ajax',
                  api: {
                    method: 'post',
                    url: '${window:CONTEXT_PATH}case/all/manual/sms/count',
                    data: {
                      ...formValue,
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      return {
                        status: status === HTTP_CODE.SUCCESS ? 0 : status,
                        msg: status === HTTP_CODE.SUCCESS ? '' : res?.message,
                        data: {
                          ...res.data,
                        },
                      };
                    },
                  },
                  feedback: batchSendSms,
                },
              ],
              bulkActions: [],
              api: {
                url: '${window:CONTEXT_PATH}case/list/all',
                method: 'post',
                data: {
                  tagStatus: '${tagStatus_form}',
                  batchNo: '${batchNo_form}',
                  orderNo: '${orderNo_form}',
                  uids: '${uids_form}',
                  customerName: '${customerName_form}',
                  caseStatus: '${caseStatus_form}',
                  caseProcess: '${caseProcess_form}',
                  companyShortName: '${companyShortName_form}',
                  transferSubject: '${transferSubject_form}',
                  entrustStartTime:
                    "${date_form ? SPLIT(date_form,',')[0] : ''}",
                  entrustEndTime: "${date_form ? SPLIT(date_form,',')[1] : ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                  remarkLike: '${remarkLike_form}',
                },
                requestAdaptor(api) {
                  const { uids } = api.data;
                  if (uids) {
                    api.data.uid = uids?.split('\n')?.map((i) => i?.trim());
                  }
                  delete api.data.uids;
                  for (const item in api.data) {
                    if (api.data[item] === '' || !api.data[item]) {
                      api.data[item] = undefined;
                    }
                  }
                  // setFormValue({ ...api.data });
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

export default AllCasePool;
