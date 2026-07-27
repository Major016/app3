import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { requestType } from "~/config/enum.config";
import { Service } from "~/core/service";

export class RoleService extends Service {
  @Inject(NetService)
  private netService: NetService;
  /**
   * 查询角色资源
   */
  @Debounce()
  public getAllRoles(data, page?) {
    return this.netService.send({
      server: managementService.roleController.getAllRoles,
      data,
      append: (page && page.pageSize) ? `getAllRoles?page=${page.pageIndex - 1}&size=${
        page.pageSize
      }` :  `getAllRoles` ,
    });
  }

  /**
   * 新增角色
   */
  @Debounce()
  public createRole(data) {
    return this.netService.send({
      server: managementService.roleController.createRole,
      data,
      loading: true,
    });
  }

  /**
   * 修改角色
   */
  @Debounce()
  public updateRole(data) {
    return this.netService.send({
      server: managementService.roleController.updateRole,
      data,
      loading: true,
    });
  }

  /**
   * 删除角色
   */
  @Debounce()
  public deleteRole(data) {
    return this.netService.send({
      server: managementService.roleController.deleteRole,
      data,
    });
  }

  /**
   * 删除用户角色
   */
  @Debounce()
  public delUserRole(data) {
    return this.netService.send({
      server: managementService.roleController.delUserRole,
      data,
    });
  }

  /**
   * 添加用户角色
   */
  @Debounce()
  public addUserRole(data) {
    return this.netService.send({
      server: managementService.roleController.addUserRole,
      data,
    });
  }

  @Debounce()
  public queryAllUsers(data, roleId) {
    return this.netService.send({
      server: managementService.roleController.queryAllUsers,
      data: {
        roleId,
      },
    });
  }

  /**
   * 角色分配资源权限
   */
  @Debounce()
  public roleAttachResource(roleId: string, resourceIds: string[]) {
    return this.netService.send({
      server: managementService.roleController.roleAttachResource,
      data: {
        resourceIds,
        roleId,
      },
      loading: true,
    });
  }

  /**
   * 获取所有资源控件信息接口
   */
  public getAllResources() {
    return this.netService.send({
      server: managementService.roleController.getAllResources,
    });
  }

  /**
   * 复制角色
   */
  public updateRoleAllotAuth(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "role",
        action: "/allot/auth",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   * 复制角色
   */
  public roleCopy(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "role",
        action: "/copy",
        type: requestType.Post,
      },
      data,
    });
  }

  /**
   * 批量操作
   */
  public batchAllotAuth(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "role",
        action: "batch/allot/auth",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   * 获取简易业务配置
   */
  public getConfig(fieldName) {
    return this.netService.send({
      server: {
        service: "",
        controller: "constantconfig",
        action: "getConfig",
        type: requestType.Get,
      },
      append: `${fieldName}`,
    });
  }

  /**
   * 电催 委外配置
   */
  public getConstantconfigQuery(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "constantconfig",
        action: "query",
        type: requestType.Get,
      },
      data,
    });
  }

  /**
   * 电催 委外配置
   */
  public getUserScene(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "call",
        action: "noAnswer/getScene",
        type: requestType.Get,
      },
      data,
    });
  }

  /**
   * 获取角色资源信息接口(新)
   */
  public getAuth(roleId) {
    return this.netService.send({
      server: {
        service: "",
        controller: "role",
        action: "auth",
        type: requestType.Get,
      },
      append: `/${roleId}`,
      loading: true,
    });
  }

  /**
   * 获取角色资源信息接口
   */
  public getSelfResources(roleId) {
    return this.netService.send({
      server: managementService.roleController.getSelfResources,
      data: {
        roleId,
      },
    });
  }

  /**
   * 查询所有的角色信息不分页
   */
  public getAllRolesList() {
    return this.netService.send({
      server: managementService.roleController.getAllRolesList,
    });
  }
}
