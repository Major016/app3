/* eslint-disable */
/**
 * 影像信息
 */
import PreviewModal from '@/components/pdfPreview';
import { HTTP_CODE } from '@/constant/httpCode';
import {
  evidenceWaitDownload,
  evidenceWaitView,
} from '@/services/assetCaseDetail';
import { fileDownload } from '@/utils/fileDownload';
import { message } from 'antd';
import { useState } from 'react';

const VideoInfo = () => {
  const [previewModalVisiable, setPreviewModalVisiable] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const handleClickModalClose = () => {
    setPreviewModalVisiable(false);
  };

  return [
    {
      type: 'crud',
      loadDataOnce: true,
      api: {
        url: '${window:CONTEXT_PATH}asset/my/evidence',
        method: 'get',
        data: {
          orderNo: '${orderNo}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            data: {
              items: res.data,
              count: res?.data?.length,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      // footerToolbar: [
      //   'statistics',
      //   {
      //     type: 'pagination',
      //     layout: 'pager,perPage,go',
      //     perPageAvailable: [20, 50, 100, 200],
      //   },
      // ],
      columns: [
        {
          name: 'fileTypeDesc',
          label: '材料类型',
        },
        {
          name: 'fileName',
          label: '附件名称',
        },
        {
          type: 'operation',
          label: '操作',
          buttons: [
            {
              visibleOn: '${VIDEO_LOOK}',
              type: 'button',
              label: '查看',
              level: 'link',
              onClick: async (event, data) => {
                const imgTypearr = [
                  'ID_CARD_FRONT',
                  'ID_CARD_BACK',
                  'LIVING_PHOTO',
                ];

                const urlViewObj = {
                  waitSell: `${CONTEXT_PATH}asset/wait/evidence/view`,
                  my: `${CONTEXT_PATH}asset/my/evidence/view`,
                  all: `${CONTEXT_PATH}asset/all/evidence/view`,
                };

                try {
                  const res = await evidenceWaitView(
                    {
                      id: data.data.id,
                    },
                    `${CONTEXT_PATH}asset/my/evidence/view`,
                  );
                  if (res.status === 200) {
                    const myBlob = new window.Blob([res.data], {
                      type: `image/jpg`,
                    });
                    const qrUrl = window.URL.createObjectURL(myBlob);
                    if (imgTypearr.includes(data.data.fileType)) {
                      setPreviewUrl(qrUrl);
                      setPreviewModalVisiable(true);
                    } else {
                      setPreviewUrl({
                        url: `${location.origin}${CONTEXT_PATH}asset/my/evidence/view?id=${data.data.id}`,
                        httpHeaders: {
                          'x-themis-token':
                            localStorage.getItem('x-themis-token'),
                          'x-themis-id': localStorage.getItem('x-themis-id'),
                        },
                      });
                      setPreviewModalVisiable(true);
                    }
                  }
                } catch (error) {
                  if (error?.data?.type === 'application/json') {
                    const reader = new FileReader();
                    reader.readAsText(error.data, 'utf-8');
                    reader.onload = function () {
                      const errData = JSON.parse(reader?.result);
                      message.error(errData?.message || '操作失败!');
                    };
                  } else {
                    message.error(error?.data?.message || '操作失败!');
                  }
                }
              },
            },
            {
              visibleOn: '${VIDEO_DOWNLOAD}',
              type: 'button',
              label: '下载',
              level: 'link',
              onClick: async (event, data) => {
                try {
                  const res = await evidenceWaitDownload(
                    {
                      id: data.data.id,
                    },
                    `${CONTEXT_PATH}asset/my/evidence/download`,
                  );
                  fileDownload(res);
                } catch (error) {
                  if (error?.data?.type === 'application/json') {
                    const reader = new FileReader();
                    reader.readAsText(error.data, 'utf-8');
                    reader.onload = function () {
                      const errData = JSON.parse(reader?.result);
                      message.error(errData?.message || '操作失败!');
                    };
                  } else {
                    message.error(error?.data?.message || '操作失败!');
                  }
                }
              },
            },
          ],
          toggled: true,
        },
      ],
    },
    {
      name: 'previewModal',
      children: () => {
        return (
          <PreviewModal
            previewUrl={previewUrl}
            previewModalVisiable={previewModalVisiable}
            handleClickModalClose={handleClickModalClose}
          />
        );
      },
    },
  ];
};

export default VideoInfo;
