import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { renderAsync } from 'docx-preview';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import DocxPreview from '@/components/docxPreview';
import PdfPreview from '@/components/pdfPreview';
import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';

import { Form, Table } from './components/pageJson';

const Agreement = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  const [LOOK, DOWNLOAD] = checkAuth([848, 849]);
  const [previewVisiable, setPreviewVisiable] = useState(false);
  const [previewPdfModalVisiable, setPreviewPdfModalVisiable] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const handleClickModalClose = () => {
    setPreviewVisiable(false);
  };

  useEffect(() => {
    if (previewPdfModalVisiable || previewVisiable) {
      document.oncontextmenu = () => {
        return false;
      };
    } else {
      document.oncontextmenu = () => {
        return true;
      };
    }
  }, [previewPdfModalVisiable, previewVisiable]);

  const handleClickPreviewModal = async (row, res) => {
    // 切割出文件名
    const attachment =
      res?.headers['content-disposition'] ||
      res?.headers['Content-Disposition'] ||
      '';

    let fileName = attachment
      ? attachment.split(`attachment;filename=`)[1]
      : undefined;

    if (fileName === undefined) {
      fileName = attachment.split(`attachment;filename*=utf-8''`)[1];
    }
    const type = fileName?.split('.')[1];
    if (type === 'docx') {
      setPreviewVisiable(true);
      // 生成docx
      renderAsync(res.data, document.querySelector('.docxClass'))
        .then(() => {})
        .catch(() => {});
    } else if (type === 'pdf') {
      setPreviewUrl({
        url: `${location.origin}${CONTEXT_PATH}contract/view?contractId=${row?.data?.id}`,
        httpHeaders: {
          'x-themis-token': localStorage.getItem('x-themis-token'),
          'x-themis-id': localStorage.getItem('x-themis-id'),
        },
      });
      setPreviewPdfModalVisiable(true);
    }
  };

  const handlePdfModalClose = () => {
    setPreviewPdfModalVisiable(false);
  };

  return (
    <div className="agreement">
      {amisRender(
        {
          type: 'page',
          data: { LOOK, DOWNLOAD },
          body: [
            {
              type: 'crud',
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '${window:CONTEXT_PATH}contract/list',
                method: 'post',
                data: {
                  contractNo: '${contractNo}',
                  batchNo: '${batchNo}',
                  companyShortName: '${companyShortName}',
                  transferSubject: '${transferSubject}',
                  assignedSubject: '${assignedSubject}',
                  contractType: '${contractType}',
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
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              filter: Form(),
              headerToolbar: [],
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              bulkActions: [],
              columns: Table({
                handleClickPreviewModal,
              }),
            },
            {
              name: 'PdfPreview',
              children: () => {
                return (
                  <PdfPreview
                    previewUrl={previewUrl}
                    previewModalVisiable={previewPdfModalVisiable}
                    handleClickModalClose={handlePdfModalClose}
                  />
                );
              },
            },
            {
              name: 'DocxPreview',
              children: () => {
                return (
                  <DocxPreview
                    previewModalVisiable={previewVisiable}
                    handleClickModalClose={handleClickModalClose}
                  />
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

export default Agreement;
