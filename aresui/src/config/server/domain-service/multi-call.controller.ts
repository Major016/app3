import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'personalContactController';

export default {
  /**
   * @description:	拨打中电话状态
   */
  updateMultiCallStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateMultiCallStatus',
    type: requestType.Post
  },
  /**
   * @description:	提交用户选择的号码类型筛选电话发送至亿讯
   */
  findPersonalPhone: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findPersonalPhone',
    type: requestType.Post
  },
  /**
   * @description:	查询拨打号码状态接口
   */
  findTaskPhoneStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'findTaskPhoneStatus',
    type: requestType.Get
  },
  /**
   * @description:	任务暂停、开始、结束、调整并发数
   */
  modifyMulti: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'modifyMulti',
    type: requestType.Get
  },
    /**
     * 查询角色的号码类型
     */
    getPhoneTypeAllByRole: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'phoneType/list/byRole',
      type: requestType.Post,
    },
    /**
     * 查询角色的号码类型
     */
     getTenantByRole: {
      service: SERVICE,
      controller: 'tenantController',
      action: 'getTenantByRole',
      type: requestType.Get,
    },
    /**
     *  切换租户
     */
     selectTenantByUid: {
      service: SERVICE,
      controller: 'tenantController',
      action: 'selectTenantByUid',
      type: requestType.Post,
    },
    /**
     *  设置角色和租户的关系
     */
     setTenantAndRole: {
      service: SERVICE,
      controller: 'tenantController',
      action: 'setTenantAndRole',
      type: requestType.Post,
    },
    /**
     * 根据角色修改号码类型权限
     */
    updatePhoneTypeByRole: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'phoneType/update/byRole',
      type: requestType.Post,
    }
};
