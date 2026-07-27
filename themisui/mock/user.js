const users = [
  { id: 0, name: 'Umi', nickName: 'U', gender: 'MALE' },
  { id: 1, name: 'Fish', nickName: 'B', gender: 'FEMALE' },
];

export default {
  'GET /themis/system/user/get/mock': (req, res) => {
    res.json({
      userName: '陈文豪',
      realName: '陈文豪',
      roles: [
        {
          id: 1,
          roleName: '法诉主管',
        },
        {
          id: 2,
          roleName: '经办',
        },
      ],
    });
  },
  'POST /themis/system/login/mock': (req, res) => {
    res.json({
      userInfo: users[0],
      token: 'TOKEN',
    });
  },
  'GET /themis/system/resource/list/mock': (req, res) => {
    res.json({
      controlResourceResponses: [
        {
          id: 251560010224,
          name: '赋强公证-文件查阅',
          parent: 205,
          resoSort: 10,
          type: 'CONTROL',
        },
        {
          id: 1210100103,
          name: '客户停催',
          parent: 12101,
          type: 'CONTROL',
        },
      ],
    });
  },
  'GET /themis/consult/list/mock': (req, res) => {
    res.json({
      list: [
        {
          id: '1',
          orderNo: 'dd1',
          approvalNo: 'sp1',
          batchNo: 'pc1',
          companyShortName: '束河',
          uid: 'xx',
          consultTotalAmt: '23',
          exemptionAmt: '33',
          lftRepPrc: 333,
          consultDate: '2023-08-01',
          consultAmtProportion: '50',
          consultTotalPeriods: 12,
          firstRepayDate: '2023-11-01',
          repayStatus: 'APPROVAL_REJECTION',
          createdAt: '2023-01-01',
          createdBy: 'x',
        },
      ],
      total: 1,
    });
  },
  'GET /themis/consult/detail/mock': (req, res) => {
    res.json({
      orderNo: 'f',
      consultTotalAmt: '23',
      exemptionAmt: '33',
      consultDate: '2023-08-01',
      consultAmtProportion: '22',
      consultTotalPeriods: '3',
      firstRepayDate: '2023-11-01',
      stageInfos: [
        {
          detailId: '1',
          stageNum: '1',
          consultPayDate: '2023-01-01',
          shouldPay: '23',
          repayStatus: 'REPAYMENT_IN_PROGRESS',
          repayNo: 'fdsf',
        },
      ],
    });
  },
  'GET /themis/case/repay/list/mock': (req, res) => {
    res.json({
      list: [
        {
          repayNo: '1',
          batchNo: '1',
          companyShortName: '束河',
          uid: 'xdd',
          orderNo: '1',
          repayDate: '2023-01-01',
          repayTotalAmt: '23',
          governmentFee: 233.33,
          paidOffFlag: 'Y',
          status: 'VERIFIED_FAIL',
          createdAt: '2023-01-01',
          updatedAt: '2023-01-01',
          createdBy: 'x',
          updatedBy: 'dd',
        },
        {
          repayNo: '12',
          batchNo: '1',
          companyShortName: '束河2',
          uid: 'xdd',
          orderNo: '1',
          repayDate: '2023-01-01',
          repayTotalAmt: '23',
          governmentFee: 233.33,
          paidOffFlag: 'Y',
          status: 'VERIFIED_FAIL',
          createdAt: '2023-01-01',
          updatedAt: '2023-01-01',
          createdBy: 'x',
          updatedBy: 'dd',
        },
      ],
      total: 2,
    });
  },
};
