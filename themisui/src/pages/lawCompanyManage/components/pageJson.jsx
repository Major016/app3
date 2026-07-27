import { history } from 'umi';

import { setStorageKey } from '@/utils/index';

import { statusOptions } from '../constant';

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
            name: 'shortName',
            type: 'input-text',
            clearable: true,
            label: '公司简称',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            name: 'companyCode',
            type: 'input-text',
            clearable: true,
            label: '公司代码',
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
      name: 'fullName',
      label: '公司名称',
      width: 100,
    },
    {
      name: 'shortName',
      label: '公司简称',
      width: 100,
    },
    {
      name: 'companyCode',
      label: '公司代码',
      width: 120,
      type: 'tooltip-wrapper',
      content: '${companyCode}',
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
      name: 'type',
      label: '公司类型',
      width: 100,
    },
    {
      name: 'contactName',
      label: '联系人姓名',
      width: 110,
    },
    {
      name: 'contactPhone',
      label: '联系人电话',
      width: 100,
    },
    {
      name: 'contactEmail',
      label: '联系人邮箱',
      width: 120,
      type: 'tooltip-wrapper',
      content: '${contactEmail}',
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
      name: 'status',
      label: '状态',
      width: 100,
    },
    {
      name: 'createdBy',
      label: '创建人',
      width: 100,
    },
    {
      name: 'createdAt',
      label: '创建时间',
      width: 150,
    },
    {
      name: 'updatedBy',
      label: '修改人',
      width: 100,
    },
    {
      name: 'updatedAt',
      label: '修改时间',
      width: 150,
    },
    {
      type: 'operation',
      label: '操作',
      width: 120,
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '编辑',
          level: 'link',
          onClick: (e, data) => {
            setStorageKey('detailCompanyCode', data.data.companyCode);
            setStorageKey(
              'returnRoute',
              '/synthesis-manage/law-company-manage',
            );
            history.push(
              `/synthesis-manage/law-company-manage-edit/${data.data.companyCode}`,
            );
          },
        },
        {
          visibleOn: '${LOOKCONFIG}',
          type: 'button',
          label: '查看配置',
          level: 'link',
          onClick: (e, data) => {
            setStorageKey('detailCompanyCode', data.data.companyCode);
            setStorageKey(
              'returnRoute',
              '/synthesis-manage/law-company-manage',
            );
            history.push(
              `/synthesis-manage/law-company-manage-config/${data.data.companyCode}`,
            );
          },
        },
      ],
      toggled: true,
    },
  ];
};
