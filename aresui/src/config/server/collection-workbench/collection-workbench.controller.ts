import { requestType } from '~/config/enum.config';
import app from "~/config/app.config";

const SERVICE = ''
const CONTROLLER = 'PlcCallRecordController'

export default {
  /**
   * 检查案件黑名单
   */
   queryCheckBlackCase: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'black/check',
    type: requestType.Post
  },
  /**
   * 新增电话流水
   */
  addCaseLegalRecord: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'addCaseLegalRecord',
    type: requestType.Post
  },
  /**
   * 新增AI电话流水
   */
  saveAiCallRecord: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'saveAiCallRecord',
    type: requestType.Post
  },
  /**
   * 获取AI文本数据-asr
   */
  queryAiAsrTextResult: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'queryAiAsrTextResult',
    type: requestType.Get
  },
  /**
   * 外呼拨号次数
   */
  callTimes: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'saveCallRecordNumber',
    type: requestType.Post
  },
  /**
   * history客户联系人外呼
   */
  historyCallTimes: {
    service: SERVICE,
    controller: 'amqueHistoryController',
    action: 'saveCallRecordNumber',
    type: requestType.Post
  },
  /**
   * 回拨拨号次数
   */
  getVirtualCodeForNoAnswerForCallIn: {
    service: SERVICE,
    controller: 'call',
    action: 'noAnswer/getVirtualCode',
    type: requestType.Post
  },
  /**
   * 外呼拨号次数
   */
  getVirtualCodeForNoAnswer: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getVirtualCodeForNoAnswer',
    type: requestType.Post
  },
  /**
   * 判断呼入客户号案件是否为入催状态
   */
  getCaseStatus: {
    service: SERVICE,
    controller: 'telCaseManageController',
    action: 'queryCaseNumber',
    type: requestType.Get
  },

  /**
   * 判断是否呼入转接
   */
  customersystem: {
    service: SERVICE,
    controller: 'telCaseManageController',
    action: 'customersystem/callIn/routeNo',
    type: requestType.Get
  },

  /**
   * 呼叫次数计数
   */
  counting: {
    service: SERVICE,
    controller: 'phone',
    action: 'event',
    type: requestType.Post
  },

  /**
   * 获取催收转客服路由号
   */
  getCollectionToCsRouteNo: {
    service: SERVICE,
    controller: 'telCaseManageController',
    action: 'collectiontocs/routeNo',
    type: requestType.Get
  },
  /**
   * 获取话务路由
   */
  getAllRouteNo: {
    service: SERVICE,
    controller: 'telCaseManageController',
    action: 'collectiontocs/getAllRouteNo',
    type: requestType.Get,
  },
  /**
   * 获取录音文件
   */
  getCallRecordFile: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'getCallRecordFile',
    type: requestType.Get
  },
  /**
   * 记录未处理拨打为已处理状态
   */
  dealRecallWithoutCaseNumber: {
    service: SERVICE,
    controller: 'call',
    action: 'noAnswer/dealRecallWithoutCaseNumber',
    type: requestType.Post
  },
  /**
   * 历史客户外呼流水
   */
  saveCallRecord: {
    service: SERVICE,
    controller: 'amqueHistoryController',
    action: 'saveCallRecord',
    type: requestType.Post
  },
  /**
   * 实时坐席辅助创建会话
   */
   createAssistSession: {
    service: SERVICE,
    controller: 'loginController',
    action: 'createAssistSession',
    type: requestType.Post
  },
  /**
   * 刷新ares session
   */
  refreshAresSession: {
    service: SERVICE,
    controller: 'loginController',
    action: 'refreshSession',
    type: requestType.Post,
  },
  /**
   * 对接闪信
   */
  sendFlashLetter: {
    service: SERVICE,
    controller: 'smsTemplate',
    action: 'sendFlashLetter',
    type: requestType.Post
  },
  /**
   * 记录同屏辅助流水
   */
   createScreenData: {
    service: SERVICE,
    controller: 'case/screen/assist/record',
    action: 'create',
    type: requestType.Post
  },
  /**
   * 获取同屏辅助流水
   */
   screenDataList: {
    service: SERVICE,
    controller: 'case/screen/assist/record',
    action: 'list',
    type: requestType.Post
  },
  /**
   *
   * AI查验图片相似度
   */
  similarityList: {
    service: SERVICE,
    controller: 'aiModel/view',
    action: 'similarity',
    type: requestType.Post
  },
  /**
   *
   * AI查验图片相似度
   */
   similarityListFile: {
    service: SERVICE,
    controller: 'aiModel/view',
    action: 'similarity/file',
    type: requestType.Post
  },
  /**
   *
   * 查看图片相似度
   */
   getFileBySimilarityId: {
    service: SERVICE,
    controller: 'uploadFileController',
    action: 'getFileBySimilarityId',
    type: requestType.Get
  },
  /**
   *
   * base64图片查看
   */
   commonDownloadForBase64: {
    service: SERVICE,
    controller: 'uploadFileController',
    action: 'commonDownloadForBase64',
    type: requestType.Get
  },
}
