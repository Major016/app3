import { templateManagePrivate } from '~/config/server';
import { NetService } from '~/utils/net.service';
import { Inject, Debounce } from '~/core/decorator';

export class PrivateManageTemplateService {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 个人短信模板页面-查询模板列表
   */
  public list(data, page) {
    return this.netService.send({
      server: templateManagePrivate.PrivateManageTemplate.list,
      data,
      page,
    });
  }

  /**
   * 个人短信模板页面-提交个人短信模板申请
   */
  public apply(data) {
    return this.netService.send({
      server: templateManagePrivate.PrivateManageTemplate.apply,
      data,
    });
  }

  /**
   * 个人短信模板页面-新增or修改前查询是否达到限制的次数
   */
  public check(data) {
    return this.netService.send({
      server: templateManagePrivate.PrivateManageTemplate.check,
      data,
    });
  }

  /**
   * 个人短信模板页面-删除个人短信模版
   */
  public delete(data) {
    return this.netService.send({
      server: templateManagePrivate.PrivateManageTemplate.delete,
      data,
    });
  }
}
