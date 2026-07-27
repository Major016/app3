import { message } from 'antd';

import FragmentUpload from '@/components/fragmentUploadPro';
import { HTTP_CODE } from '@/constant/httpCode';
import { attachmentDownload } from '@/services/repayFlow';
import { fileDownload } from '@/utils/fileDownload';

// 导入还款流水
const importModal = () => {
  const handleClickDownloadFile = async ({ ossUrl }) => {
    try {
      const res = await attachmentDownload({ ossUrl });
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
  };

  return {
    className: 'countingModal',
    size: 'lg',
    title: '导入还款流水',
    showCloseButton: false,
    body: {
      type: 'form',
      title: '内联模式',
      reload: 'repayFlowCrud',
      api: {
        url: '${window:CONTEXT_PATH}file/excel/upload',
        method: 'post',
        data: {
          templateCode: 'REPAYMENT_STATEMENT',
          fileIdEn: '${fileIdEn}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res.message,
          };
        },
      },
      body: [
        {
          type: 'button-toolbar',
          label: '模版',
          buttons: [
            {
              type: 'button',
              label: '下载模版',
              level: 'primary',
              actionType: 'download',
              api: {
                url: '${window:CONTEXT_PATH}file/template/download',
                method: 'get',
                data: {
                  templateCode: 'REPAYMENT_STATEMENT',
                },
                messages: {
                  success: '',
                },
                adaptor: async (payload, res, api, context) => {
                  const status = Number(res.status);
                  if (status !== HTTP_CODE.SUCCESS_STATUS) {
                    return {
                      status,
                      msg: res.message,
                    };
                  }
                  fileDownload(res);
                  return {
                    status: 0,
                    data: res,
                  };
                },
              },
            },
          ],
        },
        {
          required: true,
          label: '上传文件',
          type: 'custom',
          name: 'fileIdEn',
          asFormItem: true,
          description: '支持上传格式.xls、.xlsx',
          component: ({ data, onChange, ...rest }) => {
            const formatValue = (ret = {}) => {
              const retSuccess =
                ret.fileList?.filter(
                  (item) =>
                    item.status === 'done' &&
                    item.response?.code === HTTP_CODE.SUCCESS,
                ) || [];

              const retFormat = retSuccess.map(
                (item) => item.response?.data,
              )?.[0];
              return retFormat;
            };

            return (
              <FragmentUpload
                multiple={false}
                limitCount={1}
                acceptType={['.xls', '.xlsx']}
                value={data?.fileIdEn}
                onChange={onChange}
                formatValue={formatValue}
                handleClickDownload={handleClickDownloadFile}
              />
            );
          },
        },
      ],
    },
  };
};

export default importModal;
