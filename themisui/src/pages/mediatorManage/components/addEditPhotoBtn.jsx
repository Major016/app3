/* eslint-disable no-template-curly-in-string */

import { apiUserMangePhotoGet, apiUserMangePhotoSave } from '../service';
import { getFullBase64String } from '../utils';

export const addEditPhotoBtn = (config = {}) => {
  const { isEdit = false, ...restConfig } = config;

  const label = isEdit ? '修改证件照' : '上传证件照';
  const successMsg = isEdit ? '修改成功' : '上传成功';

  return {
    type: 'button',
    label,
    level: 'link',
    actionType: 'dialog',
    dialog: {
      title: label,
      showErrorMsg: false,
      showCloseButton: false,
      showLoading: false,
      body: {
        type: 'form',
        data: {
          isEdit,
        },
        id: 'addEditPhotoForm',
        initApi: {
          // 编辑时初始化数据
          sendOn: '${isEdit}',
          method: 'get',
          url: apiUserMangePhotoGet,
          data: {
            id: '${id}',
          },
          adaptor(payload = {}, res) {
            const isSuccess = res.code === 17000200;
            const resData = getFullBase64String(payload);

            return {
              status: isSuccess ? 0 : 1,
              msg: isSuccess ? undefined : res.message,
              data: {
                ...resData,
              },
            };
          },
        },
        api: {
          method: 'post',
          url: apiUserMangePhotoSave,
          data: {
            id: '${id}',
            idPhotoFile: {
              fileName: '${fileName}',
              fileBase64: '${fileBase64}',
            },
          },
          adaptor(payload, res) {
            const isSuccess = res.code === 17000200;

            return {
              status: isSuccess ? 0 : 1,
              msg: isSuccess ? successMsg : '上传失败',
            };
          },
        },
        body: [
          {
            type: 'input-image',
            name: 'fileBase64',
            label: '上传照片',
            required: true,
            asBase64: true,
            accept: '.jpg,.png,.jpeg,.JPG,.PNG,.JPEG',
            maxSize: 1024 * 1024 * 10,
            maxLength: 1,
            description: '注：支持格式.jpg、png、jpeg',
            validationErrors: {
              isRequired: '请上传一张图片',
            },
            onEvent: {
              change: {
                actions: [
                  {
                    actionType: 'custom',
                    script(_context, doAction, e) {
                      const { state, name } = e?.data?.file || {};
                      const fileName = e?.data.fileName;

                      /** state为空是删除 */
                      doAction({
                        actionType: 'setValue',
                        componentId: 'addEditPhotoForm',
                        args: {
                          value: {
                            fileName: state ? name || fileName : '',
                          },
                        },
                      });
                    },
                  },
                ],
              },
            },
          },
        ],
      },
    },
    ...restConfig,
  };
};
