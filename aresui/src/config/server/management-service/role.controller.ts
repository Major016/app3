import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'roleController';

export default {
  /**
   * 新建角色接口
   */
  createRole: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'createRole',
    type: requestType.Post,
  },
  /**
   * 角色分配资源权限接口
   */
  roleAttachResource: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'roleAttachResource',
    type: requestType.Post,
  },
  /**
   * 获取所有资源控件信息接口
   */
  getAllResources: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllResources',
    type: requestType.Get,
  },
  /**
   * 查询角色信息
   */
  getAllRoles: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Post,
  },
  /**
   * 获取角色资源信息
   */
  getSelfResources: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getSelfResources',
    type: requestType.Get,
  },
   /*** 获取资源信息角色电话号码 */
   getSelfContact: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getSelfContact',
    type: requestType.Post,
  },
  /**
   * 修改角色
   */
  updateRole: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateRole',
    type: requestType.Put,
  },

  /**
   * 查询所有的角色信息不分页
   */
  getAllRolesList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getAllRolesList',
    type: requestType.Get,
  },

  /**
   * 删除角色
   */
  deleteRole: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'deleteRole',
    type: requestType.Delete,
  },

  /**
   * 批量删除用户角色
   */
   delUserRole: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'delUserRole',
    type: requestType.Delete,
  },

  /**
   * 批量添加用户角色
   */
   addUserRole: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addUserRole',
    type: requestType.Post,
  },
  /**
   * 根据角色查询获取用户
   */
   queryAllUsers:{
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryAllUsers',
    type: requestType.Get,
   }
};
