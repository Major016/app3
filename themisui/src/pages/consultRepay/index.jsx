import './index.less';

import { render as amisRender, toast } from '@dataseed/amis';
import { useState } from 'react';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { exportAll } from '@/services/repayFlow';
import { fileDownload } from '@/utils/fileDownload';

import { Form } from './components/searchForm';
import ConsultRepayModal from './components/updateModal';
import { REPAYSTATUS_OPTIONS } from './constant';

/**
 * @description: 导出全部
 * @param {*} params 筛选条件
 * @return {*}
 */
const exportAllCase = async (params) => {
  try {
    const res = await exportAll(params);
    fileDownload(res);
  } catch (error) {
    toast.error(error?.message || '导出失败');
  }
};

const columnsJson = [
  {
    name: 'approvalNo',
    label: '审批单号',
  },
  {
    name: 'batchNo',
    label: '批次号',
    width: 160,
  },
  {
    name: 'companyShortName',
    label: '公司简称',
    width: 120,
  },
  {
    name: 'uid',
    label: 'uid',
    width: 160,
  },
  {
    name: 'orderNo',
    label: '订单号',
    width: 160,
  },
  {
    name: 'consultTotalAmt',
    label: '协商还款金额（元）',
  },
  {
    name: 'exemptionAmt',
    label: '减免金额（元）',
  },
  {
    name: 'lftRepPrc',
    label: '协商还款前剩余未还本金（元）',
  },
  {
    name: 'consultAmtProportion',
    label: '协商还款金额占本金比例',
    tpl: '${consultAmtProportion|percent:2}',
  },
  {
    name: 'consultDate',
    label: '协商日期',
    width: 100,
  },
  {
    name: 'consultTotalPeriods',
    label: '协商期数',
  },
  {
    name: 'firstRepayDate',
    label: '首期还款日',
    width: 100,
  },
  {
    name: 'repayStatus',
    label: '状态',
    type: 'mapping',
    map: REPAYSTATUS_OPTIONS,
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
    width: 160,
  },
  {
    type: 'operation',
    label: '操作',
    width: 120,
    align: 'center',
    fixed: 'right',
    buttons: [
      {
        visibleOn: '${UPDATE && repayStatus == "REPAYMENT_IN_PROGRESS"}',
        type: 'button',
        label: '更新',
        level: 'link',
        actionType: 'dialog',
        dialog: ConsultRepayModal('edit'),
      },
      {
        visibleOn: '${LOOK}',
        type: 'button',
        label: '查看',
        level: 'link',
        actionType: 'dialog',
        dialog: ConsultRepayModal('view'),
      },
    ],
    toggled: true,
  },
];

const AdminicularEvidence = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  const [LOOK, UPDATE, EXPORT] = checkAuth([869, 870, 1107]);
  const [formValue, setFormValue] = useState({});

  return (
    <div className="consultRepay">
      {amisRender(
        {
          type: 'page',
          body: {
            type: 'crud',
            primaryField: 'id',
            componentId: 'consultRepayCrudID',
            syncLocation: false,
            autoFillHeight: { maxHeight: 800 },
            alwaysShowPagination: true,
            perPage: 20,
            pageField: 'pageNum',
            perPageField: 'pageSize',
            autoGenerateFilter: {
              showBtnToolbar: false,
            },
            api: {
              url: '${window:CONTEXT_PATH}consult/list',
              method: 'post',
              data: {
                '&': '$$',
                consultDateBegin:
                  "${consultDate ? SPLIT(consultDate,',')[0] + ' 00:00:00' : ''}",
                consultDateEnd:
                  "${consultDate ? SPLIT(consultDate,',')[1] + ' 23:59:59' : ''}",
                createdAtBegin:
                  "${createdAt ? SPLIT(createdAt,',')[0] + ' 00:00:00' : ''}",
                createdAtEnd:
                  "${createdAt ? SPLIT(createdAt,',')[1] + ' 23:59:59' : ''}",
              },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                return {
                  data: {
                    items: res?.data?.list,
                    total: res?.data?.total,
                  },
                  status: status === HTTP_CODE.SUCCESS ? 0 : status,
                  msg: res?.message,
                };
              },
            },
            topToolbar: [
              {
                type: 'button',
                label: '导出',
                level: 'primary',
                onClick: (e, data) => {
                  exportAllCase(formValue);
                },
                // actionType: 'downloadFile',
                // api: {
                //   url: '${window:CONTEXT_PATH}consult/export',
                //   method: 'post',
                //   data:{...formValue},
                //   adaptor: (payload, res) => {
                //     const status = res?.status;
                //     fileDownload(res);
                //     return {
                //       status: status === 200 ? 0 : status,
                //       msg: status === 200 ? '下载成功' : res?.message,
                //     };
                //   },
                // },
                visibleOn: '${EXPORT}',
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
            filter: Form({ formValue, setFormValue }),
            columns: columnsJson,
          },
        },
        {
          data: {
            LOOK,
            UPDATE,
            EXPORT,
          },
        },
        env,
      )}
    </div>
  );
};

export default AdminicularEvidence;
