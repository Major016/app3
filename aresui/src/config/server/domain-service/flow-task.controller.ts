import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'flowTaskController';

export default {
  /**
   * 数禾 - 查看审批流
   */
  getFlowTask: {
    service: SERVICE,
    controller: 'flowTask',
    action: 'getFlowTask',
    type: requestType.Get,
  },

  /**
   * 数禾 - 增加审批流
   */
  addFlowTask: {
    service: SERVICE,
    controller: 'flowTask',
    action: 'addFlowTask',
    type: requestType.Post,
  },

  /**
   * 数禾 - 修改审批流
   */
  updateFlowTask: {
    service: SERVICE,
    controller: 'flowTask',
    action: 'updateFlowTask',
    type: requestType.Put,
  },
  /**
   * 修改/更新审批流
   */
  putFlowTask: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'flowTask',
    type: requestType.Put,
  },

  /**
   * 数禾 - 审批流程列表
   */
  queryFlowTaskList: {
    service: SERVICE,
    controller: 'flowTask',
    action: 'queryFlowTaskList',
    type: requestType.Get,
  },

  /**
   * 修改审批类型设置状态
   */
  applyCategory: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'applyCategory',
    type: requestType.Put,
  },

  /**
   * 检查审批流
   */
  checkApplyCategory: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'checkApplyCategory',
    type: requestType.Get
  },
};
