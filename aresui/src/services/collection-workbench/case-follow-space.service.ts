import { workbenchController } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";
import { requestType } from "~/config/enum.config";
import { PromiseService } from "~/utils/request";

export class CaseFollowSpaceController extends Service {
  @Inject(NetService)
  private netService: NetService;
  @Inject(PromiseService)
  private promiseService: PromiseService;

   /**
    * 案件信息
    */
  public queryCheckBlackCase(data) {
    console.info('queryCheckBlackCase')
    return this.netService.send({
      server: workbenchController.caseInfoSpaceController.queryCheckBlackCase,
      data,
      loading: true
    })
  }

  /**
   * @description: 封卡测试发起
   * @param {*} data
   * @return {*}
   */

  public workPhoneSimSendMsg(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "simSendMsg",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 云手机-封卡测试 话务发起
   * @param {*} data
   * @return {*}
   */
  public cloudPhoneCallSim(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "simCallInfo",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 云手机-封卡测试发起
   * @param {*} data
   * @return {*}
   */
  public cloudPhoneSimSendSms(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "simSendSms",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 模版测试发起
   * @param {*} data
   * @return {*}
   */

  public workPhoneTmpltSendMsg(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "tmpltSendMsg",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 云手机模版测试发起
   * @param {*} data
   * @return {*}
   */
  public cloudPhoneTmpltSendMsg(data) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "tmpltSendMsg",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 模版测试发起记录
   * @return {*}
   */

  public workPhoneTmpltSendList() {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "tmpltSendList",
        type: requestType.Post
      },
      loading: true
    });
  }

  /**
   * @description: 云手机模版测试发起记录
   * @return {*}
   */
  public cloudPhoneTmpltSendList() {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "tmpltSendList",
        type: requestType.Post
      },
      loading: true
    });
  }

  /**
   * @description: 模版测试接收记录
   * @return {*}
   */

  public workPhoneTmpltReceiveList() {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "tmpltReceiveList",
        type: requestType.Get
      },
      loading: true
    });
  }

  /**
   * @description: 云手机模版测试接收记录
   * @return {*}
   */

  public cloudPhoneTmpltReceiveList() {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "tmpltReceiveList",
        type: requestType.Get
      },
      loading: true
    });
  }

  /**
   * @description: 是否封停
   * @return {*}
   */
  public workPhoneIsSuspend() {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "isSuspend",
        type: requestType.Get
      }
    });
  }

  /**
   * @description: 切换SIM卡槽
   * @param {number} targetSimSlot
   * @return {*}
   */
  public changeSimSlot(targetSimSlot: number) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "changeSimSlot",
        type: requestType.Post
      },
      data: { targetSimSlot },
      loading: true
    });
  }

  /**
   * 关机、重启接口
   */
  public workPhoneOperate(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "workPhone",
        action: "operate",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * 关机、重启接口
   */
  public cloudWorkPhoneOperate(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "cloudMobileAccount",
        action: "shutDownOrRestart",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * 工单小眼睛
   */
  public decodeContactMobile(data) {
    return this.netService.send({
      server: {
        service: "",
        controller: "workOrder",
        action: "decodeContactMobile",
        type: requestType.Get
      },
      data
    });
  }

  /**
   * 告知ares当前通话是否已接通
   */
  public isConnected(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.isConnected,
      data
    });
  }

  /**
   * 拉取录音文本接口
   */
  @Debounce()
  public queryAsrTextResult(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.queryAsrTextResult,
      data,
      loading: true
    });
  }

  /**
   * 判断是否是历史查询
   */
  @Debounce()
  public boolChargePath(caseNumber: string) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.boolChargePath,
      append: `boolChargePath?caseNumber=${caseNumber}`
    });
  }

  /**
   * 获取催记补充记录列表
   */
  @Debounce()
  public queryFellowUpRecordRepairList(data: { caseNumber: string }, pages) {
    return this.netService.send({
      server:
        workbenchController.caseFollowSpaceController
          .queryFellowUpRecordRepairList,
      data,
      append: `queryFellowUpRecordRepairList?page=${pages.current - 1}&size=${
        pages.pageSize
      }`
    });
  }

  /**
   * 历史催记
   */
  @Debounce()
  public queryHistory(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.queryHistory,
      data
    });
  }
  /**
   * 历史催记录音
   */
  @Debounce()
  public queryRecord(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.queryRecord,
      data
    });
  }
  /**
   * 总结流水
   */
  @Debounce()
  public querySumming(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.querySumming,
      data,
    });
  }
  /**
   * 调解记录-电话记录
   */
  @Debounce()
  public queryColFindMedSumming(data) {
    return this.netService.send({
      server:
        workbenchController.caseFollowSpaceController.queryColFindMedSumming,
      data,
      loading: true
    });
  }
  /**
   * 行动流水
   */
  @Debounce()
  public queryAction(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.queryAction,
      data
    });
  }
  /**
   * 流转流水
   */
  @Debounce()
  public getCaseTurnHistory(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.getCaseTurnHistory,
      data
    });
  }
  /**
   * 新增总结
   */
  @Debounce(2000)
  public addfollowup(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.addfollowup,
      data,
      loading: true
    });
  }

  /**
   * 更新总结
   */
  @Debounce(2000)
  public updFollowUp(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.updFollowUp,
      data,
      loading: true
    });
  }

  /**
   * 新增总结
   */
  public addfollowupHistory(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.addfollowupHistory,
      data,
      loading: true
    });
  }
  public autoFollowup(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.autoFollowup,
      data
    });
  }
  /**
   * 呼入弹屏总结
   */
  @Debounce(2000)
  public incomingFollowup(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.incomingFollowup,
      data
    });
  }
  public queryAiCallRecord(data) {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.queryAiCallRecord,
      data
    });
  }

  /**
   * 获取ai总结开关
   */
  public queryAiSummarySwitch() {
    return this.netService.send({
      server:
        workbenchController.caseFollowSpaceController.queryAiSummarySwitch,
    });
  }

  public queryOutSourceAiFollowup(data) {
    return this.netService.send({
      server:
        workbenchController.caseFollowSpaceController.queryOutSourceAiFollowup,
      data
    });
  }
  public getConfig() {
    return this.netService.send({
      server: workbenchController.caseFollowSpaceController.getConfig
    });
  }

  /**
   * @description: 获取运营商配置列表
   * @param {'CALL' | 'SMS'} channel
   * @return {*}
   */
  public getCarrierConfigs(channel: 'CALL' | 'SMS') {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone/carrier",
        action: "configs",
        type: requestType.Get
      },
      data: { channel },
      loading: true
    });
  }

  /**
   * @description: 运营商拨打电话
   * @param {{ carrierCode: string }} data
   * @return {*}
   */
  @Debounce()
  public carrierCall(data: { carrierCode: string }) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone/carrier",
        action: "call",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 运营商发送短信
   * @param {{ carrierCode: string; content: string }} data
   * @return {*}
   */
  @Debounce()
  public carrierSms(data: { carrierCode: string; content: string }) {
    return this.promiseService.send({
      server: {
        service: "",
        controller: "workPhone/carrier",
        action: "sms",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }
}
