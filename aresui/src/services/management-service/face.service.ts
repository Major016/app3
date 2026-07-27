import { managementService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

export class FaceService extends Service {
  @Inject(NetService)
  private netService: NetService;
  /**
   * 查询角色资源
   */
  @Debounce()
  public getFaceRecordList(data, page?) {
    return this.netService.send({
      server: managementService.faceController.getFaceRecordList,
      data,
      append: `record`,
      loading: true
    });
  }

  /**
   * 人脸认证记录
   */
  public getRecordPhoto(data) {
    return this.netService.send({
      server: managementService.faceController.getRecordPhoto,
      loading: true,
      data
    });
  }



}
