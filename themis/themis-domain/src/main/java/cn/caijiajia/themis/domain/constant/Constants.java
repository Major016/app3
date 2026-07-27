package cn.caijiajia.themis.domain.constant;

/**
 * 常量
 *
 * @author shijianpeng
 */
public interface Constants {
    /**
     * 法诉系统
     */
    String THEMIS = "THEMIS";
    /**
     * X_THEMIS_TOKEN
     */
    String X_THEMIS_TOKEN = "x-themis-token";
    /**
     * X_THEMIS_ID
     */
    String X_THEMIS_ID = "x-themis-id";
    /**
     * 批次号
     */
    String BATCH_NO = "batchNo";
    /**
     * 001
     */
    String OO_1 = "001";
    /**
     * 冒号
     */
    String COLON_EN = ":";
    /**
     * 分号
     */
    String SEMICOLON_EN = ";";
    /**
     * 逗号
     */
    String COMMA_EN = ",";
    /**
     * 顿号
     */
    String PAUSE_CN = "、";
    /**
     * 单引号
     */
    String SINGLE_QUOTATION_EN = "'";
    /**
     * 斜杠
     */
    String SEPARATOR = "/";
    /**
     * 等于
     */
    String EQUAL = "=";
    /**
     * huanbei
     */
    String HUAN_BEI = "huanbei";
    /**
     * 小数点
     */
    String POINT = ".";
    /**
     * 单引号
     */
    String SINGLE_QUOTA = "'";
    /**
     * 横线符号
     */
    String LINE = "-";
    /**
     * 下划线
     */
    String UNDERLINE = "_";
    /**
     * %
     */
    String LIKE = "%";
    /**
     * 0
     */
    String ZERO_STR = "0";
    /**
     * system
     */
    String SYSTEM = "system";
    /**
     * system_id
     */
    Long SYSTEM_ID = 0L;
    /**
     * unknown
     */
    String UN_KNOWN = "unknown";
    /**
     * jpeg
     */
    String JPEG = ".jpeg";
    /**
     * docx
     */
    String DOCX = ".docx";
    /**
     * ZIP
     */
    String ZIP = ".zip";

    // 新时间格式
    /**
     * uuuuMMdd
     */
    String UUUUMMDD = "uuuuMMdd";
    String UUUU_MM_DD = "uuuu-MM-dd";
    String UUUUMMDDHHMMSS = "uuuuMMddHHmmss";
    String UUUU_MM_DD_HH_MM_SS = "uuuu-MM-dd HH:mm:ss";
    String UUUU_MM_DD_HH_MM_SS_SS = "uuuu-MM-dd HH:mm:ss.SSS";
    // 新时间格式
    /**
     * yyyyMMdd
     */
    String YYYYMMDD = "yyyyMMdd";
    String YYYY_MM_DD = "yyyy-MM-dd";
    String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    String YYYY_MM_DD_HH_MM_SS_SS = "yyyy-MM-dd HH:mm:ss.SSS";

    // SFTP相关
    /**
     * ZIP加密密码字典
     */
    String PWD_CODE = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789~!@#$%^-+";
    /**
     * 法诉案件临时路径
     */
    String TMP_LAW_CASE_FOLDER = "/tmp/themis/law/case/";
    /**
     * 法诉证据材料临时路径
     */
    String TMP_LAW_EVIDENCE_FOLDER = "/tmp/themis/law/evidence/";
    /**
     * 法诉证据材料Oss路径
     */
    String LAW_EVIDENCE_OSS_FOLDER = "law/evidence/";
    /**
     * 资处案件临时路径
     */
    String TMP_ASSET_CASE_FOLDER = "/tmp/themis/asset/case/";
    /**
     * 资处证据材料临时路径
     */
    String TMP_ASSET_EVIDENCE_FOLDER = "/tmp/themis/asset/evidence/";
    /**
     * 证据材料细分路径-用户
     */
    String USER_DIM = "USER";
    /**
     * 证据材料细分路径-订单
     */
    String ORDER_DIM= "ORDER";

    // 协议合同相关
    /**
     * 协议临时路径
     */
    String TMP_CONTRACT_FOLDER = "/tmp/contract/";
    /**
     * 贷款合同
     */
    String LOAN_NAME = "借款类-消费贷款合同";
    String GUARANTEE_NAME = "担保类-委托担保合同";
    String DEFAULT_EMAIL = "xxx@lattebank.com";
    // 协议模板
    /**
     * OSS上协议模板路径（法诉资处公用）
     */
    String OSS_CONTRACT_TEMPLATE_PATH = "template/contract/";
    /**
     * 法诉短信回执模板
     */
    String LAW_CONTRACT_SMS_NAME = "DEBT_TO_SMS_RECEIPT_CONTRACT.docx";
    /**
     * 法诉债转协议模板
     */
    String LAW_CONTRACT_DEBT_NAME = "DEBT_FOR_DEBT_CONTRACT.docx";
    /**
     * 资处短信回执模板
     */
    String ASSET_CONTRACT_SMS_NAME = "ASSET_DEBT_TO_SMS_RECEIPT_CONTRACT.docx";
    /**
     * 资处债转协议模板-主
     */
    String ASSET_MAIN_CONTRACT_DEBT_NAME = "ASSET_MAIN_DEBT_FOR_DEBT_CONTRACT.docx";
    /**
     * 资处债转协议模板-附件
     */
    String ASSET_SUB_CONTRACT_DEBT_NAME = "ASSET_SUB_DEBT_FOR_DEBT_CONTRACT.docx";
    // 协议生成
    /**
     * 法诉生成协议Oss路径
     */
    String OSS_CONTRACT_PATH = "law/contract";
    /**
     * 资处生成协议Oss路径
     */
    String ASSET_OSS_CONTRACT_PATH = "asset/contract";
    // 协议生成文件名称模板
    /**
     * 协议文件名称:【批次号】模板类型
     */
    String CONTRACT_FILE_NAME = "【batchNo】contractTypeDesc";
    /**
     * 协议文件名称（拆分）:【批次号】模板类型-拆分序号
     */
    String CONTRACT_MULTIPLE_FILE_NAME = "【batchNo】contractTypeDesc-no";

    /**
     * 案件进展相关
     */
    String CASE_PROGRESS_INIT = "初始化";

    /**
     * 文件上传
     */
    String COMMON_FILE_PATH = "common";


    /**
     * 错误信息最长大小
     */
    Integer MSG_MAX_LENGTH = 500;
    /**
     * 备注最长大小
     */
    Integer REMARK_MAX_LENGTH = 2000;
    /**
     * get
     */
    String GET = "get";

    /**
     * BatchGenerationContext字段数据
     */
    String HISTORY_FLAG = "historyFlag";

    String BATCH_CUSTOM_INFO = "batchCustomInfo";

    /**
     * 渠道信息
     */
    String CHANNEL="channel";
    /**
     * 是否空跑策略
     */
    String IS_EMPTY_RUN = "isEmptyRun";

    /**
     * 默认渠道信息
     */
    String CHANNEL_HUANBEI="HB";

    /**
     * value
     */
    String VALUE="value";

    /**
     * 默认租户code
     */
    String DEFAULT_TENANT_CODE="shuhe";
    /**
     * 是否分配
     */
    String IS_ALLOT="is_allot";
    /**
     * 规则码
     */
    String RULE_CODE="rule_code";
    /**
     * 拒绝code
     */
    String REFUSE_CODE="refuse_code";
    /**
     * 拒绝信息
     */
    String REFUSE_MSG="refuse_msg";
    /**
     * 到期日期
     */
    String EXPIRE_DATE="expire_date";

    /**
     * 订单类型
     */
    String PRODUCT_TYPE="productTypes";

    String FILE_NAME = "调解立案书";
    /**
     * 调解中心名称
     */
    String MEDIATION_DEPT_NAME = "新乡市红旗区万音调解中心";
    /**
     * 调解中心名称
     */
    String MEDIATION_DEPT_NAME_SYTJ = "新乡市红旗区数源调解中心";

    /**
     * 新老案标签:新户、老户重分、老户不重分
     */
    String NEW_FLAG="new_flag";

    /**
     * 是否发送短信
     */
    String SMS_TPL="sms_tpl";

    /**
     * 客群码
     */
    String SAG_COD="sag_cod";

    /**
     * 分配
     */
    String ALLOT_TRUE="true";

    /**
     * 调解文件上传临时目录
     */
    String TMP_MED_FOLDER ="/tmp/mediate/";
    /**
     * 调解文件上传OSS目录
     */
    String OSS_MED_FOLDER ="mediate/";
    /**
     * csv
     */
    String CSV=".csv";

    /**
     *exchange
     */
    String MED_GENERATE_OSS_EXCHANGE="themis.generate.oss.exchange";

    /**
     *exchange-uid
     */
    String MED_GENERATE_UID_EXCHANGE="themis.generate.uid.exchange";
    /**
     * 调解案件查询消息通知
     */
    String MED_CASE_SEARCH_EXCHANGE = "themis.med.case.search.exchange";

    /**
     * 批量生成案件信息未匹配的key
     */
    String THEMIS_ASSET_CASE_INFO_UID_NO_MATCH_KEY = "themis_asset_case_info_uid_no_match";

    /**
     * 资处案件信息导入跳过
     */
    String THEMIS_ASSET_CASE_BREAK_KEY = "themis_asset_case_break";
}
