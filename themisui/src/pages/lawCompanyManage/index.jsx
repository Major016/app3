import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';

import { Form, Table } from './components/pageJson';

const LitigationCorporation = () => {
  const { env } = useOutletContext();

  const checkAuth = useAuth();

  const [EDIT, LOOKCONFIG] = checkAuth([845, 846]);

  return (
    <div className="litigationCorporation">
      {amisRender(
        {
          type: 'page',
          data: { EDIT, LOOKCONFIG },
          body: [
            {
              type: 'crud',
              primaryField: 'id',
              syncLocation: false,
              autoFillHeight: { maxHeight: 800 },
              alwaysShowPagination: true,
              perPage: 20,
              api: {
                url: '${window:CONTEXT_PATH}company/list',
                method: 'get',
                data: {
                  shortName: '${shortName}',
                  companyCode: '${companyCode}',
                  status: '${status}',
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

export default LitigationCorporation;
