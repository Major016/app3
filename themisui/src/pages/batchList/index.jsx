/* eslint-disable  */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { regexHandleNum } from '@/utils';

import { PageForm, Table } from './components/pageJson';

const BatchList = () => {
  const { env } = useOutletContext();

  const checkAuth = useAuth();

  const [
    LOOKCASE,
    WEICASE,
    LOOKAGREEMENT,
    SENDNOTE,
    GENERATESMS,
    RECYCLE,
    GENERATION_PROTOCOL,
    MATERIAL_PUSH,
  ] = checkAuth([803, 804, 805, 806, 807, 852, 251560010284, 1106]);

  return (
    <div className="batchList">
      {amisRender(
        {
          type: 'page',
          data: {
            LOOKCASE,
            WEICASE,
            LOOKAGREEMENT,
            SENDNOTE,
            GENERATESMS,
            RECYCLE,
            GENERATION_PROTOCOL,
            MATERIAL_PUSH,
          },
          body: [
            {
              id: 'batchListId',
              type: 'crud',
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '${window:CONTEXT_PATH}batch/list',
                method: 'post',
                data: {
                  batchNo: '${batchNo}',
                  companyShortName: '${companyShortName}',
                  transferSubject: '${transferSubject}',
                  assignedSubject: '${assignedSubject}',
                  batchStatus: '${batchStatus}',
                  updatedBy: '${updatedBy}',
                  startTime: "${date ? SPLIT(date,',')[0] + ' 00:00:00' : ''}",
                  endTime: "${date ? SPLIT(date,',')[1] + ' 23:59:59' : ''}",
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                requestAdaptor(api) {
                  return {
                    ...api,
                    data: { ...api.data },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);

                  const list = res?.data?.list.map((item) => {
                    return {
                      ...item,
                      totalUnpaidPrincipal: regexHandleNum(
                        item.totalUnpaidPrincipal,
                      ),
                    };
                  });

                  return {
                    data: {
                      items: list,
                      total: res?.data?.total,
                    },
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              filter: PageForm(),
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
              columns: Table(),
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

export default BatchList;
