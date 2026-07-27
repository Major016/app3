package cn.caijiajia.aresplus.application.service.aop;

/**
 * HttpClientApiKey
 *
 * @author shijianpeng
 */
public interface HttpClientApiKey {
    /**
     * 风险调额
     */
    String QUERY_ADJUST_LIMIT_RECORDS = "queryAdjustLimitRecords";
    /**
     * 重试
     */
    String RETRY_HANDLER = "retryHandler";
    /**
     * 查询人脸授权协议
     */
    String GET_FACE_RECOGNIZE_AGREEMENT = "getFaceRecognizeUrl";
    /**
     * 获取人脸识别发起Url
     */
    String GET_FACE_RECOGNIZE_URL = "getFaceRecognizeUrl";
    /**
     * 获取人脸识别结果
     */
    String GET_FACE_RECOGNIZE_RESULT = "getFaceRecognizeResult";
    /**
     * 开始考试
     */
    String START_EXAM = "startExam";
    /**
     * 获取考试试卷
     */
    String GET_EXAM = "getExam";
    /**
     * 提交考试试卷
     */
    String SUBMIT_EXAM = "submitExam";
    /**
     * 线下还款预约相关接口
     */
    String OFFLINE_REPAY = "offlineRepay";
}
