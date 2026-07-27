/* eslint-disable  */
import { HTTP_CODE } from '@/constant/httpCode';
import { lawCaseTag, lawCompanySimpleGet } from '@/services/allCasePool';
import { clearUrlParams, setStorageKey } from '@/utils/index';
import { addRule } from '@dataseed/amis';
import { history } from 'umi';

import {
  batchStatusOptions,
  caseStatusOptions,
  tagStatus,
  tagType,
} from '../constant';

export const Form = (props) => {
  const { setFormValue } = props;

  addRule('validationsDec', (values, value) => {
    const list = value?.split('\n')?.map((i) => i?.trim());
    if (value && list.length > 500) {
      return {
        error: true,
        msg: `已输入条${list.length}, 超出最大限制500条`,
      };
    }
    return true;
  });

  return {
    title: '',
    submitText: '',
    mode: 'horizontal',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'batchNo_form',
            type: 'input-text',
            clearable: true,
            label: '批次号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'orderNo_form',
            type: 'input-text',
            clearable: true,
            label: '订单号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            label: 'uid',
            clearable: true,
            minRows: 1,
            maxRows: 3,
            type: 'textarea',
            name: 'uids_form',
            placeholder: '支持一次性查询多条，每条数据一行',
            validateOnChange: true,
            validations: {
              validationsDec: true,
            },
          },
          {
            name: 'customerName_form',
            type: 'input-text',
            clearable: true,
            label: '客户姓名',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'caseProcess_form',
            type: 'nested-select',
            clearable: true,
            label: '案件进展',
            onlyLeaf: true,
            options: batchStatusOptions,
            columnRatio: 4,
          },
          {
            name: 'companyShortName_form',
            type: 'input-text',
            clearable: true,
            label: '公司简称',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'caseStatus_form',
            type: 'select',
            clearable: true,
            label: '案件状态',
            options: caseStatusOptions,
            columnRatio: 4,
          },
          {
            name: 'transferSubject_form',
            type: 'select',
            clearable: true,
            label: '债权主体',
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'get',
              url: '${window:CONTEXT_PATH}law/transfer/subject/list',
            },
            columnRatio: 4,
          },
          {
            className: 'input-date-className',
            type: 'ds-date-range-picker',
            name: 'date_form',
            label: '委案到期日',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
          {
            type: 'select',
            clearable: true,
            name: 'tagStatus_form',
            label: '打标状态',
            options: tagStatus,
            columnRatio: 4,
          },
          {
            name: 'remarkLike_form',
            type: 'input-text',
            clearable: true,
            label: '备注',
            placeholder: '请输入',
            maxLength: 50,
            columnRatio: 4,
          },
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'clear',
        label: '重 置',
        onEvent: {
          click: {
            actions: [
              {
                actionType: 'custom',
                script: (context, doAction, e) => {
                  clearUrlParams();
                  setFormValue({});
                  doAction({
                    actionType: 'setValue',
                    componentId: 'allCasePool_ID',
                    args: {
                      value: {
                        formBatchRecycleValue: {},
                      },
                    },
                  });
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
    onEvent: {
      change: {
        actions: [
          {
            actionType: 'custom',
            script: (context, doAction, e) => {
              const value = e.data;

              const formValues = {
                tagStatus: value.tagStatus_form,
                batchNo: value.batchNo_form,
                orderNo: value.orderNo_form,
                uid: value?.uids_form
                  ? value?.uids_form?.split('\n')?.map((i) => i?.trim())
                  : undefined,
                customerName: value.customerName_form,
                caseProcess: value.caseProcess_form,
                companyShortName: value.companyShortName_form,
                caseStatus: value.caseStatus_form,
                transferSubject: value.transferSubject_form,
                entrustStartTime: value?.date_form
                  ? value?.date_form[0]
                  : undefined,
                entrustEndTime: value?.date_form
                  ? value?.date_form[1]
                  : undefined,
                remarkLike: value.remarkLike_form,
              };

              setFormValue({ ...formValues });
              doAction({
                actionType: 'setValue',
                componentId: 'allCasePool_ID',
                args: {
                  value: {
                    formBatchRecycleValue: { ...formValues },
                  },
                },
              });
            },
          },
        ],
      },
    },
  };
};

export const Table = (props) => {
  return [
    {
      name: 'batchNo',
      label: '批次号',
      width: 160,
      type: 'tooltip-wrapper',
      content: '${batchNo}',
      innerStyle: {
        maxWidth: `160px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'orderNo',
      label: '订单号',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${orderNo}',
      innerStyle: {
        maxWidth: `100px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'uid',
      label: 'uid',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${uid}',
      innerStyle: {
        maxWidth: `100px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'cusNam',
      label: '客户姓名',
      width: 100,
    },
    {
      name: 'caseStatus',
      label: '案件状态',
      width: 100,
    },
    {
      name: 'tagStatusDesc',
      label: '打标状态',
      width: 100,
    },
    {
      name: 'tagDesc',
      label: '打标说明',
      width: 100,
    },
    {
      name: 'companyShortName',
      label: '公司简称',
      width: 100,
    },
    {
      name: 'caseProgress',
      label: '案件进展',
      width: 100,
    },
    {
      name: 'subMai',
      label: '债权主体',
      width: 100,
    },
    {
      name: 'bnkNam',
      label: '资方名称',
      width: 100,
    },
    {
      name: 'guaCmp',
      label: '担保公司',
      width: 100,
    },
    {
      name: 'remark',
      label: '备注',
      width: 100,
    },
    {
      name: 'prcAmt',
      label: '放款金额',
      width: 100,
    },
    {
      name: 'ovdDay',
      label: '逾期天数',
      width: 150,
    },
    {
      name: 'unpaidAmt',
      label: '委案总额',
      width: 100,
    },
    {
      name: 'lftRepPrc',
      label: '委案本金',
      width: 150,
    },
    {
      name: 'stgNum',
      label: '借款期限',
      width: 100,
    },
    {
      name: 'payOffCnt',
      label: '已还期数',
      width: 150,
    },
    {
      name: 'lftRepInt',
      label: '委案利息',
      width: 150,
    },
    {
      name: 'lftRepGuaFee',
      label: '委案担保费',
      width: 150,
    },
    {
      name: 'lftRepIts',
      label: '委案罚息',
      width: 150,
    },
    {
      name: 'lftRepLatFee',
      label: '委案滞纳金',
      width: 150,
    },
    {
      name: 'entrustEndDate',
      label: '委案到期日',
      width: 150,
    },
    {
      type: 'operation',
      label: '操作',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          onClick: (e, data) => {
            setStorageKey('detailOrderNo', data.data.orderNo);
            setStorageKey('whenceRoute', '/case-manage/all-case-pool');
            history.push(`/case-manage/all-case-pool/${data.data.orderNo}`);
          },
        },
        {
          visibleOn:
            "${SENDTEXT && (caseStatus === '待发送债转短信' || caseStatus === '待发送回购短信')}",
          type: 'button',
          label: '发送短信',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '${window:CONTEXT_PATH}sms/case/template',
            method: 'get',
            data: {
              orderNo: '${orderNo}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === HTTP_CODE.SUCCESS ? 0 : status,
                data: {
                  ...res.data,
                  templateCode: `${res.data.templateCode} - ${res.data.templateName}`,
                },
              };
            },
          },
          feedback: {
            title: '发送短信',
            body: [
              {
                type: 'form',
                api: {
                  url: '${window:CONTEXT_PATH}sms/send/case?orderNo=${orderNo}',
                  method: 'post',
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
                    name: 'templateCode',
                    disabled: true,
                    label: '短信模版',
                  },
                ],
              },
            ],
            actions: [
              {
                type: 'button',
                reload: 'none',
                actionType: 'close',
                label: '取 消',
              },
              {
                reload: 'none',
                type: 'button',
                actionType: 'submit',
                label: '提 交',
                primary: true,
              },
            ],
          },
        },
        {
          visibleOn: "${MARKING && tagStatus === 'FAIL'}",
          type: 'button',
          label: '手动打标',
          level: 'link',
          actionType: 'dialog',
          dialog: {
            title: '手动打标确认',
            showCloseButton: false,
            showErrorMsg: false,
            body: {
              type: 'form',
              initApi: {
                sendOn: '${companyCode}',
                method: 'get',
                url: lawCompanySimpleGet,
                data: {
                  companyCode: '${companyCode}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                    data: {
                      ...res.data,
                    },
                  };
                },
              },
              api: {
                url: lawCaseTag,
                method: 'post',
                data: {
                  tagType: '${tagType}',
                  orderNo: '${orderNo}',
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
                  required: true,
                  type: 'select',
                  name: 'tagType',
                  placeholder: '请选择打标类型',
                  label: '打标类型',
                  options: tagType,
                },
                {
                  visibleOn: "${tagType === 'LITIGATION'}",
                  disabled: true,
                  type: 'input-text',
                  name: 'fullName',
                  label: '公司全称',
                },
              ],
            },
          },
        },
      ],
      toggled: true,
    },
  ];
};
