/* eslint-disable  */
import { Form, Input } from 'antd';
import { history } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';

import { batchStatusOptions } from '../constant';
import AgreementModal from './agreementModal';
import RecycleModal from './recycleModal';

export const PageForm = () => {
  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'batchNo',
            type: 'input-text',
            clearable: true,
            label: '批次号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'companyShortName',
            type: 'input-text',
            clearable: true,
            label: '公司简称',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'transferSubject',
            type: 'select',
            clearable: true,
            label: '债权主体',
            columnRatio: 4,
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'get',
              url: '${window:CONTEXT_PATH}law/transfer/subject/list',
            },
          },
          {
            name: 'assignedSubject',
            type: 'input-text',
            clearable: true,
            label: '受让主体',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'batchStatus',
            type: 'select',
            clearable: true,
            label: '批次状态',
            options: batchStatusOptions,
            columnRatio: 4,
          },
          {
            name: 'updatedBy',
            type: 'input-text',
            clearable: true,
            label: '操作人',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            className: 'input-date-className',
            type: 'ds-date-range-picker',
            name: 'date',
            label: '创建时间',
            format: 'YYYY-MM-DD',
            columnRatio: 4,
          },
        ],
      },
    ],
    actions: [
      {
        type: 'reset',
        label: '重 置',
      },
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
    ],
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
      name: 'companyShortName',
      label: '公司简称',
      width: 100,
    },
    {
      name: 'transferSubject',
      label: '债权主体',
      width: 100,
    },
    {
      name: 'lawsuitMode',
      label: '业务模式',
      width: 100,
    },
    {
      name: 'assignedSubject',
      label: '受让主体',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${assignedSubject}',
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
      name: 'customerCount',
      label: '客户数',
      width: 100,
    },
    {
      name: 'caseCount',
      label: '案件笔数',
      width: 100,
    },
    {
      name: 'totalUnpaidPrincipal',
      label: '案件总额',
      width: 100,
    },
    {
      name: 'batchStatus',
      label: '批次状态',
      width: 100,
    },
    {
      name: 'entrustTime',
      label: '委案时间',
      width: 150,
    },
    {
      name: 'entrustEndDate',
      label: '委案到期日',
      width: 100,
    },
    {
      name: 'pushFileStatus',
      label: '材料是否推送',
      width: 100,
      type: 'mapping',
      map: {
        1: '是',
        0: '否',
      },
    },
    {
      name: 'remark',
      label: '备注',
      width: 100,
      type: 'tooltip-wrapper',
      content: '${remark}',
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
      name: 'createdAt',
      label: '创建时间',
      width: 150,
    },
    {
      name: 'updatedBy',
      label: '操作人',
      width: 100,
    },
    {
      name: 'updatedAt',
      label: '更新时间',
      width: 150,
    },
    {
      type: 'operation',
      label: '操作',
      width: 200,
      align: 'center',
      fixed: 'right',
      buttons: [
        {
          visibleOn:
            "${LOOKCASE && !((lawsuitMode === '债转诉讼' || lawsuitMode === '代理诉讼'|| lawsuitMode === '债转仲裁'|| lawsuitMode === '代理仲裁' || lawsuitMode === '') && batchStatus === '已回收')}",
          type: 'button',
          label: '查看案件',
          level: 'link',
          onClick: (e, data) => {
            history.push(
              `/case-manage/all-case-pool?batchNo_form=${data.data.batchNo}`,
            );
          },
        },
        {
          visibleOn: "${RECYCLE && batchStatus === '待委案'}",
          type: 'button',
          label: '回收',
          level: 'link',
          actionType: 'dialog',
          dialog: RecycleModal,
        },
        {
          visibleOn:
            "${GENERATION_PROTOCOL && (debtContractStatus === 'INIT' || debtContractStatus === 'FAIL')}",
          type: 'button',
          label: '生成协议',
          level: 'link',
          actionType: 'dialog',
          dialog: AgreementModal,
        },
        {
          visibleOn: "${WEICASE && batchStatus === '待委案'}",
          type: 'button',
          label: '委案',
          level: 'link',
          actionType: 'dialog',
          dialog: BatchCommitteeModal({}),
        },
        {
          visibleOn:
            "${LOOKAGREEMENT && debtContractStatus === 'GENERATED' && ((lawsuitMode === '债转诉讼'||lawsuitMode === '债转仲裁') && (batchStatus === '委案中' || batchStatus === '待发送债转短信' || batchStatus === '待发送回购短信' || batchStatus === '已回收'))}",
          type: 'button',
          label: '查看协议',
          level: 'link',
          onClick: (e, data) => {
            history.push(
              `/synthesis-manage/protocol-manage?batchNo=${data.data.batchNo}`,
            );
          },
        },
        {
          visibleOn:
            "${SENDNOTE && (batchStatus === '待发送债转短信' || batchStatus === '待发送回购短信')}",
          type: 'button',
          label: '发送短信',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '${window:CONTEXT_PATH}sms/template',
            method: 'get',
            data: {
              batchNo: '${batchNo}',
              orderNo: '${orderNo}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === HTTP_CODE.SUCCESS ? 0 : status,
                data: {
                  smsTemplateList: res.data,
                },
              };
            },
          },
          feedback: SendTextMessageModal(),
        },
        {
          visibleOn:
            "${GENERATESMS && (sendSmsReceipt === 0 && batchStatus === '委案中' && (lawsuitMode === '债转诉讼'||lawsuitMode === '债转仲裁'))}",
          type: 'button',
          label: '生成短信回执',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '${window:CONTEXT_PATH}batch/smsResult',
            method: 'get',
            data: {
              batchNo: '${batchNo}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === HTTP_CODE.SUCCESS ? 0 : status,
                data: { num: res.data },
              };
            },
          },
          feedback: GenerateSMSModal(),
        },
        {
          visibleOn: "${MATERIAL_PUSH && batchStatus === '委案中'}",
          type: 'button',
          label: '材料推送',
          level: 'link',
          actionType: 'dialog',
          dialog: MaterialPushModal({}),
        },
      ],
      toggled: true,
    },
  ];
};

// 批次委案
export const BatchCommitteeModal = (props) => {
  return {
    className: 'batchCommitteeModal',
    title: '批次委案',
    size: 'lg',
    body: {
      type: 'form',
      api: {
        url: '${window:CONTEXT_PATH}batch/entrust',
        method: 'post',
        data: {
          batchNo: '${batchNo}',
          assignedSubject: '${assignedSubject}',
          lawsuitMode: '${lawsuitMode1}',
          entrustDate: '${entrustDate}',
          remark: '${remark}',
        },
        requestAdaptor(api) {
          const newObj = JSON.parse(JSON.stringify(api.data));
          if (newObj.lawsuitMode === 'PROXY') {
            newObj.assignedSubject = undefined;
          }
          return {
            ...api,
            data: { ...newObj },
          };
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
          type: 'group',
          body: [
            {
              clearable: true,
              disabled: true,
              name: 'batchNo',
              type: 'input-text',
              label: '批次号',
            },
            {
              clearable: true,
              disabled: true,
              name: 'companyShortName',
              type: 'input-text',
              label: '公司简称',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              clearable: true,
              disabled: true,
              name: 'transferSubject',
              type: 'input-text',
              label: '债权主体',
            },
            {
              clearable: true,
              disabled: true,
              name: 'customerCount',
              type: 'input-text',
              label: '客户数',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              clearable: true,
              disabled: true,
              name: 'caseCount',
              type: 'input-text',
              label: '案件笔数',
            },
            {
              clearable: true,
              disabled: true,
              name: 'totalUnpaidPrincipal',
              type: 'input-text',
              label: '案件总额',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              clearable: true,
              required: true,
              label: '业务模式',
              type: 'select',
              name: 'lawsuitMode1',
              labelField: 'name',
              valueField: 'code',
              source: {
                method: 'get',
                url: '${window:CONTEXT_PATH}company/suit/mode/get',
                data: {
                  companyCode: '${companyCode}',
                },
              },
            },
            {
              visibleOn:
                "${lawsuitMode1 === 'DEBT_FOR_DEBT' || lawsuitMode1 === 'DEBT_FOR_ARB' }",
              clearable: true,
              required: true,
              label: '受让主体',
              type: 'select',
              name: 'assignedSubject',
              labelField: 'fullName',
              valueField: 'socialCreditCode',
              source: {
                method: 'get',
                url: '${window:CONTEXT_PATH}company/assignedSubject',
                data: {
                  companyCode: '${companyCode}',
                },
              },
            },
            {
              visibleOn:
                "${!lawsuitMode1 || lawsuitMode1 === 'PROXY' || lawsuitMode1 === 'PROXY_ARB'}",
              type: 'group',
              body: [
                {
                  className: 'entrustDate',
                  clearable: true,
                  required: true,
                  label: '委案到期日',
                  type: 'ds-date-picker',
                  name: 'entrustDate',
                  minDate: 'now',
                  maxDate: '+1years',
                },
              ],
            },
          ],
        },
        {
          visibleOn:
            "${lawsuitMode1 === 'DEBT_FOR_DEBT' || lawsuitMode1 === 'DEBT_FOR_ARB'}",
          type: 'group',
          body: [
            {
              className: 'entrustDate',
              clearable: true,
              required: true,
              label: '委案到期日',
              type: 'ds-date-picker',
              name: 'entrustDate',
              minDate: 'now',
              maxDate: '+1years',
              columnRatio: 6,
            },
          ],
        },
        {
          name: 'remark',
          type: 'textarea',
          label: '备注',
          clearable: true,
          showCounter: true,
          maxLength: 500,
          placeholder: '请输入',
          columnRatio: 12,
        },
      ],
    },
  };
};

const SmsTemplate = (props) => {
  const { smsTemplateList } = props;
  return (
    <Form labelCol={{ span: 8 }} disabled wrapperCol={{ span: 16 }}>
      {smsTemplateList?.map((item, index) => {
        return (
          <Form.Item label="短信模版编号">
            <Input
              style={{ width: 350 }}
              value={`${item.templateCode}（${item.templateName}）`}
            />
          </Form.Item>
        );
      })}
    </Form>
  );
};

// 发送短信
export const SendTextMessageModal = (props) => {
  return {
    className: 'batchCommitteeModal',
    title: '发送短信',
    size: 'lg',
    body: {
      type: 'form',
      api: {
        url: '${window:CONTEXT_PATH}sms/send/batch?batchNo=${batchNo}',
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
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'batchNo',
              type: 'input-text',
              label: '批次号',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'companyShortName',
              type: 'input-text',
              label: '公司简称',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'transferSubject',
              type: 'input-text',
              label: '债权主体',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'assignedSubject',
              type: 'input-text',
              label: '受让主体',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'caseCount',
              type: 'input-text',
              label: '案件笔数',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'customerCount',
              type: 'input-text',
              label: '客户数',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'batchStatus',
              type: 'input-text',
              label: '批次状态',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'totalUnpaidPrincipal',
              type: 'input-text',
              label: '案件总额',
              placeholder: '请输入',
            },
          ],
        },
        {
          name: 'SmsTemplate',
          children: ({ data }) => {
            console.log('data', data);
            return <SmsTemplate smsTemplateList={data?.smsTemplateList} />;
          },
        },
      ],
    },
    actions: [
      {
        reload: 'none',
        type: 'button',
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
  };
};

// 生成短信回执
export const GenerateSMSModal = () => {
  return {
    className: 'batchCommitteeModal',
    title: '生成短信回执',
    size: 'lg',
    body: {
      type: 'form',
      api: {
        url: '${window:CONTEXT_PATH}batch/smsReceipt?batchNo=${batchNo}',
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
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'batchNo',
              type: 'input-text',
              label: '批次号',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'companyShortName',
              type: 'input-text',
              label: '公司简称',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'transferSubject',
              type: 'input-text',
              label: '债权主体',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'assignedSubject',
              type: 'input-text',
              label: '受让主体',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'caseCount',
              type: 'input-text',
              label: '案件笔数',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'customerCount',
              type: 'input-text',
              label: '客户数',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              name: 'batchStatus',
              type: 'input-text',
              label: '批次状态',
              placeholder: '请输入',
            },
            {
              disabled: true,
              name: 'totalUnpaidPrincipal',
              type: 'input-text',
              label: '案件总额',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'tpl',
              tpl: '<h4 style="margin-left: 32px;font-size: 20px;font-weight: 500;">提示：</h4>',
            },
          ],
        },
        {
          visibleOn: '${num < caseCount}',
          type: 'group',
          body: [
            {
              type: 'tpl',
              tpl: '<h4 style="margin: 0;font-weight: 500;text-align: center;font-size: 20px;color: #D9001B">债转短信发送成功数：${num} ＜ 案件笔数：${caseCount}</h4>',
            },
          ],
        },
        {
          visibleOn: '${num === caseCount}',
          type: 'group',
          body: [
            {
              type: 'tpl',
              tpl: '<h4 style="margin: 0;font-weight: 500;text-align: center;font-size: 20px;color: #03B615">债转短信发送成功数：${num} = 案件笔数：${caseCount}</h4>',
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'tpl',
              tpl: '<h4 style="margin: 0;font-weight: 500;text-align: center;font-size: 20px">确认生成短信回执？</h4>',
            },
          ],
        },
      ],
    },
    actions: [
      {
        type: 'button',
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
  };
};

// 材料推送
export const MaterialPushModal = (props) => {
  return {
    title: '材料推送',
    size: 'lg',
    body: [
      {
        type: 'alert',
        body: '<b style="line-height: 1.375rem;font-size: 14px;">确定推送材料？确认后将打包批次中所有案件材料，并推送至【${companyShortName || ""}】SFTP服务器！</b>',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        static: true,
        api: {
          url: '${window:CONTEXT_PATH}batch/lawSftpPushByBatchNo',
          method: 'get',
          data: {
            batchNo: '${batchNo}',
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
            type: 'group',
            body: [
              {
                name: 'batchNo',
                type: 'input-text',
                label: '批次号',
              },
              {
                name: 'transferSubject',
                type: 'input-text',
                label: '债权主体',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'customerCount',
                type: 'input-text',
                label: '客户数',
              },
              {
                name: 'caseCount',
                type: 'input-text',
                label: '案件笔数',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                name: 'totalUnpaidPrincipal',
                type: 'input-text',
                label: '案件总额',
              },
              {
                name: 'companyShortName',
                type: 'input-text',
                label: '公司简称',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                label: '业务模式',
                type: 'input-text',
                name: 'lawsuitMode',
              },
              {
                name: 'pushFileStatus',
                type: 'static-mapping',
                label: '材料是否推送',
                map: {
                  1: '是',
                  0: '否',
                },
              },
            ],
          },
        ],
      },
    ],
  };
};
