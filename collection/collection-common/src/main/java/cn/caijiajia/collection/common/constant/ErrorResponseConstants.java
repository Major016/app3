package cn.caijiajia.collection.common.constant;

/**
 * Collection错误列表 全部12开头5位
 */
public interface ErrorResponseConstants {

    public static final int FILE_UPLOAD_ERROR_CODE = 12001;
    public static final String FILE_UPLOAD_ERROR_MSG = "上传文件处理失败,请稍后重试";
    public static final String FILE_PROCESS_ERROR = "Avaya文件处理异常";

    public static final String FILE_PARSE_ERROR = "data convert error";

    public static final String CONVERT_ERROR = "转换失败";
    public static final int EMPTY_RECORD_CODE = 12002;
    public static final String EMPTY_RECORD_MSG = "录音回调为空";
    public static final int ERROR_RECORD_CODE = 12003;
    public static final String ERROR_RECORD_MSG = "录音信息错误";
    public static final int HAS_NOT_RECORD_CODE = 12004;
    public static final String HAS_NOT_RECORD_MSG = "暂时无录音文件";
    public static final String GET_RECORD_ERROR_MSG = "录音转换失败";
    public static final int COMMON_VALIDATE_ERROR_CODE = 12000;
    public static final int JOB_INTERUPPED_CODE = 12010;
    public static final String JOB_INTERRUPTED_MESSAGE = "job中断";
    public static final int COMMON_ERROR_CODE = 12111;

    public static final int METHOD_NOT_IMPLEMENTATION_CODE = 12112;
    public static final String METHOD_NOT_IMPLEMENTATION_MSG = "方法未实现";

    public static final int CALL_DHB_ERROR_CODE = 12301;
    public static final String CALL_DHB_ERROR_MESSAGE = "贷后邦调用异常";

    public static final int OUT_SOURCE_CHANNEL_NOT_EXIST_CODE = 12302;
    public static final String OUT_SOURCE_CHANNEL_NOT_EXIST_MESSAGE = "无此对应外包渠道:";

    public static final int TABLE_TRANSFER_ERROR_CODE = 12303;
    public static final String TABLE_TRANSFER_ERROR_MESSAGE = "TABLE_TRANSFER_ERROR,table:[%s],info:[%s]";

    public static final int SUB_TASK_ERROR_CODE = 12304;
    public static final String SUB_TASK_ERROR_MESSAGE = "SUB_TASK_ERROR:";

    public static final String COLLECTION_CONTENT_BUILD_ERROR_MESSAGE = "COLLECTION_CONTENT_BUILD_ERROR,data:[%s]";

    public static final int OUT_SOURCE_UPLOAD_ERROR_CODE = 12305;
    public static final String OUT_SOURCE_UPLOAD_ERROR_MESSAGE = "催收外包导入案件失败,outSource:[%s],reason:[%s],info:[%s]";

    // 催收客户信息查询界面异常抛出 start
    public static final int OUT_SOURCE_SEARCH_CUS_INFO_CODE = 12306;
    public static final String OUT_SOURCE_SEARCH_CUS_INFO_MSG = "客户信息查询异常";
    // end

    // sftp服务异常 start
    public static final int UPLOAD_SERVER_ERROR_CODE = 200005;
    public static final String GET_UPLOAD_SESSION_FACTORY_ERROR_MSG = "获取 upload server工厂失败";
    // end

    // sftp下载文件异常 start
    public static final int DOWN_SFTP_ERROR_CODE = 200006;
    public static final String DOWN_SFTP_ERROR_MSG = "下载异常：";
    // end


    // 委外自动化
    public static final int OUT_SOURCE_BATCH_INFO_COUNT_ERROR_CODE = 30001;
    public static final String OUT_SOURCE_BATCH_INFO_COUNT_ERROR_MSG = "查询自动化委外批次发生异常";
    public static final int VERIFY_XML_ERROR_CODE = 200007;
    public static final String VERIFY_XML_ERROR_MESSAGE = "验签失败";

    public static final int DATA_INVALID_CODE = 200008;
    public static final String DATA_INVALID_MESSAGE = "无效数据";

    public static final int LAWYER_LETTER_CREATE_FAIL_CODE = 200009;
    public static final String LAWYER_LETTER_CREATE_FAIL_MSG = "电子律师函创建失败";

    public static final int LAWYER_LETTER_DOWNLOAD_FAIL_CODE = 200010;
    public static final String LAWYER_LETTER_DOWNLOAD_FAIL_MSG = "电子律师函下载失败";

    public static final int QUALITY_INSPECTION_SOURCE_ID_NOT_EQUAL_CODE = 200011;
    public static final String QUALITY_INSPECTION_SOURCE_ID_NOT_EQUAL_MSG = "质检结果主体和质检明细列表中的sourceId不一致";

    public static final int CALL_RECORD_PUSH_QUALITY_INSPECTION_ERROR_CODE = 200012;
    public static final String CALL_RECORD_PUSH_QUALITY_INSPECTION_ERROR_MSG = "录音文件上传至沃泱质检平台异常";

    int REDUCTION_HANDLER_UNKNOWN_ERROR_CODE = 200013;
    String REDUCTION_HANDLER_UNKNOWN_ERROR_MSG = "不是贷后经办，无减免数据";

}
