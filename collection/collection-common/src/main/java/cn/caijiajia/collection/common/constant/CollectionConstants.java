package cn.caijiajia.collection.common.constant;

/**
 *
 */
public class CollectionConstants {

    public  static final String AVAYA_SUCC_CODE="000000";
    public  static final String AVAYA_FAIL_EMPTY_FILE_CODE="E000001";
    public static final String  AVAYA_RETURN_STATUS_CODE="statusCode";
//    public static final String TMP_FOLDER = "/tmp";
    public static final String TMP_AVAYA_FOLDER = "/tmp/avaya";
    public static final String TMP_AVAYA_FILE_FOLDER = "/tmp/avayafile";
    public static final String AVAYA = "avaya";
    public static final String AVAYA_SFTP = "avaya_sftp";
//    public static final String SFTP_AVAYA = "/sftp/avaya";
    public static final String TMP_QI_WOYANG_FOLDER = "/tmp/qi/woyang";
    public static final String TMP_QI_WAV_FOLDER = "/tmp/qi/wav";



    // 结果文件名称
    public static final String AVAYA_REUSLTFILE_FILE_NAME = "q_pds_2_10_pcs_data.csv";

    // 原始文件名称
    public static final String AVAYA_YCWHORIGINAL_FILE_NAME = "ycwhoriginal.csv";
    public static final String AVAYA_TASK_ORIGINAL_FILE_NAME = "task_original.csv";
    public static final String AVAYA_MANUAL_ORIGINAL_FILE_NAME = "manual_original.csv";
    public static final String AVAYA_AGENT_ORIGINAL_FILE_NAME = "agent_original.csv";

    // 报表文件名称
    public static final String AVAYA_TASK_REPORT_FILE_NAME = "task_report.csv";
    public static final String AVAYA_TASK_AGENT_REPORT_FILE_NAME = "task_agent_report.csv";
    public static final String AVAYA_TASK_STATUS_REPORT_FILE_NAME = "task_status_report.csv";
    public static final String AVAYA_AGENT_WORK_REPORT_FILE_NAME = "agent_work_report.csv";
    public static final String AVAYA_AGENT_WORK_DAY_REPORT_FILE_NAME = "agent_work_day_report.csv";
    public static final String AVAYA_AGENT_WORK_HOUR_REPORT_FILE_NAME = "agent_work_hour_report.csv";

    public static  final String SIMPLE_FORMAT_DATETIME="yyyy-MM-dd HH:mm:ss";
    public static  final String SIMPLE_FORMAT_DATE="yyyy-MM-dd";

    public static final int DEFAULT_PAGE_SIZE = 100;


    // 兴业音频文件打包配置
    public static final String XINGYE_FOLDER = "/tmp/xingye";
    public static final String XINGYE_PACK_KEY = "xingye_";

    // ayava文件下载
    public static final String AVAYA_RECORD_DOWN = "avaya_record_down_";

    // ayava文件清理
    public static final String AVAYA_RECORD_DEL = "avaya_record_del_";

    // avaya文件解析
    public static final String AVAYA_FILE_PARSER = "avaya_file_parser_";

    // ayava文件同步
    public static final String AVAYA_RECORD_SYNC = "avaya_record_sync_";

    // 催记数据同步 start
    public static final String TMP_CUIJI_FILE_FOLDER = "/tmp/cuiji";
    public static final String TMP_AVAYA_SFTP_FILE_2_s3_FOLDER = "/tmp/avayasftp2s3";
    public static final String TMP_CUIJI_AUDIO_FILE_FOLDER = "/tmp/cuijiaudio";
    public static final String CUIJI_AUDIO_FILE = "cuiji";
    public static  final String CUIJI_FORMAT_DATETIME="yyyy/MM/dd HH:mm";
    // 催记数据同步 end

    public static final String TENCENT_OUTSOURCE_FOLDER = "/tmp/tencent/outsource";
    public static final String TENCENT = "tencent";
    public static final String TENCENT_UPLOADDATAFILE_LOCK = "collection.tencent.UploadDataFile.lock";
    public static final String TENCENT_DESCRIBETASKSTATUS_LOCK = "collection.tencent.DescribeTaskStatus.lock";
    public static final String TENCENT_REPORT_FOLDER = "/tmp/tencent/report";
    public static final String TENCENT_RECORD_FOLDER = "/tmp/tencent/record";
    public static final String TENCENT_DIALOGUE_FOLDER = "/tmp/tencent/dialogue";

    public static final char DELIMITER = ',';
    public static final String FILE_PATH_DELIMITER = "/";
    public static final String FILE_PREFIX = "collection_records_";
    public static final Integer MYSQL_QUERY_BATCH_LIMIT = 500;
    public static final Integer MYSQL_INSERT_BATCH_LIMIT = 500;
    public static final Integer RECORD_BATCH_SIZE = 10 * 1000;

    public static final String TMP_ARES_QI_WOYANG_FOLDER = "/tmp/ares/qi/woyang";
    public static final String TMP_ARES_QI_WAV_FOLDER = "/tmp/ares/qi/wav";

    public static final String TMP_WORK_PHONE_QI_WOYANG_FOLDER = "/tmp/workphone/qi/woyang";
    public static final String TMP_WORK_PHONE_QI_WAV_FOLDER = "/tmp/workphone/qi/wav";

    public static final String TMP_WEIWAI_FOLDER ="/tmp/weiwai";

    public static final String TMP_SUPPLIER_FOLDER ="/tmp/supplier";

    public static final String TMP_ASR_FOLDER ="/tmp/asr";

    public static final String TMP_SUPPLIER_FOLDER_OSS ="/tmp/supplieross";

    public static final String TMP_FANWEITUO ="/tmp/fanweituo";

    public static final String DEFAULT_ERROR = "D#999";
    public static final String N = "N";

    public static final String AO_CHUANG = "AO_CHUANG";

    public static final String ORIGINAL = "ORIGINAL";

    public static final String GENESYS = "genesys";

    public static final String DUYAN = "duyan";


    public static final String REMOTE = "REMOTE";

    public static final String LOCAL = "LOCAL";
    public static final String ONE = "1";

    public static final String CODE = "code";

    public static final String VAL = "val";

    public static final String LENGTH = "length";

    public static final String TMP_AIF_FOLDER ="/tmp/supplier";

    public static final String AIF_DATA_JOB_KEY="collection:aifdata:job:lock:";
    public final static String AIF_DATA_JOB="AIF_DATA_JOB";

    public final static String AIF_DATA_DP_TABLE="ads_app_collect_aif_black_production_uid_detail_df";
    /**
     * M0
     */
    public static final String M0 = "M0";
    /**
     * 逗号
     */
    public static final String COMMA_EN = ",";
    /**
     * AIF_DATA_V2_JOB
     */
    public final static String AIF_DATA_V2_JOB="AIF_DATA_V2_JOB";

    /**
     * AIF_DATA_DP_V2_TABLE
     */
    public final static String AIF_DATA_DP_V2_TABLE="ads_app_collect_aif_black_production_uid_detail_v2_df";

    public static final String TMP_BPM_FOLDER ="/tmp/bpm";

    public static final String HECC = "hecc";

    /**
     * 账损减免
     */
    public static final String SHUHE_COMPENSATION = "SHUHE_COMPENSATION";
}
