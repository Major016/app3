import { message } from 'antd';

import { fileDownload } from '@/utils/fileDownload';

import { statusOptions, typeOptions } from '../constant';
import { downloadFile } from '../service';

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
            name: 'type',
            type: 'select',
            clearable: true,
            label: '证据类型',
            options: typeOptions,
            columnRatio: 4,
          },
          {
            name: 'bpmNo',
            type: 'input-text',
            clearable: true,
            label: '审批申请号',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'status',
            type: 'select',
            clearable: true,
            label: '状态',
            options: statusOptions,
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

export const Table = () => {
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
      name: 'type',
      label: '证据类型',
      width: 100,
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
      type: 'operation',
      label: '附件',
      width: 80,
      buttons: [
        {
          visibleOn: '${DOWNLOAD}',
          type: 'button',
          label: '下载',
          level: 'link',
          onClick: async (event, data) => {
            try {
              const res = await downloadFile({
                idEn: data.data.idEn,
              });
              fileDownload(res);
            } catch (error) {
              message.error('下载失败！');
            }
          },
        },
      ],
    },
    {
      name: 'bpmNo',
      label: '审批申请号',
      width: 150,
      type: 'tooltip-wrapper',
      content: '${bpmNo}',
      innerStyle: {
        maxWidth: `150px`,
        textOverflow: 'ellipsis',
        display: 'inline-block',
        overflow: 'hidden',
        whiteSpace: 'nowrap',
        marginTop: '7px',
      },
    },
    {
      name: 'status',
      label: '状态',
      width: 150,
    },
    {
      name: 'createdBy',
      label: '创建人',
      width: 150,
    },
    {
      name: 'createdAt',
      label: '创建时间',
      width: 150,
    },
  ];
};
