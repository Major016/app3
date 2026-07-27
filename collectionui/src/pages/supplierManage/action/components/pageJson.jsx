import { contactTypeOptions } from '../../constant';

export const AddContactModal = (setDetailInfo, type = 'add') => {
  const typeMap = {
    add: '新增联系人',
    edit: '编辑联系人',
  };
  const modalTitle = typeMap[type];
  return {
    className: 'addContactModal',
    size: 'lg',
    title: modalTitle,
    body: {
      type: 'form',
      title: '内联模式',
      body: [
        {
          required: true,
          type: 'input-text',
          name: 'name',
          label: '姓名',
          placeholder: '请输入',
        },
        {
          clearable: true,
          type: 'select',
          name: 'contactType',
          label: '联系人类型',
          placeholder: '请选择',
          options: contactTypeOptions,
        },
        {
          type: 'input-text',
          name: 'department',
          label: '所属部门',
          placeholder: '请输入',
        },
        {
          type: 'input-text',
          name: 'job',
          label: '职务',
          placeholder: '请输入',
        },
        {
          required: true,
          type: 'input-text',
          name: 'mobile',
          label: '移动电话',
          placeholder: '请输入',
        },
        {
          type: 'input-text',
          name: 'email',
          label: '邮箱',
          placeholder: '请输入',
        },
        {
          type: 'input-text',
          name: 'officeTel',
          label: '办公电话',
          placeholder: '请输入',
        },
        {
          required: true,
          type: 'radios',
          name: 'defaultContact',
          label: '默认联系人',
          options: [
            {
              label: '是',
              value: true,
            },
            {
              label: '否',
              value: false,
            },
          ],
        },
        {
          required: true,
          type: 'radios',
          name: 'isEnable',
          label: '启用',
          options: [
            {
              label: '是',
              value: true,
            },
            {
              label: '否',
              value: false,
            },
          ],
        },
        {
          type: 'textarea',
          name: 'remark',
          label: '备注',
          placeholder: '请输入',
        },
      ],
    },
    actions: [
      {
        type: 'button',
        label: '取消',
        actionType: 'close',
      },
      {
        type: 'submit',
        label: '确认',
        level: 'primary',
        onClick(e, data, ...args) {
          const formData = data.data;
          // 修改表单数据域
          const valid =
            formData.name !== undefined &&
            formData.name !== '' &&
            formData.mobile !== undefined &&
            formData.mobile &&
            formData.defaultContact !== undefined &&
            formData.isEnable !== undefined;
          if (!valid) return;

          if (type === 'add') {
            // 如果当前有选默认，需要将其他数据的默认变成false
            setDetailInfo((s) => {
              const { contactInfo = [] } = s;
              let newContactInfo = contactInfo;
              if (formData.defaultContact) {
                newContactInfo = newContactInfo.map((d) => ({
                  ...d,
                  defaultContact: false,
                }));
              }
              newContactInfo = [...newContactInfo, formData];
              return {
                ...s,
                contactInfo: newContactInfo,
              };
            });
          } else if (type === 'edit') {
            const { index } = formData.__super;
            setDetailInfo((s) => {
              const { contactInfo = [] } = s;
              const newContactInfo = contactInfo.map((d, i) => {
                if (formData.defaultContact && i !== index) {
                  return {
                    ...d,
                    defaultContact: false,
                  };
                }
                if (i === index) {
                  return formData;
                }
                return d;
              });
              return {
                ...s,
                contactInfo: newContactInfo,
              };
            });
          }
        },
      },
    ],
  };
};

export const ContactsTable = (setDetailInfo, type) => {
  return [
    {
      name: 'name',
      label: '姓名',
    },
    {
      name: 'contactType',
      label: '联系人类型',
      type: 'mapping',
      map: contactTypeOptions,
    },
    {
      name: 'department',
      label: '所属部门',
    },
    {
      name: 'job',
      label: '职务',
    },
    {
      name: 'mobile',
      label: '移动电话',
    },
    {
      name: 'email',
      label: '邮箱',
    },
    {
      name: 'officeTel',
      label: '办公电话',
    },
    {
      name: 'defaultContact',
      label: '默认联系人',
      type: 'mapping',
      map: {
        true: '是',
        false: '否',
      },
    },
    {
      name: 'remark',
      label: '备注',
    },
    {
      name: 'isEnable',
      label: '启用',
      type: 'mapping',
      map: {
        true: '是',
        false: '否',
      },
    },
    ...(type !== 'view'
      ? [
          {
            type: 'operation',
            label: '操作',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                label: '修改',
                level: 'link',
                actionType: 'dialog',
                dialog: AddContactModal(setDetailInfo, 'edit'),
              },
              {
                type: 'button',
                label: '删除',
                level: 'link',
                actionType: 'dialog',
                dialog: {
                  title: '提示',
                  body: '请确认是否删除联系人“${name}”?',
                  actions: [
                    {
                      type: 'button',
                      label: '取消',
                      actionType: 'close',
                    },
                    {
                      type: 'button',
                      label: '确认',
                      level: 'primary',
                      actionType: 'confirm',
                      onClick(e, data) {
                        const { index } = data.data.__super;
                        // 修改表单数据域
                        setDetailInfo((s) => {
                          const { contactInfo = [] } = s;
                          const newContactInfo = contactInfo.filter(
                            (d, i) => i !== index,
                          );
                          return {
                            ...s,
                            contactInfo: newContactInfo,
                          };
                        });
                      },
                      onEvent: {
                        click: {
                          actions: [
                            {
                              actionType: 'toast',
                              args: {
                                msg: '删除成功',
                              },
                            },
                          ],
                        },
                      },
                    },
                  ],
                },
              },
            ],
          },
        ]
      : []),
  ];
};

export const AccountTable = () => {
  return [
    {
      name: 'name',
      label: '账户名称',
    },
    {
      name: 'use',
      label: '用途',
    },
    {
      name: 'bank',
      label: '开户银行',
    },
    {
      name: 'headAddress',
      label: '总行地址',
    },
    {
      name: 'branchBank',
      label: '开户分支行',
    },
    {
      name: 'correspondentNumber',
      label: '联行号',
    },
    {
      name: 'account',
      label: '账号',
    },
    {
      name: 'province',
      label: '开户省份',
    },
    {
      name: 'city',
      label: '开户城市',
    },
    {
      name: 'provinceCityCode',
      label: '省市代码',
    },
    {
      name: 'status',
      label: '状态',
      type: 'mapping',
      map: {
        true: '启用',
        false: '停用',
      },
    },
  ];
};
