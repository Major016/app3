/* eslint-disable */
/**
 * 案件详情
 *  待出让案件池
 *  我的案件池
 *  全部案件池都用同一个页面
 *
 */
import { useAuth } from '@/hooks';
import { getStorageKey } from '@/utils/index';
import { render as renderAmis } from '@dataseed/amis';
import { history, useOutletContext, useParams } from 'umi';
import detail from './components/detail';
import sellList from './components/sellList';
import tabs from './components/tabs';

const AssetCaseDetail = () => {
  const { env } = useOutletContext();

  // 解析查询参数
  const params = useParams();
  const orderNo = params?.orderNo;

  /**
   * 按钮权限
   * 待出让案件池
   *    ORDER_INFO 订单详情
   *    PAYMENT_PLAN 还款计划
   *    VIDEO_INFO 影像信息
   *    VIDEO_LOOK 影像文件查看
   *    VIDEO_DOWNLOAD 影像文件下载
   *    SELL_RECORD  出让记录 只有全部案件池有
   */
  const checkAuth = useAuth();
  let authList = [];
  const [
    ORDER_INFO,
    PAYMENT_PLAN,
    VIDEO_INFO,
    VIDEO_LOOK,
    VIDEO_DOWNLOAD,
    SELL_RECORD,
  ] = checkAuth([1097, 1098, 1099, 1100, 1101, 1102]);
  return (
    <div className="asset-case-detail-my-page">
      {renderAmis(
        {
          type: 'page',
          body: [
            {
              type: 'flex',
              className: 'bg-white',
              justify: 'flex-end',
              alignItems: 'center',
              items: [
                {
                  style: {
                    margin: 10,
                  },
                  type: 'button',
                  level: 'primary',
                  icon: 'fas fa-reply',
                  onClick: () => {
                    const value = getStorageKey('whenceRoute');
                    history.push(value);
                  },
                },
              ],
            },
            detail(),
            tabs(),
            sellList(),
          ],
        },
        {
          data: {
            ORDER_INFO,
            PAYMENT_PLAN,
            VIDEO_INFO,
            VIDEO_LOOK,
            VIDEO_DOWNLOAD,
            SELL_RECORD,
            orderNo,
          },
          standardMode: true,
        },
        env,
      )}
    </div>
  );
};

export default AssetCaseDetail;
