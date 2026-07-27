/* eslint-disable  */
import FragmentUpload from '@/components/fragmentUploadPro';
import { HTTP_CODE } from '@/constant/httpCode';
import { fileDownload } from '@/utils/fileDownload';

import { templateOptions } from '../constant';

import { arbitationTemplateOptions, bussinessModelOptions } from '../constant';

const caseProgressImport = {
  className: 'caseProgressImport',
  title: '案件进展导入',
  debug: true,
  body: {
    type: 'form',
    id: 'caseProgressImportForm',
    api: {
      url: '${window:CONTEXT_PATH}file/excel/upload',
      method: 'post',
      data: {
        templateCode: '${templateCode}',
        fileIdEn: '${attachmentReq}',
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
        type: 'group',
        body: [
          {
            required: true,
            name: 'bussinessMode',
            type: 'select',
            label: '业务模式',
            options: bussinessModelOptions,
            columnRatio: 8,
            onEvent: {
              change: {
                actions: [
                  {
                    actionType: 'setValue',
                    componentId: 'caseProgressImportForm',
                    args: {
                      value: {
                        templateCode: undefined,
                      },
                    },
                  },
                ],
              },
            },
          },
          {
            required: true,
            name: 'templateCode',
            type: 'select',
            label: '案件进展',
            options: templateOptions,
            visibleOn: '${bussinessMode === "LITIGATION"}',
            columnRatio: 8,
          },
          {
            required: true,
            name: 'templateCode',
            type: 'select',
            label: '案件进展',
            options: arbitationTemplateOptions,
            visibleOn: '${bussinessMode === "ARBITATION"}',
            columnRatio: 8,
          },
          {
            visibleOn: '${templateCode}',
            type: 'button',
            label: '下载模版',
            level: 'link',
            columnRatio: 2,
            actionType: 'download',
            api: {
              url: '${window:CONTEXT_PATH}file/template/download',
              method: 'get',
              data: {
                templateCode: '${templateCode}',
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
          {
            required: true,
            primary: true,
            label: '上传文件',
            columnRatio: 10,
            name: 'attachmentReq',
            asFormItem: true,
            description: '支持.xls、.xlsx格式',
            component: ({ data, onChange, ...rest }) => {
              const formatValue = (ret = {}) => {
                const retSuccess =
                  ret?.fileList?.filter(
                    (item) =>
                      item?.status === 'done' &&
                      item?.response?.code === HTTP_CODE.SUCCESS,
                  ) || [];

                const retFormat = retSuccess?.map(
                  (item) => item?.response?.data,
                )?.[0];
                return retFormat;
              };
              return (
                <FragmentUpload
                  limitCount={1}
                  multiple={false}
                  acceptType={['.xls', '.xlsx']}
                  value={data?.attachmentReq}
                  onChange={onChange}
                  formatValue={formatValue}
                />
              );
            },
          },
        ],
      },
    ],
  },
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取消',
    },
    {
      type: 'button',
      actionType: 'confirm',
      label: '确认',
      primary: true,
    },
  ],
};

export default caseProgressImport;
