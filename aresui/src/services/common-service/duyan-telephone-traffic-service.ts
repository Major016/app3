import { NetService } from "~/utils/net.service";
import { Inject } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";

export class DuyanTelephoneTrafficService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 用户和度言账号关系列表及查询
   */
  public getAllUserList(data, page) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userAgentInfo",
        action: "",
        type: requestType.Post,
      },
      data,
      page,
      loading: true,
      append:
        page && page.pageSize
          ? `getAllUserList?page=${page.pageIndex - 1}&size=${page.pageSize}`
          : `getAllUserList`,
    });
  }

  /**
   * 批量分配
   */
  public batchAllocation(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userAgentInfo",
        action: "batchAllocation",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   *  批量移除
   */
  public batchRemove(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userAgentInfo",
        action: "batchRemove",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   *  移除
   */
  public remove(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userAgentInfo",
        action: "remove",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }

  /**
   *  分配
   */
  public allocation(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "userAgentInfo",
        action: "allocation",
        type: requestType.Post,
      },
      data,
      loading: true,
    });
  }
}
