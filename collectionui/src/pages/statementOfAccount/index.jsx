/* eslint-disable */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import {
  getBatchOperateListSchemaV2,
  getButtonList,
} from '@dataseed/amis-utils';
import { message } from 'antd';
import React, { useState } from 'react';
import { useOutletContext } from 'umi';
import { v4 as uuidv4 } from 'uuid';

import { bigDivFn, bigMinusFn, bigSumFn, bigTimesFn } from '@/utils/bignumber';
import { dayjsMonthDate } from '@/utils/dayJs';
import { formatNumber } from '@/utils/formatNumber';
import { Authorized } from '@dataseed/pro-components';

import CheckingModal from './components/checkingModal';
import {
  AddModal,
  countingModal,
  Form,
  reconciliationModal,
  Table,
} from './components/pageJson';
import { CreateJobButtonSchema } from './schema/JobButton';
import { reconciliation, statementAccount } from './service';

/**
 * @description: 差异率比较后高亮
 * @return {*}
 */
registerFilter('highlightMap', (a) => {
  const v1 = Number(a.differenceRate);
  const v2 = Number(a.highlightValue);

  if (v1 < 0) {
    const differenceRate = Number(a.differenceRate.split('-')[1]);
    const highlightValue = Number(a.highlightValue);
    if (differenceRate > highlightValue || differenceRate === highlightValue) {
      return `<span style='color:#ff4d4f'>${a.differenceRate}%</span>`;
    }
  } else if (v1 > v2 || v1 === v2) {
    return `<span style='color:#ff4d4f'>${a.differenceRate}%</span>`;
  }
  return `<span>${a.differenceRate}%</span>`;
});

/**
 * @description: 计算金额
 * @return {*}
 */
registerFilter('calculatedAmount', (arr, type) => {
  switch (type) {
    // 计提金额
    case 'accrualAmount':
      return formatNumber(bigSumFn(arr, 'accrualAmount').toFixed(2));
    // 对账单金额
    case 'statementAmount':
      return formatNumber(bigSumFn(arr, 'statementAmount').toFixed(2));
    // 供应商对账单金额
    case 'supplierStatementAmount':
      return formatNumber(bigSumFn(arr, 'supplierStatementAmount').toFixed(2));
    // 差异率
    case 'differenceRate': {
      const handleArr = arr.map((item) => {
        // (供应商对账单金额 - 对账单金额) / 对账单金额
        const handleMinus = bigMinusFn(
          item.supplierStatementAmount,
          item.statementAmount,
        );
        const finalNum = bigTimesFn(
          bigDivFn(handleMinus, item.statementAmount),
          100,
        ).toFixed(2);
        return {
          ...item,
          differenceRate: finalNum,
        };
      });
      return handleArr;
    }
    default:
      break;
  }
});

registerFilter('handleselectedData', (value) => {
  return value.map((v) => {
    return {
      ...v,
      accrualAmount: v.statementAmount,
      supplierStatementAmount: v.statementAmount,
    };
  });
});

registerFilter('addModalValidate', (value) => {
  for (const key in value) {
    if (value[key] === undefined || value[key] === '') {
      return false;
    }
  }
  return true;
});

registerFilter('jtBtn', (value) => {
  if (value !== undefined && value?.length !== 0) {
    const isShow = value?.every((v) => v.status === '1');
    if (isShow) {
      return value?.length > 20;
    }
    return !isShow;
  }
  return true;
});

registerFilter('dzBtn', (value) => {
  if (value !== undefined && value.length !== 0) {
    const isShow = value?.every((v) => v.status === '2' || v.status === '4');
    return !isShow;
  }
  return true;
});

const StatementOfAccount = React.memo((props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;

  const ADD = checkAuthority('config-statementOfAccount-add'); // 新增按钮
  const DZ = checkAuthority('config-statementOfAccount-dz'); // 对账按钮
  const DETAIL = checkAuthority('config-statementOfAccount-detail'); // 详情按钮
  const MX = checkAuthority('config-statementOfAccount-mx'); // 明细按钮
  const JT = checkAuthority('config-statementOfAccount-jt'); // 计提按钮
  const CANCELLATION = checkAuthority('config-statementOfAccount-cancellation'); // 取消按钮
  const RJ = checkAuthority('config-statementOfAccount-runJob'); // 运行按钮

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isDetailModal, setIsDetailModal] = useState(true);
  const [detailModalData, setDetailModalData] = useState({});
  const [isReloadList, setIsReloadList] = useState(null);

  const handleReconciliation = async (values) => {
    try {
      const files = values?.fileList.map((item) => {
        return { ...item?.response?.data };
      });

      const params = {
        reconciliationReqList: [
          {
            statementAccountCode: values?.statementAccountCode,
            batchNo: dayjsMonthDate(values?.batchNo).replace(/-/g, ''),
            supplierStatementAmount: values?.supplierStatementAmount,
            statementStandard: values?.statementStandard,
          },
        ],
        attachmentReq: files.filter((v) => v.fileName && v.ossUrl),
        remark: values?.remark,
      };

      const res = await reconciliation({ ...params });
      if (res.code === 200) {
        message.success('操作成功');
        setIsReloadList(uuidv4());
        setIsModalOpen(false);
      }
    } catch (error) {
      if (error.message) {
        message.error(error.message);
      }
    }
  };

  const handleModalClickAmend = async (data) => {
    try {
      const res = await statementAccount({
        statementAccountCode: data?.statementAccountCode,
      });
      if (res.code === 200) {
        setIsModalOpen(true);
        setIsDetailModal(false);
        setDetailModalData(res?.data);
      }
    } catch (error) {
      if (error?.message) {
        message.error(error.message);
      }
    }
  };
  /**
   * @description 对账单CRUD 页面
   * {@link http://moka.dmz.dev.caijj.net/dataseeddesigndocui/#/amis/examples/list/batchOperate 带批量操作}
   */
  return (
    <div className="statementOfAccount">
      {amisRender(
        {
          type: 'page',
          id: 'statementOfAccount_id',
          data: {
            isReloadList,
            ADD,
            DZ,
            DETAIL,
            MX,
            JT,
            RJ,
            CANCELLATION,
          },
          body: [
            getBatchOperateListSchemaV2({
              id: 'crud_id',
              updateAllRows: true,
              primaryField: 'statementAccountCode',
              alwaysShowPagination: true,
              keepItemSelectionOnPageChange: true,
              perPage: 20,
              api: {
                url: '/collectionmeasure/fee/statementAccount/page?isReloadList=${isReloadList}',
                method: 'post',
                data: {
                  supplierType: '${supplierType}',
                  businessItem: '${businessItem}',
                  supplierCode: '${supplierCode}',
                  supplierShortName: '${supplierShortName}',
                  feeName: '${feeName}',
                  status: '${status}',
                  statementAccountCode: '${statementAccountCode}',
                  cycleBeginTime: "${date1 ? SPLIT(date1,',')[0] : ''}",
                  cycleEndTime: "${date1 ? SPLIT(date1,',')[1] : ''}",
                  minStatementGenerateTime:
                    "${date2 ? SPLIT(date2,',')[0] + ' 00:00:00' : ''}",
                  maxStatementGenerateTime:
                    "${date2 ? SPLIT(date2,',')[1] + ' 23:59:59' : ''}",
                  minStatementApproveTime:
                    "${date3 ? SPLIT(date3,',')[0] + ' 00:00:00': ''}",
                  maxStatementApproveTime:
                    "${date3 ? SPLIT(date3,',')[1] + ' 23:59:59': ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                requestAdaptor(api) {
                  for (const item in api.data) {
                    if (api.data[item] === '') {
                      api.data[item] = undefined;
                    }
                  }
                  return {
                    ...api,
                    data: { ...api.data },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  const newList = res?.data?.list.map((item) => {
                    return {
                      ...item,
                      period: `${item.cycleBeginTime} ~ ${item.cycleEndTime}`,
                    };
                  });
                  return {
                    data: {
                      items: newList,
                      total: res?.data?.total,
                      extraField: res?.data?.extraField,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              topToolbar: getButtonList([
                {
                  visibleOn: '${ADD}',
                  align: 'right',
                  type: 'button',
                  label: '新增',
                  level: 'primary',
                  actionType: 'dialog',
                  dialog: AddModal,
                },
                CreateJobButtonSchema('${RJ}'),
              ]),
              filter: Form(),
              onEvent: {
                selectedChange: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'statementOfAccount_id',
                      args: {
                        value: {
                          selectedData:
                            '${event.data.newItems|handleselectedData}',
                        },
                      },
                    },
                  ],
                },
              },
              footerToolbar: [
                {
                  type: 'tpl',
                  align: 'left',
                  tpl: '总对账单金额：<strong>${extraField.statementAmountSum}</strong>（元），总供应商对账单金额：<strong>${extraField.supplierStatementAmountSum}</strong>（元），总计提金额：<strong>${extraField.accrualAmountSum}</strong>（元）',
                  toolbarClassName: 'pm-flex-1 pm-panel-px', // TODO 无法去除需要和组件库提issue
                },
                {
                  type: 'pagination',
                  layout: 'total,pager,perPage,go',
                  mode: 'normal',
                  showPageInput: true,
                  disabled: false,
                  maxButtons: 4,
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              bulkActions: [
                {
                  visibleOn: '${JT}',
                  tooltipPlacement: 'top',
                  disabledOn: '${selectedData|jtBtn}',
                  disabledTip: '请选择【初始化】状态对账单发起计提，最多20条！',
                  type: 'button',
                  level: 'primary',
                  label: '计提',
                  actionType: 'dialog',
                  dialog: countingModal,
                },
                {
                  visibleOn: '${DZ}',
                  tooltipPlacement: 'top',
                  disabledOn: '${selectedData|dzBtn}',
                  disabledTip:
                    '请选择【已计提】或【对账审批不通过】状态对账单发起计提！',
                  type: 'button',
                  label: '对账',
                  actionType: 'dialog',
                  dialog: reconciliationModal,
                },
              ],
              columns: Table({
                setIsModalOpen,
                setIsDetailModal,
                setDetailModalData,
              }),
            }),
            {
              name: 'CheckingModal',
              children: () => {
                return (
                  isModalOpen && (
                    <CheckingModal
                      detailModalData={detailModalData}
                      isModalOpen={isModalOpen}
                      isDetailModal={isDetailModal}
                      setIsModalOpen={setIsModalOpen}
                      handleReconciliation={handleReconciliation}
                      handleModalClickAmend={handleModalClickAmend}
                    />
                  )
                );
              },
            },
          ],
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
});

export default Authorized.useAuthority('/collectionui/#/statementOfAccount')(
  StatementOfAccount,
);
