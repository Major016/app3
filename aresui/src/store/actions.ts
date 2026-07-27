import { StorageService } from "~/utils/storage.service";
import { WebsocketNet } from "~/utils/websocket.service"

const createCompanyService = () => import("~/services/management-service/company.service")
const createPrincipalService = () => import('~/services/domain-service/principal.service')
const createDepartmentService = () => import('~/services/management-service/department.service')
const createDataPoolService = () => import('~/services/common-service/data-pool.service');
const createTelCodeService = () => import('~/services/management-service/tel-code-manage.service');

const WS = new WebsocketNet();

export default {
  /**
   * 更新公司列表
   */
  async getCompanyList({ getters, dispatch, commit }) {
    try {
      const { CompanyService = { getInstance: () => {} } } = await createCompanyService();
      const instance = CompanyService.getInstance();
      if (instance && instance.findAllCompany) {
        instance.findAllCompany()
        .subscribe(data => {
          commit('updateCompanyList', data)
        })
      }

    } catch(err) {
      console.log(err);
    }
  },
  /**
   * 更新委托方列表
   */
  async getPrincipalList({ state, commit }) {
    try {
      const { PrincipalService = { getInstance: () => {} } } = await createPrincipalService();
      const instance = PrincipalService.getInstance();
      if (instance && instance.getPrincipalList) {
        instance.getPrincipalList(state.userData.companyCode)
        .subscribe(data => {
          commit('updatePrincipalList', data)
        })
      }
    } catch(err) {
      console.log(err);
    }
  },
  /**
   * 获取部门数据
   * @param param0
   */
  async getDepartmentList({ dispatch, commit }) {
    try {
      const { DepartmentService = { getInstance: () => {} } } = await createDepartmentService();
      const instance = DepartmentService.getInstance();
      if (instance && instance.querySubDepartment) {
        // 全部机构数据
        instance.querySubDepartment().subscribe(data => {
          if (data instanceof Array) {
            commit('updateDepartmentList', data)
          } else {
            commit('updateDepartmentList', [])
          }
        }, err => console.log(err));
      }
      if (instance && instance.departmentForOuter) {
        // 委外机构数据
        instance.departmentForOuter({ deptType: "OUTER" }).subscribe(data => {
          if (data instanceof Array) {
            commit('updateOuterDepartmentList', data)
          } else {
            commit('updateOuterDepartmentList', [])
          }
        })
      }

    } catch(err) {
      console.log(err);
    }
  },

  /**
   * 获取自定义数据字典
   * @param param0
   */
  async getCustomDataDict({ state, commit }) {
    try {
      const { DataPoolService = { getInstance: () => {} } } = await createDataPoolService();
      const instance = DataPoolService.getInstance();
      if (instance && instance.getDataPools) {
        instance.getDataPools()
        .subscribe(data => commit("updateCustomDataDict", data));
      }
    } catch(err) {
      console.log(err);
    }
  },

  /**
   * 更新用户登录数据
   * @param param0
   * @param user 用户登录数据
   */
  updateUserLoginData({ state, commit, dispatch }, user) {
    // 更新用户token
    if (!!user.token) {
      commit('updateUserToken', user.token);
    }
    // 更新公司编号
    commit('updateCompanyCode', user.companyCode);

    // 更新用户数据
    const selectTenant = (user.ownTenants || []).filter( tenant => tenant.tenantCode === user.selectTenantCode)[0]
    commit('updateUserData', {
      ...user,
      id: user.userId,
      selectTenant,
    });

    // 更新机构数据
    dispatch('getDepartmentList')
    // 更新电话码
    dispatch("getTelCodeList")
    // 连接消息websocket
    dispatch("connectTaskWS");
    // 保存最后登录用户id (会有iframe嵌套自己页面的情况，只有非iframe时才重新设置)
    if (window.self === window.top) {
      StorageService.setItem("last_login_user_id", { id: user.userId, time: new Date().getTime() });
    }
  },
  /**
   * 连接消息websocket
   */
  connectTaskWS({ state, commit, dispatch }, resources) {
    WS.connect();
  },
  /**
   * 关闭消息websocket
   */
  closeTaskWS({ state, commit, dispatch }, resources) {
    try {
      WS.close();
    } catch(err) {
      console.log(err);
    }
  },
  /**
   * 更新用户资源信息
   * @param param0
   * @param resources 资源信息
   */
  updateResourcesData({ state, commit, dispatch }, resources) {
    // 更新用户控件资源
    commit('updateUserControlResource', resources.controlResourceResponses);

    // 更新用户菜单资源
    commit('updateUserMenuResource', resources.menuResourceResponses);

  },
  /**
   * 清除登录数据
   */
  clearUserLoginData({ commit, dispatch }) {
    // 重置用户token
    commit('updateUserToken', "");
    // 更新用户菜单资源
    commit('updateUserMenuResource', []);
    // 重置用户控件资源
    commit('updateUserControlResource', []);
    // 重置用户数据
    commit('updateUserData', {})
    // 重置受托方列表
    commit('updateOutSourceList', [])
    // 重置委托方列表
    commit("updatePrincipalList", [])
    // 重置门店列表
    commit("updateStoreList", [])
    // 更新公司编号
    commit('updateCompanyCode', "");
    //重置token过期标识
    commit('updateTokenExpire', false);
    //
    commit("updateCustomDataDict", [])
    // 关闭消息通知
    dispatch("closeTaskWS");
  },
  /**
   * 获取电话码
   */
  async getTelCodeList({ commit }) {
    try {
      const { TelCodeManageService = { getInstance: () => {} }} = await createTelCodeService();
      const instance = TelCodeManageService.getInstance();
      if (instance && instance.getTelCodeList) {
        instance
        .getTelCodeList({ enabledStatus: "ENABLED" })
        .subscribe(data => commit('setTelCodeList', data.content));
      }
    } catch(e) {
      console.log(e);
    }
  }
}
