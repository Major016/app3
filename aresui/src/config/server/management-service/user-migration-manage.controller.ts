import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'userMigrateDataController';

export default {
  /**
   * 用户递补
   */
  migrateUser: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'migrate',
    type: requestType.Post
  }
}
