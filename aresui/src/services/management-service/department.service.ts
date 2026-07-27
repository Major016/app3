import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { requestType } from "~/config/enum.config";
import { Service } from "~/core/service";

export class DepartmentService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 记录用户稽核信息
   *
   */
  public saveOperationLog(data): any {
    return this.netService.send({
      server: managementService.departmentController.saveOperationLog,
      data,
    });
  }

  /**
   * 获取本级及以下机构
   *
   */
  public querySuDepartmentGet() {
    return this.netService.send({
      server: {
        service: "",
        controller: "departmentController",
        action: "sub/department/get",
        type: requestType.Get,
      },
    });
  }

  /**
   * 获取本级及以下机构 树结构
   *
   */
   public dataAuthTree(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "departmentController",
        action: "dataAuth/tree",
        type: requestType.Post
      },
      data,
      loading: true,
    });
  }

  /**
   * 获取本级及以下机构
   *
   */
  public querySubDepartment(): any {
    return this.netService.send({
      server: managementService.departmentController.querySubDepartment,
    });
  }

  /**
   * 获取委外机构数据
   */
  public departmentForOuter(data): any {
    return this.netService.send({
      server: managementService.departmentController.departmentForOuter,
      data,
    });
  }

  /**
   * 获取父级及评级的机构
   */
  public queryParentDepartment(id) {
    return this.netService.send({
      server: managementService.departmentController.queryParentDepartment,
      data: {
        id,
      },
    });
  }
  /**
   * 获取全部的机构（传参指定委外或电催）
   */
  public queryAllDepartment(data?) {
    return this.netService.send({
      server: managementService.departmentController.queryAllDepartment,
      data,
    });
  }
  /**
   * 获取供应商
   */
  public aiSupplier(data?) {
    return this.netService.send({
      server: managementService.departmentController.aiSupplier,
      data,
    });
  }
  /**
   * 获取所有机构以及用户
   */
  public queryAllDepartmentAndUser() {
    return this.netService.send({
      server: managementService.departmentController.queryAllDepartmentAndUser,
    });
  }

  /**
   * 获取电催机构
   */
  public departmentControllerCurrentDepartment(data) {
    return this.netService.send({
      server: {
        service: '',
        controller: 'departmentController',
        action: 'current/department',
        type: requestType.Get
      },
      data,
      loading: true,
    });
  }

  /**
   * 是否可以选主催
   */
   public outSourceAllotJudge(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "outSourceCase",
        action: "outSourceAllotJudge",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * 获取电催机构
   */
  public queryAllDepartmentAndUserTel(data) {
    return this.netService.send({
      server:
        managementService.departmentController.queryAllDepartmentAndUserTel,
      data,
    });
  }

  /**
   * 移动组织结构
   */
  public moveDepartment(data) {
    return this.netService.send({
      server: managementService.departmentController.moveDepartment,
      data,
    });
  }

  /**
   * 移动组织结构
   */
  public deleteDepartment(id: string) {
    return this.netService.send({
      server: managementService.departmentController.deleteDepartment,
      append: id,
    });
  }
  /**
   * 修改部门
   */
  public updateDepartment(data) {
    return this.netService.send({
      server: managementService.departmentController.updateDepartment,
      data,
      loading: true,
    });
  }

  /**
   * 增加部门
   */
  public createDepartment(data) {
    return this.netService.send({
      server: managementService.departmentController.createDepartment,
      data,
      loading: true,
    });
  }

  /**
   * 绩效删除
   */
  public deletePerformanceDetailById(performanceDetailId) {
    return this.netService.send({
      server:
        managementService.departmentController.deletePerformanceDetailById,
      data: {
        performanceDetailId,
      },
    });
  }

  public queryDepartmentByUserIds(data) {
    return this.netService.send({
      server: managementService.departmentController.queryDepartmentByUserIds,
      data,
    });
  }

  /**
   * 搜索查询机构
   */
  public queryDepartment(data) {
    return this.netService.send({
      server: managementService.departmentController.queryDepartment,
      data,
    });
  }

  public getOuterDepartment(): any {
    return this.netService.send({
      server: managementService.departmentController.getOuterDepartment,
    });
  }
}
