/*
 * @Author: lushuaibing
 * @Date: 2024-11-04 10:09:47
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-08 10:26:31
 * @Description: 全部案件池
 */
import { useAuth } from '@/hooks';
import { render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';
import { crudJson } from './components/pageJson';

const AssetAllCasePool = () => {
  const { env } = useOutletContext();
  /** 按钮权限 */
  const checkAuth = useAuth();
  /** 按钮权限 查看 打标 剔除 发送短信 导出 */
  const [LOOK, TAG, REMOVE, SEND, EXPORT] = checkAuth([1068, 1069, 1070, 1071, 1072]);

  return (
    <div className="asset-all-case-pool">
      {amisRender(
        crudJson(),
        {
          data: {
            LOOK,
            TAG,
            REMOVE,
            SEND,
            EXPORT,
          },
        },
        env,
      )}
    </div>
  );
};

export default AssetAllCasePool;
