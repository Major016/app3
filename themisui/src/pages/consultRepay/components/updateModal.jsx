import { HTTP_CODE } from '@/constant/httpCode';

import { ALLREPAYSTATUS_OPTIONS, REPAYINGSTATUS_OPTIONS } from '../constant';

const ConsultRepayModal = (type) => {
  const typeMap = {
    edit: {
      title: '更新',
    },
    view: {
      title: '查看',
    },
  };
  const { title } = typeMap[type];
  const isView = type === 'view';

  return {
    className: 'consultRepayModal',
    title,
    size: 'lg',
    showCloseButton: false,
    body: {
      type: 'form',
      labelWidth: '160px',
      api: {
        url: '${window:CONTEXT_PATH}consult/edit',
        method: 'post',
        data: {
          '&': '$$',
          id: '${id}',
        },
        requestAdaptor(api) {
          // 无数据、无修改的数据不提交
          const { originStageInfos = [], stageInfos = [], ...rest } = api.data;
          const newStageInfos = stageInfos.filter(
            (item, index) =>
              originStageInfos[index].repayNo !== item.repayNo ||
              originStageInfos[index].repayStatus !== item.repayStatus,
          );

          return {
            ...api,
            data: {
              ...rest,
              stageInfos: newStageInfos,
            },
          };
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      initApi: {
        method: 'get',
        url: '${window:CONTEXT_PATH}consult/detail/${id}?id=${id}',
        responseData: {
          '&': '$$',
          newConsultAmtProportion: '${consultAmtProportion|percent:2}',
          originStageInfos: '${stageInfos}',
        },
      },
      body: [
        {
          type: 'group',
          gap: 'normal',
          body: [
            {
              disabled: true,
              name: 'consultTotalAmt',
              type: 'input-text',
              label: '协商还款金额（元）',
              placeholder: '请输入',
              columnRatio: 4,
            },
            {
              disabled: true,
              name: 'exemptionAmt',
              type: 'input-text',
              label: '减免金额（元）',
              placeholder: '请输入',
              columnRatio: 4,
            },
            {
              disabled: true,
              name: 'consultDate',
              type: 'input-text',
              label: '协商日期',
              placeholder: '请输入',
              columnRatio: 4,
            },
            {
              disabled: true,
              name: 'newConsultAmtProportion',
              type: 'input-text',
              label: '协商还款金额占本金比例',
              placeholder: '请输入',
              columnRatio: 4,
            },
            {
              disabled: true,
              name: 'consultTotalPeriods',
              type: 'input-text',
              label: '协商期数',
              placeholder: '请输入',
              columnRatio: 4,
            },
            {
              disabled: true,
              name: 'firstRepayDate',
              type: 'input-text',
              label: '首期还款日',
              placeholder: '请输入',
              columnRatio: 4,
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'input-table',
              name: 'stageInfos',
              label: false,
              columns: [
                {
                  label: '期数',
                  name: 'consultPeriods',
                },
                {
                  type: 'date',
                  label: '协商还款日',
                  name: 'consultRepayDate',
                  format: 'YYYY-MM-DD',
                },
                {
                  label: '应还金额（元）',
                  name: 'consultAmt',
                },
                {
                  label: '状态',
                  name: 'repayStatus',
                  type: 'select',
                  options: isView
                    ? ALLREPAYSTATUS_OPTIONS
                    : REPAYINGSTATUS_OPTIONS,
                  static: isView,
                },
                {
                  label: '还款流水号',
                  name: 'repayNo',
                  type: 'input-text',
                  static: isView,
                },
              ],
            },
          ],
        },
      ],
    },
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: isView ? '关闭' : '取消',
      },
      ...(isView
        ? []
        : [
            {
              type: 'button',
              actionType: 'confirm',
              label: '确认',
              primary: true,
            },
          ]),
    ],
  };
};

export default ConsultRepayModal;
