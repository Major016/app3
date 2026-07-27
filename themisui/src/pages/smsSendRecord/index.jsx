import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';

import { Form, Table } from './components/pageJson';

const SmsSendRecord = () => {
  const { env } = useOutletContext();

  return (
    <div className="smsSendRecord">
      {amisRender(
        {
          type: 'page',
          data: {},
          body: [
            {
              type: 'crud',
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '${window:CONTEXT_PATH}sms/record',
                method: 'post',
                data: {
                  bizNo: '${bizNo}',
                  batchNo: '${batchNo}',
                  companyShortName: '${companyShortName}',
                  transferSubject: '${transferSubject}',
                  assignedSubject: '${assignedSubject}',
                  orderNo: '${orderNo}',
                  smsType: '${smsType}',
                  smsStatus: '${smsStatus}',
                  startTime: "${date ? SPLIT(date,',')[0] + ' 00:00:00' : ''}",
                  endTime: "${date ? SPLIT(date,',')[1] + ' 23:59:59' : ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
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
              filter: Form(),
              headerToolbar: [],
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              bulkActions: [],
              columns: Table({}),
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
};

export default SmsSendRecord;
