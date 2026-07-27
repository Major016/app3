/* eslint-disable no-template-curly-in-string */
import { addRule, registerFilter } from '@dataseed/amis';
import { getBasicListSchemaV2, getRangeItems } from '@dataseed/amis-utils';

import {
  allotStatusOptions,
  caseStatusOptions,
  medStatusOptions,
} from '../constant';
import { apiCaseFileGet, apiCaseList, apiMedCenterList } from '../service';
import {
  dateRangeFmtMinMax,
  getQueryObject,
  getQueryObjectFun,
  isQueryObjectEmpty,
  multiInputFilter,
  selectArrayFilter,
} from '../utils';
/** 弹窗-结案 */
import closeCaseBtn from './closeCaseBtn';
/** 弹窗-结案详情 */
import closeCaseDetailDialog from './closeCaseDetailDialog';
/** 导出 */
import exportBtn from './exportBtn';
/** 弹窗-流案 */
import keepCaseBtn from './keepCaseBtn';
/** 弹窗-手工分案 */
import manualDivisionCaseBtn from './manualDivisionCaseBtn';

// 过滤下拉
registerFilter('selectArrayFilter', selectArrayFilter);
// 多输入框
registerFilter('multiInputFilter', multiInputFilter);

// 格式化日期范围最大最小值
registerFilter('dateRangeFmtMinMax', dateRangeFmtMinMax);

addRule('validationMedKeepDate', (values, value) => {
  if (!value) {
    return {
      error: true,
      msg: '请选择调解留案日期',
    };
  }

  const minDate = values?.medExpiryDate;
  const selectedDate = new Date(value).getTime();
  const compareDate = new Date(minDate).getTime();
  if (selectedDate <= compareDate) {
    return {
      error: true,
      msg: `填写的日期必须是大于“${minDate}”。`,
    };
  }
  return true;
});

addRule('validationsChannelCustNs', (values, value) => {
  const list = value?.split('\n')?.map((i) => i?.trim());
  if (value && list.length > 100) {
    return {
      error: true,
      msg: `已输入条${list.length}, 超出最大限制100条`,
    };
  }
  return true;
});

const pageJson = () => {
  const token = localStorage.getItem('x-themis-token');
  const id = localStorage.getItem('x-themis-id');

  return {
    type: 'page',
    id: 'rootPage',
    initApi: {
      method: 'post',
      url: apiMedCenterList,
      adaptor(payload, res) {
        return {
          data: {
            defaultMedCenterCode: res?.data?.[0]?.code,
            formValues: {
              medCenterCode: res?.data?.[0]?.code,
              pageNum: 1,
            },
          },
        };
      },
    },
    data: {
      isNoSearch: true,
      formValues: {},
    },
    body: [
      getBasicListSchemaV2({
        id: 'mediationCasePoolPage',
        perPage: 20,
        filterFormAdvanceSearchAble: true,

        /** 获取列表 */
        api: {
          method: 'post',
          url: apiCaseList,
          data: {
            pageSize: '${perPage}',
            pageNum: '${page}',
            ...getQueryObject(),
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

        filter: {
          title: '',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'custom',
                  script: (context, doAction, e) => {
                    const value = e.data;
                    const formValues = getQueryObjectFun(value);
                    const isNoSearch = isQueryObjectEmpty(formValues);

                    doAction({
                      componentId: 'rootPage',
                      actionType: 'setValue',
                      args: {
                        value: {
                          formValues: { ...formValues },
                          isNoSearch,
                        },
                      },
                    });
                  },
                },
              ],
            },
          },
          actions: [
            {
              type: 'reset',
              label: '重 置',
              onEvent: {
                click: {
                  actions: [
                    {
                      actionType: 'custom',
                      script: (context, doAction, e) => {
                        doAction({
                          actionType: 'setValue',
                          componentId: 'rootPage',
                          args: {
                            value: {
                              isNoSearch: true,
                              formValues: {
                                medCenterCode: '${defaultMedCenterCode}',
                                pageNum: 1,
                              },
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
          body: [
            {
              type: 'input-text',
              name: 'medNo',
              label: '调解案号',
              placeholder: '请输入',
              clearable: true,
            },
            {
              type: 'select',
              name: 'allotStatus',
              label: '分案状态',
              options: allotStatusOptions,
              clearable: true,
              multiple: true,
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
              type: 'textarea',
              name: 'channelCustNs',
              label: '客户唯一标识',
              placeholder: '支持一次性查询多条，每条数据一行',
              clearable: true,
              minRows: 1,
              maxRows: 3,
              validateOnChange: true,
              validations: {
                validationsChannelCustNs: true,
              },
            },
            {
              type: 'select',
              name: 'caseStatus',
              label: '案件状态',
              options: caseStatusOptions,
              clearable: true,
              multiple: true,
              maxTagCount: 2,
            },
            {
              type: 'select',
              name: 'medStatus',
              label: '调解结果',
              options: medStatusOptions,
              clearable: true,
              multiple: true,
            },
            {
              type: 'input-text',
              name: 'applyName',
              label: '申请人',
              placeholder: '请输入',
              clearable: true,
            },
            {
              type: 'input-text',
              name: 'respondentName',
              label: '被申请人',
              placeholder: '请输入',
              clearable: true,
            },
            {
              type: 'input-text',
              name: 'medOperatorName',
              label: '调解员',
              placeholder: '请输入',
              clearable: true,
            },
            getRangeItems({
              label: '申请调解金额（元）',
              separatorStr: '~',
              items: [
                {
                  type: 'input-number',
                  name: 'medMoneyMin',
                  min: 0,
                  max: '${medMoneyMax}',
                  precision: 2,
                },
                {
                  type: 'input-number',
                  name: 'medMoneyMax',
                  min: '${medMoneyMin}',
                  precision: 2,
                },
              ],
            }),
            {
              type: 'ds-date-range-picker',
              label: '调解受理日期',
              name: 'medAcceptDate',
              clearable: true,
            },
            {
              type: 'ds-date-range-picker',
              label: '调解立案日期',
              name: 'medFilingDate',
              clearable: true,
            },
            {
              type: 'ds-date-range-picker',
              label: '调解截止日期',
              name: 'medExpiryDate',
              clearable: true,
            },
          ],
        },

        /** 列表批量操作-非勾选-关联查询条件（且必须有值） */
        headerToolbar: [
          /** 弹窗-手工分案 */
          manualDivisionCaseBtn({
            // disabledOn: '${isNoSearch}',
            visibleOn: '${isPManualDivisionCaseBtn}',
          }),
          /** 弹窗-留案 */
          keepCaseBtn({
            visibleOn: '${isKeepCaseBtn}',
          }),
          /** 弹窗-结案 */
          closeCaseBtn({
            // disabledOn: '${isNoSearch}',
            isBatch: true,
            visibleOn: '${isPCloseCaseBtn}',
          }),
          /** 导出 */
          exportBtn({
            // disabledOn: '${isNoSearch}',
            visibleOn: '${isPExport}',
          }),
        ],

        columns: [
          {
            name: 'medNo',
            label: '调解案号',
            fixed: 'left',
            width: 200,
            canAccessSuperData: false,
            type: 'typography',
            text: '${medNo}',
            ellipsis: {
              rows: 2,
            },
          },
          {
            name: 'applyName',
            label: '申请人名称',
            width: 100,
            canAccessSuperData: false,
          },
          {
            name: 'applyIdCard',
            label: '申请人证件号',
            width: 120,
          },
          {
            name: 'applyPhone',
            label: '申请人联系电话',
            width: 100,
          },

          {
            name: 'respondentName',
            label: '被申请人姓名',
            width: 60,
            canAccessSuperData: false,
          },
          {
            name: 'respondentIdCard',
            label: '被申请人证件号',
            width: 120,
          },
          {
            name: 'respondentPhone',
            label: '被申请人联系电话',
            width: 100,
          },

          {
            name: 'channelCustNo',
            label: '客户唯一标识',
            width: 200,
            canAccessSuperData: false,
          },

          {
            name: 'caseStatusDesc',
            label: '案件状态',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medStatusDesc',
            label: '调解结果',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'allotStatusDesc',
            label: '分案状态',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medOperatorName',
            label: '调解员',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medMoney',
            label: '申请调解金额（元）',
            align: 'right',
            width: 120,
            canAccessSuperData: false,
          },

          {
            name: 'medAcceptDate',
            label: '调解受理日期',
            format: 'YYYY-MM-DD',
            valueFormat: 'x',
            type: 'date',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medFilingDate',
            label: '调解立案日期',
            format: 'YYYY-MM-DD',
            valueFormat: 'x',
            type: 'date',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medExpiryDate',
            label: '调解截止日期',
            format: 'YYYY-MM-DD',
            valueFormat: 'x',
            type: 'date',
            width: 80,
            canAccessSuperData: false,
          },

          {
            name: 'medReason',
            label: '案由',
            width: 150,
          },

          {
            type: 'operation',
            label: '操作',
            fixed: 'right',
            width: 120,
            buttons: [
              /** 立案通知书 */
              {
                type: 'pdf',
                src: {
                  url: `${apiCaseFileGet}?medSerial=\${medSerial}&medCenterCode=\${medCenterCode}`,
                  httpHeaders: {
                    'x-themis-token': token,
                    'x-themis-id': id,
                  },
                  withCredentials: true,
                },
                visibleOn: '${isPFileReview&&medContract}',
                enlargeTrigger: {
                  label: '立案通知书',
                  level: 'link',
                },
                pdfMode: 'original',
                watermarkConfig: {
                  color: 'red',
                  content: '${waterContent}',
                },
              },

              /** 结案 */
              closeCaseBtn({
                level: 'link',
                /** 状态为已立案时显示 */
                visibleOn: '${caseStatus==="FILING" && isPCloseCaseBtn}',
                /** 不同于批量操作，单个结案需要传一些默认值 */
                applyName: '${applyName}',
                medMoney: '${medMoney| toFloat}',
                medSerial: '${medSerial}',
                caseCount: 1,
              }),

              /** 结案详情 */
              {
                type: 'button',
                label: '结案详情',
                level: 'link',
                actionType: 'dialog',
                dialog: closeCaseDetailDialog,
                /** 状态为已结案时显示 */
                visibleOn:
                  '${caseStatus === "RESOLVED" && isPCloseCaseDetailBtn}',
              },

              /** 默认文本 */
              {
                type: 'tpl',
                tpl: '<span class="text-muted">-</span>',
                visibleOn:
                  '${!(isPFileReview && medContract) && !(caseStatus === "FILING" && isPCloseCaseBtn) && !(caseStatus === "RESOLVED" && isPCloseCaseDetailBtn)}',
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
};
export default pageJson;
