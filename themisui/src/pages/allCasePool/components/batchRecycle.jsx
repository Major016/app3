/* eslint-disable  */
import { Form, Input } from 'antd';

import { HTTP_CODE } from '@/constant/httpCode';

const SmsTemplate = (props) => {
  const { smsTemplateList } = props;
  return (
    <Form labelCol={{ span: 8 }} disabled wrapperCol={{ span: 16 }}>
      {smsTemplateList?.map((item, index) => {
        return (
          <Form.Item label="回购短信模板">
            <Input
              style={{ width: 404 }}
              value={`${item.templateCode}（${item.templateName}）`}
            />
          </Form.Item>
        );
      })}
    </Form>
  );
};

const batchRecycle = {
  className: 'batchRecycleClass',
  title: '案件回收',
  size: 'lg',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}case/all/manual/recycle',
      method: 'post',
      data: {
        batchNo: '${formBatchRecycleValue.batchNo}',
        orderNo: '${formBatchRecycleValue.orderNo}',
        uid: '${formBatchRecycleValue.uid}',
        customerName: '${formBatchRecycleValue.customerName}',
        caseStatus: '${formBatchRecycleValue.caseStatus}',
        caseProcess: '${formBatchRecycleValue.caseProcess}',
        companyShortName: '${formBatchRecycleValue.companyShortName}',
        transferSubject: '${formBatchRecycleValue.transferSubject}',
        entrustStartTime: '${formBatchRecycleValue.entrustStartTime}',
        entrustEndTime: '${formBatchRecycleValue.entrustEndTime}',
        remarkLike: '${formBatchRecycleValue.remarkLike}',
        tagStatus: '${formBatchRecycleValue.tagStatus}',
        recycleEliminate: '${recycleEliminate}',
        recycleRemark: '${recycleRemark}',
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
            disabled: true,
            type: 'input-text',
            label: '公司简称',
            name: 'companyShortName',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '客户数',
            name: 'uidCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件笔数',
            name: 'caseCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件总额',
            name: 'lftRepPrcSum',
            columnRatio: 6,
            suffix: '元',
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件状态',
            name: 'caseStatusDesc',
            columnRatio: 6,
          },
          {
            visibleOn: "${caseStatus === 'ENTRUSTED'}",
            disabled: true,
            type: 'input-text',
            label: '业务模式',
            name: 'lawsuitModeDesc',
            columnRatio: 6,
          },
          {
            type: 'textarea',
            label: '备注',
            name: 'recycleRemark',
            maxLength: 100,
            showCounter: true,
            columnRatio: 12,
          },
          {
            name: 'recycleEliminate',
            type: 'radios',
            required: true,
            value: '0',
            label: '是否剔除',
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
            columnRatio: 6,
          },
        ],
      },
      {
        name: 'SmsTemplate',
        children: ({ data }) => {
          console.log('data', data);
          return <SmsTemplate smsTemplateList={data?.smsTemplates} />;
        },
      },
      {
        visibleOn: "${lawsuitMode === 'DEBT_FOR_DEBT'}",
        type: 'tpl',
        tpl: '<h4 class="tplTitle">确认回收案件并发送回购短信？</h4>',
      },
      {
        visibleOn: "${caseStatus === 'TO_BE_ENTRUST'}",
        type: 'tpl',
        tpl: '<h4 class="tplTitle">确认回收案件？</h4>',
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
      reload: 'none',
      type: 'button',
      actionType: 'confirm',
      label: '确定',
      primary: true,
    },
  ],
};

export default batchRecycle;
