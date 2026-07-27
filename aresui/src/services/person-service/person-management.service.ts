import { workbenchController } from '~/config/server'
import { Inject, Debounce } from "~/core/decorator"
import { Service } from '~/core/service'
import { NetService } from '~/utils/net.service';

export class PersonService extends Service {
  @Inject(NetService)
  private NetService: NetService
  

  /**
   * 组织机构查询
   */
  public queryAllDepartment(data?) {
    return this.NetService.send({
      server: workbenchController.personWorkbench.queryAllDepartments,
      data,
    })
  }

  /**
   * 常量查询
   */
   public constantQuery(data) {
    return this.NetService.send({
      server: workbenchController.personWorkbench.constantQuery,
      data,
    })
  }

  /**
   * 人员管理查询
   */
  public query(data,page) {
    return this.NetService.send({
      server: workbenchController.personWorkbench.query,
      data,
      page,
      loading:true
    })
  }

  /**
   * 角色查询
   */
    public getAllRoles(data?,page?) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.getAllRoles,
        data,
        append: (page && page.pageSize) ? `getAllRoles?page=${page.pageIndex - 1}&size=${page.pageSize}` : `getAllRoles` 
      })
    }

  /**
   * 规则码查询
   */
    public getEnableRule(data?,page?) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.getEnableRule,
        data,
        append: (page && page.pageSize) ? `getAllRule?page=${page.pageIndex - 1}&size=${page.pageSize}` : `getAllRule` 
      })
    }

  /**
   * 新增
   */
    public save(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.save,
        data,
      })
    }

  /**
   * 编辑
   */
     public update(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.update,
        data,
      })
    }

  /**
   * 复制
   */
     public copy(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.copy,
        data,
      })
    }
  
  /**
   * 批量停用
   */
     public batchStop(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.batchStop,
        data,
      })
    }

  /**
   * @description: 查詢所有员工基本信息
   */
   @Debounce()
    public getAllUserBaseInfo(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.getAllUserBaseInfo,
        data,
      })
    } 


  /**
   * @description: 查詢替补人基本信息
   */
   @Debounce()
   public getUserController(data) {
     return this.NetService.send({
       server: workbenchController.personWorkbench.getUserController,
       data
     });
   }

  /**
   * @description: 上传文件
   */
    public getImportSchedulingTemplate(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.getImportSchedulingTemplate,
        data,
      })
    } 

  /**
   * @description:  在职发起
   */
       public create(data) {
        return this.NetService.send({
          server: workbenchController.personWorkbench.create,
          data,
        })
      } 

  /**
   * @description:  获取任务
   */
   public getTaskQuery(data,page) {
    return this.NetService.send({
      server: workbenchController.personWorkbench.getTaskQuery,
      data,
      page,
      loading:true
    })
  }

  /**
   * @description:  停止任务
   */
     public suspend(data) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.suspend,
        data
      })
    }
    
  /**
   * @description:  查看明细接口
   */
       public detail(data) {
        return this.NetService.send({
          server: workbenchController.personWorkbench.detail,
          data
        })
      } 

  /**
   * @description:  下载
   */
      public getImportFile(data) {
        return this.NetService.send({
          server: workbenchController.personWorkbench.getImportFile,
          responseType: 'blob',
          data
        })
      }

  /**
   * 角色查询
   */
    public getAllDataRoles(data?) {
      return this.NetService.send({
        server: workbenchController.personWorkbench.getAllDataRoles,
        data,
      })
    }
}