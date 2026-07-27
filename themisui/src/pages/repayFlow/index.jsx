import './index.less';

import { render as amisRender, toast } from '@dataseed/amis';
import { useState } from 'react';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { paymentExportAll } from '@/services/repayFlow';
import { fileDownload } from '@/utils/fileDownload';

import checkModal from './components/checkModal';
import importModal from './components/importModal';
import { Form } from './components/searchForm';
import updateModal from './components/updateModal';
import { PAIDOFFFLAG_OPTIONS, STATUS_OPTIONS } from './constant';

/**
 * @description: 导出全部
 * @param {*} params 筛选条件
 * @return {*}
 */
const exportAllCase = async (params) => {
  try {
    const res = await paymentExportAll(params);
    fileDownload(res);
  } catch (error) {
    console.log(error);
    toast.error(error?.message || '导出失败');
  }
};

const columnsJson = [
  {
    name: 'repayNo',
    label: '还款流水号',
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
    name: 'repayDate',
    label: '还款日期',
    width: 100,
  },
  {
    name: 'repayAmt',
    label: '还款总额（元）',
  },
  {
    name: 'governmentFee',
    label: '官费金额（元）',
  },
  {
    name: 'paidOffFlag',
    label: '是否结清',
    type: 'mapping',
    map: PAIDOFFFLAG_OPTIONS,
  },
  {
    name: 'status',
    label: '状态',
    type: 'mapping',
    map: STATUS_OPTIONS,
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
    width: 140,
  },
  {
    name: 'updatedBy',
    label: '修改人',
    width: 100,
  },
  {
    name: 'updatedAt',
    label: '修改时间',
    width: 140,
  },
  {
    type: 'operation',
    label: '操作',
    width: 120,
    align: 'center',
    fixed: 'right',
    buttons: [
      {
        visibleOn: '${UPDATE && status === "VERIFIED_FAIL"}',
        type: 'button',
        label: '修改',
        level: 'link',
        actionType: 'dialog',
        dialog: updateModal('edit'),
      },
      {
        visibleOn: '${DELETE && status === "VERIFIED_FAIL"}',
        type: 'button',
        label: '删除',
        level: 'link',
        actionType: 'dialog',
        dialog: updateModal('delete'),
      },
      {
        visibleOn: '${CHECK && status === "TO_BE_VERIFIED"}',
        type: 'button',
        label: '核对',
        level: 'link',
        actionType: 'dialog',
        dialog: checkModal(false),
      },
    ],
    toggled: true,
  },
];

const AdminicularEvidence = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();
  const [formValue, setFormValue] = useState({});

  const [IMPORT, CHECK, UPDATE, DELETE, EXPORT] = checkAuth([
    864, 865, 866, 867, 1108,
  ]);

  return (
    <div className="repayFlow">
      {amisRender(
        {
          type: 'page',
          body: {
            type: 'crud',
            name: 'repayFlowCrud',
            id: 'repayFlowCrudID',
            primaryField: 'repayNo',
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
              url: '${window:CONTEXT_PATH}repayment/list',
              method: 'post',
              data: {
                '&': '$$',
                repayDateBegin:
                  "${repayDate ? SPLIT(repayDate,',')[0] + ' 00:00:00' : ''}",
                repayDateEnd:
                  "${repayDate ? SPLIT(repayDate,',')[1] + ' 23:59:59' : ''}",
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
            itemCheckableOn: "this.status === 'TO_BE_VERIFIED'",
            topToolbar: [
              {
                visibleOn: '${IMPORT}',
                label: '导入',
                level: 'primary',
                type: 'button',
                actionType: 'dialog',
                dialog: importModal(),
              },
              {
                type: 'button',
                label: '导出',
                level: 'primary',
                onClick: (e, data) => {
                  exportAllCase(formValue);
                },
                visibleOn: '${EXPORT}',
              },
            ],
            headerToolbar: ['bulkActions'],
            bulkActions: [
              {
                visibleOn: '${CHECK}',
                disabledOn:
                  '[...new Set(this.selectedItems.map(item => item.companyShortName))].length>1',
                type: 'button',
                label: '核对',
                className: 'toolbarCheckBtn',
                level: 'primary',
                actionType: 'dialog',
                disabledTip: '批量核对的流水需属于同一家法诉公司',
                tooltipPlacement: 'top',
                dialog: checkModal(true),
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
            IMPORT,
            CHECK,
            UPDATE,
            DELETE,
            EXPORT,
          },
        },
        env,
      )}
    </div>
  );
};

export default AdminicularEvidence;
