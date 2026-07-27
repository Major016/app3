/* eslint-disable no-template-curly-in-string */
import { getSubjectUrl } from '../../services/assetBatchList';
import { updateAppRepayUrl } from '../../services/assetBatchList/requestUrl';
/**
 * 搜索参数
 */
export const searchParams = {
  soldStartTime: '${soldTime[0]|default:undefined}' /** 出让开始时间 */,
  soldEndTime: '${soldTime[1]|default:undefined}' /** 出让结束时间 */,
  batchNo: '${batchNo|default:undefined}' /** 资产批次号 */,
  updatedBy: '${updatedBy|default:undefined}' /** 操作人 */,
  createdStartTime: '${createdAt[0]|default:undefined}' /** 创建开始时间 */,
  createdEndTime: '${createdAt[1]|default:undefined}' /** 创建结束时间 */,
  pageSize: '${perPage|default:undefined}',
  assignedSubject: '${assignedSubject|default:undefined}',
  pageNum: '${page|default:undefined}',
  companyShortName: '${companyShortName|default:undefined}' /** 公司简称 */,
  transferSubject: '${transferSubject|default:undefined}' /** 债权主体 */,
  packetStartTime: '${packetTime[0]|default:undefined}' /** 封包开始时间 */,
  packetEndTime: '${packetTime[1]|default:undefined}' /** 封包结束时间 */,
  batchStatus: '${batchStatus|default:undefined}' /** 状态 */,
};
/**
 * 状态枚举
 */
export const STATUS_OPTIONS = [
  // {
  //   label: '初始化',
  //   value: 'INIT',
  // },
  // {
  //   label: '待出让',
  //   value: 'TO_BE_SOLD',
  // },
  {
    label: '待封包',
    value: 'WAIT_PACKET',
  },
  {
    label: '封包审批中',
    value: 'PACKET_APPLYING',
  },
  {
    label: '已封包',
    value: 'PACKET',
  },
  {
    label: '待发送债转短信',
    value: 'TO_SEND_TRANSFER_MSG',
  },
  {
    label: '出让审批中',
    value: 'SOLD_APPLYING',
  },
  {
    label: '已出让',
    value: 'SOLD',
  },
  // {
  //   label: '已剔除',
  //   value: 'ELIMINATE',
  // },
  // {
  //   label: '已结清',
  //   value: 'SQUARE',
  // },
];
/**
 * 搜索条件
 */
export const search = [
  {
    name: 'batchNo',
    label: '资产包批次号',
    type: 'input-text',
    clearable: true,
    placeholder: '输入批次号',
  },
  {
    name: 'companyShortName',
    label: '公司简称',
    type: 'input-text',
    clearable: true,
    placeholder: '输入公司简称',
  },
  {
    clearable: true,
    type: 'select',
    name: 'transferSubject',
    label: '债权主体',
    labelField: 'name',
    valueField: 'code',
    source: {
      method: 'get',
      url: getSubjectUrl,
    },
    placeholder: '选择债权主体',
  },
  {
    label: '受让主体',
    name: 'assignedSubject',
    type: 'input-text',
    clearable: true,
    placeholder: '输入受让主体',
  },
  {
    clearable: true,
    type: 'select',
    name: 'batchStatus',
    label: '状态',
    placeholder: '选择状态',
    options: STATUS_OPTIONS,
  },
  {
    label: '操作人',
    name: 'updatedBy',
    type: 'input-text',
    clearable: true,
    placeholder: '输入操作人',
  },
  {
    type: 'ds-date-range-picker',
    label: '创建时间',
    name: 'createdAt',
    showTime: true,
  },
  {
    type: 'ds-date-range-picker',
    label: '封包时间',
    name: 'packetTime',
    showTime: true,
  },
  {
    type: 'ds-date-range-picker',
    label: '出让时间',
    name: 'soldTime',
    showTime: true,
  },
];

/**
 * 列表展示项
 */
export const columns = [
  {
    name: 'batchNo',
    label: '资产包批次号',
    type: 'typography',
    text: '${batchNo}',
    ellipsis: {
      width: 150,
    },
  },
  {
    name: 'companyShortName',
    label: '公司简称',
    type: 'typography',
    text: '${companyShortName}',
    ellipsis: {
      width: 150,
    },
  },
  {
    name: 'transferSubjectDesc',
    label: '债权主体',
    width: 100,
  },
  {
    label: '受让主体',
    name: 'assignedSubject',
    type: 'typography',
    text: '${assignedSubject}',
    ellipsis: {
      width: 100,
    },
  },
  {
    label: '状态',
    name: 'batchStatusDesc',
    width: 140,
  },
  {
    label: '客户数',
    name: 'customerCount',
  },
  {
    label: '资产笔数',
    name: 'caseCount',
  },
  {
    label: '资产总额',
    name: 'totalUnpaidAmt',
    type: 'number',
    kilobitSeparator: true,
    precision: 2,
  },
  {
    label: '债转本金总额',
    name: 'totalUnpaidPrincipal',
    type: 'number',
    kilobitSeparator: true,
    precision: 2,
  },
  {
    label: '封包时间',
    name: 'packetTime',
    width: 180,
  },
  {
    label: '出让时间',
    name: 'soldTime',
    width: 180,
  },
  {
    label: '材料是否推送',
    name: 'sftpSend',
    type: 'mapping',
    map: {
      1: '是',
      0: '否',
    },
  },
  {
    label: 'APP还款',
    type: 'container',
    body: {
      type: 'form',
      data: {
        supportAppRepay: '${supportAppRepay}',
        batchNo: '${batchNo}',
      },
      actions: [],
      wrapWithPanel: false,
      body: [
        {
          type: 'switch',
          name: 'supportAppRepay',
          id: 'appRepaySwitch-${batchNo}',
          trueValue: 1,
          falseValue: 0,
          disabledOn: '${!APP_REPAY}',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'dialog',
                  args: {
                    data: {
                      supportAppRepay: '${event.value}',
                      batchNo: '${batchNo}',
                    },
                    dialog: {
                      type: 'dialog',
                      title: false,
                      showCloseButton: false,
                      showLoading: false,
                      data: {
                        batchNo: '${batchNo}',
                        supportAppRepay: '${supportAppRepay}',
                      },
                      body: [
                        {
                          type: 'form',
                          body: [
                            {
                              type: 'tpl',
                              tpl: '是否${supportAppRepay ? "开启" : "关闭"}APP还款？',
                            },
                          ],
                          api: {
                            method: 'post',
                            url: updateAppRepayUrl,
                            data: {
                              batchNo: '${batchNo}',
                              supportAppRepay: '${supportAppRepay}',
                            },
                            adaptor: (payload, res) => {
                              const status = Number(res?.code);
                              return {
                                status: status === 17000200 ? 0 : status,
                                msg: res?.message,
                              };
                            },
                          },
                          onEvent: {
                            submitSucc: {
                              actions: [
                                {
                                  actionType: 'reload',
                                  componentId: 'asset-batch-list',
                                },
                              ],
                            },
                          },
                        },
                      ],
                      onEvent: {
                        cancel: {
                          actions: [
                            {
                              actionType: 'setValue',
                              componentName: 'supportAppRepay',
                              args: {
                                value: '${supportAppRepay === 1 ? 0 : 1}',
                              },
                            },
                          ],
                        },
                      },
                    },
                  },
                },
              ],
            },
          },
        },
      ],
    },
  },
  {
    label: '备注',
    name: 'remarks',
    type: 'tooltip-wrapper',
    disabledOn: '${remarks.length <= 2 || !remarks || remarks.length === 0}',
    content: {
      type: 'each',
      value: '${remarks || []}',
      items: {
        type: 'wrapper',
        size: 'none',
        body: '<%= data.item %>',
      },
    },
    body: [
      /** 备注 长度不超过 2个 */
      {
        type: 'typography',
        text: '${remarks[0]}',
        visibleOn: '${remarks.length <= 2 && remarks.length > 0}',
        ellipsis: {
          width: 200,
        },
      },
      /** 备注 长度超过 2个 */
      {
        type: 'typography',
        text: '${remarks[0]}',
        visibleOn: '${remarks.length > 2}',
        ellipsis: {
          width: 200,
          tooltipMode: 'none',
        },
      },
      /** 备注 长度不超过 2个 */
      {
        /** 防止第二个 typography 在没有出现省略号的情况下出现提示框 */
        type: 'wrapper',
        size: 'none',
        visibleOn: '${remarks.length === 2}',
        body: [
          {
            type: 'typography',
            text: '${remarks[1]}',
            ellipsis: {
              width: 200,
            },
          },
        ],
      },
      /** 备注 长度超过 2个 */
      {
        type: 'typography',
        text: '${remarks[1]}',
        visibleOn: '${remarks.length > 2}',
        ellipsis: {
          width: 200,
          tooltipMode: 'none',
        },
      },
      /** 无值时展示 */
      {
        type: 'typography',
        visibleOn: '${remarks.length === 0 || !remarks}',
        text: '',
      },
    ],
  },
  {
    label: '创建时间',
    name: 'createdAt',
    width: 180,
  },
  {
    label: '操作人',
    name: 'updatedBy',
    width: 100,
  },
  {
    label: '更新时间',
    name: 'updatedAt',
    width: 180,
  },
];
