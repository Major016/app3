const createDepartmentService = () => import("~/services/management-service/department.service")
const createRoleService = () => import("~/services/management-service/role.service")
import { CommonService } from "~/utils/common.service";


export default {
  namespaced: true,
  state: {
    modulePermissRoleId: '', // 用户角色Id
    modulePermissDialog: false,
    modulePermissRoleCode: '',
    // orgInfo: [], // 组织名称信息
    companyName: [], // 公司名称
    resource: [], // 所有资源
    filterMenuIds: [15, 16, 251560010290], // 不显示菜单(15: 电催, 16: 委外, 工作手机运维: 251560010290)
  },
  getters: {
    systemMenus(state) {
      return [...state.resource.filter(x => x.type !== 'CONTROL' && x.type !== 'BUTTON')]
    },
    systemControls(state, getters) {
      return [...state.resource.filter(x => x.type === 'CONTROL' && x.isShow !== 'N' )]
    },
    systemQuantine(state) {
      console.log(state.resource, 'state.resource')
      return [...state.resource.filter(x => x.type === 'BUTTON')]
    }
  },
  mutations: {
    // 用户角色Id
    updateModuleRoleId(state, val) {
      state.modulePermissRoleId = val
    },
    updateModuleRoleCode(state, val) {
      state.modulePermissRoleCode = val
    },
    updateModuleDialog(state, val) {
      state.modulePermissDialog = val
    },
    // /**
    //  * 更新组织名称信息
    //  * @param {*} state
    //  * @param {*} value
    //  */
    // OrgNameInfo(state, value) {
    //   state.orgInfo = value
    // },
    /**
     * 更新公司名称信息
     */
    // companyNameInfo(state, value) {
    //   state.companyName = value
    // },
    updateResource(state, value) {
      state.resource = value
    },
  },
  actions: {
    /**
     * 所有资源
     * @param param0
     */
    async updateResource({ state, commit }) {
      try {
        const { RoleService = { getInstance: () => {} } } = await createRoleService();
        const instance = RoleService.getInstance();
        if (instance && instance.getAllResources) {
          instance.getAllResources().subscribe(data => {
            commit("updateResource", data)
          }, err => console.log(err));
        }
      } catch(err) {
        console.log(err);
      }
    },
  }
}
