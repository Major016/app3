/* eslint-disable  */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';

import caseEliminateModal from './components/caseEliminateModal';
import manualSubmissionModal from './components/manualSubmissionModal';
import { Form, Table } from './components/pageJson';

const WaitCasePool = () => {
  const { env } = useOutletContext();

  const checkAuth = useAuth();
  // 手动委案、剔除、查看
  const [MANUAL_SUBMISSION, ELIMINATE, LOOK] = checkAuth([854, 855, 856]);

  registerFilter('btnDisabledOn', (value) => {
    if (
      (value?.orderNo !== undefined && value?.orderNo !== '') ||
      (value?.uid !== undefined && value?.uid !== '') ||
      (value?.customerName !== undefined && value?.customerName !== '') ||
      (value?.caseStatus !== undefined && value?.caseStatus !== '') ||
      (value?.transferSubject !== undefined && value?.transferSubject !== '')(
        value?.remark !== undefined && value?.remark !== '',
      )
    ) {
      return false;
    } else {
      return true;
    }
  });

  return (
    <div className="waitCasePool">
      {amisRender(
        {
          id: 'waitCasePool_ID',
          type: 'page',
          data: {
            MANUAL_SUBMISSION,
            ELIMINATE,
            LOOK,
            selectedOrderNo: [],
          },
          body: [
            {
              type: 'crud',
              primaryField: 'orderNo',
              pageField: 'pageNum',
              perPageField: 'pageSize',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              headerToolbar: [
                'bulkActions',
                {
                  disabledOn: '${formValues|btnDisabledOn}',
                  visibleOn: '${MANUAL_SUBMISSION}',
                  align: 'right',
                  type: 'button',
                  label: '手动委案',
                  level: 'primary',
                  actionType: 'ajax',
                  api: {
                    url: '${window:CONTEXT_PATH}case/wait/manual/distribute/count',
                    method: 'post',
                    data: {
                      orderNo: '${formValues.orderNo}',
                      uid: '${formValues.uid}',
                      customerName: '${formValues.customerName}',
                      caseStatus: '${formValues.caseStatus}',
                      transferSubject: '${formValues.transferSubject}',
                      remarkLike: '${formValues.remarkLike}',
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
                  feedback: manualSubmissionModal,
                },
                {
                  disabledOn: '${formValues|btnDisabledOn}',
                  visibleOn: '${ELIMINATE}',
                  align: 'right',
                  type: 'button',
                  label: '案件剔除',
                  level: 'primary',
                  actionType: 'ajax',
                  api: {
                    url: '${window:CONTEXT_PATH}case/wait/manual/eliminate/count',
                    method: 'post',
                    data: {
                      orderNo: '${formValues.orderNo}',
                      uid: '${formValues.uid}',
                      customerName: '${formValues.customerName}',
                      caseStatus: '${formValues.caseStatus}',
                      transferSubject: '${formValues.transferSubject}',
                      remarkLike: '${formValues.remarkLike}',
                    },
                  },
                  feedback: caseEliminateModal,
                },
              ],
              bulkActions: [],
              api: {
                url: '${window:CONTEXT_PATH}case/list/wait',
                method: 'post',
                data: {
                  orderNo: '${orderNo_form}',
                  uid: '${uids_form}',
                  customerName: '${customerName_form}',
                  caseStatus: '${caseStatus_form}',
                  transferSubject: '${transferSubject_form}',
                  remarkLike: '${remarkLike_form}',
                  pageNum: '${pageNum}',
                  pageSize: '${pageSize}',
                },
                requestAdaptor(api) {
                  const { uid } = api.data;
                  if (uid) {
                    api.data.uid = uid?.split('\n')?.map((i) => i?.trim());
                  }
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
              filter: Form(),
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

export default WaitCasePool;
