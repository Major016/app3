/* eslint-disable */
import BigNumber from 'bignumber.js';

import PdfPreview from '@/components/pdfPreview';
import { HTTP_CODE } from '@/constant/httpCode';

import { APPLYCATEGORYDESC_OPTIONS } from '../constant';
import lookModal from './lookModal';

const columnsJson = (props) => {
  const { setPreviewModalVisiable, setPreviewUrl } = props;
  return [
    {
      width: 20,
      name: '${index + 1}',
      label: '序号',
    },
    {
      name: 'applyNo',
      label: '申请号',
      searchable: {
        clearable: true,
        placeholder: '请输入',
      },
    },
    {
      name: 'applyCategoryDesc',
      label: '审批类型',
    },
    {
      name: 'applyRealName',
      label: '申请人',
    },
    {
      name: 'applyUserDynamicDeptName',
      label: '组织机构',
    },
    {
      name: 'applyTime',
      label: '申请时间',
      searchable: {
        className: 'input-date-className',
        type: 'ds-date-range-picker',
        format: 'YYYY-MM-DD',
      },
    },
    {
      name: 'applyStatusDesc',
      label: '审批状态',
      searchable: {
        type: 'select',
        clearable: true,
        options: APPLYCATEGORYDESC_OPTIONS,
      },
    },
    {
      type: 'operation',
      label: '操作',
      align: 'center',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '${window:CONTEXT_PATH}approval/detail?applyNo=${applyNo}',
            method: 'get',
            adaptor: (payload, res) => {
              const status = Number(res?.code);
              const data = JSON.parse(res.data.data);
              console.log('dataadata', data);
              const isNull = (value) => {
                return value === undefined ? '' : value;
              };
              const content = (key) => {
                switch (key) {
                  case 'MEDIATION_CLOSE': {
                    const cases = data.cases
                      .map((item) => {
                        return `${isNull(item.medNo)}\t${isNull(
                          item.applyName,
                        )}\t${isNull(item.respondentName)}\t${isNull(
                          item.medMoney,
                        )}\t${isNull(item.medFilingDateFormat)}\t${isNull(
                          item.medOperatorName,
                        )}\n`;
                      })
                      .join('');

                    return `调解案件总数：${isNull(
                      data.caseCount,
                    )}\n申请调解总金额：${isNull(
                      data.sumAmount,
                    )}\n申请调解结果：${isNull(
                      data.medStatusDesc,
                    )}\n申请结案案件清单：\n调解案号\t申请人名称\t被申请人名称\t申请调解金额\t调解立案日期\t调解员\n${cases}`;
                  }
                  case 'LAW_ENTRUST':
                    return `委案批次：${isNull(
                      data.batchNo,
                    )}\n债权主体：${isNull(
                      data.transferSubjectDesc,
                    )}\n公司简称：${isNull(
                      data.companyShortName,
                    )}\n案件客户数：${isNull(
                      data.customerCount,
                    )}\n案件笔数：${isNull(data.caseCount)}\n案件总额：${isNull(
                      data.totalUnpaidPrincipal,
                    )}\n业务模式：${isNull(data.lawsuitModeDesc)}\n${
                      isNull(data.assignedSubject)
                        ? `受让主体：${data.assignedSubject}\n`
                        : ''
                    }委案到期日：${isNull(
                      data.entrustTimeDesc,
                    )}\n备注：${isNull(data.remark)}`;
                  case 'LAW_LEAVE_CASE': {
                    // 留案客户名单
                    const cases = data.cases
                      .map((item) => {
                        return `${isNull(item.cusNam)} - ${isNull(item.uid)}\n`;
                      })
                      .join('');
                    return `案件批次：${isNull(
                      data.batchNo,
                    )}\n留案客户数：${isNull(
                      data.customerCount,
                    )}\n案件笔数：${isNull(data.caseCount)}\n案件总额：${isNull(
                      data.totalUnpaidPrincipal,
                    )}\n留案到期日：${isNull(
                      data.entrustDurationDesc,
                    )}\n留案原因：${isNull(
                      data.reason,
                    )}\n留案客户名单：\n${cases}`;
                  }
                  case 'LAW_CONSULT_REPAYMENT_TWO':
                  case 'LAW_CONSULT_REPAYMENT_SINGLE': {
                    const x = new BigNumber(
                      data?.consultAmtProportion
                        ? data.consultAmtProportion
                        : 0,
                    );
                    const consultAmtProportion = x.times(100).toFixed(2);

                    const stageInfos = data.stageInfos
                      .map((item) => {
                        return `${isNull(item.consultPeriods)}\t${isNull(
                          item.consultRepayDate,
                        )}\t${isNull(item.consultAmt)}\n`;
                      })
                      .join('');
                    return `案件批次：${isNull(data.batchNo)}\n订单号：${isNull(
                      data.orderNo,
                    )}\n客户姓名：${isNull(data.cusName)}\nuid：${isNull(
                      data.uid,
                    )}\n协商还款金额：${isNull(
                      data.consultTotalAmt,
                    )}\n减免金额：${isNull(
                      data.exemptionAmt,
                    )}\n协商还款金额占本金比例：${
                      isNull(data.consultAmtProportion)
                        ? `${consultAmtProportion}%`
                        : null
                    }\n协商日期：${isNull(
                      data.consultDate,
                    )}\n协商期数：${isNull(
                      data.consultPeriods,
                    )}\n首期还款日：${isNull(
                      data.firstRepayDate,
                    )}\n还款计划：\n期数\t协商还款日\t应还金额\n${stageInfos}`;
                  }
                  case 'LAW_SUPPLEMENT_EVIDENCE_UPLOAD': {
                    return `批次号：${isNull(data.batchNo)}\n法诉公司：${isNull(
                      data.companyName,
                    )}\n债权主体：${isNull(
                      data.transferSubjectDesc,
                    )}\n证据类型：${isNull(
                      data.evidenceTypeDesc,
                    )}\n备注：${isNull(data.remark)}\n`;
                  }
                  case 'ASSET_PACKET': {
                    return `资产包批次号：${isNull(
                      data.batchNo,
                    )}\n债权主体：${isNull(
                      data.transferSubjectDesc,
                    )}\n客户数：${isNull(
                      data.customerCount,
                    )}\n资产笔数：${isNull(data.caseCount)}\n资产总额：${isNull(
                      data.totalUnpaidAmt,
                    )}\n债转本金总额：${isNull(data.totalUnpaidPrincipal)}
                    \n注：${isNull(data.remark)}\n`;
                  }
                  default:
                    return '';
                }
              };

              return {
                data: {
                  detailInfo: {
                    ...res.data,
                    content: content(res?.data?.applyCategory),
                    ...data,
                  },
                },
                status: status === HTTP_CODE.SUCCESS ? 0 : status,
              };
            },
          },
          feedback: lookModal({ setPreviewUrl, setPreviewModalVisiable }),
        },
      ],
      toggled: true,
    },
  ];
};

const pageJson = (props) => {
  const {
    previewUrl,
    previewModalVisiable,
    setPreviewUrl,
    setPreviewModalVisiable,
    handleClickModalClose,
  } = props;
  return {
    type: 'page',
    body: [
      {
        type: 'crud',
        primaryField: 'orderNo',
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
          url: '${window:CONTEXT_PATH}approval/my/list',
          method: 'get',
          data: {
            pageNum: '${pageNum}',
            pageSize: '${pageSize}',
            applyNo: '${applyNo}',
            applyStatus: '${applyStatusDesc}',
            applyTimeStart:
              "${applyTime ? SPLIT(applyTime,',')[0] + ' 00:00:00' : ''}",
            applyTimeEnd:
              "${applyTime ? SPLIT(applyTime,',')[1] + ' 23:59:59' : ''}",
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
        footerToolbar: [
          'statistics',
          {
            type: 'pagination',
            layout: 'perPage,pager,go',
            perPageAvailable: [20, 50, 100, 200],
          },
        ],
        columns: columnsJson({ setPreviewUrl, setPreviewModalVisiable }),
      },
      {
        name: 'PdfPreview',
        children: () => {
          return (
            <PdfPreview
              previewUrl={previewUrl}
              previewModalVisiable={previewModalVisiable}
              handleClickModalClose={handleClickModalClose}
            />
          );
        },
      },
    ],
  };
};

export default pageJson;
