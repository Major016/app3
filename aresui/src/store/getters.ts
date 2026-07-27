import { CommonService } from "~/utils/common.service";

export default {
  departmentTreeData(state) {
    return (deptType: string) => {
      const list = Array.isArray(state.departmentList) ? state.departmentList : [];
      const departmentList: any[] = list.filter(x => {
        return deptType ? x.deptType === deptType : true
      }).map(v => ({ ...v }))
      return CommonService.generateTreeData(departmentList, {
        keyName: 'id',
        parentKeyName: 'parentId'
      })
    }
  },

  departmentTreeDataTwo(state) {
    return (deptType1: string,deptType2: string) => {
      const list = Array.isArray(state.departmentList) ? state.departmentList : [];
      const departmentList: any[] = list.filter(x => {
        return deptType1 && deptType2 ? (x.deptType === deptType1 || x.deptType === deptType2) : true
      }).map(v => ({ ...v }))
      return CommonService.generateTreeData(departmentList, {
        keyName: 'id',
        parentKeyName: 'parentId'
      })
    }
  },

  outerDepartmentTreeData(state) {
    return (deptType: string) => {
     
      const list = Array.isArray(state.outerDepartmentList) ? state.outerDepartmentList : [];
      const outerDepartmentList: any[] = list.filter(x => {
        return deptType ? x.deptType === deptType : true
      }).map(v => ({ ...v }))
      return CommonService.generateTreeData(outerDepartmentList, {
        keyName: 'id',
        parentKeyName: 'parentId'
      })
    }
  },

  /**
   * 用户部门数据
   * @param param0
   */
  departmentData(state, getters) {
    return getters.departmentTreeData()
  },
  /**
   * 委外机构数据
   */
  outDepartmentData(state, getters) {
    return getters.outerDepartmentTreeData()
  },
  /**
   * 用户部门数据
   * @param param0
   */
  visitDepartmentData(state, getters) {
    return getters.departmentTreeData("VISIT")
  },

  /**
   * 电话催收部门数据
   * @param param0
   */
  callDepartmentData(state, getters) {
    return getters.departmentTreeData("TEL")
  },

  /**
   * 外访部门数据无root
   * @param param0
   */
  visitDepartmentDataNoRoot(state, getters) {
    return getters.departmentTreeData("VISIT")
  },

  /**
   * 法务催收部门数据
   * @param param0
   */
  legalDepartmentData(state, getters) {
    return getters.departmentTreeData("LEGAL")
  },

  /**
   * 返回是否超级管理员
   */
  isSupperAdmin(state, getters) {
    return state.userData.companyCode === null;
  },

  /**
   * 欺诈部门数据无root
   * @param param0
   */
  cheatDepartmentDataNoRoot(state, getters) {
    return getters.departmentTreeData("CHEAT")
  },

  /**
   * 诉讼部门数据无root
   * @param param0
   */
  lawDepartmentDataNoRoot(state, getters) {
    return getters.departmentTreeData("LAW")
  },
  /**
   * 外诉部门数据无root
   * @param param0
   */
  OutLawDepartmentDataNoRoot(state, getters) {
    return getters.departmentTreeData("OUT_LAW")
  },
  /**
   * 信用修复部门数据 无root
   * @param state
   * @param getters
   */
  creditRepairDepartmentDataNoRoot(state, getters) {
    return getters.departmentTreeData("REPAIR")
  },
  getAllParentId(state) {
    const findParent = (id: string, type: string): string[] => {
      const list = Array.isArray(state.departmentList) ? state.departmentList : [];
      const departmentList: any[] = list.filter(x => {
        return type ? x.deptType === type : true
      })
      if (!departmentList.length) return [id]
      const current = departmentList.find(x => x.id === id)
      if (!current) return [id]
      const parent = departmentList.find(x => x.id === current.parentId)
      if (parent) {
        return findParent(parent.id, type).concat(current.id)
      } else {
        return [current.id]
      }
    }
    return findParent
  },
  /**
   * 根据ID获取deptCode
   * @param state
   */
  getDeptCodeById(state) {
    return (id: string) => {
      const dept = state.departmentList.find(x => x.id === id)
      return dept ? dept.deptCode : ''
    }
  },
  /**
   * 获取电催和法务的数据
   * @param param0
   */
  departmentDataTwo(state, getters) {
    return getters.departmentTreeDataTwo("TEL","LEGAL")
  },
  /**
   * 度言供应商登录信息
   */
  duyanAgentInfo(state) {
    const { agentType, agentInfo = {} } = state.userData;
    return agentInfo[agentType] || {
      "accountId": "10485293",
      "token": "2bca2a98-6693-4d6d-bdbe-b401320f032b",
      "config": {
        "nomsb": true,
        "nopo": true,
        "noOpBtn": true,
        "noNumberInput": true,
        "noCtrlCenter": true,
        "noAgentCenter": true,
        "noMissedCall ": true,
        "noRecentCall": false,
        "noNumberSelect": false
      }
    }
  }
};
