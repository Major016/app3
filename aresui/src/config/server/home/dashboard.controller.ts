import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'guanData'

export default {
  /**
   * 查询驾驶舱url
   */
  getUrlList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getUrlList',
    type: requestType.Get
  },
  /**
   * 查询预测外呼数据
   */
  getPredictCount: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getPredictCount',
    type: requestType.Get
  }
}
