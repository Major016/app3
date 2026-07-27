import { message } from 'antd';

import { fileDownload } from '@/utils/fileDownload.js';
import { clearUrlParams } from '@/utils/index';

import { contractTypeOptions } from '../constant';
import { contractDownload, contractView } from '../service';

export const Form = () => {
  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            name: 'contractNo',
            type: 'input-text',
            clearable: true,
            label: '协议编号',
            placeholder: '请输入',
            columnRatio: 4,
          },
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
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'get',
              url: '${window:CONTEXT_PATH}law/transfer/subject/list',
            },
            columnRatio: 4,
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
            name: 'contractType',
            type: 'select',
            clearable: true,
            label: '协议类型',
            options: contractTypeOptions,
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
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'clear',
        label: '重 置',
        onClick: () => {
          clearUrlParams();
        },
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
  const { handleClickPreviewModal } = props;

  return [
    {
      name: 'contractNo',
      label: '协议编号',
      width: 120,
      type: 'tooltip-wrapper',
      content: '${contractNo}',
      innerStyle: {
        maxWidth: `120px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'batchNo',
      label: '批次号',
      width: 120,
      type: 'tooltip-wrapper',
      content: '${batchNo}',
      innerStyle: {
        maxWidth: `120px`,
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
      width: 120,
    },
    {
      name: 'transferSubject',
      label: '债权主体',
      width: 120,
    },
    {
      name: 'assignedSubject',
      label: '受让主体',
      width: 120,
      type: 'tooltip-wrapper',
      content: '${assignedSubject}',
      innerStyle: {
        maxWidth: `120px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'contractType',
      label: '协议类型',
      width: 120,
    },
    {
      name: 'contractStatus',
      label: '状态',
      width: 120,
    },
    {
      name: 'updatedBy',
      label: '操作人',
      width: 120,
    },
    {
      name: 'createdAt',
      label: '创建时间',
      width: 150,
    },
    {
      type: 'operation',
      label: '操作',
      width: 120,
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK && contractStatus !== "生成失败"}',
          type: 'button',
          label: '查看',
          level: 'link',
          onClick: async (e, row) => {
            try {
              const res = await contractView({ contractId: row?.data?.id });
              handleClickPreviewModal(row, res);
            } catch (error) {
              if (error?.data?.type === 'application/json') {
                const reader = new FileReader();
                reader.readAsText(error.data, 'utf-8');
                reader.onload = function () {
                  const data = JSON.parse(reader?.result);
                  message.error(data?.message || '操作失败!');
                };
              } else {
                message.error(error?.data?.message || '操作失败!');
              }
            }
          },
        },
        {
          visibleOn: '${DOWNLOAD && contractStatus !== "生成失败"}',
          type: 'button',
          label: '下载',
          level: 'link',
          onClick: async (e, row) => {
            try {
              const res = await contractDownload({
                contractId: row?.data?.id,
              });
              fileDownload(res);
            } catch (error) {
              if (error?.data?.type === 'application/json') {
                const reader = new FileReader();
                reader.readAsText(error.data, 'utf-8');
                reader.onload = function () {
                  const data = JSON.parse(reader?.result);
                  message.error(data?.message || '操作失败!');
                };
              } else {
                message.error(error?.data?.message || '操作失败!');
              }
            }
          },
        },
      ],
      toggled: true,
    },
  ];
};
