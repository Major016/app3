/* eslint-disable */

import { HTTP_CODE } from '@/constant/httpCode';
import { orderMobileDecode } from '@/services/workOrderListService';
import { fileBase64Download } from '@/utils/fileBase64Download';
// 工单类型:COLLECTION_TRANSFER——催收转办,COMPLAINT_APPEASEMENT——投诉安抚
export const orderInfo1 = (type) => {
  return [
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'bpmNo',
          label: '工单编号',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'uid',
          label: 'uid',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'userName',
          label: '客户姓名',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'caseNumber',
          label: '客户号',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'mobile',
          label: '手机号',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'contactName',
          label: '联系人名称',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'taskTypeDesc',
          label: '任务摘要',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'contactRelationDesc',
          label: '与客户关系',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'group',
          label: '可联号码',
          className: 'eye-wrapper',
          withoutMarginBottom: true,
          body: [
            {
              type: 'flex',
              justify: 'flex-start',
              items: [
                {
                  visibleOn: '${!viewicon}',
                  type: 'input-text',
                  className: 'pm-mb-0',
                  name: 'contactMobile',
                  label: false,
                },
                {
                  visibleOn: '${viewicon}',
                  type: 'input-text',
                  className: 'pm-mb-0',
                  name: 'mobileView',
                  label: false,
                },
                {
                  type: 'icon',
                  icon: 'view',
                  className: 'icon-eye pm-ml-1 text-info',
                  visible: type === 'workOrder',
                  visibleOn: '${EYE && viewicon && contactMobile}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          componentId: 'detail_modal_id',
                          actionType: 'setValue',
                          args: {
                            value: {
                              viewicon: false,
                            },
                          },
                        },
                      ],
                    },
                  },
                },
                {
                  type: 'icon',
                  icon: 'invisible',
                  className: 'icon-eye pm-ml-1 text-info',
                  visible: type === 'workOrder',
                  visibleOn: '${EYE && !viewicon && contactMobile}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: orderMobileDecode,
                              method: 'post',
                              data: {
                                bpmNo: '${bpmNo}',
                              },
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  data: {
                                    ...res.data,
                                    code: status,
                                  },
                                  status:
                                    status === HTTP_CODE.SUCCESS ? 0 : status,
                                  msg:
                                    status === HTTP_CODE.SUCCESS
                                      ? undefined
                                      : res.message,
                                };
                              },
                            },
                          },
                        },
                        {
                          expression:
                            '${event.data.code && event.data.code === 17000200}',
                          componentId: 'detail_modal_id',
                          actionType: 'setValue',
                          args: {
                            value: {
                              viewicon: true,
                              mobileView: '${event.data.mobile}',
                            },
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
        {
          type: 'input-text',
          name: 'contactTime',
          label: '可联时间',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'isUrgentDesc',
          label: '是否加急',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'orderStatusDesc',
          label: '工单状态',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'auditStatusDesc',
          label: '审批结果',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'textarea',
          name: 'userTag',
          label: '客户标签',
          minRows: 2,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'textarea',
          name: 'problemDescription',
          label: '问题描述',
          minRows: 2,
        },
      ],
    },
    {
      type: 'service',
      api: {
        method: 'get',
        url: '${window:CONTEXT_PATH}work/order/queryCertificateList',
        data: {
          bpmNo: '${bpmNo}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
            data: {
              certificates: payload || [],
            },
          };
        },
      },
      onEvent: {
        fetchInited: {
          actions: [
            {
              actionType: 'setValue',
              componentId: 'detail_modal_id',
              args: {
                value: {
                  certificates: '${certificates}',
                },
              },
            },
          ],
        },
      },
    },
    {
      type: 'group',
      body: [
        {
          label: '凭证',
          type: 'input-table',
          name: 'certificates',
          className: 'no-margin-bottom',
          columns: [
            {
              name: 'name',
              label: '凭证名称',
            },
            {
              fixed: 'right',
              type: 'operation',
              label: '操作',
              buttons: [
                // {
                //   visibleOn: "${minetype === '.pdf'}",
                //   label: '查看',
                //   type: 'button',
                //   level: 'link',
                //   actionType: 'dialog',
                //   dialog: {
                //     title: '查看',
                //     body: {
                //       type: 'pdf',
                //       pdfMode: 'original',
                //       className: 'pm-w-full',
                //       src: '${base64}',
                //     },
                //     actions: [],
                //   },
                // },
                // {
                //   visibleOn:
                //     "${minetype === '.jpg' || minetype === '.jepg' || minetype === '.png' || minetype === '.JPG' || minetype === '.JPEG' || minetype === '.PNG'}",
                //   label: '查看',
                //   type: 'button',
                //   level: 'link',
                //   actionType: 'dialog',
                //   dialog: {
                //     title: '查看',
                //     body: {
                //       width: '100%',
                //       height: '100%',
                //       type: 'image',
                //       src: '${base64}',
                //     },
                //     actions: [],
                //   },
                // },
                {
                  label: '下载',
                  type: 'button',
                  level: 'link',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            if (e?.data?.name && e?.data?.base64) {
                              const base64 = e?.data?.base64.split(',')[1];
                              fileBase64Download(e.data.name, base64);
                            }
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
      ],
    },
  ];
};

export const orderInfo2 = (type) => {
  return [
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'bpmNo',
          label: '工单编号',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'orderTypeDesc',
          label: '工单类型',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'caseNumber',
          label: '客户号',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'uid',
          label: 'uid',
          columnRatio: 4,
        },
        {
          type: 'button',
          label: '编辑',
          level: 'link',
          visible: type === 'workOrder',
          visibleOn: `\${UID_EDIT}`,
          actionType: 'dialog',
          dialog: {
            type: 'dialog',
            title: '编辑uid',
            body: {
              type: 'form',
              onEvent: {
                submitSucc: {
                  actions: [
                    {
                      actionType: 'close',
                    },
                    {
                      actionType: 'reload',
                      componentId: 'detail_modal_form_id',
                    },
                  ],
                },
              },
              api: {
                url: '${window:CONTEXT_PATH}work/order/uid/update',
                method: 'post',
                data: {
                  bpmNo: '${bpmNo}',
                  uid: '${uid}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  type: 'input-text',
                  name: 'uid',
                  required: true,
                  label: 'uid',
                },
              ],
            },
          },
          linkWithoutPadding: true,
          columnRatio: 2,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'userName',
          label: '客户姓名',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'mobile',
          label: '注册手机号',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'handler',
          label: '处理人',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'createdAt',
          label: '工单创建时间',
          columnRatio: 6,
        },
      ],
    },

    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'orderStatusDesc',
          label: '工单状态',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'auditStatusDesc',
          label: '审批结果',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'tpl',
      tpl: '工单内容',
      className: 'text-lg font-medium text-black',
    },
    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'complaintCategory',
          label: '投诉分类',
          columnRatio: 12,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'group',
          label: '可联号码',
          className: 'eye-wrapper',
          withoutMarginBottom: true,
          body: [
            {
              type: 'flex',
              justify: 'flex-start',
              items: [
                {
                  visibleOn: '${!viewicon}',
                  type: 'input-text',
                  className: 'pm-mb-0',
                  name: 'contactMobile',
                  label: false,
                },
                {
                  visibleOn: '${viewicon}',
                  type: 'input-text',
                  className: 'pm-mb-0',
                  name: 'mobileView',
                  label: false,
                },
                {
                  type: 'icon',
                  icon: 'view',
                  className: 'icon-eye pm-ml-1 text-info',
                  visible: type === 'workOrder',
                  visibleOn: '${EYE && viewicon && contactMobile}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          componentId: 'detail_modal_id',
                          actionType: 'setValue',
                          args: {
                            value: {
                              viewicon: false,
                            },
                          },
                        },
                      ],
                    },
                  },
                },
                {
                  type: 'icon',
                  icon: 'invisible',
                  className: 'icon-eye pm-ml-1 text-info',
                  visible: type === 'workOrder',
                  visibleOn: '${EYE && !viewicon && contactMobile}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: orderMobileDecode,
                              method: 'post',
                              data: {
                                bpmNo: '${bpmNo}',
                              },
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  data: {
                                    ...res.data,
                                    code: status,
                                  },
                                  status:
                                    status === HTTP_CODE.SUCCESS ? 0 : status,
                                  msg:
                                    status === HTTP_CODE.SUCCESS
                                      ? undefined
                                      : res.message,
                                };
                              },
                            },
                          },
                        },
                        {
                          expression:
                            '${event.data.code && event.data.code === 17000200}',
                          componentId: 'detail_modal_id',
                          actionType: 'setValue',
                          args: {
                            value: {
                              viewicon: true,
                              mobileView: '${event.data.mobile}',
                            },
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
        {
          type: 'input-text',
          name: 'complaintTime',
          label: '投诉发生时间',
          columnRatio: 6,
        },
      ],
    },

    {
      type: 'group',
      body: [
        {
          type: 'input-text',
          name: 'channelCategory',
          label: '渠道分类',
          columnRatio: 6,
        },
        {
          type: 'input-text',
          name: 'assetCategory',
          label: '资方来源分类',
          columnRatio: 6,
        },
      ],
    },
    {
      type: 'group',
      body: [
        {
          type: 'textarea',
          name: 'problemDescription',
          label: '问题描述',
          minRows: 2,
        },
      ],
    },
    {
      type: 'service',
      api: {
        method: 'get',
        url: '${window:CONTEXT_PATH}work/order/queryCertificateList',
        data: {
          bpmNo: '${bpmNo}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
            data: {
              certificates: payload || [],
            },
          };
        },
      },
      onEvent: {
        fetchInited: {
          actions: [
            {
              actionType: 'setValue',
              componentId: 'detail_modal_id',
              args: {
                value: {
                  certificates: '${certificates}',
                },
              },
            },
          ],
        },
      },
    },
    {
      type: 'group',
      body: [
        {
          label: '凭证',
          type: 'input-table',
          name: 'certificates',
          className: 'no-margin-bottom',
          columns: [
            {
              name: 'name',
              label: '凭证名称',
            },
            {
              fixed: 'right',
              type: 'operation',
              label: '操作',
              buttons: [
                // {
                //   visibleOn: "${minetype === '.pdf'}",
                //   label: '查看',
                //   type: 'button',
                //   level: 'link',
                //   actionType: 'dialog',
                //   dialog: {
                //     title: '查看',
                //     body: {
                //       type: 'pdf',
                //       pdfMode: 'original',
                //       className: 'pm-w-full',
                //       src: '${base64}',
                //     },
                //     actions: [],
                //   },
                // },
                // {
                //   visibleOn:
                //     "${minetype === '.jpg' || minetype === '.jepg' || minetype === '.png' || minetype === '.JPG' || minetype === '.JPEG' || minetype === '.PNG'}",
                //   label: '查看',
                //   type: 'button',
                //   level: 'link',
                //   actionType: 'dialog',
                //   dialog: {
                //     title: '查看',
                //     body: {
                //       width: '100%',
                //       height: '100%',
                //       type: 'image',
                //       src: '${base64}',
                //     },
                //     actions: [],
                //   },
                // },
                {
                  label: '下载',
                  type: 'button',
                  level: 'link',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            if (e?.data?.name && e?.data?.base64) {
                              const base64 = e?.data?.base64.split(',')[1];
                              fileBase64Download(e.data.name, base64);
                            }
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
      ],
    },
  ];
};
