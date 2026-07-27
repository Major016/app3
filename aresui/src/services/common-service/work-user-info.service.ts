import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { PromiseService } from '~/utils/request'

export class WorkUserInfoService extends Service {
  @Inject(PromiseService)
  private promiseService: PromiseService

  // 呼入消息发送-前端
  public inboundSendMsg(data) {
    return this.promiseService.send({
      server: {
        service: '',
        controller: "PlcCallRecordController",
        action: "inboundSendMsg",
        type: requestType.Post
      },
      data
    });
  }
}
