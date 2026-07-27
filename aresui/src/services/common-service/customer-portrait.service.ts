import { commonService } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service"

export class CustomerPortraitService extends Service {

  @Inject(NetService)
  private netService: NetService

  /**
   * 新增
   */
   @Debounce()
    public add(data, page?) {
        return this.netService.send({
            server: commonService.portraitFeatureConfController.add,
            data, 
            page
        })
    }
   /**
    * 编辑
    */
    @Debounce()
    public update(data, page?) {
        return this.netService.send({
            server: commonService.portraitFeatureConfController.update,
            data, 
            page
        })
    }
    /**
     * 查看画像
     */
     @Debounce()
     public queryPortrait(data) {
         return this.netService.send({
             server: commonService.portraitFeatureConfController.queryPortrait,
             append: `${data.id}`
         })
     }
    /**
     * 状态切换接口
     */
     @Debounce()
     public updateStatus(data, page?) {
         return this.netService.send({
             server: commonService.portraitFeatureConfController.updateStatus,
             data, 
             page
         })
     }
    /**
     * 列表查询接口
     */
    @Debounce()
    public list(data, page, sort?) {
        return this.netService.send({
        server:
        commonService.portraitFeatureConfController.list,
        data,
        page,
        append: (page && page.pageSize) ? `?page=${page.pageIndex - 1}&size=${
            page.pageSize
        }` : `list`,
        sort
        });
    }
    /**
     * 特征类型
     */
      @Debounce()
      public queryFeatureTypeList() {
          return this.netService.send({
              server: commonService.portraitFeatureConfController.queryFeatureTypeList
          })
      }
    /**
     * 用户画像信息查询
     */
       @Debounce()
       public queryPortraitList(data) {
           return this.netService.send({
               server: commonService.portraitFeatureConfController.queryPortraitList,
               data
           })
       }
}

