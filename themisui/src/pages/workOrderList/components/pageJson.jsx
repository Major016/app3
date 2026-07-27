/* eslint-disable */
import { getBasicListSchemaV2 } from '@dataseed/amis-utils';

import { getselectOps, listApi } from '@/services/workOrderListService';

import { complaintHandlingModal } from './complaintHandlingModal';
import { reassignModal } from './reassignModal';

export const crudJson = {
  type: 'page',
  className: 'bg-light',
  id: 'workOrderPage',
  body: getBasicListSchemaV2({
    filterFormAdvanceSearchAble: true,
    id: 'workOrderCrud',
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
      url: listApi,
      method: 'post',
      data: {
        bpmNo: '${bpmNo_form}',
        uid: '${uid_form}',
        mobile: '${mobile_form}',
        caseNumber: '${caseNumber_form}',
        orderStatus: '${orderStatus_form}',
        orderBeginTime:
          "${order_date ? SPLIT(order_date,',')[0] + ' 00:00:00' : ''}",
        orderEndTime:
          "${order_date ? SPLIT(order_date,',')[1] + ' 23:59:59' : ''}",
        taskType: '${taskType_form}',
        handleBeginTime:
          "${handle_date ? SPLIT(handle_date,',')[0] + ' 00:00:00' : ''}",
        handleEndTime:
          "${handle_date ? SPLIT(handle_date,',')[1] + ' 23:59:59' : ''}",
        defaultDate: '${default|creactTime}',
        auditStatus: '${auditStatus_form}',
        isUrgent: '${isUrgent_form}',
        handler: '${handler_form}',
        pageNum: '${page}',
        pageSize: '${perPage}',
        orderType: '${orderType}',
      },
      requestAdaptor(api) {
        for (const item in api.data) {
          if (api.data[item] === '' || !api.data[item]) {
            api.data[item] = undefined;
          }
        }
        if (!api.data.orderBeginTime && !api.data.orderEndTime) {
          api.data.orderBeginTime = `${api.data.defaultDate[0]} 00:00:00`;
          api.data.orderEndTime = `${api.data.defaultDate[1]} 23:59:59`;
        }
        api.data.defaultDate = undefined;
        return {
          ...api,
          data: { ...api.data },
        };
      },
    },
    filter: {
      id: 'form_id',
      title: '',
      body: [
        {
          type: 'input-text',
          name: 'bpmNo_form',
          label: '工单编号',
          placeholder: '输入工单编号',
          columnRatio: 4,
        },
        {
          type: 'input-text',
          name: 'uid_form',
          label: 'uid',
          placeholder: '输入uid',
          columnRatio: 4,
        },
        {
          type: 'input-text',
          name: 'mobile_form',
          label: '手机号码',
          placeholder: '输入手机号码',
          columnRatio: 4,
        },
        {
          type: 'input-text',
          name: 'caseNumber_form',
          label: '客户号',
          placeholder: '输入客户号',
          columnRatio: 4,
        },
        {
          label: '工单状态',
          name: 'orderStatus_form',
          type: 'select',
          labelField: 'name',
          valueField: 'code',
          source: {
            method: 'get',
            url: getselectOps,
            data: {
              code: 'workOrderStatus',
            },
          },
          columnRatio: 4,
          placeholder: '请选择工单状态',
          clearable: true,
        },
        {
          id: 'order_date_form_id',
          type: 'ds-date-range-picker',
          name: 'order_date',
          label: '工单创建时间',
          format: 'YYYY-MM-DD',
          value: '${default|creactTime}',
          columnRatio: 4,
          allowClear: false,
        },
        {
          label: '任务摘要',
          name: 'taskType_form',
          type: 'select',
          labelField: 'name',
          valueField: 'code',
          source: {
            method: 'get',
            url: getselectOps,
            data: {
              code: 'workOrderTaskType',
            },
          },
          placeholder: '选择任务摘要',
          clearable: true,
          columnRatio: 4,
        },
        {
          name: 'handle_date',
          type: 'ds-date-range-picker',
          label: '处理时间',
          format: 'YYYY-MM-DD',
          columnRatio: 4,
        },
        {
          label: '审批结果',
          name: 'auditStatus_form',
          type: 'select',
          labelField: 'name',
          valueField: 'code',
          source: {
            method: 'get',
            url: getselectOps,
            data: {
              code: 'workOrderAuditStatus',
            },
          },
          placeholder: '选择审批结果',
          clearable: true,
          columnRatio: 4,
        },
        {
          label: '是否加急',
          name: 'isUrgent_form',
          type: 'select',
          options: [
            {
              label: '是',
              value: '1',
            },
            {
              label: '否',
              value: '0',
            },
          ],
          placeholder: '选择是否加急',
          clearable: true,
          columnRatio: 4,
        },
        {
          label: '处理人',
          type: 'input-text',
          name: 'handler_form',
          placeholder: '输入处理人',
        },
        {
          label: '工单类型',
          name: 'orderType',
          type: 'select',
          options: [
            {
              label: '催收转办',
              value: 'COLLECTION_TRANSFER',
            },
            {
              label: '投诉处理',
              value: 'COMPLAINT_DEAL',
            },
            {
              label: '投诉材料上传',
              value: 'COMPLAINT_FILE_UPLOAD',
            },
          ],
          placeholder: '选择工单类型',
          clearable: true,
          columnRatio: 4,
        },
      ],
      actions: [
        {
          type: 'button',
          label: '重 置',
          onEvent: {
            click: {
              actions: [
                {
                  actionType: 'clear',
                  componentId: 'form_id',
                },
                {
                  actionType: 'setValue',
                  componentId: 'order_date_form_id',
                  args: {
                    value: '${default|creactTime}',
                  },
                },
              ],
            },
          },
        },
        {
          type: 'submit',
          level: 'primary',
          label: '查 询',
        },
      ],
    },
    columns: [
      {
        name: 'sourceDesc',
        label: '渠道',
        width: 80,
      },
      {
        name: 'orderTypeDesc',
        label: '工单类型',
        width: 120,
      },
      {
        name: 'bpmNo',
        label: '工单编号',
        type: 'flex',
        gap: true,
        items: [
          {
            type: 'icon',
            icon: 'fas fa-exclamation',
            className: 'pm-text-danger pm-mr-1',
            visibleOn: '${view}',
          },
          {
            type: 'typography',
            text: '${bpmNo}',
            ellipsis: {
              width: 150,
            },
          },
        ],
      },
      {
        name: 'caseNumber',
        label: '客户号',
      },
      {
        name: 'uid',
        label: 'uid',
        type: 'typography',
        text: '${uid}',
        ellipsis: {
          width: 150,
        },
      },
      {
        name: 'mobile',
        label: '手机号码',
      },
      {
        name: 'isUrgentDesc',
        label: '是否加急',
      },
      {
        name: 'createdAt',
        label: '工单创建时间',
      },
      {
        name: 'orderStatusDesc',
        label: '工单状态',
      },
      {
        name: 'taskTypeDesc',
        label: '任务摘要',
      },
      {
        name: 'handler',
        label: '处理人',
      },
      {
        name: 'handleTime',
        label: '处理时间',
      },
      {
        name: 'handleResult',
        label: '处理结果',
      },
      {
        name: 'auditStatusDesc',
        label: '审批结果',
      },
      {
        fixed: 'right',
        type: 'operation',
        label: '操作',
        buttons: [
          {
            visibleOn: '${LOOK}',
            label: '查看',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            // dialog: modal('detail'),
            dialog: complaintHandlingModal('detail'),
          },
          {
            visibleOn:
              '${{auth:REASSIGN,orderStatus:orderStatus,auditStatus:auditStatus,auditResult:auditResult,handleOrder:handleOrder}|reassignShow}',
            label: '转派',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: reassignModal(),
          },
          // {
          //   // visibleOn:
          //   //   '${{auth:WORK_ORDER_HANDLE,orderStatus:orderStatus,auditStatus:auditStatus,auditResult:auditResult,handleOrder:handleOrder,workOrder:workOrder}|handleAuth1}',
          //   label: '工单处理',
          //   type: 'button',
          //   level: 'link',
          //   actionType: 'dialog',
          //   dialog: modal('detail'),
          // },
          {
            visibleOn:
              '${{auth:WORK_ORDER_HANDLE,orderStatus:orderStatus,auditStatus:auditStatus,auditResult:auditResult,handleOrder:handleOrder}|handleAuth}',
            label: '工单处理',
            type: 'button',
            level: 'link',
            actionType: 'dialog',
            dialog: complaintHandlingModal('workOrder'),
          },
          {
            visibleOn:
              '${{auth:WORK_ORDER_HANDLE,orderStatus:orderStatus,auditStatus:auditStatus,auditResult:auditResult,handleOrder:handleOrder}|handleAuth2}',
            label: '工单处理',
            type: 'button',
            level: 'link',
            actionType: 'toast',
            toast: {
              items: [
                {
                  body: '无处理工单权限，请选择属于自己或所负责机构下的工单！',
                  level: 'error',
                },
              ],
            },
          },
        ],
      },
    ],
  }),
};
