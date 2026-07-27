import { outsourceServeice } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';
import { Service } from "~/core/service";

export class OutsourceCompanyService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 查询外包公司
   */
  @Debounce()
  public getAllOutCompany(data, page) {
    return this.netService.send({
      server: outsourceServeice.OutsourceCompanyController.getAllOutCompany,
      data,
      page
    })
  }

  /**
   * 查询外包公司详情
   */
  @Debounce()
  public viewCompanyDetail(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourceCompanyController.viewCompanyDetail,
      data
    })
  }

  /**
   * 新增外包公司
   */
  @Debounce()
  public addOutSourceCompany(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourceCompanyController.addOutSourceCompany,
      data
    })
  }

  /**
   * 更新外包公司
   */
  @Debounce()
  public updateOutSourceCompany(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourceCompanyController.updateOutSourceCompany,
      data
    })
  }

  /**
   * 删除外包公司
   */
  @Debounce()
  public deleteCompany(data) {
    return this.netService.send({
      server: outsourceServeice.OutsourceCompanyController.deleteCompany,
      data
    })
  }
}