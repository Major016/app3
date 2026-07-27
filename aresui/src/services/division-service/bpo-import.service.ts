import { divisionService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service"

export class CaseManager extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 查询案件导入列表
   */
  public fileList(data, page) {
    let params = '';
    // 拼接参数
    for (const key of Object.keys(data)) {
      params += `&${key}=${data[key]}`;
    }
    return this.netService.send({
      server: divisionService.CaseManager.fileList,
      append: `fileList?page=${page.pageIndex}&size=${page.pageSize}` + params,
      page,
    })
  }

  /**
   * 校验文件
   */
   public check(data) {
    return this.netService.send({
      server: divisionService.CaseManager.check,
      data,
    })
  }

  /**
   * 文件上传
   */
   public updateLoad(data) {
    return this.netService.send({
      server: divisionService.CaseManager.updateLoad,
      data,
    })
  }
}
