import { message } from 'antd';

import { fileDownload } from '@/utils/fileDownload';

import { typeOptions } from '../constant';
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
    },
    {
      name: 'companyShortName',
      label: '公司简称',
    },
    {
      name: 'transferSubject',
      label: '债权主体',
      width: 100,
    },
    {
      name: 'type',
      label: '证据类型',
    },
    {
      name: 'remark',
      label: '备注',
      width: 200,
      type: 'tooltip-wrapper',
      content: '${remark}',
      innerStyle: {
        maxWidth: `200px`,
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
      name: 'createdBy',
      label: '创建人',
    },
    {
      name: 'createdAt',
      label: '创建时间',
    },
  ];
};
