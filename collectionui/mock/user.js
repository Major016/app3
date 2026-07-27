const users = [
  { id: 0, name: 'Umi', nickName: 'U', gender: 'MALE' },
  { id: 1, name: 'Fish', nickName: 'B', gender: 'FEMALE' },
];

export default {
  'GET /api/user/list': (req, res) => {
    res.json({
      success: true,
      data: [
        {
          name: 'wfh',
          age: 20,
        },
      ],
      errorCode: 0,
    });
  },
  'PUT /api/user/': (req, res) => {
    res.json({
      data: users,
      success: true,
      errorCode: 0,
    });
  },
  'get /collectionmeasure/fee/supplier/details/mock': (req, res) => {
    res.json({
      success: true,
      data: {
        socialCreditCode: 'xxCreditCode',
        supplierCode: 'xxCode',
        supplierName: 'xxName',
        contactInfo: [
          {
            name: '房东',
            contactType: '1',
            department: 'fe',
            job: '1',
            mobile: '1',
            email: '1',
            officeTel: '1',
            defaultContact: '1',
            remark: '1',
            isEnable: true,
          },
        ],
        accountInfo: [
          {
            name: '房东啊',
            accountType: '1',
            use: '1',
            bank: '1',
            headAddress: '1',
            branchBank: '1',
            correspondentNumber: '1',
            account: '1',
            province: '1',
            city: '1',
            provinceCityCode: '1',
            status: true,
          },
        ],
      },
      errorCode: 0,
    });
  },
  'post /collectionmeasure/fee/supplier/suppliers/mock': (req, res) => {
    res.json([
      {
        supplierCode: 'xxCode',
        supplierName: '亿迅',
      },
    ]);
  },
};
