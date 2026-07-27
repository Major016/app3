import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'portraitFeatureConfController'

export default {
  /**
   * 新增
   */
   add: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'add',
    type: requestType.Post,
  },
  /**
   * 编辑
   */
   update: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'update',
    type: requestType.Put,
  },
  /**
   * 查看画像
   */
   queryPortrait: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryPortrait',
    type: requestType.Get,
  },
  /**
   * 状态切换接口
   */
   updateStatus: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateStatus',
    type: requestType.Post,
  },
  /**
   * 查看画像
   */
   list: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'list',
    type: requestType.Post,
  },
  /**
   * 特征类型
   */
   queryFeatureTypeList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryFeatureTypeList',
    type: requestType.Get,
  },
  /**
   * 用户画像信息查询
   */
   queryPortraitList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryPortraitList',
    type: requestType.Get,
  },
}
