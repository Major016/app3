/* eslint-disable no-template-curly-in-string */
import { registerFilter } from '@dataseed/amis';
import { getBasicListSchemaV2 } from '@dataseed/amis-utils';

import { apiMedCenterList } from '../../mediationCasePool/service';
import {
  dateRangeFmtMinMax,
  selectArrayFilter,
} from '../../mediationCasePool/utils';
import {
  caseSwitchOptions,
  hangingNetFlagOptions,
  userStatusOptions,
} from '../constant';
import { apiUserMangeMedList } from '../service';
import { addEditPhotoBtn } from './addEditPhotoBtn';
import { detailTabBtn } from './detailTabBtn';

// 过滤下拉
registerFilter('selectArrayFilter', selectArrayFilter);

// 格式化日期范围最大最小值
registerFilter('dateRangeFmtMinMax', dateRangeFmtMinMax);

const pageJson = {
  type: 'page',
  body: [
    getBasicListSchemaV2({
      id: 'mediatorManagePage',
      perPage: 20,

      /** 获取列表 */
      api: {
        method: 'post',
        url: apiUserMangeMedList,
        data: {
          size: '${perPage}',
          page: '${page}',

          // 分案系数
          // proportion: '${proportion}',

          // 用户名
          userName: '${userName}',
          // 分案开关
          caseSwitches: '${caseSwitches|selectArrayFilter}',
          // 工号
          employeeNumber: '${employeeNumber}',
          // 姓名
          realName: '${realName}',

          // userIds
          // userIds: '${userIds}',

          // 状态
          userStatuses: '${userStatus|selectArrayFilter}',

          // 调解中心
          medCenterCode: '${medCenterCode}',

          // 业务类型
          // businessTypes: '${businessTypes}',

          // 是否挂网
          hangingNetFlags: '${hangingNetFlags|selectArrayFilter}',

          // 入职日期
          entryTimeStart: '${entryTime|dateRangeFmtMinMax}',
          entryTimeEnd: '${entryTime|dateRangeFmtMinMax:true}',

          // 更新时间
          updatedAtStart: '${updatedAt|dateRangeFmtMinMax:false:true}',
          updatedAtEnd: '${updatedAt|dateRangeFmtMinMax:true:true}',
        },
        adaptor(payload, res) {
          const isSuccess = res.code === 17000200;

          if (!isSuccess) {
            return {
              total: 0,
              count: 0,
              rows: [],
            };
          } else {
            const { total = 0, list = [] } = payload || {};

            return {
              total,
              count: total,
              rows: list,
            };
          }
        },
      },
      filterFormAdvanceSearchAble: true,
      filter: {
        title: '',
        body: [
          {
            type: 'input-text',
            name: 'realName',
            label: '姓名',
            placeholder: '请输入',
            clearable: true,
          },
          {
            type: 'input-text',
            name: 'userName',
            label: '用户名',
            placeholder: '请输入',
            clearable: true,
          },
          {
            type: 'select',
            name: 'userStatus',
            label: '状态',
            multiple: true,
            options: userStatusOptions,
            clearable: true,
          },
          {
            type: 'select',
            name: 'caseSwitches',
            label: '分案开关',
            multiple: true,
            options: caseSwitchOptions,
            clearable: true,
          },
          {
            type: 'select',
            name: 'hangingNetFlags',
            label: '是否挂网',
            multiple: true,
            options: hangingNetFlagOptions,
            clearable: true,
          },
          {
            type: 'select',
            name: 'medCenterCode',
            label: '调解中心',
            source: {
              url: apiMedCenterList,
              method: 'post',
              adaptor(payload, res) {
                return {
                  data: {
                    value: res?.data?.[0]?.code,
                    options: res?.data?.map((item) => ({
                      label: item.name,
                      value: item.code,
                    })),
                  },
                };
              },
            },
          },
          {
            type: 'ds-date-range-picker',
            label: '入职日期',
            name: 'entryTime',
            clearable: true,
          },
          {
            type: 'ds-date-range-picker',
            label: '更新时间',
            name: 'updatedAt',
            showTime: true,
            clearable: true,
          },
          {
            type: 'input-text',
            name: 'employeeNumber',
            label: '工号',
            placeholder: '请输入',
            clearable: true,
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
      columns: [
        {
          name: 'realName',
          label: '姓名',
          fixed: 'left',
          width: 80,
        },

        {
          name: 'deptName',
          label: '组织机构',
          width: 100,
        },

        {
          name: 'userEmail',
          label: '邮箱',
          width: 220,
        },

        {
          name: 'employeeNumber',
          label: '工号',
          width: 100,
        },

        {
          name: 'userName',
          label: '用户名',
          width: 100,
        },

        {
          name: 'userStatusDesc',
          label: '状态',
          width: 60,
        },

        {
          name: 'moduleDesc',
          label: '模块',
          width: 60,
        },

        {
          name: 'caseSwitchDesc',
          label: '分案开关',
          width: 60,
        },

        {
          name: 'proportion',
          label: '分案系数',
        },

        {
          name: 'hangingNetFlagDesc',
          label: '是否挂网',
          width: 60,
        },

        {
          name: 'idPhotoIdFlag',
          label: '是否上传证件照',
          type: 'mapping',
          map: {
            0: '否',
            1: '是',
          },
        },

        {
          name: 'operatorRealName',
          label: '操作人',
          width: 80,
        },

        {
          name: 'entryTime',
          label: '入职日期',
          format: 'YYYY-MM-DD',
          valueFormat: 'x',
          type: 'date',
          width: 120,
        },

        {
          name: 'updatedAt',
          label: '更新时间',
          format: 'YYYY-MM-DD HH:mm:ss',
          valueFormat: 'x',
          type: 'date',
          width: 150,
        },

        {
          type: 'operation',
          label: '操作',
          fixed: 'right',
          buttons: [
            /** 上传证件照 */
            addEditPhotoBtn({
              visibleOn: '${isPEditPhoto&&idPhotoIdFlag==="0"}',
            }),
            /** 修改证件照 */
            addEditPhotoBtn({
              isEdit: true,
              visibleOn: '${isPEditPhoto&&idPhotoIdFlag==="1"}',
            }),
            /** 查看 */
            detailTabBtn({
              visibleOn: '${isPViewDetail}',
            }),

            /** 展示默认文本 */
            {
              type: 'tpl',
              tpl: '<span class="text-muted">-</span>',
              visibleOn:
                '${!(isPEditPhoto && (idPhotoIdFlag === "0" || idPhotoIdFlag === "1")) && !isPViewDetail}',
            },
          ],
        },
      ],

      footerToolbar: [
        'statistics',
        {
          type: 'pagination',
          layout: 'pager,perPage,go',
          perPageAvailable: [20, 50, 100, 200],
        },
      ],
    }),
  ],
};

export default pageJson;
