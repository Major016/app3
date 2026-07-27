import Vue from 'vue'

const creatDataDictService = () => import('~/services/common-service/data-dict.service')
const createLoginService = () => import('~/services/management-service/login.service')
const createCompanyService = () => import('~/services/management-service/company.service')

export const loginPath = '/aresui/';

export default async function ({ store, router }) {
  const { DataDictService } = await creatDataDictService()
  const { LoginService } = await createLoginService()
  const { CompanyService } = await createCompanyService()

  const dataDictService = new DataDictService()
  const loginService = new LoginService()
  const companyService = new CompanyService()

  // 启动数据初始化
  const flag = await Promise.all([
    //upgetDataDictHashCode(),
    getDictData(),
    updateUserData()
  ]).then(() => {
    return true
  }).catch(ex => {
    // 基础数据初始化失败
    return false
  })

  // 初始化业务数据
  if (flag) {
    await updateBusinessData()
  }

  store.commit('ready', true)

  /**
   * 检测用户数据
   */
  async function updateUserData() {
    return new Promise<void>((reslove, reject) => {
      // 登录页面不更新用户数据
      if (!store.state.userToken && window.location.pathname === loginPath) {
        reslove()
        return
      }

      // 不存在token不更新用户数据
      if (!store.state.userToken && window.location.pathname !== loginPath) {
        store.commit("updateTokenExpire", true);
        reject()
        return
      }

      // 更新用户数据
      loginService.getUserByToken(store.state.userToken).subscribe(user => {
        if (typeof user !== 'object') return reslove();

        // 更新用户控件资源
        store.dispatch('updateUserLoginData', user)

        loginService.getAllResourcesByRoleId(user).subscribe(resources => {
          const defaultResources = {
            menuResourceResponses: [],
            controlResourceResponses: []
          };
          const resourcesData = resources && typeof resources === 'object' ? resources : defaultResources;
          // 更新用户控件资源
          store.dispatch('updateResourcesData', resourcesData)
          reslove()
        }, () => {
          // 用户资源获取异常
          store.commit("updateTokenExpire", true)
          reject()
        })
      }, () => {
        // 用户数据获取异常
        store.commit("updateTokenExpire", true)
        reject()
      })
    })
  }

  // /**
  //  * 检查数据字典
  //  * @param reslove
  //  */
  // function updateDictData() {
  //   return new Promise((reslove, reject) => {
  //     if (!store.state.dictDataHash) {
  //       return getDictData(reslove, reject)
  //     }

  //     dataDictService.getDictHash().subscribe(({ dataDictHashCode }) => {
  //       if (store.state.dictDataHash !== store.state.dictDataHash) {
  //         getDictData(reslove, reject)
  //       } else {
  //         reslove()
  //       }
  //     }, () => {
  //       reject()
  //     })
  //   })
  // }




  // function checkHash(){
  //   const localHash = store.state.dictHashCode
  //   if(localHash){
  //     return new Promise((resolve,reject) =>{
  //       dataDictService.getDataDictHashCode()
  //         .subscribe(data => {
  //           if(data && data.localHash === localHash){
  //             resolve(true)
  //           }else{
  //             store.commit('updateDictHashCode',data)
  //             resolve(false)
  //           }
  //         },() =>{
  //           reject(false)
  //         })
  //     })
  //   }else{
  //     return Promise.resolve(false)
  //   }
  // }


  /**
   * 获取数据字典
   * @param reslove
   */
  function getDictData() {
    return new Promise<void>((resolve, reject) => {
      dataDictService.getDictData().subscribe((data) => {
        store.commit('updateDictData', data)
        resolve()
      }, () => {
        reject()
      })
    })
  }

  /**
   * 更新业务数据
   * 更新公司列表
   * 更新委托方列表
   * 更新部门列表
   */
  function updateBusinessData() {
    // return new Promise(async (reslove, reject) => {
    //   // 全局业务数据 - 与用户无关
    //   await store.dispatch('getAllCompany')
    //   reslove()
    // })
  }
}
