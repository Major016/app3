import { domainService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";

export class ProductService {
  @Inject(NetService)
  private netService: NetService


  /**
   * 首页耐消下拉
   */
  public selectProductList() {
    return this.netService.send({
      server: domainService.productController.selectProductList
    })
  }
  

}
