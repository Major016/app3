/* eslint-disable */
// 导入用于生成表单、标题、对话框面板等的工具函数
import {
  generateGroupForm,
  generateHeaderTitle,
  getDialogGroupPanelSchema,
  getMiddleSizeDialogSchema,
  getWithoutMarginsCRUDSchemaV2,
} from '@dataseed/amis-utils';

// 导入HTTP状态码常量
import { HTTP_CODE } from '@/constant/httpCode'; // HTTP状态码常量
// 导入工作单列表相关的服务函数
import {
  detail,
  handleRecordList,
  orderMobileDecode,
  workOrderHandle,
  workOrderReply,
} from '@/services/workOrderListService'; // 工作单列表服务
// 导入用于下载文件的工具函数
import { fileBase64Download } from '@/utils/fileBase64Download'; // 文件Base64下载工具

// 导入沟通结果的常量
import { resultsOfCommunication } from '../constant'; // 沟通结果常量

// 根据类型返回模态框的标题
const modalTitle = (type) => {
  switch (type) {
    case 'detail': // 如果类型是'detail'
      return '详情'; // 返回'详情'
    case 'workOrder': // 如果类型是'workOrder'
      return '工单处理'; // 返回'工单处理'
  }
};

// 根据类型返回模态框的API配置
const modalApi = (type) => {
  switch (type) {
    case 'detail': // 如果类型是'detail'
      return {}; // 返回空对象，因为详情不需要API配置
    case 'replyApply': // 如果类型是'replyApply'
      return {
        api: {
          url: workOrderReply, // 设置API的URL为workOrderReply
          method: 'post', // 设置请求方法为POST
          data: {
            bpmNo: '${bpmNo}', // 设置bpmNo参数
            uid: '${uid}', // 设置uid参数
            handleType: '${handleType_form}', // 设置handleType参数
            handleResult: '${handleResult_form}', // 设置handleResult参数
          },
          requestAdaptor(api) {
            // 请求适配器，用于处理请求数据
            for (const item in api.data) {
              // 遍历请求数据
              if (api.data[item] === '' || !api.data[item]) {
                // 如果数据为空或未定义
                api.data[item] = undefined; // 将其设置为undefined
              }
            }
            return api; // 返回处理后的API配置
          },
          adaptor: (payload, res) => {
            // 响应适配器，用于处理响应数据
            const status = Number(res?.code); // 获取响应状态码
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status, // 如果状态码为成功，则返回0，否则返回原状态码
              msg: res?.message, // 返回响应消息
            };
          },
        },
      };
    case 'workOrder': // 如果类型是'workOrder'
      return {
        api: {
          url: workOrderHandle, // 设置API的URL为workOrderHandle
          method: 'post', // 设置请求方法为POST
          data: {
            bpmNo: '${bpmNo}', // 设置bpmNo参数
            uid: '${uid}', // 设置uid参数
            remark: '${remark}', // 设置remark参数
            contactPhone: '${contactPhone_form}', // 设置contactPhone参数
            contactResult: '${contactResult_form}', // 设置contactResult参数
            isHandleApply: '${isHandleApply_form}', // 设置isHandleApply参数
            handleType:
              "${isHandleApply_form === 1 ? handleType_form : 'HANDLE_ORDER'}", // 根据isHandleApply参数设置handleType
            handleResult:
              "${isHandleApply_form === 1 ? handleResult_form : ''}", // 根据isHandleApply参数设置handleResult
          },
          requestAdaptor(api) {
            // 请求适配器，用于处理请求数据
            for (const item in api.data) {
              // 遍历请求数据
              if (api.data[item] === '' || !api.data[item]) {
                // 如果数据为空或未定义
                api.data[item] = undefined; // 将其设置为undefined
              }
            }
            return api; // 返回处理后的API配置
          },
          adaptor: (payload, res) => {
            // 响应适配器，用于处理响应数据
            const status = Number(res?.code); // 获取响应状态码
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status, // 如果状态码为成功，则返回0，否则返回原状态码
              msg: res?.message, // 返回响应消息
            };
          },
        },
      };
  }
};

// 根据类型返回模态框的表单配置
const handleJson = (type) => {
  switch (type) {
    case 'detail': // 如果类型是'detail'
      return []; // 返回空数组，因为详情不需要额外的表单配置
    case 'workOrder': // 如果类型是'workOrder'
      return [
        {
          type: 'panel', // 设置类型为panel
          title: generateHeaderTitle({
            // 设置标题
            type: 'tpl', // 设置标题类型为tpl
            tpl: '工单处理', // 设置标题内容为'工单处理'
          }),
          body: [
            {
              type: 'group', // 设置类型为group
              body: [
                {
                  required: true, // 设置为必填项
                  name: 'contactResult_form', // 设置表单字段名为'contactResult_form'
                  type: 'select', // 设置表单类型为select
                  label: '沟通结果', // 设置表单标签为'沟通结果'
                  options: resultsOfCommunication, // 设置选项为resultsOfCommunication常量
                },
                {
                  required: true, // 设置为必填项
                  name: 'contactPhone_form', // 设置表单字段名为'contactPhone_form'
                  type: 'input-text', // 设置表单类型为input-text
                  label: '联络号码', // 设置表单标签为'联络号码'
                  validateOnChange: true, // 设置为在输入时验证
                  validations: {
                    isPhoneNumber: true, // 设置验证规则为手机号验证
                  },
                },
              ],
            },
            {
              type: 'group', // 设置类型为group
              body: [
                {
                  visibleOn: "${contactResult_form === '咨询'}", // 设置可见条件为contactResult_form等于'咨询'
                  required: true, // 设置为必填项
                  type: 'textarea', // 设置表单类型为textarea
                  name: 'remark', // 设置表单字段名为'remark'
                  label: '备注', // 设置表单标签为'备注'
                  showCounter: true, // 设置显示计数器
                  maxLength: 200, // 设置最大长度为200
                  minRows: 2, // 设置最小行数为2
                },
                {
                  visibleOn: "${contactResult_form !== '咨询'}", // 设置可见条件为contactResult_form不等于'咨询'
                  type: 'textarea', // 设置表单类型为textarea
                  name: 'remark', // 设置表单字段名为'remark'
                  label: '备注', // 设置表单标签为'备注'
                  showCounter: true, // 设置显示计数器
                  maxLength: 200, // 设置最大长度为200
                  minRows: 2, // 设置最小行数为2
                },
              ],
            },
            {
              type: 'group', // 设置类型为group
              body: [
                {
                  name: 'isHandleApply_form', // 设置表单字段名为'isHandleApply_form'
                  type: 'radios', // 设置表单类型为radios
                  label: '是否提交回复申请', // 设置表单标签为'是否提交回复申请'
                  value: '0', // 设置默认值为'0'
                  options: [
                    {
                      label: '是', // 设置选项标签为'是'
                      value: 1, // 设置选项值为1
                    },
                    {
                      label: '否', // 设置选项标签为'否'
                      value: 0, // 设置选项值为0
                    },
                  ],
                },
              ],
            },
          ],
        },
      ];
  }
};

// 根据类型返回模态框的操作按钮配置
const actionsBtn = (type) => {
  if (type !== 'detail') {
    // 如果类型不是'detail'
    return [
      {
        type: 'button', // 设置类型为button
        actionType: 'cancel', // 设置操作类型为cancel
        label: '取 消', // 设置按钮标签为'取 消'
      },
      {
        type: 'submit', // 设置类型为submit
        level: 'primary', // 设置按钮级别为primary
        label: '确 认', // 设置按钮标签为'确 认'
      },
    ];
  } else {
    return []; // 返回空数组，因为详情不需要操作按钮
  }
};

// 根据类型返回模态框的完整配置
export const modal = (type) => {
  return getMiddleSizeDialogSchema({
    className: 'detail-modal', // 设置类名为'detail-modal'
    id: 'detail_modal_id', // 设置ID为'detail_modal_id'
    data: {
      EYE: '${EYE}', // 设置数据中的EYE字段
      viewicon: false, // 设置数据中的viewicon字段为false
      bpmNo: '${bpmNo}', // 设置数据中的bpmNo字段
    },
    showErrorMsg: false, // 设置是否显示错误消息为false
    showCloseButton: type === 'detail', // 设置是否显示关闭按钮，如果类型是'detail'则显示
    title: modalTitle(type), // 设置标题为modalTitle函数返回的值
    actions: actionsBtn(type), // 设置操作按钮为actionsBtn函数返回的值
    body: generateGroupForm({
      labelWidth: 120, // 设置标签宽度为120
      title: '', // 设置标题为空
      bodyClassName: 'pt-0 pb-0', // 设置主体类名为'pt-0 pb-0'
      panelClassName: 'pm-mb-0', // 设置面板类名为'pm-mb-0'
      initApi: {
        url: detail, // 设置初始化API的URL为detail
        method: 'get', // 设置请求方法为GET
        data: {
          bpmNo: '${bpmNo}', // 设置bpmNo参数
        },
        adaptor: (payload, res) => {
          // 响应适配器，用于处理响应数据
          const status = Number(res?.code); // 获取响应状态码
          return {
            data: {
              ...res.data, // 返回响应数据
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status, // 如果状态码为成功，则返回0，否则返回原状态码
            msg: status === HTTP_CODE.SUCCESS ? undefined : res.message, // 如果状态码为成功，则返回undefined，否则返回响应消息
          };
        },
      },
      ...modalApi(type), // 合并modalApi函数返回的API配置
      body: getDialogGroupPanelSchema(
        [
          {
            static: true, // 设置为静态内容
            type: 'panel', // 设置类型为panel
            className: 'mb-0', // 设置类名为'mb-0'
            title: generateHeaderTitle({
              // 设置标题
              type: 'tpl', // 设置标题类型为tpl
              tpl: '工单详情', // 设置标题内容为'工单详情'
            }),
            body: [
              {
                type: 'group', // 设置类型为group
                body: [
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'bpmNo', // 设置表单字段名为'bpmNo'
                    label: '工单编号', // 设置表单标签为'工单编号'
                    columnRatio: 6, // 设置列比例为6
                  },
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'uid', // 设置表单字段名为'uid'
                    label: 'uid', // 设置表单标签为'uid'
                    columnRatio: 6, // 设置列比例为6
                  },
                ],
              },
              {
                type: 'group', // 设置类型为group
                body: [
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'userName', // 设置表单字段名为'userName'
                    label: '客户姓名', // 设置表单标签为'客户姓名'
                    columnRatio: 6, // 设置列比例为6
                  },
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'caseNumber', // 设置表单字段名为'caseNumber'
                    label: '客户号', // 设置表单标签为'客户号'
                    columnRatio: 6, // 设置列比例为6
                  },
                ],
              },
              {
                type: 'group', // 设置类型为group
                body: [
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'mobile', // 设置表单字段名为'mobile'
                    label: '手机号', // 设置表单标签为'手机号'
                    columnRatio: 6, // 设置列比例为6
                  },
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'contactName', // 设置表单字段名为'contactName'
                    label: '联系人名称', // 设置表单标签为'联系人名称'
                    columnRatio: 6, // 设置列比例为6
                  },
                ],
              },
              {
                type: 'group', // 设置类型为group
                body: [
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'taskTypeDesc', // 设置表单字段名为'taskTypeDesc'
                    label: '任务摘要', // 设置表单标签为'任务摘要'
                    columnRatio: 6, // 设置列比例为6
                  },
                  {
                    type: 'input-text', // 设置表单类型为input-text
                    name: 'contactRelationDesc', // 设置表单字段名为'contactRelationDesc'
                    label: '与客户关系', // 设置表单标签为'与客户关系'
                    columnRatio: 6, // 设置列比例为6
                  },
                ],
              },
              {
                type: 'group', // 设置类型为group
                body: [
                  {
                    type: 'group', // 设置类型为group
                    label: '可联号码', // 设置标签为'可联号码'
                    className: 'eye-wrapper', // 设置类名为'eye-wrapper'
                    withoutMarginBottom: true, // 设置无底部边距
                    body: [
                      {
                        type: 'flex', // 设置类型为flex
                        justify: 'flex-start', // 设置对齐方式为flex-start
                        items: [
                          {
                            visibleOn: '${!viewicon}', // 设置可见条件为viewicon为false
                            type: 'input-text', // 设置表单类型为input-text
                            className: 'pm-mb-0', // 设置类名为'pm-mb-0'
                            name: 'contactMobile', // 设置表单字段名为'contactMobile'
                            label: false, // 设置无标签
                          },
                          {
                            visibleOn: '${viewicon}', // 设置可见条件为viewicon为true
                            type: 'input-text', // 设置表单类型为input-text
                            className: 'pm-mb-0', // 设置类名为'pm-mb-0'
                            name: 'mobileView', // 设置表单字段名为'mobileView'
                            label: false, // 设置无标签
                          },
                          {
                            type: 'icon', // 设置类型为icon
                            icon: 'view', // 设置图标为view
                            className: 'icon-eye pm-ml-1 text-info', // 设置类名为'icon-eye pm-ml-1 text-info'
                            visibleOn: '${EYE && viewicon && contactMobile}', // 设置可见条件为EYE为true且viewicon为true且contactMobile不为空
                            onEvent: {
                              click: {
                                actions: [
                                  {
                                    componentId: 'detail_modal_id', // 设置组件ID为'detail_modal_id'
                                    actionType: 'setValue', // 设置操作类型为setValue
                                    args: {
                                      value: {
                                        viewicon: false, // 设置viewicon为false
                                      },
                                    },
                                  },
                                ],
                              },
                            },
                          },
                          {
                            type: 'icon', // 设置类型为icon
                            icon: 'invisible', // 设置图标为invisible
                            className: 'icon-eye pm-ml-1 text-info', // 设置类名为'icon-eye pm-ml-1 text-info'
                            visibleOn: '${EYE && !viewicon && contactMobile}', // 设置可见条件为EYE为true且viewicon为false且contactMobile不为空
                            onEvent: {
                              click: {
                                actions: [
                                  {
                                    actionType: 'ajax', // 设置操作类型为ajax
                                    args: {
                                      api: {
                                        url: orderMobileDecode, // 设置API的URL为orderMobileDecode
                                        method: 'post', // 设置请求方法为POST
                                        data: {
                                          bpmNo: '${bpmNo}', // 设置bpmNo参数
                                        },
                                        adaptor: (payload, res) => {
                                          // 响应适配器，用于处理响应数据
                                          const status = Number(res?.code); // 获取响应状态
                                          return {
                                            data: {
                                              ...res.data,
                                              code: status,
                                            },
                                            status:
                                              status === HTTP_CODE.SUCCESS
                                                ? 0
                                                : status,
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
                                        const base64 =
                                          e?.data?.base64.split(',')[1];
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
            ],
          },
          {
            type: 'panel',
            bodyClassName: 'panel-body-no-padding-bottom',
            className: 'panel-body-no-margin-bottom',
            title: generateHeaderTitle({
              type: 'tpl',
              tpl: '处理历史',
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
                      },
                      columns: [
                        {
                          width: 100,
                          name: 'handleTypeDesc',
                          label: '处理类型',
                        },
                        {
                          width: 100,
                          name: 'handleTime',
                          label: '处理时间',
                        },
                        {
                          width: 100,
                          name: 'contactMobile',
                          label: '联络号码',
                        },
                        {
                          width: 100,
                          name: 'contactResult',
                          label: '沟通结果',
                        },
                        {
                          width: 250,
                          name: 'remark',
                          label: '备注',
                          type: 'container',
                          body: [
                            {
                              className: 'pm-ellipsis',
                              type: 'tooltip-wrapper',
                              content: '${remark}',
                              body: '${remark}',
                              visibleOn: '${remark}',
                            },
                            {
                              type: 'tpl',
                              tpl: '-',
                              className: 'text-muted',
                              visibleOn: '${!remark}',
                            },
                          ],
                        },
                        {
                          width: 100,
                          name: 'operatorName',
                          label: '处理人',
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
