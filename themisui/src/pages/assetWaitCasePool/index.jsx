/* eslint-disable */

/**
 * 资处案件管理
 *     待出让案件池
 *
 */
import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { render as renderAmis } from '@dataseed/amis';
import { useOutletContext } from 'umi';
import delBtn from './components/delBtn';
import packBtn from './components/packBtn';
import { columns, filter } from './constant';

const AssetWaitCasePool = () => {
  const { env } = useOutletContext();
  /** 按钮权限*/
  const checkAuth = useAuth();

  // LOOK 查看 1061
  // PACKET 打包 1062
  // DELETE 剔除 1063
  const [LOOK, PACKET, DELETE] = checkAuth([1061, 1062, 1063]);

  return (
    <div className="asset-wait-case-pool">
      {renderAmis(
        {
          type: 'page',
          id: 'rootPage',
          data: {
            isNoSearch: true,
            formValues: {},
          },
          body: {
            type: 'crud',
            api: {
              url: '${window:CONTEXT_PATH}asset/list/wait',
              method: 'post',
              data: {
                transferSubject: '${transferSubject|default:undefined}',
                orderNos:
                  '${orderNos && SPLIT(orderNos, ",")|default:undefined}',
                uid: "${uid && SPLIT(uid, ',')|default:undefined}", // uid
                customerName: '${customerName|default:undefined}',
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
              requestAdaptor(api) {
                for (const item in api.data) {
                  if (api.data[item] === '' || !api.data[item]) {
                    api.data[item] = undefined;
                  }
                }
                return api;
              },
            },
            filter,
            headerToolbar: [
              packBtn({
                disabledOn: '${isNoSearch}',
              }),
              delBtn({
                disabledOn: '${isNoSearch}',
              }),
            ],
            columns,
          },
        },
        {
          data: {
            LOOK,
            PACKET,
            DELETE,
          },
          standardMode: true,
        },
        env,
      )}
    </div>
  );
};

export default AssetWaitCasePool;
