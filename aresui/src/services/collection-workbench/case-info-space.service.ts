import { workbenchController } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator"
import { Service } from '~/core/service'

export class CaseInfoSpaceService extends Service {
  @Inject(NetService)
  private netService: NetService


  /**
   * 案件信息
   */
  public queryCheckBlackCase(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryCheckBlackCase,
      data,
      loading: true
    })
  }

  /**
   * 案件信息
   */
  public queryCaseDetailInfo(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryCaseDetailInfo,
      data,
      loading: true
    })
  }
  /**
   * 案件信息 - 客户标签
   */
  @Debounce()
  public getCaseTags(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.getCaseTags,
      data
    })
  }
  /**
   * 客户信息
   */
  @Debounce()
  public queryPersonalInfo(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryPersonalInfo,
      data
    })
  }
  /**
   * 客户银行卡信息
   */
  public queryDesensitizationCardList(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryDesensitizationCardList,
      data
    })
  }
  /**
   * 展示银行卡号
   */
  public queryNotDesensitizationCard(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryNotDesensitizationCard,
      data
    })
  }
  /**
   * 查询详细信息
   */
  @Debounce()
  public noSensitive(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.noSensitive,
      data
    })
  }

 /**
  * 查询明文信息
  */
  @Debounce()
  public queryPlainText(data,append) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryPlainText,
      data,
      append,
      loading:true,
    })
  }



  /**
   * 关联订单（全部）
   */
  @Debounce()
  public loanAllList(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.loanAllList,
      data,
      page
    })
  }
  /**
   * 关联订单（入催）
   */
   @Debounce()
   public loanInList(data, page?) {
     return this.netService.send({
       server: workbenchController.caseInfoSpaceController.loanInList,
       data,
       page
     })
   }
  /**
   * 关联订单
   */
  @Debounce()
  public queryLoanInfoList(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryLoanInfoList,
      data,
      page
    })
  }
  /**
   * 还款计划详情
   */
  public stagePlans(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.stagePlans,
      data
    })
  }
  /**
   * app端数据
   */
  @Debounce()
  public queryApp(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryApp,
      data,
      page
    })
  }
  /**
   * 电子律师函
   */
  @Debounce()
  public lawyerLetterList(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.lawyerLetterList,
      data,
      page
    })
  }
  /**
   * 注记
   */
  @Debounce()
  public caseRemark(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.caseRemark,
      data,
      page
    })
  }

  /**
   * 最近案件注记查询
   */
  public queryRecentCaseRemark(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryRecentCaseRemark,
      data
    });
  }

  /**
   * 查询联系人
   */
  @Debounce()
  public personalContacts(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.personalContacts,
      data,
      page
    })
  }

  /**
   * 走策略的联系人
   */
   @Debounce()
  public personalContactsByNumberStrategy(data, page?) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.personalContactsByNumberStrategy,
      data,
      page
    })
  }

  /**
   * 查询红警名单/停催联系人明文电话
   */
  @Debounce()
  public redAndStopDecodeContact(append) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.redAndStopDecodeContact,
      append
    })
  }
  /**
   * 查询手机号码
   */
  @Debounce()
  public decodeContact(append) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.decodeContact,
      append
    })
  }
  /**
   * 征信查询
   */
  @Debounce()
  public credit(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.credit,
      data
    })
  }
  /**
   * 新增电话
   */
  @Debounce()
  public addPersonalContact(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.addPersonalContact,
      data
    })
  }
  /**
   * 新增注记
   */
  @Debounce()
  public addCaseRemark(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.addCaseRemark,
      data
    })
  }
  /**
   * 下一个案件（查询下一个客户号）
   */
  @Debounce()
  public queryNextCaseInfo(data, sort) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryNextCaseInfo,
      data,
      sort
    })
  }
  /**
   * 下一个案件（查询下一个客户号）—— 委外
   */
  @Debounce()
  public queryNextCaseInfoOuter(data, sort) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryNextCaseInfoOuter,
      data,
      sort
    })
  }
  /**
   * 下一个案件（查询下一个客户号）—— 综合查询
   */
  @Debounce()
  public queryNextCaseInfoSynthesize(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryNextCaseInfoSynthesize,
      data
    })
  }
  /**
   * 自定义任务标记
   */
  @Debounce()
  public caseInfoHandWorkCode(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.caseInfoHandWorkCode,
      data
    })
  }

   /**
    * AI剧本状态信息
    */
  public queryAiPlayStatus(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryAiPlayStatus,
      data,
    })
  }
  /**
   * AI剧本列表查询(script截断30字符)
   */
  public queryAiPlayList(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryAiPlayList,
      data,
    })
  }
  /**
   * AI剧本详情查询
   */
  public queryAiPlayDetail(data) {
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryAiPlayDetail,
      data,
      loading:true,
    })
  }
}
