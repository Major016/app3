import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { FilterService } from "~/utils/filter.service";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";

export class LoginService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   *  登录预效验
   */
  public loginCheck(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "loginController",
        action: "login/check",
        type: requestType.Post
      },
      data
    });
  }

  /**
   *  登录验证码
   */
  public validCodeGenerate() {
    return this.netService.send({
      server: {
        service: "",
        controller: "loginController",
        action: "valid/code/generate",
        type: requestType.Get
      }
    });
  }

  /**
   *  session 过期时间
   */
  public getSessionExpireTime() {
    return this.netService.send({
      server: {
        service: "",
        controller: "systemLogController",
        action: "getSessionExpireTime",
        type: requestType.Get
      }
    });
  }

  /**
   * 通过角色Id获取所有资源信息
   * @param data 查询参数实体
   */
  public getAllResourcesByRoleId(data: any): any {
    return this.netService.send({
      server: managementService.loginController.getAllResourcesByRoleId,
      data: {
        // 用户拥有的角色列表
        roleIds: data.roleIds,
        // 用户名-登录名
        userName: data.userName,
        //
        realName: data.realName,
        // 用户Id
        userId: data.userId,
        // token
        token: data.token,
        // 公司编码
        companyCode: data.companyCode,
        // 机构id
        deptId: data.deptId
      }
    });
  }

  /**
   * 通过userToken获取用户信息
   * @param userToken  登陆token
   */
  public getUserByToken(userToken: string): any {
    return this.netService.send({
      server: managementService.loginController.getUserByToken,
      data: {
        // 用户token
        userToken
      }
    });
  }

  /**
   * 用户登录
   * @param data 登陆参数实体
   */
  @Debounce()
  public login(data: any): any {
    return this.netService.send({
      server: managementService.loginController.login,
      data,
      loading: true
    });
  }

  /**
   * 退出登录
   */
  @Debounce()
  public logout(): any {
    return this.netService.send({
      server: managementService.loginController.logout,
      loading: true
    });
  }

  /**
   * 更新用户密码
   * @param data 用户实体
   */
  @Debounce()
  public updatePassword(data: any): any {
    return this.netService.send({
      server: managementService.loginController.updatePassword,
      data: {
        newPassword: data.newPassword,
        oldPassword: data.oldPassword
      },
      loading: true
    });
  }

  /**
   * 稽核查询
   */
  @Debounce()
  public querylog(data: any, page?): any {
    return this.netService.send({
      server: managementService.loginController.querylog,
      data,
      page,
      loading: true
    });
  }

  /**
   * 稽核查询类型
   */
  @Debounce()
  public queryRemarkType(data: any): any {
    return this.netService.send({
      server: managementService.loginController.queryRemarkType,
      data
    });
  }

  /**
   * 获取用户信息
   */
  @Debounce()
  public getUserSimple(): any {
    return this.netService.send({
      server: managementService.loginController.getUserSimple
    });
  }

  /**
   * 人脸识别预校验
   */
  @Debounce()
  public faceRecognizeCheck(data): any {
    return this.netService.send({
      server: managementService.loginController.faceRecognizeCheck,
      data,
      loading: true
    });
  }

  /**
   *  查询人脸授权协议
   */
  @Debounce()
  public faceAgreement(): any {
    return this.netService.send({
      server: managementService.loginController.faceAgreement,
      loading: true
    });
  }

  /**
   *  查询人脸授权协议
   */
  @Debounce()
  public faceRecognizeUrl(data): any {
    return this.netService.send({
      server: managementService.loginController.faceRecognizeUrl,
      data,
      loading: true
    });
  }

  /**
   *  开始考试
   */
  @Debounce()
  public startExam(data): any {
    return this.netService.send({
      server: managementService.loginController.startExam,
      data,
      loading: true
    });
  }

  /**
   *  获取考试试卷
   */
  @Debounce()
  public getExam(data): any {
    return this.netService.send({
      server: managementService.loginController.getExam,
      data,
      loading: true
    });
  }

  /**
   *  提交考试
   */
  @Debounce()
  public submitExam(data): any {
    return this.netService.send({
      server: managementService.loginController.submitExam,
      data,
      loading: true
    });
  }
}
