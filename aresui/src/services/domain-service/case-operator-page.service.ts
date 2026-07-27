import { domainService } from "~/config/server";
import { NetService } from "~/utils/net.service";
import { Inject, Debounce } from "~/core/decorator";
import { Service } from "~/core/service";

import { requestType } from "~/config/enum.config";
import { PromiseService } from '~/utils/request'

export class CaseOperatorPageService extends Service {
  @Inject(NetService)
  private netService: NetService;

  @Inject(PromiseService)
  private promiseService: PromiseService

  // 通知中心回复流水查询
  public replyRecord(data) {
    return this.promiseService.send({
      server: {
        service: '',
        controller: "smsRecord",
        action: "reply/record",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // 调解工作台 - 催收记录 - 通知中心回复流水查询
  public medReplyRecord(data) {
    return this.promiseService.send({
      server: {
        service: '',
        controller: "smsRecord",
        action: "reply/record/medfindCol",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // AI交互式短信信息查询接口
  public getAiSmsRecordList(data) {
    return this.promiseService.send({
      server: {
        service: '',
        controller: "smsRecord",
        action: "getAiSmsRecordList",
        type: requestType.Post
      },
      data,
      loading: true
    });
  }

  // 详情
  public getAiSmsDetail(data) {
    return this.promiseService.send({
      server: {
        service: '',
        controller: "smsRecord",
        action: "getAiSmsDetail",
        type: requestType.Get
      },
      data,
      loading: true
    });
  }

  /**
   * @description: 短信记录查询接口
   */
   public smsRecordResult(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.smsRecordResult,
      data,
      loading: true
    });
  }
  /**
   * @description: 短信记录查询接口
   */
  public medSmsRecordResult(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.medSmsRecordResult,
      data,
      loading: true
    });
  }
  /**
   * @description: 短信记录查询接口
   */
  public colSmsRecordResult(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.colSmsRecordResult,
      data,
      loading: true
    });
  }
  /**
   * @description: 数禾 - 短信/电话停催管理
   */
  public queryStopSmsAndPhone(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryStopSmsAndPhone,
      data: {
        ...data,
        sort: JSON.parse(JSON.stringify(sort.sort))
      },
      page,
      loading: true
    });
  }
  /**
   * @description: 数禾 - 客户停催管理
   */
  public queryStopCase(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryStopCase,
      data: {
        ...data,
        sort: JSON.parse(JSON.stringify(sort.sort))
      },
      page,
      loading: true
    });
  }
  /**
   * @description: 数禾  客户/电话/短信停催/- 客户/电话/短信停催解除
   */
  public casePauseActive(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.stopAndReleaseOperator,
      data,
      loading: true
    });
  }
 /**
  * @description: 停催联系人
  */
 public stopContact(data,append) {
  return this.netService.send({
    server: domainService.caseOperatorPageController.stopContact,
    data,
    append,
    loading: true
  });
}

  /**
   * @description: 数禾 - 联系人停催校验
   */
  public stopPhoneCheck(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.stopPhoneCheck,
      data,
      loading: true
    });
  }
  /**
   * @description: 数禾 - 客户停催解除
   */
  public queryStopList(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryStopList,
      data,
      page,
      loading: true
    });
  }
  /**
   * @description: 数禾 - 停催天数编辑
   */
  public updateStopDays(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.updateStopDays,
      data,
      loading: true
    });
  }
  /**
   * 新增地址
   * @param data
   */
  public addPersonalAddress(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addPersonalAddress,
      data,
      loading: true
    });
  }
  /**
   * 查询外访附件
   */
  public queryVisitAttachment(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryVisitAttachment,
      data: {
        followRecordId: data
      }
    });
  }

  /**
   * 分页查询跟进
   */
  public caseFollowupRecord(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.caseFollowupRecord,
      data,
      page,
      sort
    });
  }
  /**
   * 电话录音查询列表
   */
  public caseTelRecord(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.caseTelRecord,
      data,
      page,
      sort
    });
  }

  /**
   * 增加催收总结
   */
  public addCaseTelRecord(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addCaseTelRecord,
      data
    });
  }
  /**
   * 客户开户信息查询
   */
  public personalBankInfo(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.personalBankInfo,
      data: {
        caseId
      }
    });
  }
  /**
   * 客户联系人信息查询
   */
  @Debounce()
  public personalContacts(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.personalContacts,
      data: {
        caseId
      }
    });
  }
  /**
   * 客户信息查询
   */
  public personalInfo(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.personalInfo,
      data: {
        caseId
      }
    });
  }
  /**
   * 执行页顶部信息
   */
  @Debounce()
  public topInfo(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.topInfo,
      data: {
        caseId: data
      }
    });
  }

  /**
   * 客户房产信息
   */
  public queryPersonalHouse(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryPersonalHouse,
      data: {
        caseId
      }
    });
  }

  /**
   * 客户收支状况查询
   */
  public queryPersonalIncome(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryPersonalIncome,
      data: {
        caseId
      }
    });
  }

  /**
   * 产品信息查询
   */
  public queryProduct(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryProduct,
      data: {
        caseId
      }
    });
  }

  /**
   * 产品信息查询
   */
  public queryCaseInfo(caseId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseInfo,
      data: {
        caseId
      }
    });
  }
  /**
   * 共债信息查询
   */
  public queryDebtCaseInfo(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryDebtCaseInfo,
      data,
      page,
      sort
    });
  }

  /**
   * 案件批注分页查询
   */
  public caseRemark(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.caseRemark,
      data,
      page,
      sort
    });
  }

  /**
   * 添加案件批注
   */
  public addCaseRemark(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addCaseRemark,
      data,
      loading: true
    });
  }

  /**
   * 客户联系人地址信息查询
   */
  public queryPersonalAddress(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryPersonalAddress,
      data,
      page,
      sort
    });
  }

  // 删除地址
  public deletePersonalAddress(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.deletePersonalAddress,
      data,
      loading: true
    });
  }

  /**
   * 增加催收跟进
   */
  public addCaseFollowupRecord(append, data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addCaseFollowupRecord,
      append,
      data,
      loading: true
    });
  }

  /**
   * 查询催收总结
   */
  public findCaseTelRecord(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.findCaseTelRecord,
      data,
      page
    });
  }

  /**
   * 申请历史
   */
  public caseApplyHistory(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.caseApplyHistory,
      data,
      page
    });
  }
  /**
   * 催收执行页面--通讯录--添加联系人
   * @param data
   * @param loading
   */
  @Debounce()
  public addPersonalContact2(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addPersonalContact,
      data,
      loading: true
    });
  }
  @Debounce()
  public addPersonalContact(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addPersonalContact,
      data,
      loading: true
    });
  }
  /**
   * 执行页--新增电话--自催和外包联系人电话等级下拉获取接口
   * @param data
   * @param loading
   */
  @Debounce()
  public getPhoneRankList() {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getPhoneRankList,
      // data,
      loading: true
    });
  }
  /**
   * 催收执行页面--通讯录--删除联系人
   * @param data
   */
  @Debounce()
  public deletePersonalContact(personalId: string) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.deletePersonalContact,
      data: {
        id: personalId
      },
      loading: true
    });
  }

  /**
   * 催收执行页面--行动区--流转历史
   * @param data
   */
  public getAllCaseTurnRecords(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getAllCaseTurnRecords,
      data,
      page
    });
  }

  /**
   * 催收执行页面--发送短信
   * @param data
   * @param loading
   */
  @Debounce()
  public sendSms(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.sendSms,
      data,
    });
  }

  /**
   * 催收执行页面--发送邮件
   * @param data
   * @param loading
   */
  @Debounce()
  public sendMail(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.sendMail,
      data,
      loading: true
    });
  }

  /**
   * 催收执行页面--发送短信--获取短信内容
   * @param data
   * @param loading
   */
  @Debounce()
  public getTemplateContent(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getTemplateContent,
      data
    });
  }
  /**
   * 催收执行页--还款计划
   */
  @Debounce()
  public queryRepaymentPlan(data: any, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryRepaymentPlan,
      data: {
        caseId: data
      },
      page
    });
  }
  /**
   * 催收执行页--附件信息
   */
  @Debounce()
  public queryCaseUploadFile(data: any, page?, sort?) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseUploadFile,
      data: {
        caseId: data
      },
      page,
      sort
    })
  }
  /**
   * 更改风险客户标识
   */
  public modifyRiskFlag(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.modifyRiskFlag,
      data: {
        caseId: data
      },
    });
  }

  /**
   * 外放总结获取联系人信息
   */
  public getPersonalContactInfo(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getPersonalContactInfo,
      data,
    });
  }

  /**
   * 增加法务催收跟进
   */
  public addCaseLegalRecord(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.addCaseLegalRecord,
      data,
    });
  }

  /**
   * 分页查询法务跟进
   */
  public queryCaseLegalRecord(data, page, sort) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseLegalRecord,
      data,
      page,
      sort,
    });
  }

  /**
   * 查询最新的未结案的法催记录
   */
  @Debounce()
  public queryUnClossCaseLegalRecord(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryUnClossCaseLegalRecord,
      data: {
        caseId: data
      }
    })
  }
  /**
   * 通过id查询法催记录
   */
  @Debounce()
  public queryCaseLegalRecordById(data: any) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseLegalRecordById,
      data: {
        id: data
      }
    })
  }
  /**
   * 查询执行立案法院名称去重
   */
  @Debounce()
  public queryExecuteCourtName() {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryExecuteCourtName
    })
  }
  public queryWarehouseChangeRecords(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryWarehouseChangeRecords,
      data,
      page
    });
  }
  /**
   * 单个附件删除
   */
  public deleteCaseUploadFileById(fileId) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.deleteCaseUploadFileById,
      data: {
        fileId
      }
    });
  }

  public caseHistoryTrack(data, page, sort?) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.caseHistoryTrack,
      data,
      page,
      sort
    });
  }

  public updateCaseRemarkTop(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.updateCaseRemarkTop,
      data,
      loading: true
    });
  }
  public queryCaseDetailInfo(caseId) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseDetailInfo,
      data: {
        caseId
      }
    });
  }

  public queryCaseOverdueInfo(caseId) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseOverdueInfo,
      data: {
        caseId
      }
    });
  }

  public queryCaseEntityInfo(caseId) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryCaseEntityInfo,
      data: {
        caseId
      }
    });
  }

  public queryLoanInfo(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryLoanInfo,
      data
    });
  }

  public queryPersonalInfo(caseId) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.queryPersonalInfo,
      data: {
        caseId
      }
    });
  }

  public applyPauseCaseActive(data) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.applyPauseCaseActive,
      data
    });
  }
  /**
   * @description: 数禾 - 短信流水
   */
  public findSmsRecordLog(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.findSmsRecordLog,
      data,
      page
    });
  }

  /**
   * @description: 数禾 - 短信流水
   */
  public findMedSmsRecordLog(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.findMedSmsRecordLog,
      data,
      page
    });
  }


  // 云短信信息查询接口
  public getCloudSmsRecordList(data, pages) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getCloudSmsRecordList,
      data,
      append: `findCloudMobileSmsRecordLog?page=${pages.pageIndex-1}&size=${
        pages.pageSize
      }`,
      loading: true
    });
  }

  // 短信流水--工作手机
  public getMobileSmsRecordList(data, pages) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getMobileSmsRecordList,
      data,
      append: `result?page=${pages.pageIndex-1}&size=${
        pages.pageSize
      }`,
      loading: true
    });
  }

  // 调解记录-短信记录-工作手机（催收案件查询调解记录）
  public  getColFindMedSmsRecordList(data, pages) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getColFindMedSmsRecordList,
      data,
      append: `colFindMed?page=${pages.pageIndex-1}&size=${
        pages.pageSize
      }`,
      loading: true
    });
  }

  // 催收记录-短信记录-工作手机（调解记录查询催收案件）
  public  getMedFindColSmsRecordList(data, pages) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getMedFindColSmsRecordList,
      data,
      append: `medFindCol?page=${pages.pageIndex-1}&size=${
        pages.pageSize
      }`,
      loading: true
    });
  }

  /**
   * 调解 催收记录 云短信
   * @param data
   * @param pages
   * @returns
   */
  public getCloudMobileSmsRecordByMed(data, pages) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.getCloudMobileSmsRecordByMed,
      data,
      append: `findCloudMobileSmsRecordByMed?page=${pages.pageIndex-1}&size=${
        pages.pageSize
      }`,
      loading: true
    });
  }


  /**
   * @description: 数禾 - 短信流水
   */
  public findColSmsRecordLog(data, page) {
    return this.netService.send({
      server: domainService.caseOperatorPageController.findColSmsRecordLog,
      data,
      page
    });
  }
}
