import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'casePauseActiveController';

export default {
  /**
   * 停催申请
   */
  casePauseActive: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'casePauseActive',
    type: requestType.Post,
  },
  /**
   * 审批停催案件
   */
  getCasePauseActiveInfo: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getCasePauseActiveInfo',
    type: requestType.Get,
  }
};
