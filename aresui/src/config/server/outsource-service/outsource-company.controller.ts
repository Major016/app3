import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'outSource'

export default {
  /**
   * 查询外包公司
   */
  getAllOutCompany: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllOutCompany',
    type: requestType.Get
  },
  /**
   * 查询外包公司详情
   */
  viewCompanyDetail: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'viewCompanyDetail',
    type: requestType.Get
  },
  /**
   * 新增外包公司
   */
  addOutSourceCompany: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addOutSourceCompany',
    type: requestType.Post
  },
  /**
   * 更新外包公司
   */
  updateOutSourceCompany: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateOutSourceCompany',
    type: requestType.Post
  },
  /**
   * 删除外包公司
   */
  deleteCompany: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'deleteCompany',
    type: requestType.Get
  }
}