/* eslint-disable */
import { addRule } from '@dataseed/amis';
import {
  getGlobalActionButtonListSchemaV2,
  getMiddleSizeDialogSchema,
} from '@dataseed/amis-utils';
import $http from '@lattebank/webadmin-http';

import { Modal as PlanDetailModal } from '../../schemeManage/components/pageJson';
import {
  addReportApi,
  deleteReportApi,
  detailReportApi,
  downloadReportApi,
  getEnablePlanListApi,
  getReportStatusApi,
  getReportTaskStatus,
  planCalculateDetailApi,
  planDetailApi,
  reportListApi,
  runReportApi,
  sendReportApi,
  updateReportApi,
} from '../service';

/**
 * 轮询定时器 & 轮询计数器
 */
let pollingTimer;
let timerCount = 0;

/**
 * 获取最近N月月份（包含当前月）
 */
const getPastSixMonths = (maxMonthCount) => {
  const months = [];
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();

  /**
   * 循环 maxMonthCount 次，从当前月份开始，逐月向前推
   */
  for (let i = 0; i < maxMonthCount; i++) {
    const date = new Date(year, month - i);

    /**
     * 获取年份和月份（月份+1以符合常规月份表示）
     */
    const yearStr = date.getFullYear().toString();
    const monthStr = (date.getMonth() + 1).toString();

    /**
     * 将年份和月份拼接成"YYYY年MM月"格式
     */
    const monthFormatted = `${yearStr}年${monthStr}月`;

    /**
     * 将格式化的月份添加到数组中
     * 使用unshift在数组开头添加元素
     */
    months.unshift(monthFormatted);
  }

  return months;
};

/**
 * 新增、编辑、查看弹窗
 */
export const Modal = (props) => {
  const { modalTitle, apiUrl, method = 'post', modalType } = props;

  /**
   * 绩效科目名称唯一性校验
   */
  addRule('uniqueSubjectName', (values, val) => {
    const { plans = [], index } = values;
    const newPlans = plans.concat();
    if (index + 1 > newPlans.length) {
      newPlans.push({
        subjectName: val,
      });
    }
    if (newPlans.length < 2) return true;
    const filterPlans = plans.filter((_, idx) => idx !== index);
    const result = filterPlans.filter(
      (plan) => plan.subjectName && plan.subjectName === val,
    );
    return result.length === 0
      ? true
      : {
          error: true,
          msg: '绩效科目名称不能重复',
        };
  });

  /**
   * 方案唯一性校验
   */
  addRule('uniquePlan', (values, val) => {
    const { plans = [], index } = values;
    const newPlans = plans.concat();
    if (index + 1 > newPlans.length) {
      newPlans.push({
        planCode: val,
      });
    }
    if (newPlans.length < 2) return true;
    const filterPlans = plans.filter((_, idx) => idx !== index);
    const result = filterPlans.filter(
      (plan) => plan.planCode && plan.planCode === val,
    );
    return result.length === 0
      ? true
      : {
          error: true,
          msg: '方案不能重复',
        };
  });

  return getMiddleSizeDialogSchema({
    title: modalTitle,
    showErrorMsg: false,
    showCloseButton: modalType === 'DETAILS',
    data:
      modalType === 'ADD'
        ? {
            scene: undefined,
            reportDate: undefined,
            reportName: undefined,
            perRemark: undefined,
            plans: undefined,
            tenantCode: undefined,
            modalType: 'ADD',
            sceneOptions: '${sceneOptions}',
          }
        : {
            sceneOptions: '${sceneOptions}',
            id: '${id}',
            scene: '${scene}',
            reportDate: '${reportDate}',
            reportName: '${reportName}',
            perRemark: '${remark}',
            plans: '${plans}',
            tenantCode: '${tenantCode}',
            modalType: '${modalType}',
          },
    body: {
      type: 'form',
      static: modalType === 'DETAILS',
      id: 'modal-form-id',
      initApi: {
        method: 'get',
        url: '/collectionmeasure/badge/configure/get/user/tenantCode',
        adaptor: (payload) => {
          const tenantCodeOptions = payload?.map((item) => ({
            value: item?.value,
            label: item?.name,
          }));
          return {
            ...payload,
            tenantCodeOptions,
          };
        },
      },
      api: {
        url: apiUrl,
        method,
        data: {
          id: '${id}',
          scene: '${scene}',
          reportDate: '${reportDate}',
          reportName: '${reportName}',
          remark: '${perRemark}',
          plans: '${plans}',
          tenantCode: '${tenantCode}',
          tenantCodeOptions: '${tenantCodeOptions}',
        },
        requestAdaptor: (api) => {
          const { plans: oldPlans } = api.data;
          api.data.plans = oldPlans.map((plan, index) => ({
            ...plan,
            detailOrder: index,
          }));
          const { reportName, tenantCode, tenantCodeOptions } = api.data;
          const tenantCodeStr = tenantCodeOptions.map(
            (item) => item.label + '_',
          );
          const tenantCodeMap = tenantCodeOptions.reduce((acc, item) => {
            acc[item.value] = item.label + '_';
            return acc;
          }, {});
          const isIn = tenantCodeStr.some((item) =>
            reportName.startsWith(item),
          );
          api.data.reportName =
            reportName && isIn
              ? reportName
              : tenantCodeMap[tenantCode] + reportName;
          delete api?.data?.tenantCodeOptions;
          return {
            ...api,
          };
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === 200 ? 0 : status,
            msg: res.message,
          };
        },
      },
      body: [
        {
          type: 'group',
          body: [
            {
              type: 'select',
              name: 'scene',
              required: true,
              placeholder: '请选择使用场景',
              label: '使用场景',
              columnRatio: 6,
              source: '${sceneOptions}',
              onEvent: {
                change: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'modal-form-id',
                      args: {
                        value: {
                          plans: [],
                        },
                      },
                    },
                  ],
                },
              },
            },
            {
              type: 'select',
              name: 'reportDate',
              required: true,
              placeholder: '请选择详单月份',
              label: '详单月份',
              columnRatio: 6,
              options: getPastSixMonths(3),
              onEvent: {
                change: {
                  actions: [
                    /**
                     * 加载方案详情信息,放到当前行数据中
                     */
                    {
                      expression: '${plans.length > 0}',
                      actionType: 'custom',
                      script: (context, doAction, e) => {
                        const { reportDate, plans } = e.data;
                        const dataArr = plans.map((item) => {
                          return new Promise((resolve) => {
                            $http
                              .get(
                                `${planCalculateDetailApi}?planCode=${item.planCode}&limitYearMonth=${reportDate}`,
                              )
                              .then((res) => {
                                resolve(res.data || {});
                              });
                          });
                        });

                        Promise.all(dataArr).then((result) => {
                          const newPlans = plans.map((plan) => {
                            const newData = result.filter(
                              (itm) => itm?.planCode === plan?.planCode,
                            );
                            const { calculateType, remark, latestMeasureDate } =
                              newData?.[0] || {};
                            return {
                              ...plan,
                              calculateType,
                              remark,
                              latestMeasureDate,
                            };
                          });
                          doAction({
                            actionType: 'setValue',
                            componentId: 'modal-form-id',
                            args: {
                              value: {
                                plans: newPlans,
                              },
                            },
                          });
                        });
                      },
                    },
                  ],
                },
              },
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'input-text',
              name: 'reportName',
              required: true,
              placeholder: '请输入详单名称',
              label: '详单名称',
              maxLength: 20,
              columnRatio: 6,
            },
            {
              type: 'select',
              label: '业务线',
              name: 'tenantCode',
              required: true,
              columnRatio: 6,
              disabledOn: '${modalType === "edit"}',
              selectFirst: modalType === 'ADD',
              source: '${tenantCodeOptions}',
              onEvent: {
                change: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'modal-form-id',
                      args: {
                        value: {
                          plans: [],
                          scene: undefined,
                          reportDate: undefined,
                          reportName: undefined,
                          perRemark: undefined,
                        },
                      },
                    },
                    {
                      actionType: 'clearError',
                      componentId: 'modal-form-id',
                    },
                  ],
                },
              },
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              visibleOn: "${modalType !== 'detail'}",
              type: 'textarea',
              name: 'perRemark',
              label: '备注',
              placeholder: '请输入',
              maxLength: 100,
              columnRatio: 12,
            },
            {
              visibleOn: "${modalType === 'detail'}",
              type: 'textarea',
              name: 'perRemark',
              label: '备注',
              value: '${perRemark|default: "-"}',
              ignoreSchemaCheck: true,
              maxLength: 100,
              columnRatio: 12,
            },
          ],
        },
        {
          type: 'service',
          api: {
            method: 'get',
            url: `${getEnablePlanListApi}`,
            sendOn: '${tenantCode && scene}',
            trackExpression: '${tenantCode},${scene}',
            data: {
              scene: '${scene}',
              tenantCode: '${tenantCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === 200 ? 0 : status,
                data: {
                  planOptions: res.data || [],
                },
              };
            },
          },
          body: [
            {
              type: 'input-table',
              label: '方案选择',
              id: 'plans-table-id',
              name: 'plans',
              required: true,
              addable: modalType !== 'DETAILS',
              needConfirm: false,
              showTableAddBtn: false,
              columnsTogglable: false,
              updateAllRows: true,
              columns: [
                {
                  label: '绩效科目名称',
                  name: 'subjectName',
                  quickEdit: {
                    type: 'input-text',
                    required: true,
                    maxLength: 10,
                    validations: {
                      uniqueSubjectName: true,
                    },
                    validateOnChange: true,
                  },
                },
                {
                  visibleOn: "${modalType === 'detail'}",
                  label: '方案',
                  name: 'planName',
                  width: 200,
                  quickEdit: {
                    type: 'select',
                    required: true,
                    selectedTooltipMode: 'overflow',
                    labelField: 'planName',
                    valueField: 'planCode',
                    menuTpl: {
                      type: 'tooltip-wrapper',
                      content: '${planName}',
                      body: '${planName}',
                    },
                    value: '${planName}',
                    source: '${planOptions}',
                  },
                },
                {
                  visibleOn: "${modalType !== 'detail'}",
                  label: '方案',
                  name: 'planCode',
                  width: 200,
                  quickEdit: {
                    type: 'select',
                    searchable: true,
                    required: true,
                    selectedTooltipMode: 'overflow',
                    labelField: 'planName',
                    valueField: 'planCode',
                    menuTpl: {
                      type: 'tooltip-wrapper',
                      content: '${planName}',
                      body: '${planName}',
                    },
                    source: '${planOptions}',
                    validations: {
                      uniquePlan: true,
                    },
                    validateOnChange: true,
                    autoFill: {
                      showSuggestion: false,
                      api: {
                        data: {
                          planCode: '${planCode}',
                          limitYearMonth: '${reportDate}',
                        },
                        url: planCalculateDetailApi,
                        responseData: {
                          calculateType: '${calculateType}',
                          remark: '${remark}',
                          latestMeasureDate: '${latestMeasureDate}',
                        },
                        silent: false,
                      },
                    },
                  },
                },
                {
                  label: '方案备注',
                  name: 'remark',
                  width: 160,
                  quickEdit: false,
                },
                {
                  label: '正负值类型',
                  name: 'calculateType',
                  quickEdit: false,
                  type: 'mapping',
                  map: {
                    ADD: '正向',
                    SUBTRACT: '负向',
                  },
                },
                {
                  label: '当月最新绩效日期',
                  name: 'latestMeasureDate',
                  quickEdit: false,
                },
                {
                  type: 'group',
                  label: '操作',
                  width: 80,
                  body: [
                    {
                      type: 'button',
                      icon: 'fa fa-external-link',
                      label: '',
                      level: 'link',
                      linkWithoutPadding: true,
                      size: 'xs',
                      tooltip: '详情',
                      tooltipPlacement: 'top',
                      disabledOn: '${!planCode}',
                      columnRatio: 4,
                      onEvent: {
                        click: {
                          actions: [
                            {
                              actionType: 'ajax',
                              args: {
                                api: {
                                  url: planDetailApi,
                                  method: 'get',
                                  data: {
                                    planCode: '${planCode}',
                                  },
                                  adaptor: (payload, res) => {
                                    const status = Number(res.code);
                                    return {
                                      PlanDetailModaldata: res.data,
                                      showPlanModal: true,
                                    };
                                  },
                                },
                              },
                            },
                            {
                              expression: '${showPlanModal}',
                              actionType: 'dialog',
                              dialog: {
                                data: {
                                  '&': '$$',
                                  modalTitle: 'look',
                                  scene: '${PlanDetailModaldata.scene}',
                                  remark: '${PlanDetailModaldata.remark}',
                                  planName: '${PlanDetailModaldata.planName}',
                                  planCode: '${PlanDetailModaldata.planCode}',
                                  operator: '${PlanDetailModaldata.operator}',
                                  calculateType:
                                    '${PlanDetailModaldata.calculateType}',
                                  dateNo: '${PlanDetailModaldata.dateNo}',
                                  status: '${PlanDetailModaldata.status}',
                                  operateTime:
                                    '${PlanDetailModaldata.operateTime}',
                                  frequency: '${PlanDetailModaldata.frequency}',
                                  id: '${PlanDetailModaldata.id}',
                                  expression:
                                    '${PlanDetailModaldata.expression}',
                                  effectDate:
                                    '${PlanDetailModaldata.effectDate}',
                                  calculationDay:
                                    '${PlanDetailModaldata.calculationDay}',
                                  calculationDayType:
                                    '${PlanDetailModaldata.calculationDayType}',
                                },
                                ...PlanDetailModal({
                                  modalTitle: '查看',
                                  apiUrl: '',
                                  staticShow: true,
                                }),
                              },
                            },
                          ],
                        },
                      },
                    },
                    {
                      type: 'button',
                      icon: 'fa fa-minus',
                      level: 'link',
                      tooltip: '删除',
                      tooltipPlacement: 'top',
                      label: '',
                      columnRatio: 4,
                      size: 'xs',
                      visible: modalType !== 'DETAILS',
                      onEvent: {
                        click: {
                          actions: [
                            {
                              actionType: 'custom',
                              script: (context, doAction, e) => {
                                const { plans, index } = e.data;
                                doAction({
                                  actionType: 'deleteItem',
                                  componentId: 'plans-table-id',
                                  args: {
                                    index: index.toString(),
                                  },
                                });
                              },
                            },
                          ],
                        },
                      },
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    },
    actions:
      modalType === 'DETAILS'
        ? []
        : [
            {
              type: 'button',
              actionType: 'cancel',
              reload: 'none',
              label: '取消',
            },
            {
              type: 'button',
              actionType: 'submit',
              label: '提交',
              reload: modalType === 'EDIT' ? 'none' : null,
              primary: true,
            },
          ],
  });
};

/**
 * 列表页
 */
export const pageIndex = (loading, setLoading) => {
  return {
    type: 'page',
    className: 'bg-light',
    data: {
      reportDate: getPastSixMonths(3)[2],
    },
    body: {
      type: 'spinner',
      show: loading,
      size: 'lg',
      body: getGlobalActionButtonListSchemaV2({
        api: {
          url: reportListApi,
          method: 'post',
          data: {
            scene: '${scene_search}',
            reportDate: '${reportDate_search}',
            reportName: '${reportName_search}',
            operator: '${operator}',
            operatorDateStart: '${operateTime[0]}',
            operatorDateEnd: '${operateTime[1]}',
            tenantCode: '${tenantCode_search}',
            pageNum: '${page}',
            pageSize: '${perPage}',
          },
          requestAdaptor(api) {
            return {
              ...api,
              data: { ...api.data },
            };
          },
          adaptor: (payload, res) => {
            const status = Number(res.code);
            return {
              status: status === 200 ? 0 : status,
              data: {
                ...res.data,
              },
            };
          },
        },
        perPage: 20,
        topToolbar: [
          {
            type: 'button',
            label: '新增',
            actionType: 'dialog',
            level: 'primary',
            dialog: Modal({
              modalTitle: '新增',
              apiUrl: addReportApi,
              modalType: 'ADD',
            }),
          },
        ],
        filter: {
          title: '',
          canAccessSuperData: false,
          mode: 'horizontal',
          body: [
            {
              type: 'group',
              body: [
                {
                  type: 'input-text',
                  name: 'reportName_search',
                  label: '详单名称',
                  placeholder: '请输入详单名称',
                  columnRatio: 4,
                },
                {
                  type: 'input-text',
                  name: 'operator',
                  label: '操作人',
                  placeholder: '请输入操作人',
                  columnRatio: 4,
                },
                {
                  type: 'ds-date-range-picker',
                  name: 'operateTime',
                  label: '操作日期',
                  showTime: true,
                  columnRatio: 4,
                },
                {
                  type: 'select',
                  name: 'reportDate_search',
                  label: '详单月份',
                  placeholder: '请输入详单月份',
                  columnRatio: 4,
                  options: getPastSixMonths(6),
                },
                {
                  type: 'select',
                  name: 'scene_search',
                  label: '使用场景',
                  placeholder: '请选择使用场景',
                  columnRatio: 4,
                  source: '${sceneOptions}',
                },
                {
                  type: 'select',
                  label: '业务线',
                  name: 'tenantCode_search',
                  clearable: true,
                  columnRatio: 4,
                  source: {
                    method: 'get',
                    url: '/collectionmeasure/badge/configure/get/user/tenantCode',
                    adaptor: (payload) => {
                      return payload?.map((item) => ({
                        value: item?.value,
                        label: item?.name,
                      }));
                    },
                  },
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
        columns: [
          {
            name: 'reportName',
            label: '详单名称',
          },
          {
            name: 'reportDate',
            label: '详单月份',
          },
          {
            name: 'scene',
            label: '使用场景',
            type: 'mapping',
            source: '${sceneOptions}',
          },
          {
            name: 'tenantCodeDesc',
            label: '业务线',
          },
          {
            name: 'remark',
            label: '备注',
          },
          {
            name: 'operator',
            label: '操作人',
          },
          {
            name: 'operateTime',
            label: '操作时间',
          },
          {
            type: 'operation',
            label: '操作',
            buttons: [
              {
                type: 'button',
                level: 'link',
                label: '详情',
                actionType: 'ajax',
                api: {
                  url: detailReportApi,
                  method: 'get',
                  data: {
                    id: '${id}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    return {
                      status: status === 200 ? 0 : status,
                      data: { ...res.data, modalType: 'detail' },
                    };
                  },
                },
                feedback: {
                  ...Modal({
                    modalTitle: '详情',
                    modalType: 'DETAILS',
                  }),
                },
              },
              {
                type: 'button',
                level: 'link',
                label: '编辑',
                actionType: 'ajax',
                api: {
                  url: detailReportApi,
                  method: 'get',
                  data: {
                    id: '${id}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    return {
                      status: status === 200 ? 0 : status,
                      data: { ...res.data, modalType: 'edit' },
                    };
                  },
                },
                feedback: {
                  ...Modal({
                    modalTitle: '编辑',
                    apiUrl: updateReportApi,
                    modalType: 'EDIT',
                  }),
                },
              },
              {
                type: 'button',
                level: 'link',
                label: '导出',
                onEvent: {
                  click: {
                    actions: [
                      /**
                       * 第一步：先获取当前详单最近一次执行状态
                       */
                      {
                        actionType: 'ajax',
                        args: {
                          api: {
                            method: 'get',
                            url: getReportTaskStatus,
                            data: {
                              id: '${id}',
                            },
                            adaptor: (payload, res) => {
                              const status = Number(res.code);
                              return {
                                status: status === 200 ? 0 : status,
                                data: {
                                  ...res.data,
                                  latestStatusInfo: res.data,
                                },
                              };
                            },
                          },
                        },
                      },
                      /**
                       * 第二步：若最近一次执行状态为Fail，或者未执行过，展示loading，调用执行接口
                       */
                      {
                        expression:
                          "${latestStatusInfo.status === 'FAIL' || !latestStatusInfo.status}",
                        actionType: 'custom',
                        script: () => {
                          setLoading(true);
                        },
                      },
                      {
                        expression:
                          "${latestStatusInfo.status === 'FAIL' || !latestStatusInfo.status}",
                        actionType: 'ajax',
                        args: {
                          api: {
                            method: 'get',
                            url: runReportApi,
                            data: {
                              reportId: '${id}',
                            },
                            adaptor: (payload, res) => {
                              const status = Number(res.code);
                              return {
                                status: status === 200 ? 0 : status,
                                data: {
                                  ...res.data,
                                  runStatus: true,
                                },
                              };
                            },
                          },
                        },
                      },
                      {
                        expression: '${!runStatus}',
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          setLoading(false);
                        },
                      },
                      /**
                       * 第三步：执行接口调用成功后，轮询查询获取当前执行状态，
                       * 10s内获取到执行结果，停止轮询，进行导出
                       * 超过10s仍未获得执行结果，停止轮询，toast提示报错信息
                       */
                      {
                        expression: '${runStatus}',
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          /**
                           * 轮询请求
                           */
                          pollingTimer = setInterval(() => {
                            timerCount++;
                            if (
                              timerCount < 10 &&
                              e.data.pollingStatus !== 'SUCCESS' &&
                              e.data.pollingStatus !== 'FAIL'
                            ) {
                              const { taskId } = e.data;
                              doAction({
                                actionType: 'ajax',
                                args: {
                                  api: {
                                    method: 'get',
                                    url: getReportStatusApi,
                                    data: {
                                      taskId,
                                    },
                                    adaptor: (payload, res) => {
                                      const status = Number(res.code);
                                      return {
                                        status: status === 200 ? 0 : status,
                                        data: {
                                          ...res.data,
                                          pollingStatus: res.data.status,
                                        },
                                      };
                                    },
                                  },
                                },
                              });
                            } else {
                              clearInterval(pollingTimer);
                              timerCount = 0;
                              if (e.data.pollingStatus === 'SUCCESS') {
                                const { taskId } = e.data;
                                window.open(
                                  `${location.origin}${downloadReportApi}?taskId=${taskId}`,
                                );
                              } else if (e.data.pollingStatus === 'FAIL') {
                                doAction({
                                  actionType: 'toast',
                                  args: {
                                    msgType: 'error',
                                    msg: '绩效详单生成失败！',
                                  },
                                });
                              } else {
                                doAction({
                                  actionType: 'toast',
                                  args: {
                                    msgType: 'error',
                                    msg: '绩效详单任务执行超时，请稍后再试',
                                  },
                                });
                              }
                              setLoading(false);
                            }
                          }, 1000);
                        },
                      },
                      /**
                       * 若最近一次执行状态为PROCESSING || INIT, toast提示：详单生成中，请稍后！
                       */
                      {
                        expression:
                          "${latestStatusInfo.status === 'PROCESSING' || latestStatusInfo.status === 'INIT'}",
                        actionType: 'toast',
                        args: {
                          msgType: 'info',
                          msg: '详单生成中，请稍后！',
                        },
                      },
                      /**
                       * 若最近一次执行状态为SUCCESS, 弹出导出弹窗
                       */
                      {
                        expression: "${latestStatusInfo.status === 'SUCCESS'}",
                        actionType: 'dialog',
                        dialog: {
                          title: '导出',
                          id: 'export_modal_id',
                          showCloseButton: false,
                          body: [
                            {
                              type: 'icon',
                              className: 'icon pm-icon-mr',
                              icon: 'alert-warning',
                            },
                            {
                              type: 'tpl',
                              tpl: '存在该详单于${latestStatusInfo.createdAt}成功执行的结果,是否使用该结果进行导出？选择否将重新执行！',
                            },
                          ],
                          actions: [
                            /**
                             * 导出弹窗：取消，关闭弹窗
                             */
                            {
                              type: 'button',
                              actionType: 'close',
                              label: '取消',
                            },
                            /**
                             * 导出弹窗：否，调用执行接口，再导出
                             */
                            {
                              type: 'button',
                              label: '否',
                              onEvent: {
                                click: {
                                  debounce: {
                                    wait: 500,
                                  },
                                  actions: [
                                    {
                                      actionType: 'custom',
                                      script: () => {
                                        setLoading(true);
                                      },
                                    },
                                    {
                                      actionType: 'ajax',
                                      args: {
                                        api: {
                                          method: 'get',
                                          url: runReportApi,
                                          data: {
                                            reportId: '${id}',
                                          },
                                          adaptor: (payload, res) => {
                                            const status = Number(res.code);
                                            return {
                                              status:
                                                status === 200 ? 0 : status,
                                              data: {
                                                ...res.data,
                                                runStatus: true,
                                              },
                                            };
                                          },
                                        },
                                      },
                                    },
                                    {
                                      expression: '${!runStatus}',
                                      actionType: 'custom',
                                      script: (context, doAction, e) => {
                                        setLoading(false);
                                      },
                                    },
                                    {
                                      expression: '${runStatus}',
                                      actionType: 'custom',
                                      script: (context, doAction, e) => {
                                        /**
                                         * 轮询请求
                                         */
                                        pollingTimer = setInterval(() => {
                                          timerCount++;
                                          if (
                                            timerCount <= 10 &&
                                            e.data.pollingStatus !==
                                              'SUCCESS' &&
                                            e.data.pollingStatus !== 'FAIL'
                                          ) {
                                            const { taskId } = e.data;
                                            doAction({
                                              actionType: 'ajax',
                                              args: {
                                                api: {
                                                  method: 'get',
                                                  url: getReportStatusApi,
                                                  data: {
                                                    taskId,
                                                  },
                                                  adaptor: (payload, res) => {
                                                    const status = Number(
                                                      res.code,
                                                    );
                                                    return {
                                                      status:
                                                        status === 200
                                                          ? 0
                                                          : status,
                                                      data: {
                                                        ...res.data,
                                                        pollingStatus:
                                                          res.data.status,
                                                      },
                                                    };
                                                  },
                                                },
                                              },
                                            });
                                          } else {
                                            clearInterval(pollingTimer);
                                            timerCount = 0;
                                            if (
                                              e.data.pollingStatus === 'SUCCESS'
                                            ) {
                                              const { taskId } = e.data;
                                              window.open(
                                                `${location.origin}${downloadReportApi}?taskId=${taskId}`,
                                              );
                                            } else if (
                                              e.data.pollingStatus === 'FAIL'
                                            ) {
                                              doAction({
                                                actionType: 'toast',
                                                args: {
                                                  msgType: 'error',
                                                  msg: '绩效详单生成失败！',
                                                },
                                              });
                                            } else {
                                              doAction({
                                                actionType: 'toast',
                                                args: {
                                                  msgType: 'error',
                                                  msg: '绩效详单任务执行超时，请稍后再试',
                                                },
                                              });
                                            }
                                            setLoading(false);
                                          }
                                        }, 1000);
                                      },
                                    },
                                    {
                                      actionType: 'close',
                                      componentId: 'export_modal_id',
                                    },
                                  ],
                                },
                              },
                            },
                            /**
                             * 导出弹窗：是，使用历史成功任务进行导出
                             */
                            {
                              type: 'button',
                              level: 'primary',
                              label: '是',
                              onEvent: {
                                click: {
                                  actions: [
                                    {
                                      actionType: 'custom',
                                      script: (context, doAction, e) => {
                                        const { taskId } = e.data;
                                        window.open(
                                          `${location.origin}${downloadReportApi}?taskId=${taskId}`,
                                        );
                                      },
                                    },
                                    {
                                      actionType: 'close',
                                      componentId: 'export_modal_id',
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
                },
              },
              {
                type: 'button',
                level: 'link',
                label: '发送',
                onEvent: {
                  click: {
                    debounce: {
                      wait: 500,
                    },
                    actions: [
                      {
                        actionType: 'ajax',
                        args: {
                          api: {
                            method: 'get',
                            url: getReportTaskStatus,
                            data: {
                              id: '${id}',
                            },
                            adaptor: (payload, res) => {
                              const status = Number(res.code);
                              return {
                                status: status === 200 ? 0 : status,
                                data: {
                                  ...res.data,
                                  latestStatusInfo: res.data,
                                },
                              };
                            },
                          },
                        },
                      },
                      /**
                       * 若最近一次执行状态非SUCCESS, toast提示不符合发送条件
                       */
                      {
                        expression: "${latestStatusInfo.status !== 'SUCCESS'}",
                        actionType: 'toast',
                        args: {
                          msgType: 'error',
                          msg: '该详单无成功执行结果，请先执行导出后再发送！',
                        },
                      },
                      /**
                       * 若最近一次执行状态为SUCCESS, 弹出发送邮件弹窗
                       */
                      {
                        expression: "${latestStatusInfo.status === 'SUCCESS'}",
                        actionType: 'dialog',
                        dialog: {
                          title: '发送邮件',
                          showCloseButton: false,
                          showErrorMsg: true,
                          body: {
                            type: 'form',
                            title: '',
                            labelWidth: 50,
                            api: {
                              url: sendReportApi,
                              method: 'post',
                              data: {
                                reportId: '${id}',
                                emails: '${emails}',
                              },
                              requestAdaptor(api) {
                                const { emails } = api.data;

                                const list = emails
                                  ?.split('\n')
                                  .map((i) => i.trim());
                                return {
                                  ...api,
                                  data: { ...api.data, emails: list },
                                };
                              },
                              adaptor: (payload, res) => {
                                const status = Number(res?.code);
                                return {
                                  status: status === 200 ? 0 : status,
                                  msg: res.message,
                                };
                              },
                            },
                            body: [
                              {
                                type: 'alert',
                                body: '将发送该详单于${latestStatusInfo.createdAt}成功执行的结果，注意查收！',
                                level: 'success',
                                showIcon: true,
                                className: 'pm-alert-mb',
                              },
                              {
                                type: 'textarea',
                                name: 'emails',
                                label: '收件人',
                                placeholder: '请输入',
                                required: true,
                                descriptions:
                                  '支持录入多个邮箱地址，请用回车键隔开',
                              },
                            ],
                          },
                        },
                      },
                    ],
                  },
                },
              },
              {
                type: 'button',
                label: '删除',
                actionType: 'ajax',
                level: 'link',
                confirmText: '确认要删除吗？',
                api: {
                  method: 'get',
                  url: deleteReportApi,
                  data: {
                    id: '${id}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res?.code);
                    return {
                      status: status === 200 ? 0 : status,
                      msg: res.message,
                    };
                  },
                },
              },
            ],
          },
        ],
        footerToolbar: [
          'statistics',
          {
            type: 'pagination',
            layout: 'perPage,pager,go',
            perPageAvailable: [20, 50, 100, 200],
          },
        ],
      }),
    },
  };
};
