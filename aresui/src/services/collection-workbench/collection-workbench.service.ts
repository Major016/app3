import { workbenchController } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

export class CollectionWorkbenchService extends Service {
  @Inject(NetService)
  private netService: NetService;

  /**
   * 新增电话流水
   */
  public addCaseLegalRecord(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.addCaseLegalRecord,
      data
    });
  }

  /**
   * 外呼拨号次数
   */
  public callTimes(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.callTimes,
      data,
      timeout: 3000,
      timeoutFuseSwitch: true
    });
  }

  public getVirtualCodeForNoAnswerForCallIn(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController
          .getVirtualCodeForNoAnswerForCallIn,
      data
    });
  }

  /**
   * 外呼拨号次数
   */
  public getVirtualCodeForNoAnswer(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController
          .getVirtualCodeForNoAnswer,
      data
    });
  }

  /**
   * 判断呼入客户号案件是否为入催状态
   */
  public getCaseStatus(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getCaseStatus,
      data
    });
  }

  /**
   * 判断是否呼入转接
   */
  public customersystem(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.customersystem,
      data
    });
  }

  /**
   * 呼叫次数计数
   */
  public counting(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.counting,
      data
    });
  }

  /**
   * 获取催收转客服路由号
   */
  public getCollectionToCsRouteNo(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController
          .getCollectionToCsRouteNo,
      data
    });
  }

  /**
   * 获取话务路由
   */
  public getAllRouteNo(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getAllRouteNo,
      data
    });
  }

  /**
   * 获取录音文件
   */
  public getCallRecordFile(id) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.getCallRecordFile,
      append: id
    });
  }

  /**
   * 记录未处理拨打为已处理状态
   */
  public dealRecallWithoutCaseNumber(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController
          .dealRecallWithoutCaseNumber,
      data
    });
  }

  /**
   * 客户联系人外呼
   */
  public saveCallRecordNumber(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.historyCallTimes,
      data,
      timeout: 3000,
      timeoutFuseSwitch: true
    });
  }

  /**
   * 历史客户外呼流水
   */
  public addCaseLegalRecordHistory(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.saveCallRecord,
      data
    });
  }
  /**
   * 新增AI电话流水
   */
  public saveAiCallRecord(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.saveAiCallRecord,
      data
    });
  }
  /**
   * 获取AI文本数据-asr
   */
  public queryAiAsrTextResult(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.queryAiAsrTextResult,
      data
    });
  }
  /**
   * 实时坐席辅助创建会话
   */
  public createAssistSession(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.createAssistSession,
      data
    });
  }

  /**
   * 刷新ares session
   */
  public refreshAresSession(data?) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.refreshAresSession,
      data
    });
  }

  /**
   * 对接闪信
   */
  public sendFlashLetter(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.sendFlashLetter,
      data
    });
  }

  /**
   * 记录同屏辅助流水
   */
  public createScreenData(data) {
    return this.netService.send({
      server:
        workbenchController.collectionWorkbenchController.createScreenData,
      data
    });
  }
  /**
   * 记录同屏辅助流水
   */
  public screenDataList(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.screenDataList,
      data,
      loading: true
    });
  }

  // 相似度查询
  public similarityList(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.similarityList,
      data,
    });
  }


  // 相似度查询--图片版本
  public similarityListFile(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.similarityListFile,
      data,
      loading: true
    });
  }
  // 相似度照片查看
  public getFileBySimilarityId(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.getFileBySimilarityId,
      append: data.similarityId,
      data,
      loading: true
    });
  }
  // 相似度照片查看
  public commonDownloadForBase64(data) {
    return this.netService.send({
      server: workbenchController.collectionWorkbenchController.commonDownloadForBase64,
      data,
      loading: true
    });
  }
}
