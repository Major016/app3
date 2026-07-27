import { StorageService } from '~/utils/storage.service';
import { CommonService } from "~/utils/common.service"

export default {
  /**
   * 更新菜单折叠状态
   * @param state
   * @param collapse
   */
  updateMenuCollapse(state, collapse) {
    state.menuCollapse = collapse;
  },
  /**
   * 更新页面布局
   * @param state
   * @param layout
   */
  updateLayout(state, layout) {
    state.layout = layout || 'default';
  },
  /**
   * 更新字典数据
   * @param state
   * @param data
   */
  updateDictData(state, data) {
    state.dictData = data;
  },
  /**
   * 更新用户token
   * @param state
   * @param token
   */
  updateUserToken(state, token) {
    if (!token) {
      state.tokenExpire = false;
    }
    state.userToken = token;
    StorageService.setItem('userToken', token, StorageService.session);
    StorageService.setItem('xtest', 'test', StorageService.session);
  },
  /**
   * 更新用户数据
   * @param state
   * @param user
   */
  updateUserData(state, user) {
    // 当前租户是否为万音调解、数源调解
    const isMediationTenant = user.selectTenant?.tenantCode === "wytj" || user.selectTenant?.tenantCode === "sytj"
    const { tenantAppLogo } = CommonService.getTenantImageAndTitle(user?.selectTenant?.tenantCode)

    // 切换租户时更新logo和url图标
    CommonService.updateTenantImageAndTitle(user?.selectTenant?.tenantCode)

    state.userData = {
      ...user || {},
      isMediationTenant,
      tenantAppLogo,
    };
    localStorage.setItem('ares_agentId',user?.agentId)
  },
  /**
   * 更新用户资源信息
   * @param state
   * @param rescource
   */
  updateUserMenuResource(state, rescource) {
    state.menuResource = rescource;
  },
  /**
   * 更新用户资源信息
   * @param state
   * @param rescource
   */
  updateUserControlResource(state, rescource) {
    state.controlResource = rescource;
  },
  /**
   * 更新公司数据
   * @param state
   * @param data
   */
  updateCompanyList(state, data) {
    state.companyList = data;
  },
  /**
   * 更新委托方数据
   * @param state
   * @param data
   */
  updatePrincipalList(state, data) {
    state.principalList = data;
  },
  /**
   * 更新门店数据
   * @param state
   * @param data
   */
  updateStoreList(state, data) {
    state.storeList = data;
  },
  updateOutSourceList(state, data) {
    state.outSourceList = data;
  },
  /**
   * 更新部门数据
   * @param state
   * @param data
   */
  updateDepartmentList(state, data) {
    state.departmentList = data;
  },
  /**
   * 更新委外机构数据
   */
  updateOuterDepartmentList(state, data) {
    state.outerDepartmentList = data;
  },

  /**
   * 更新公司编号
   * @param state
   * @param data
   */
  updateCompanyCode(state, data) {
    state.companyCode = data;
  },
  /**
   * 修改token过期标识
   * @param state
   * @param data
   */
  updateTokenExpire(state, data) {
    state.tokenExpire = data;
  },
  /**
   * 更新初始化状态
   * @param state
   */
  ready(state) {
    state.ready = true;
  },
  /**
   * 更新催收状态
   * @param state
   */
  updateCollectionType(state, data) {
    state.collectionType = data;
  },
  /**
   * 更新自定义数据字典
   * @param state
   * @param data
   */
  updateCustomDataDict(state, data) {
    state.customDataDict = data
  },
  /**
   * 获取哈希code
   */
  updateDictHashCode(state, data) {
    state.dictHashCodeData = data
  },
  /**
   * 更新电话码
   */
  setTelCodeList(state, data) {
    state.telCodeList = data
  },
  /**
   * 更新推荐开始时间
   */
  setRecommendStartTime(state, data) {
    state.recommendStartTime = data
  },
   /**
    * 奥创sdk登录
    */
    updateAochuangLogin(state, data) {
      state.aochuangLogin = data
    }
};
