/* eslint-disable */

/**
 * tabs
 *  订单详情
 *  还款计划
 *  影像信息
 */
import OrderDetail from './orderDetail';
import PaymentPlan from './paymentPlan';
import VideoInfo from './videoInfo';

const Tabs = () => {
  return {
    type: 'tabs',
    tabs: [
      {
        title: '订单详情',
        tab: [OrderDetail()],
        visibleOn: '${ORDER_INFO}',
      },
      {
        title: '还款计划',
        tab: [PaymentPlan()],
        visibleOn: '${PAYMENT_PLAN}',
      },
      {
        title: '影像信息',
        tab: VideoInfo(),
        visibleOn: '${VIDEO_INFO}',
      },
    ],
  };
};

export default Tabs;
