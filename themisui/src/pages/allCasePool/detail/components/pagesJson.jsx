import { message } from 'antd';
import BigNumber from 'bignumber.js';
import { useState } from 'react';

import PreviewModal from '@/components/pdfPreview';
import { HTTP_CODE } from '@/constant/httpCode';
import { fileDownload } from '@/utils/fileDownload';

import { evidenceDownload, evidenceView, progressDetail } from '../service';
import CaseProgressModal from './caseProgressModal';

// 订单详情
export const OrderDetail = (props) => {
  const { detailInfo, isReloadProgress } = props;
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [caseProgressList, setCaseProgressList] = useState([]);
  const [caseProgressModalDetail, setCaseProgressModalDetail] = useState({});
  const [caseProgressModalType, setCaseProgressModalType] = useState('');

  const [caseProgressModalEditID, setCaseProgressModalEditID] =
    useState(undefined);

  const handleCancel = (reload) => {
    if (reload) {
      isReloadProgress(reload);
    }
    setIsModalOpen(false);
  };

  const getProgressDetail = async (params) => {
    try {
      const res = await progressDetail({ id: params.id });
      if (res.code === HTTP_CODE.SUCCESS) {
        setCaseProgressModalEditID(params.id);
        setCaseProgressModalDetail(res.data);
        setCaseProgressModalType(params.type);
        setIsModalOpen(true);
      }
    } catch (error) {
      console.log(error);
    }
  };

  return [
    {
      type: 'form',
      title: '',
      mode: 'horizontal',
      static: true,
      columnCount: 4,
      labelWidth: 150,
      body: [
        {
          label: '批次号',
          type: 'static',
          name: '${detailInfo.batchNo}',
        },
        {
          label: '资方订单号',
          type: 'static',
          name: '${detailInfo.fndOrdNo}',
        },
        {
          label: '资方名称',
          type: 'static',
          name: '${detailInfo.bnkNam}',
        },
        {
          label: '担保机构',
          type: 'static',
          name: '${detailInfo.guaCmp}',
        },
        {
          label: '债权主体',
          type: 'static',
          name: '${detailInfo.subMai}',
        },
        {
          label: '放款金额',
          type: 'static',
          name: '${detailInfo.prcAmt}',
        },
        {
          label: '放款日期',
          type: 'static',
          name: '${detailInfo.fstItsDte}',
        },
        {
          label: '借款期限',
          type: 'static',
          name: '${detailInfo.stgNum}',
        },
        {
          label: '综合利率',
          type: 'static',
          name: '${detailInfo.yerFeeRat}',
        },
        {
          label: '还款方式',
          type: 'static',
          name: '${detailInfo.repayment}',
        },
        {
          label: '收款银行卡号',
          type: 'static',
          name: '${detailInfo.crdNo}',
        },
        {
          label: '收款银行卡开户行',
          type: 'static',
          name: '${detailInfo.crdBnkNam}',
        },
        {
          label: '首逾日期',
          type: 'static',
          name: '${detailInfo.fstOvdDte}',
        },
        {
          label: '逾期天数',
          type: 'static',
          name: '${detailInfo.ovdDay}',
        },
        {
          label: '已还期数',
          type: 'static',
          name: '${detailInfo.payOffCnt}',
        },
        {
          label: '委案总额',
          type: 'static',
          name: '${detailInfo.unpaidAmt}',
        },
        {
          label: '委案本金',
          type: 'static',
          name: '${detailInfo.lftRepPrc}',
        },
        {
          label: '委案利息',
          type: 'static',
          name: '${detailInfo.lftRepInt}',
        },
        {
          label: '委案罚息',
          type: 'static',
          name: '${detailInfo.lftRepIts}',
        },
        {
          label: '委案担保费',
          type: 'static',
          name: '${detailInfo.lftRepGuaFee}',
        },
        {
          label: '委案滞纳金',
          type: 'static',
          name: '${detailInfo.lftRepLatFee}',
        },
        {
          label: '最后一次还款时间',
          type: 'static',
          name: '${detailInfo.lstRepTim}',
        },
        {
          label: '委案到期日',
          type: 'static',
          name: '${detailInfo.entrustEndDate}',
        },
        {
          label: '实际代偿金额',
          type: 'static',
          name: '${detailInfo.actAmt}',
        },
        {
          label: '最后一次代偿日期',
          type: 'static',
          name: '${detailInfo.repBnkDte}',
        },
        {
          label: '公司简称',
          type: 'static',
          name: '${detailInfo.companyShortName}',
        },
        {
          label: '剩余未还总额',
          type: 'static',
          name: '${detailInfo.lftUnpaidAmt}',
        },
        {
          label: '剩余未还本金',
          type: 'static',
          name: '${detailInfo.lftUnpaidPrc}',
        },
      ],
      actions: [],
    },
    {
      type: 'flex',
      justify: 'flex-start',
      alignItems: 'center',
      items: [
        {
          type: 'html',
          html: `<h4 style="margin-right: 10px;font-size: 16px;font-weight: 500;">案件进展</h4>`,
        },
        {
          visibleOn: '${ADD_CASE_PROGRESS}',
          label: '新增案件进展',
          type: 'button',
          level: 'primary',
          onClick: () => {
            setCaseProgressModalType('add');
            setIsModalOpen(true);
          },
        },
        {
          name: 'CaseProgressModal',
          children: () => {
            return (
              <>
                {isModalOpen ? (
                  <CaseProgressModal
                    detailInfo={detailInfo}
                    isModalOpen={isModalOpen}
                    handleCancel={handleCancel}
                    caseProgressList={caseProgressList}
                    caseProgressModalEditID={caseProgressModalEditID}
                    caseProgressModalType={caseProgressModalType}
                    caseProgressModalDetail={caseProgressModalDetail}
                  />
                ) : null}
              </>
            );
          },
        },
      ],
    },
    {
      type: 'crud',
      syncLocation: false,
      autoFillHeight: true,
      alwaysShowPagination: true,
      perPage: 20,
      footerToolbar: [
        'statistics',
        {
          type: 'pagination',
          layout: 'perPage,pager,go',
          perPageAvailable: [20, 50, 100, 200],
        },
      ],
      api: {
        url: '${window:CONTEXT_PATH}case/all/progress/list?isReload=${isReload}',
        method: 'get',
        data: {
          orderNo: '${orderNo}',
          pageNum: '${page}',
          pageSize: '${perPage}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          setCaseProgressList(res?.data?.list);

          return {
            data: {
              rows: res?.data?.list,
              total: res?.data?.total,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      columns: [
        {
          name: 'progressType',
          label: '案件进展',
        },
        {
          name: 'updatedBy',
          label: '更新人',
        },
        {
          name: 'updatedAt',
          label: '更新时间',
        },
        {
          type: 'operation',
          label: '操作',
          align: 'center',
          buttons: [
            {
              visibleOn: '${LOOK_CASE_PROGRESS && readable === 1}',
              type: 'button',
              label: '查看',
              level: 'link',
              onClick: (event, data) => {
                getProgressDetail({ type: 'look', id: data.data.id });
              },
            },
            {
              visibleOn: '${EDIT_CASE_PROGRESS && editable === 1}',
              type: 'button',
              label: '编辑',
              level: 'link',
              onClick: (event, data) => {
                getProgressDetail({ type: 'edit', id: data.data.id });
              },
            },
          ],
          toggled: true,
        },
      ],
    },
  ];
};

// 还款计划
export const RepaymentSchedule = () => {
  return {
    type: 'crud',
    loadDataOnce: true,
    api: {
      url: '${window:CONTEXT_PATH}case/all/stage',
      method: 'get',
      data: {
        orderNo: '${orderNo}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          data: {
            items: res?.data,
            count: res?.data?.length,
          },
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
        };
      },
    },
    columns: [
      {
        name: 'stgNo',
        label: '期数',
      },
      {
        name: 'stgPlnNo',
        label: '分期计划号',
        width: 150,
        type: 'tooltip-wrapper',
        content: '${stgPlnNo}',
        innerStyle: {
          maxWidth: `160px`,
          textOverflow: 'ellipsis',
          display: 'inline-block',
          overflow: 'hidden',
          whiteSpace: 'nowrap',
          marginTop: '7px',
        },
      },
      {
        name: 'dueDte',
        label: '到期日',
      },
      {
        name: 'repDte',
        label: '当期最新还款日期',
      },
      {
        name: 'dedTyp',
        label: '当期最新还款方式',
      },
      {
        name: 'ovdStt',
        label: '当期逾期阶段',
      },
      {
        name: 'stgStt',
        label: '分期计划状态',
      },
      {
        name: 'prcAmt',
        label: '应还本金',
      },
      {
        name: 'schPayInt',
        label: '应还利息',
      },
      {
        name: 'schPayGurAmt',
        label: '应还担保费',
      },
      {
        name: 'itsFee',
        label: '应还罚息',
      },
      {
        name: 'latFee',
        label: '应还滞纳金',
      },
      {
        name: 'shdSum',
        label: '应还总额',
      },
      {
        name: 'repPrc',
        label: '已还本金',
      },
      {
        name: 'repFee',
        label: '已还利息',
      },
      {
        name: 'repWryFee',
        label: '已还担保费',
      },
      {
        name: 'repIts',
        label: '已还罚息',
      },
      {
        name: 'repLatFee',
        label: '已还滞纳金',
      },
      {
        name: 'repSum',
        label: '已还总额',
      },
      {
        name: 'lftPayPrc',
        label: '剩余本金',
      },
      {
        name: 'lftPayInt',
        label: '剩余利息',
      },
      {
        name: 'lftPayGurAmt',
        label: '剩余担保费',
      },
      {
        name: 'lftPayIts',
        label: '剩余罚息',
      },
      {
        name: 'lftPayLatFee',
        label: '剩余滞纳金',
      },
      {
        name: 'lftPaySum',
        label: '剩余总额',
      },
    ],
  };
};

// 还款记录
export const PaymentHistory = () => {
  return {
    type: 'crud',
    syncLocation: false,
    autoFillHeight: true,
    alwaysShowPagination: true,
    perPage: 20,
    footerToolbar: [
      'statistics',
      {
        type: 'pagination',
        layout: 'perPage,pager,go',
        perPageAvailable: [20, 50, 100, 200],
      },
    ],
    api: {
      url: '${window:CONTEXT_PATH}case/all/repay',
      method: 'get',
      data: {
        orderNo: '${orderNo}',
        pageNum: '${page}',
        pageSize: '${perPage}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          data: {
            rows: res?.data?.list,
            total: res?.data?.total,
          },
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
        };
      },
    },
    columns: [
      {
        name: 'repayAmount',
        label: '总金额',
      },
      {
        name: 'repaySuccessAmount',
        label: '成功金额',
      },
      {
        name: 'repayStatus',
        label: '交易结果',
      },
      {
        type: 'static-date',
        name: 'createAt',
        label: '还款时间',
        valueFormat: 'x',
        format: 'YYYY-MM-DD HH:mm:ss',
      },
      {
        type: 'static-date',
        name: 'updateAt',
        label: '还款更新时间',
        valueFormat: 'x',
        format: 'YYYY-MM-DD HH:mm:ss',
      },
      {
        name: 'repayWay',
        label: '还款方式',
      },
      {
        name: 'repayApplyNo',
        label: '交易日志编号',
      },
    ],
    subTable: {
      type: 'crud',
      syncLocation: false,
      alwaysShowPagination: true,
      perPage: 20,
      api: {
        url: '${window:CONTEXT_PATH}case/repay/deduct/list',
        method: 'post',
        data: {
          repayApplyNo: '${repayApplyNo}',
          pageNum: '${page}',
          pageSize: '${perPage}',
        },
        adaptor: (payload, res, apis) => {
          const status = Number(res?.code);
          return {
            data: {
              childrens: res?.data?.list,
              total: res?.data?.total,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      columns: [
        {
          name: 'deductAmount',
          label: '总金额',
        },
        {
          name: 'realDeductAmount',
          label: '成功金额',
        },
        {
          name: 'stageOrderNoList',
          label: '订单号',
          type: 'tooltip-wrapper',
          content: '${stageOrderNoList}',
          innerStyle: {
            maxWidth: `100px`,
            textOverflow: 'ellipsis',
            display: 'inline-block',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            marginTop: '7px',
          },
        },
        {
          name: 'payType',
          label: '支付方式',
        },
        {
          name: 'payInstrumentNo',
          label: '还款卡号',
        },
        {
          name: 'bankName',
          label: '还款银行',
        },
        {
          name: 'repayChannel',
          label: '扣款渠道',
        },
        {
          name: 'payChannel',
          label: '扣款方',
        },
        {
          name: 'deductStatus',
          label: '扣款结果',
        },
        {
          name: 'incomeSerialNo',
          label: '流水号',
          width: 100,
          type: 'tooltip-wrapper',
          content: '${incomeSerialNo}',
          innerStyle: {
            maxWidth: `100px`,
            textOverflow: 'ellipsis',
            display: 'inline-block',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            marginTop: '7px',
          },
        },
      ],
    },
  };
};

// 影像信息
export const ImageInformation = () => {
  const [previewModalVisiable, setPreviewModalVisiable] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const handleClickModalClose = () => {
    setPreviewModalVisiable(false);
  };

  return [
    {
      type: 'crud',
      loadDataOnce: true,
      api: {
        url: '${window:CONTEXT_PATH}case/all/evidence',
        method: 'get',
        data: {
          orderNo: '${orderNo}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            data: {
              items: res.data,
              count: res?.data?.length,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      columns: [
        {
          name: 'fileTypeDesc',
          label: '材料类型',
        },
        {
          name: 'fileName',
          label: '附件名称',
        },
        {
          type: 'operation',
          label: '操作',
          buttons: [
            {
              visibleOn: '${IMG_VIEW}',
              type: 'button',
              label: '查看',
              level: 'link',
              onClick: async (event, data) => {
                const imgTypearr = [
                  'ID_CARD_FRONT',
                  'ID_CARD_BACK',
                  'LIVING_PHOTO',
                ];
                try {
                  const res = await evidenceView({
                    id: data.data.id,
                  });
                  if (res.status === 200) {
                    const myBlob = new window.Blob([res.data], {
                      type: `image/jpg`,
                    });
                    const qrUrl = window.URL.createObjectURL(myBlob);
                    if (imgTypearr.includes(data.data.fileType)) {
                      setPreviewUrl(qrUrl);
                      setPreviewModalVisiable(true);
                    } else {
                      setPreviewUrl({
                        url: `${location.origin}${CONTEXT_PATH}case/all/evidence/view?id=${data.data.id}`,
                        httpHeaders: {
                          'x-themis-token':
                            localStorage.getItem('x-themis-token'),
                          'x-themis-id': localStorage.getItem('x-themis-id'),
                        },
                      });
                      setPreviewModalVisiable(true);
                    }
                  }
                } catch (error) {
                  if (error?.data?.type === 'application/json') {
                    const reader = new FileReader();
                    reader.readAsText(error.data, 'utf-8');
                    reader.onload = function () {
                      const errData = JSON.parse(reader?.result);
                      message.error(errData?.message || '操作失败!');
                    };
                  } else {
                    message.error(error?.data?.message || '操作失败!');
                  }
                }
              },
            },
            {
              visibleOn: '${IMG_DOWNLOAD}',
              type: 'button',
              label: '下载',
              level: 'link',
              onClick: async (event, data) => {
                try {
                  const res = await evidenceDownload({
                    id: data.data.id,
                  });
                  fileDownload(res);
                } catch (error) {
                  if (error?.data?.type === 'application/json') {
                    const reader = new FileReader();
                    reader.readAsText(error.data, 'utf-8');
                    reader.onload = function () {
                      const errData = JSON.parse(reader?.result);
                      message.error(errData?.message || '操作失败!');
                    };
                  } else {
                    message.error(error?.data?.message || '操作失败!');
                  }
                }
              },
            },
          ],
          toggled: true,
        },
      ],
    },
    {
      name: 'previewModal',
      children: () => {
        return (
          <PreviewModal
            previewUrl={previewUrl}
            previewModalVisiable={previewModalVisiable}
            handleClickModalClose={handleClickModalClose}
          />
        );
      },
    },
  ];
};

// 还款
export const Rembursement = () => {
  return [
    {
      type: 'tpl',
      tpl: '还款流水',
      className: 'tplTitle',
    },
    {
      type: 'crud',
      pageField: 'pageNum',
      perPageField: 'pageSize',
      syncLocation: false,
      perPage: 20,
      autoFillHeight: { maxHeight: 500 },
      alwaysShowPagination: true,
      api: {
        url: '${window:CONTEXT_PATH}case/repayment/record/list',
        method: 'post',
        data: {
          orderNo: '${orderNo}',
          pageNum: '${pageNum}',
          pageSize: '${pageSize}',
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            data: {
              items: res?.data.list,
              total: res?.data.total,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      footerToolbar: [
        'statistics',
        {
          type: 'pagination',
          layout: 'perPage,pager,go',
          perPageAvailable: [20, 50, 100, 200],
        },
      ],
      columns: [
        {
          name: 'repayNo',
          label: '还款流水号',
        },
        {
          name: 'batchNo',
          label: '所属批次',
        },
        {
          name: 'repayDate',
          label: '还款日期',
        },
        {
          name: 'repayAmt',
          label: '还款金额',
        },
        {
          name: 'paidOffFlagDesc',
          label: '是否结清',
        },
        {
          name: 'statusDesc',
          label: '状态',
        },
        {
          name: 'createdBy',
          label: '创建人',
        },
        {
          name: 'createdAt',
          label: '创建时间',
        },
        {
          name: 'updatedBy',
          label: '更新人',
        },
        {
          name: 'updatedAt',
          label: '更新时间',
        },
      ],
    },
    {
      type: 'tpl',
      tpl: '协商还款',
      className: 'tplTitle',
    },
    {
      type: 'service',
      api: {
        url: '${window:CONTEXT_PATH}case/consult/repayment/list',
        method: 'post',
        data: {
          orderNo: '${orderNo}',
          pageNum: 1,
          pageSize: 20,
        },
        adaptor: (payload, res) => {
          const status = Number(res?.code);
          const x = new BigNumber(
            res?.data?.consultAmtProportion
              ? res?.data?.consultAmtProportion
              : 0,
          );
          const consultAmtProportion = x.times(100).toFixed(2);
          const info = {
            ...res.data,
            consultAmtProportion: res?.data?.consultAmtProportion
              ? `${consultAmtProportion}%`
              : '',
          };
          return {
            data: {
              negotiateRepaymentInfo: info,
            },
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      body: [
        {
          type: 'form',
          title: '',
          mode: 'horizontal',
          static: true,
          columnCount: 3,
          labelWidth: 160,
          body: [
            {
              label: '协商还款金额（元）',
              type: 'static',
              name: '${negotiateRepaymentInfo.consultTotalAmt}',
            },
            {
              label: '减免金额（元）',
              type: 'static',
              name: '${negotiateRepaymentInfo.exemptionAmt}',
            },
            {
              label: '协商日期',
              type: 'static',
              name: '${negotiateRepaymentInfo.consultDate}',
            },
            {
              label: '协商还款金额占本金比例',
              type: 'static',
              name: '${negotiateRepaymentInfo.consultAmtProportion}',
            },
            {
              label: '协商期数',
              type: 'static',
              name: '${negotiateRepaymentInfo.consultTotalPeriods}',
            },
            {
              label: '首期还款日',
              type: 'static',
              name: '${negotiateRepaymentInfo.firstRepayDate}',
            },
          ],
          actions: [],
        },
        {
          style: {
            marginBottom: 20,
          },
          source: '${negotiateRepaymentInfo.stageInfos}',
          type: 'table',
          syncLocation: false,
          autoFillHeight: { maxHeight: 500 },
          columns: [
            {
              name: 'consultPeriods',
              label: '期数',
            },
            {
              name: 'consultRepayDate',
              label: '协商应还日',
            },
            {
              name: 'consultAmt',
              label: '应还金额',
            },
            {
              name: 'repayStatusDesc',
              label: '状态',
            },
            {
              name: 'repayNo',
              label: '还款流水号',
            },
          ],
        },
      ],
    },
  ];
};
