import { workbenchController, mediationWorkbenchController } from '~/config/server'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from "~/core/decorator"
import { Service } from '~/core/service'

export class MediationWorkbenchService extends Service {
  @Inject(NetService)
  private netService: NetService

  /**
   * 新增电话流水
   */
  public addCaseLegalRecord(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.addCaseLegalRecord,
      data
    })
  }

  /**
   * 外呼拨号次数
   */
  public callTimes(data) {
    return this.netService.send({
      server: mediationWorkbenchController.mediationWorkbench.callTimes,
      data,
      timeout: 3000,
      timeoutFuseSwitch: true,
    })
  }

  public getVirtualCodeForNoAnswerForCallIn(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getVirtualCodeForNoAnswerForCallIn,
      data
    })
  }

  /**
   * 外呼拨号次数
   */
  public getVirtualCodeForNoAnswer(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getVirtualCodeForNoAnswer,
      data
    })
  }

  /**
   * 判断呼入客户号案件是否为入催状态
   */
  public getCaseStatus(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getCaseStatus,
      data
    })
  }

  /**
   * 判断是否呼入转接
   */
  public customersystem(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.customersystem,
      data
    })
  }

  /**
   * 呼叫次数计数
   */
  public counting(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.counting,
      data
    })
  }

  /**
   * 获取催收转客服路由号
   */
  public getCollectionToCsRouteNo(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getCollectionToCsRouteNo,
      data
    })
  }

  /**
   * 获取话务路由
   */
  public getAllRouteNo(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getAllRouteNo,
      data
    })
  }

  /**
   * 获取录音文件
   */
  public getCallRecordFile(id) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getCallRecordFile,
      append: id
    })
  }

  /**
   * 记录未处理拨打为已处理状态
   */
  public dealRecallWithoutCaseNumber(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.dealRecallWithoutCaseNumber,
      data
    })
  }

  /**
   * 客户联系人外呼
   */
  public saveCallRecordNumber(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.historyCallTimes,
      data,
      timeout: 3000,
      timeoutFuseSwitch: true,
    })
  }

  /**
   * 历史客户外呼流水
   */
   public addCaseLegalRecordHistory(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.saveCallRecord,
      data
    })
  }
  /**
   * 新增AI电话流水
   */
  public saveAiCallRecord(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.saveAiCallRecord,
      data
    })
  }
  /**
   * 获取AI文本数据-asr
   */
  public queryAiAsrTextResult(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.queryAiAsrTextResult,
      data
    })
  }
  /**
   * 实时坐席辅助创建会话
   */
   public createAssistSession(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.createAssistSession,
      data
    })
  }

  /**
   * 刷新ares session
   */
  public refreshAresSession(data?) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.refreshAresSession,
      data,
    })
  }

  /**
   * 获取关联案件列表
   */
  public queryRelationCaseList(data) {
    return this.netService.send({
      server: mediationWorkbenchController.mediationWorkbench.queryRelationCaseList,
      data
    })
  }

  /**
   * 对接闪信
   */
  public sendFlashLetter(data) {
    return this.netService.send({
      server: mediationWorkbenchController.mediationWorkbench.sendFlashLetter,
      data
    })
  }

}
