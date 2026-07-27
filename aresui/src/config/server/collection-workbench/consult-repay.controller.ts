import { requestType } from '~/config/enum.config';
import app from "~/config/app.config";

const SERVICE = ''
const CONTROLLER = 'consult'

export default {
  /**
   * 协商还款列表查询
   */
  queryRepaymentList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'repayment/list',
    type: requestType.Post
  },

  /**
   * 协商还款详情
   */
  queryRepaymentDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'repayment/get',
    type: requestType.Post
  },

  /**
   * 协商还款更新
   */
  updateRepayment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'repayment/update',
    type: requestType.Post
  },
}
