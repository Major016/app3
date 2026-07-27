import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

const Bashboard = () => {
  const { env } = useOutletContext();

  return (
    <div className="dashboard">
      {amisRender(
        {
          type: 'page',
          body: {
            type: 'service',
            api: {
              url: '${window:CONTEXT_PATH}/report/guanbi/get',
              method: 'get',
              data: {
                baseUrl: location.origin,
              },
            },
            body: [
              {
                visibleOn: '${guanbiReports[0].url}',
                type: 'iframe',
                src: '${guanbiReports[0].url}',
              },
              {
                visibleOn: '${!guanbiReports[0].url}',
                type: 'flex',
                items: [
                  {
                    type: 'tpl',
                    tpl: '暂无报表',
                  },
                ],
              },
            ],
          },
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default Bashboard;
