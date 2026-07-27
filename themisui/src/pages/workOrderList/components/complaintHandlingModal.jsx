/* eslint-disable */
import {
  generateGroupForm,
  generateHeaderTitle,
  getDialogGroupPanelSchema,
  getMiddleSizeDialogSchema,
  getWithoutMarginsCRUDSchemaV2,
} from '@dataseed/amis-utils';
import { message } from 'antd';
import moment from 'moment';

import { HTTP_CODE } from '@/constant/httpCode';
import {
  commonUploadFile,
  detail,
  handleRecordList,
  workOrderHandle,
} from '@/services/workOrderListService';
import { fileDownload } from '@/utils/fileDownload';
import {
  collectionStageOption,
  handleTypeOption,
  taskResultOption,
} from '../constant';
import { downloadFile } from '../service';
// import CustomUploader from './customUploader/CustomUploader';
import { orderInfo1, orderInfo2 } from './orderInfo';

const modalTitle = (type) => {
  switch (type) {
    case 'detail':
      return '详情';
    case 'workOrder':
      return '工单处理';
  }
};

const modalApi = (type) => {
  switch (type) {
    case 'detail':
      return {};
    case 'workOrder':
      return {
        api: {
          url: '${window:CONTEXT_PATH}file/multiple/commonUploadFile',
          method: 'post', // 请求方法
          data: {
            bpmNo: '${bpmNo}',
            uid: '${uid}',
            handleType: '${handleType}',
            darkIndustryMark: '${darkIndustryMark}',
            dealType: '${dealType}',
            closureType: '${closureType}',
            liableStaffId: '${liableStaffId}',
            complaintAttributionDate: '${complaintAttributionDate}',
            collectionStage: '${collectionStage}',
            deptName: '${deptName}',
            handleResult: '${handleResult}',
            files: '${files}',
            contactPhone: '${contactPhone}',
            involvesDocument9: '${involvesDocument9}',
          },
          tdata: {
            files: '${files}',
          },
          requestAdaptor: (api) => {
            const { bpmNo, files } = api.data || {};
            let url = workOrderHandle;
            let resObj = {};
            if (files && files.length > 0) {
              const formData = new FormData();
              url = commonUploadFile;
              files?.forEach((file) => {
                formData.append('files', file);
              });
              formData.append('category', 'WORK_ORDER_HANDLE_RECORD');
              formData.append('bpmNo', bpmNo);
              resObj.data = formData;
              resObj.headers = {
                ...api.headers,
                'Content-Type': 'multipart/form-data', // 设置 Content-Type
              };
            } else {
              resObj.data = {};
              for (const item in api.data) {
                resObj.data[item] = api.data[item];
                if (api.data[item] === '' || !api.data[item]) {
                  resObj.data[item] = undefined;
                }
              }
            }
            return {
              ...api,
              ...resObj,
              url,
            };
          },
          adaptor: (payload, res, tdata) => {
            console.log(payload, res, tdata, 'tdata');
            const status = Number(res?.code);
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status,
              // msg: tdata?.tdata?.files?.length > 0 ? '' : res?.message,
              data: {
                ...payload,
              },
            };
          },
        },
      };
  }
};
// 投诉处理的工单处理的表单
const complaintDealInfo = (type) => {
  return {
    type: 'container',
    visibleOn: '${orderType ==="COMPLAINT_DEAL"}',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'handleType',
            type: 'radios',
            visible: type !== 'detail',
            required: true,
            value: 'HANDLE_ORDER',
            label: '处理结果',
            // 针对orderType为COMPLAINT_DEAL时，隐藏“作废”选项
            options: handleTypeOption?.filter(
              (item) => item?.value !== 'CANCEL_WORKER_ORDER',
            ),
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'darkIndustryMark',
            type: 'select',
            label: '疑似黑产标记',
            disabled: type === 'detail',
            searchable: true,
            labelField: 'name',
            clearable: true,
            valueField: 'code',
            source: {
              method: 'post',
              url: '${window:CONTEXT_PATH}work/order/enum/get',
              data: { codes: ['SUSPECTED_DARK_INDUSTRY_LABEL'] },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                let list =
                  res?.data?.enums?.SUSPECTED_DARK_INDUSTRY_LABEL || [];
                return {
                  data: list,
                  status: status === HTTP_CODE.SUCCESS ? 0 : status,
                  msg: res?.message,
                };
              },
            },
          },
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'dealType',
            type: 'select',
            label: '处理方式',
            searchable: true,
            labelField: 'name',
            valueField: 'code',
            clearable: true,
            disabled: type === 'detail',
            source: {
              method: 'post',
              url: '${window:CONTEXT_PATH}work/order/enum/get',
              data: { codes: ['HANDLE_TYPE'] },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                let list = res?.data?.enums?.HANDLE_TYPE || [];
                return {
                  data: list,
                  status: status === HTTP_CODE.SUCCESS ? 0 : status,
                  msg: res?.message,
                };
              },
            },
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'closureType',
            type: 'select',
            searchable: true,
            disabled: type === 'detail',
            label: '结案类型',
            clearable: true,
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'post',
              url: '${window:CONTEXT_PATH}work/order/enum/get',
              data: { codes: ['CLOSURE_TYPE'] },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                let list = res?.data?.enums?.CLOSURE_TYPE || [];
                return {
                  data: list,
                  status: status === HTTP_CODE.SUCCESS ? 0 : status,
                  msg: res?.message,
                };
              },
            },
          },
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'involvesDocument9',
            type: 'select',
            disabled: type === 'detail',
            label: '是否涉及9号文',
            clearable: true,
            options: [
              {
                label: '否',
                value: '0',
              },
              {
                label: '是',
                value: '1',
              },
            ],
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'liableStaffId',
            type: 'select',
            label: '责任人',
            labelField: 'name',
            disabled: 'true',
            searchable: true,
            valueField: 'code',
            source: {
              method: 'post',
              url: '${window:CONTEXT_PATH}work/order/enum/get',
              data: { codes: ['LIABLE_STAFF_ID'] },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                let list = res?.data?.enums?.LIABLE_STAFF_ID || [];
                return {
                  data: list,
                  status: status === HTTP_CODE.SUCCESS ? 0 : status,
                  msg: res?.message,
                };
              },
            },
          },
          {
            name: 'complaintAttributionDate',
            label: '投诉归属日期',
            requiredOn: '${handleType==="REPLY_APPLY"}',
            disabled: type === 'detail',
            type: 'ds-date-picker',
            className: 'input-date-className',
            format: 'YYYY-MM-DD',
            clearable: true,
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            requiredOn: '${handleType==="REPLY_APPLY"}',
            name: 'collectionStage',
            type: 'select',
            label: '催收阶段',
            disabled: type === 'detail',
            clearable: true,
            searchable: true,
            options: collectionStageOption,
          },
          {
            name: 'deptName',
            type: 'input-text',
            disabled: type === 'detail',
            clearable: true,
            label: '机构名称',
            placeholder: '请输入',
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            type: 'input-file',
            name: 'files',
            label: '上传附件',
            multiple: true,
            disabled: type === 'detail',
            accept: '.zip,.jpg,.jpeg,.pdf',
            autoUpload: false,
            asBlob: true,
            maxLength: 10,
            hideUploadButton: true,
            extraActions: {
              type: 'tpl',
              tpl: ' 注：支持文件格式：.zip,.jpg,.jpeg,.pdf',
            },
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            requiredOn:
              "${handleType=='REPLY_APPLY' || handleType=='CANCEL_WORKER_ORDER'}",
            type: 'textarea',
            name: 'handleResult',
            disabled: type === 'detail',
            label: '处理意见',
            clearable: true,
            showCounter: true,
            maxLength: 500,
            minRows: 2,
          },
        ],
      },
    ],
  };
};

// 材料上传的工单处理的表单
const complaintFileUploadInfo = (type) => {
  return {
    type: 'container',
    visibleOn: '${orderType ==="COMPLAINT_FILE_UPLOAD"}',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'handleType',
            disabled: type === 'detail',
            type: 'radios',
            required: true,
            value: 'HANDLE_ORDER',
            label: '处理结果',
            // 针对orderType为COMPLAINT_FILE_UPLOAD时，隐藏“作废”选项
            options: handleTypeOption?.filter(
              (item) => item?.value !== 'CANCEL_WORKER_ORDER',
            ),
            visible: type !== 'detail',
          },
        ],
      },
      {
        type: 'group',
        visibleOn: '${handleType != "CANCEL_WORKER_ORDER"}',
        body: [
          {
            requiredOn: '${handleType === "REPLY_APPLY"}',
            type: 'input-file',
            name: 'files',
            label: '材料上传',
            multiple: true,
            disabled: type === 'detail',
            accept: '.zip,.jpg,.jpeg,.pdf',
            autoUpload: false,
            asBlob: true,
            maxLength: 10,
            hideUploadButton: true,
            extraActions: {
              type: 'tpl',
              tpl: ' 注：支持文件格式：.zip,.jpg,.jpeg,.pdf',
            },
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            requiredOn:
              "${handleType=='REPLY_APPLY' || handleType=='CANCEL_WORKER_ORDER'}",
            type: 'textarea',
            name: 'handleResult',
            disabled: type === 'detail',
            label: '处理意见',
            showCounter: true,
            maxLength: 500,
            minRows: 2,
          },
        ],
      },
    ],
  };
};

// 催收转办的工单处理的表单
const collectionTransferInfo = (type) => {
  return {
    type: 'container',
    visibleOn: '${orderType ==="COLLECTION_TRANSFER"}',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'handleType',
            type: 'radios',
            required: true,
            disabled: type === 'detail',
            value: 'HANDLE_ORDER',
            label: '处理结果',
            options: handleTypeOption,
            visible: type !== 'detail',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            requiredOn: "${handleType=='REPLY_APPLY'}",
            name: 'contactPhone',
            type: 'input-text',
            disabled: type === 'detail',
            placeholder: '请输入',
            label: '联系号码',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            requiredOn:
              "${handleType=='REPLY_APPLY' || handleType=='CANCEL_WORKER_ORDER'}",
            type: 'textarea',
            name: 'handleResult',
            label: '处理意见',
            showCounter: true,
            disabled: type === 'detail',
            placeholder: '请输入',
            maxLength: 500,
            minRows: 2,
          },
        ],
      },
    ],
  };
};

// 投诉安抚的工单处理的表单
const complaintAppeasementInfo = (type) => {
  return {
    type: 'container',
    visibleOn: '${orderType ==="COMPLAINT_APPEASEMENT"}',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'handleType',
            type: 'radios',
            required: true,
            value: 'HANDLE_ORDER',
            label: '处理结果',
            options: handleTypeOption,
            visible: type !== 'detail',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            required: true,
            name: 'contactResult',
            type: 'select',
            label: '沟通结果',
            options: taskResultOption,
            autoFill: {
              handleResult: '${value+":"+${handleResult||""}}',
            },
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            requiredOn:
              "${handleType=='REPLY_APPLY' || handleType=='CANCEL_WORKER_ORDER'}",
            type: 'textarea',
            name: 'handleResult',
            label: '处理意见',
            showCounter: true,
            maxLength: 500,
            minRows: 2,
          },
        ],
      },
    ],
  };
};

const handleJson = (type) => {
  return [
    {
      type: 'panel',
      title: generateHeaderTitle({
        type: 'tpl',
        tpl: '工单处理',
      }),
      body: [
        complaintDealInfo(type),
        complaintFileUploadInfo(type),
        collectionTransferInfo(type),
        complaintAppeasementInfo(type),
      ],
    },
  ];
};

const actionsBtn = (type) => {
  if (type !== 'detail') {
    return [
      {
        type: 'button',
        actionType: 'cancel',
        label: '取 消',
      },
      {
        type: 'button',
        actionType: 'submit',
        level: 'primary',
        label: '确认',
      },
    ];
  } else {
    return [];
  }
};

export const complaintHandlingModal = (type) => {
  return getMiddleSizeDialogSchema({
    className: 'detail-modal',
    id: 'detail_modal_id',
    data: {
      // '&': '$$',
      orderType: '${orderType}',
      EYE: '${EYE}',
      REASSIGN: '${REASSIGN}',
      UID_EDIT: '${UID_EDIT}',
      DOWNLOAD_FILE: '${DOWNLOAD_FILE}',
      viewicon: false,
      bpmNo: '${bpmNo}',
      currAudioCallRecordId: '',
    },
    showErrorMsg: false,
    showCloseButton: type === 'detail',
    title: modalTitle(type),
    actions: actionsBtn(type),
    body: generateGroupForm({
      labelWidth: 120,
      title: '',
      bodyClassName: 'pt-0 pb-0',
      panelClassName: 'pm-mb-0',
      id: 'detail_modal_form_id',
      initApi: {
        url: detail,
        method: 'get',
        data: {
          bpmNo: '${bpmNo}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          let resData = { ...res?.data, ...res?.data?.complaintDeal };
          if (res?.data?.complaintDeal?.complaintAttributionDate) {
            resData.complaintAttributionDate = moment(
              res?.data?.complaintDeal?.complaintAttributionDate,
            ).format('YYYY-MM-DD');
          }
          delete resData.certificates;
          return {
            data: {
              ...resData,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: status === HTTP_CODE.SUCCESS ? undefined : res.message,
          };
        },
      },
      onEvent: {
        submitSucc: {
          actions: [
            {
              actionType: 'ajax',
              expression: '${result.data.fileIdEn}',
              args: {
                api: {
                  url: workOrderHandle,
                  method: 'post',
                  sendOn: '${result.data.fileIdEn}',
                  data: {
                    bpmNo: '${bpmNo}',
                    uid: '${uid}',
                    handleType: '${handleType}',
                    darkIndustryMark: '${darkIndustryMark}',
                    dealType: '${dealType}',
                    closureType: '${closureType}',
                    liableStaffId: '${liableStaffId}',
                    complaintAttributionDate: '${complaintAttributionDate}',
                    collectionStage: '${collectionStage}',
                    deptName: '${deptName}',
                    handleResult: '${handleResult}',
                    fileIdEn: '${result.data.fileIdEn}',
                    contactPhone: '${contactPhone}',
                    involvesDocument9: '${involvesDocument9}',
                  },
                  requestAdaptor(api) {
                    for (const item in api.data) {
                      if (api.data[item] === '' || !api.data[item]) {
                        api.data[item] = undefined;
                      }
                    }
                    return api;
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    return {
                      status: status === HTTP_CODE.SUCCESS ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
              },
            },
          ],
        },
      },
      ...modalApi(type),
      body: getDialogGroupPanelSchema(
        [
          {
            static: true,
            type: 'panel',
            className: 'mb-0',
            title: generateHeaderTitle({
              type: 'tpl',
              tpl: '工单详情',
            }),
            visibleOn:
              '${orderType === "COLLECTION_TRANSFER" || orderType === "COMPLAINT_APPEASEMENT"}',
            body: orderInfo1(type),
          },
          {
            static: true,
            type: 'panel',
            className: 'mb-0',
            visibleOn:
              '${orderType === "COMPLAINT_DEAL" || orderType === "COMPLAINT_FILE_UPLOAD"}',
            title: generateHeaderTitle({
              type: 'tpl',
              tpl: '工单详情',
            }),
            body: orderInfo2(type),
          },
          {
            type: 'panel',
            bodyClassName: 'panel-body-no-padding-bottom',
            className: 'panel-body-no-margin-bottom',
            title: generateHeaderTitle({
              type: 'tpl',
              tpl: '处理记录',
            }),
            body: [
              {
                type: 'group',
                body: [
                  getWithoutMarginsCRUDSchemaV2(
                    {
                      footerToolbar: [
                        {
                          type: 'tpl',
                          tpl: '共${total}条',
                          className: 'pr-2',
                        },
                        {
                          type: 'pagination',
                          layout: 'pager,perPage,go',
                        },
                      ],
                      api: {
                        url: handleRecordList,
                        method: 'post',
                        data: {
                          bpmNo: '${bpmNo}',
                          pageNum: '${page}',
                          pageSize: '${perPage}',
                        },
                        adaptor: (payload, res) => {
                          const status = Number(res?.code);
                          return {
                            data: {
                              items: payload.list.map((item) => {
                                return {
                                  ...item,
                                  handleResult: item.handleResult || '',
                                };
                              }),
                              total: payload.total,
                            },
                            status: status === HTTP_CODE.SUCCESS ? 0 : status,
                            msg: res?.message,
                          };
                        },
                      },
                      updateAllRows: true,
                      columns: [
                        {
                          width: 100,
                          name: 'handleTypeDesc',
                          label: '处理类型',
                        },
                        {
                          width: 120,
                          name: 'handleTime',
                          label: '处理时间',
                        },
                        {
                          width: 120,
                          name: 'contactMobile',
                          label: '联系号码',
                        },
                        {
                          width: 130,
                          name: 'contactResult',
                          label: '处理结果',
                        },
                        {
                          width: 200,
                          name: 'handleResult',
                          label: '处理意见',
                        },
                        {
                          name: 'operatorName',
                          label: '处理人',
                        },
                        {
                          type: 'operation',
                          label: '操作',
                          buttons: [
                            {
                              visibleOn:
                                '${DOWNLOAD_FILE && isPlay && callRecordId != currAudioCallRecordId}',
                              type: 'button',
                              label: '播放录音',
                              level: 'link',
                              onEvent: {
                                click: {
                                  actions: [
                                    {
                                      actionType: 'setValue',
                                      componentId: 'detail_modal_form_id',
                                      args: {
                                        value: {
                                          currAudioCallRecordId:
                                            '${callRecordId}',
                                        },
                                      },
                                    },
                                  ],
                                },
                              },
                            },
                            {
                              type: 'audio',
                              source: {
                                url: '${window:CONTEXT_PATH}work/order/getCallRecordFile',
                                method: 'post',
                                data: {
                                  id: '${callRecordId}',
                                },
                                responseType: 'blob',
                              },
                              autoPlay: true,
                              visibleOn:
                                '${callRecordId === currAudioCallRecordId}',
                            },
                            {
                              visibleOn: '${DOWNLOAD_FILE && isDownload}',
                              type: 'button',
                              label: '下载',
                              level: 'link',
                              onClick: async (event, data) => {
                                console.log(data, 'data');
                                try {
                                  const res = await downloadFile({
                                    fileIdEn: data?.data?.downloadFileId,
                                  });
                                  fileDownload(res);
                                } catch (error) {
                                  console.log(error, 'error');
                                  if (
                                    error?.data?.type === 'application/json'
                                  ) {
                                    const reader = new FileReader();
                                    reader.readAsText(error.data, 'utf-8');
                                    reader.onload = function () {
                                      const errData = JSON.parse(
                                        reader?.result,
                                      );
                                      message.error(
                                        errData?.message || '操作失败!',
                                      );
                                    };
                                  } else {
                                    message.error(
                                      error?.data?.message || '操作失败!',
                                    );
                                  }
                                }
                              },
                            },
                          ],
                          toggled: true,
                        },
                      ],
                    },
                    true,
                    true,
                  ),
                ],
              },
            ],
          },
          ...handleJson(type),
        ],
        true,
      ),
    }),
  });
};
