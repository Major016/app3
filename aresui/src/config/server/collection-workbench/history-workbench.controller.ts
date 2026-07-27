import { requestType } from '~/config/enum.config';
import app from "~/config/app.config";

const SERVICE = ''
const CONTROLLER = 'amqueHistoryController'

export default {
  /**
   * 历史客户明细查询
   */
  queryHistoryCaseInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryHistoryCaseInfo',
    type: requestType.Get
  },

  /**
   * 客户订单查询
   */
  queryCustLoanDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCustLoanDetail',
    type: requestType.Get
  },

  /**
   * 客户注记查询
   */
  queryCustMarkDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCustMarkDetail',
    type: requestType.Get
  },

  /**
   * 客户历史催记查询
   */
  queryCollectionHistoryCustDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCollectionHistoryCustDetail',
    type: requestType.Get
  },

  /**
   * 客户历史委外查询
   */
  queryOutHistoryCustDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryOutHistoryCustDetail',
    type: requestType.Get
  },

  /**
   * 客户联系人查询
   */
  queryCustPhoneDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryCustPhoneDetail',
    type: requestType.Get
  }
}
