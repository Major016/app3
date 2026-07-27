import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { useAuth } from '@/hooks';

import pageJson from './components/pageJson';

/** 调解业务管理-调解员管理页面 */
const MediatorManage = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  // 上传/修改证件照、查看详情
  const [isPEditPhoto, isPViewDetail] = checkAuth([904, 905]);

  return (
    <div>
      {amisRender(
        pageJson,
        {
          data: {
            isPEditPhoto,
            isPViewDetail,
          },
        },
        env,
      )}
    </div>
  );
};

export default MediatorManage;
