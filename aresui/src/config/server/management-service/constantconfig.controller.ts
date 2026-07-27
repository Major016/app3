import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'constantconfig'

export default {
  /**
   * 用户本日回款提示
   */
  getSumTodayMoney: {
    service: SERVICE,
    controller: 'userController',
    action: 'getSumTodayMoney',
    type: requestType.Get
  },

  /**
   * 常量查询
   */
  queryConstant: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'query',
    type: requestType.Get
  },
  /**
   * 查询话务类型常量
   */
   getCallType: {
    service: SERVICE,
    controller: "caseOperatorPageController",
    action: "getCallType",
    type: requestType.Get,
  },
  /**
   * 并发数数查询
   */
     getMultiCallConcNo: {
      service: SERVICE,
      controller: CONTROLLER,
      action: 'getMultiCallConcNo',
      type: requestType.Get
    },
  /**
   * 获取电话码列表
   */
  obtainPhoneCodeList: {
    service: SERVICE,
    controller: 'phoneCode',
    action: 'obtainPhoneCodeList',
    type: requestType.Get
  },
  /**
   * 被森员工查询
   */
  getInnerssoUser: {
    service: SERVICE,
    controller: 'innerssoUser',
    action: 'getInnerssoUser',
    type: requestType.Get
  },
  /**
   * 生命周期和性格测试查询
   */
  getFieldConfigs: {
    service: SERVICE,
    controller: 'userController',
    action: 'getFieldConfigs',
    type: requestType.Get
  },
  /**
   * 查询常量值
   */
  queryByCode: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryByCode',
    type: requestType.Get
  },
  /**
   * 查询承诺还款留存天数
   */
  getRetainedDays: {
    service: SERVICE,
    controller: 'retained',
    action: 'days',
    type: requestType.Get
  },
  /**
   * 新增常量
   */
  addConstant: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'add',
    type: requestType.Post
  },
  /**
   * 编辑常量
   */
  updateConstant: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'update',
    type: requestType.Post
  },
  /**
   * 删除常量
   */
  delConstant: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'delete',
    type: requestType.Post
  }
}
