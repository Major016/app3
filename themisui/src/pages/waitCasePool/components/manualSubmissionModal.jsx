import { HTTP_CODE } from '@/constant/httpCode';

const manualSubmission = {
  className: 'batchRecycleClass',
  title: '手动委案',
  size: 'lg',
  body: {
    type: 'form',
    api: {
      url: '${window:CONTEXT_PATH}case/wait/manual/distribute',
      method: 'post',
      data: {
        orderNo: '${formValues.orderNo}',
        uid: '${formValues.uid}',
        customerName: '${formValues.customerName}',
        caseStatus: '${formValues.caseStatus}',
        transferSubject: '${formValues.transferSubject}',
        companyCode: '${companyCode}',
        remarkLike: '${formValues.remarkLike}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          status: status === HTTP_CODE.SUCCESS ? 0 : status,
          msg: res?.message,
        };
      },
    },
    body: [
      {
        type: 'group',
        body: [
          {
            disabled: true,
            type: 'input-text',
            label: '债权主体',
            name: 'transferSubjectDesc',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件笔数',
            name: 'caseCount',
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '客户数',
            name: 'uidCount',
            columnRatio: 6,
          },
          {
            required: true,
            type: 'select',
            label: '公司简称',
            name: 'companyCode',
            labelField: 'shortName',
            valueField: 'companyCode',
            autoComplete: {
              method: 'post',
              url: '${window:CONTEXT_PATH}company/name/list',
              data: {
                shortName: '${term}',
                pageNum: 1,
                pageSize: 10000,
                type: 'LAWSUIT',
              },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                return {
                  status: status === 200 ? 0 : status,
                  data: {
                    options: res.data.list,
                  },
                };
              },
            },
            columnRatio: 6,
          },
          {
            disabled: true,
            type: 'input-text',
            label: '案件总额',
            name: 'lftRepPrcSum',
            columnRatio: 6,
            suffix: '元',
          },
        ],
      },
    ],
  },
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取消',
    },
    {
      reload: 'none',
      type: 'button',
      actionType: 'confirm',
      label: '保存',
      primary: true,
    },
  ],
};

export default manualSubmission;
