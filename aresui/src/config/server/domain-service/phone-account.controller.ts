import { requestType } from '~/config/enum.config';

const SERVICE = '';

export default {
  /**
   * @description: 手机账号列表查询
   */
  mobileAccount: {
    service: SERVICE,
    controller: 'mobileAccount',
    type: requestType.Post
  },
  /**
   * @description: 手机账号列表新增
   */
  createRole: {
    service: SERVICE,
    controller: 'mobileAccount',
    action: 'create',
    type: requestType.Post
  },
  /**
   * @description: 手机账号列表编辑
   */
  editRole: {
    service: SERVICE,
    controller: 'mobileAccount',
    action: 'modify',
    type: requestType.Post
  },
  /**
   * @description: 手机账号列表编辑
   */
  deleteRole: {
    service: SERVICE,
    controller: 'mobileAccount',
    type: requestType.Delete
  },
  /**
   * @description: 手机账号列表批量编辑
   */
  deleteListRole: {
    service: SERVICE,
    controller: 'mobileAccount',
    type: requestType.Post
  },
  /**
   * @description: 手机账号列表批量导入校验
   */
  checkFile: {
    service: SERVICE,
    controller: 'mobileAccount',
    action: 'check',
    type: requestType.Post
  },
  /**
   * @description: 资源批量配置校验
   */
  checkResource: {
    service: SERVICE,
    controller: 'caseQueueController',
    action: 'checkResource',
    type: requestType.Post
  },
  /**
   * @description: 手机账号列表批量导入导入
   */
  batchSave: {
    service: SERVICE,
    controller: 'mobileAccount',
    action: 'import',
    type: requestType.Post
  },
  /**
   * @description: 获取人员列表
   */
  getAllByUserName: {
    service: SERVICE,
    controller: 'userController',
    action: 'getAllByUserName',
    type: requestType.Get
  },
  /**
   * @description: 获取员工基本信息
   */
  getAllUserBaseInfo: {
    service: SERVICE,
    controller: 'userController',
    action: 'getAllUserBaseInfo',
    type: requestType.Get
  },
  /**
   * @description: 根据用户名搜索用户列be
   */
  getUserInfoByUserName: {
    service: SERVICE,
    controller: 'userController',
    action: 'getUserListByUserName',
    type: requestType.Get
  },
  /**
   * @description: 获取供应商列表
   */
  getMobileSupplier: {
    service: SERVICE,
    controller: 'mobileAccount',
    action: 'getMobileSupplier',
    type: requestType.Get
  },
  /**
   * @description: 下载手机模版
   */
  getMobileAccountTemplateFile: {
    service: SERVICE,
    controller: 'uploadFileController',
    action: 'downloadFileOss',
    type: requestType.Get
  },

};
