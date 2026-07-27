/* eslint-disable no-template-curly-in-string */
import { getBasicListSchemaV2 } from '@dataseed/amis-utils';

import { apiGetMedUserList } from '../service';

/** 分配调解员picker */
export const assignMediatorsPicker = (config) => ({
  type: 'picker',
  name: 'userIds',
  joinValues: true,
  valueField: 'id',
  labelField: 'realName',
  label: '分配调解员',
  source: {
    method: 'POST',
    url: apiGetMedUserList,
    data: {
      /** 调解中心 */
      medCenterCode: '${formValues.medCenterCode}',

      /** 姓名【全模糊查询】 */
      realName: '${realName}',
      /** 工号 */
      employeeNumber: '${employeeNumber}',
      /** 分页 */
      page: '${page}',
      size: '${perPage}',
    },
    adaptor(payload, res) {
      const isSuccess = res.code === 17000200;
      return {
        status: isSuccess ? 0 : 1,
        msg: isSuccess ? undefined : res.message,
        data: {
          total: payload?.totalElements,
          rows: payload?.content,
        },
      };
    },
  },
  size: 'lg',
  multiple: true,
  pickerSchema: {
    mode: 'table',
    ...getBasicListSchemaV2({
      name: 'thelist',
      syncLocation: false,
      canAccessSuperData: false,
      updateAllRows: true,
      filter: {
        title: '',
        body: [
          {
            type: 'group',
            mode: 'horizontal',
            body: [
              {
                type: 'input-text',
                name: 'realName',
                label: '姓名',
                clearable: true,
                placeholder: '请输入姓名',
              },
              {
                type: 'input-text',
                name: 'employeeNumber',
                label: '工号',
                clearable: true,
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
      },
      footerToolbar: [
        'statistics',
        {
          type: 'pagination',
          layout: 'pager,perPage,go',
          perPageAvailable: [20, 50, 100, 200],
        },
      ],
      columns: [
        /** 姓名、工号、模块、分案开关、分案系数、是否挂网、状态 */
        {
          name: 'realName',
          label: '姓名',
        },
        {
          name: 'employeeNumber',
          label: '工号',
        },
        {
          name: 'moduleDesc',
          label: '模块',
        },
        {
          name: 'caseSwitchDesc',
          label: '分案开关',
        },
        {
          name: 'proportion',
          label: '分案系数',
        },
        {
          name: 'hangingNetFlagDesc',
          label: '是否挂网',
        },
        {
          name: 'userStatusDesc',
          label: '状态',
        },
      ],
      perPage: 20,
    }),
  },
  modalConfig: {
    showCloseButton: false,
  },
  ...config,
});
