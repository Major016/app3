import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER_FILE = 'file'

export default {
  /**
   * 查询案件导入列表
   */
  fileList: {
    service: SERVICE,
    controller: CONTROLLER_FILE,
    type: requestType.Post
  },

  /**
   * 校验文件
   */
  check: {
    service: SERVICE,
    controller: CONTROLLER_FILE,
    action: 'check',
    type: requestType.Post
  },

  /**
   * 文件上传
   */
  updateLoad: {
    service: SERVICE,
    controller: CONTROLLER_FILE,
    action: 'updateLoad',
    type: requestType.Post
  },
}