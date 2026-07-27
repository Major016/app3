import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useState } from 'react';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';

import { Form, Table } from './components/pageJson';
import UploadModal from './components/uploadModal';

const AdminicularEvidence = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  const [UPLOADING, DOWNLOAD] = checkAuth([809, 810]);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isReload, setIsReload] = useState('');

  const handleModalCancel = () => {
    setIsModalOpen(false);
  };

  const handleModalOk = () => {
    const Key = (Math.random() + new Date().getTime()).toString(32).slice(0, 8);

    setIsModalOpen(false);
    setIsReload(Key);
  };

  return (
    <div className="adminicularEvidence">
      {amisRender(
        {
          type: 'page',
          data: {
            isReload,
            UPLOADING,
            DOWNLOAD,
          },
          body: [
            {
              type: 'crud',
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '${window:CONTEXT_PATH}law/supplement/evidence/list?isReload=${isReload}',
                method: 'get',
                data: {
                  batchNo: '${batchNo}',
                  companyShortName: '${companyShortName}',
                  transferSubject: '${transferSubject}',
                  type: '${type}',
                  bpmNo: '${bpmNo}',
                  status: '${status}',
                  createdAtStart:
                    "${date ? SPLIT(date,',')[0] + ' 00:00:00' : ''}",
                  createdAtEnd:
                    "${date ? SPLIT(date,',')[1] + ' 23:59:59' : ''}",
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
                      total: res?.data?.total,
                    },
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              filter: Form(),
              headerToolbar: [
                {
                  visibleOn: '${UPLOADING}',
                  type: 'button',
                  label: '上传证据',
                  level: 'primary',
                  onClick: () => {
                    setIsModalOpen(true);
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
            {
              name: 'UploadModal',
              children: () => {
                return isModalOpen ? (
                  <UploadModal
                    isModalOpen={isModalOpen}
                    handleModalOk={handleModalOk}
                    handleModalCancel={handleModalCancel}
                  />
                ) : null;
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

export default AdminicularEvidence;
