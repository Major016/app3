import { workbenchController } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

export class UserSupplement extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 根据案件查询用户上传列表
   */
  @Debounce()
  public userSupplementList(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.userSupplementList,
      data,
      loading: true,
    });
  }

  /**
   * 获取事项类型
   */
  public queryListByParentParamCode({ loading = true, ...data}: any = {}) {
    return this.netService.send({
      server:
        workbenchController.userUploadController.queryListByParentParamCode,
      data,
      loading,
    });
  }

  /**
   * 根据流水号查询用户上传资料详情
   */
  public querySupplementInfo(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.querySupplementInfo,
      data,
      loading: true,
    });
  }

  /**
   * 查询影像信息
   */
  public queryImgBase64ByImgId(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.queryImgBase64ByImgId,
      data,
      loading: true,
    });
  }

  /**
   * 删除影像信息
   */
  public updateImgStatus(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.updateImgStatus,
      data,
      loading: true,
    });
  }

  /**
   * 更新文本信息
   */
  public updateSupplementData(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.updateSupplementData,
      data,
      loading: true,
    });
  }

  /**
   * 发送用户通知
   */
  public userSupplementSend(data) {
    return this.netService.send({
      server: workbenchController.userUploadController.userSupplementSend,
      data,
      loading: true,
    });
  }
}
