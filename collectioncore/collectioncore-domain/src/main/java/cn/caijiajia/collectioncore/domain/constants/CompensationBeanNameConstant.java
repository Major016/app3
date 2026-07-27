package cn.caijiajia.collectioncore.domain.constants;

/**
 * @author sukailiang.
 * @date 2022/04/13.
 */
public class CompensationBeanNameConstant {

    //推送录音质检补偿
    public static final String PUSH_QUALITY_ORDER_SERVICE = "pushQualityOrderCompensationServiceImpl";

    //推送文本质检补偿
    public static final String PUSH_TEXT_SERVICE = "pushTextCompensationServiceImpl";

    //上传部门补偿
    public static final String UPLOAD_ORG_SERVICE = "uploadOrgCompensationServiceImpl";

    //上传人员补偿
    public static final String UPLOAD_STAFF_SERVICE = "uploadStaffCompensationServiceImpl";

    //短信归并补偿
    public static final String MERGE_SMS_SERVICE = "mergeSmsCompensationServiceImpl";

    //微信归并补偿
    public static final String MERGE_WECHAT_SERVICE = "mergeWechatCompensationServiceImpl";
    //ASR结果补偿
    public static final String ASR_RESULT_COMPENSATION_SERVICE = "cycleAsrCompensateServiceImpl";
    //质检结果补偿
    public static final String QUALITY_RESULT_COMPENSATION_SERVICE = "cycleQualityResultCompensateServiceImpl";

    //推送录音质检动作补偿
    public static final String PUSH_RECORD_COMPENSATION_SERVICE = "pushRecordCheckCompensationServiceImpl";

    //推送文本质检动作补偿
    public static final String PUSH_TEXT_COMPENSATION_SERVICE = "pushTextCheckCompensationServiceImpl";

}
