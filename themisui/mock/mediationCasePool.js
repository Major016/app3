export default {
  /** 调解管理全部案件池分页查询 */
  'POST /themis/med/case/list111': (req, res) => {
    res.json({
      code: 17000200,
      message: 304,
      data: {
        total: 819,
        totalPage: 483,
        list: [
          {
            medNo: 'XyodEv7',
            applyName: 'IqEtIyW',
            applyIdCard: 'Mn0JAA',
            applyPhone: 'ySEPlu',
            respondentName: '8IGjs',
            respondentIdCard: 'HukVJ',
            respondentPhone: 'QZPrEh',
            channelCustNo: 'uJK',
            caseStatusDesc: 'W9XV8',
            medStatusDesc: 't18oKFE',
            allotStatusDesc: 'AYyfj',
            medOperatorName: 'UnVRDe',
            medMoney: 702.7,
            medAcceptDate: 'iMi',
            medFilingDate: 'zDP',
            medExpiryDate: 'BGrr',
            medReason: '2lMgN',
          },
          {
            medNo: 'xlekiIJ',
            applyName: 'B71A5',
            applyIdCard: '7kA6RVb',
            applyPhone: '4mJ',
            respondentName: 'vGbW',
            respondentIdCard: 'hMsDk',
            respondentPhone: '989',
            channelCustNo: 'yYu7',
            caseStatusDesc: 'auMF',
            medStatusDesc: 'ifi',
            allotStatusDesc: 'mxs',
            medOperatorName: '4Hrqd',
            medMoney: 245.5,
            medAcceptDate: 'DIWsjD',
            medFilingDate: 'qt8Tfl',
            medExpiryDate: '55XoMD',
            medReason: 'PdH',
          },
          {
            medNo: 'Bli0',
            applyName: 'MSV',
            applyIdCard: 'zZ3AISv',
            applyPhone: 'xCn',
            respondentName: 'kcizUb',
            respondentIdCard: 'Lo2QI',
            respondentPhone: 'vmq9S',
            channelCustNo: 'k18ign8',
            caseStatusDesc: 'JdOGRT',
            medStatusDesc: 'e7L',
            allotStatusDesc: 'XsVx3r',
            medOperatorName: 'WW2U',
            medMoney: 928.6,
            medAcceptDate: 'fuY',
            medFilingDate: 'wWz4kC',
            medExpiryDate: '31GdQ',
            medReason: 'lbZa',
          },
          {
            medNo: 'WLIs28G',
            applyName: 'SkS',
            applyIdCard: '9znem',
            applyPhone: 'hyMVx',
            respondentName: 'uqDG',
            respondentIdCard: 'CeudKa',
            respondentPhone: 'vqK',
            channelCustNo: 'N0jj',
            caseStatusDesc: 'pMr3k',
            medStatusDesc: 'eFcqNci',
            allotStatusDesc: 'lCEc8',
            medOperatorName: '0kuX',
            medMoney: 725.77,
            medAcceptDate: 'MwOX6T',
            medFilingDate: 'HUNLVC',
            medExpiryDate: 'Uw42',
            medReason: 'Gtcmns4',
          },
          {
            medNo: '2pLvHJ',
            applyName: '2uTKG',
            applyIdCard: 'dUbX7',
            applyPhone: 'l0N',
            respondentName: '7FMgb7o',
            respondentIdCard: 'Q4UVxZ',
            respondentPhone: 'AR5Ek6',
            channelCustNo: 'vQ8SmT',
            caseStatusDesc: 'hnQKr',
            medStatusDesc: 'KqSKQL',
            allotStatusDesc: 'TN7o',
            medOperatorName: 'hLfOsM',
            medMoney: 655.4,
            medAcceptDate: '17AwRQ',
            medFilingDate: 'g4moDT',
            medExpiryDate: 'SkFTDdl',
            medReason: 'jidGtc',
          },
        ],
      },
    });
  },

  /** 获取查询条件下获取统计信息 */
  'POST /themis/med/case/checkCaseAndGetSum111': (req, res) => {
    res.json({
      code: 100000,
      data: {
        caseCount: 621,
        sumAmount: 709.86,
      },
      message: 'pSdgwM',
    });
  },

  /** 调解案件手工分案 */
  'POST /themis/med/case/distribute111': (req, res) => {
    res.json({
      code: 694,
      data: {},
      message: '1iRp',
    });
  },

  /** 获取调解员列表 */
  'POST /themis/user/getMedUserList111': (req, res) => {
    res.json({
      code: 100000,
      data: {
        totalPages: 813,
        content: [
          {
            realName: '8FdD0',
            proportion: 516,
            moduleDesc: 'pVo',
            userStatusDesc: 'cbV',
            hangingNetFlagDesc: 'l2As',
            id: 855,
            caseSwitchDesc: 'F8qy',
            employeeNumber: 'owOTKw',
          },
          {
            realName: 'Ug6',
            proportion: 522.8,
            moduleDesc: 'lMLwsL',
            userStatusDesc: 'OG0Ah',
            hangingNetFlagDesc: 'JAV6l6',
            id: 351,
            caseSwitchDesc: 'cUUC',
            employeeNumber: 'e5M80',
          },
          {
            realName: 'xpQg4p',
            proportion: 51,
            moduleDesc: '97xL',
            userStatusDesc: 'TKS',
            hangingNetFlagDesc: 'LhRZ',
            id: 311,
            caseSwitchDesc: 'mMSZP9',
            employeeNumber: 'GRrU0EE',
          },
        ],
        totalElements: 298,
      },
      message: 'rgsS',
    });
  },

  /** 调解案件结案 */
  'POST /themis/med/case/case/close': (req, res) => {
    res.json({
      code: 694,
      data: {},
      message: '1iRp',
    });
  },
};
