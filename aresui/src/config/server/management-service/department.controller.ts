import { requestType } from '~/config/enum.config'

const SERVICE = ''
const CONTROLLER = 'departmentController'

export default {
  /**
   * 记录用户稽核信息
   */
  saveOperationLog: {
    service: SERVICE,
    controller: 'caseOperatorPageController',
    action: 'saveOperationLog',
    type: requestType.Post
  },
  getOuterDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getOuterDepartment',
    type: requestType.Get
  },
  /**
   * 获取本级及以下机构
   */
  querySubDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'querySubDepartment',
    type: requestType.Get
  },
  /**
   * 获取委外机构数据
   */
  departmentForOuter: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'departmentByType',
    type: requestType.Get
  },
  /**
   * 获取父级及评级的机构
   */
  queryParentDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryParentDepartment',
    type: requestType.Get
  },
  // 获取全部的机构
  queryAllDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryAllDepartment',
    type: requestType.Get
  },
  // 获取供应商
  aiSupplier: {
    service: SERVICE,
    controller: 'aiSupplier',
    action: 'code/list',
    type: requestType.Get
  },
  /**
   * 获取所有机构以及用户
   */
  queryAllDepartmentAndUser: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryAllDepartmentAndUser',
    type: requestType.Get
  },
  /**
   * 获取当前电催、委外或的子级机构
   */
  queryAllDepartmentAndUserTel: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'telDepartment',
    type: requestType.Get
  },
  /**
   * 移动组织机构
   */
  moveDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'moveDepartment',
    type: requestType.Get
  },
  /**
   * 删除部门
   */
  deleteDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: '',
    type: requestType.Delete
  },
  /**
   * 修改部门
   */
  updateDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'updateDepartment',
    type: requestType.Put
  },
  /**
   * 增加部门
   */
  createDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'createDepartment',
    type: requestType.Post
  },
  /**
   * 绩效删除
   */
  deletePerformanceDetailById: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'deletePerformanceDetailById',
    type: requestType.Get
  },

  // 根据用户获取用户所在机构集合（案件转派使用）
  queryDepartmentByUserIds: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryDepartmentByUserIds',
    type: requestType.Get
  },

  /**
   * 通过搜索查询机构
   */
  queryDepartment: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryDepartment',
    type: requestType.Get
  }
}
