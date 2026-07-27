package cn.caijiajia.collectionmeasure.domain.constant;

/**
 * 常量
 *
 * @author shijianpeng
 */
public interface Constants {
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
     * A
     */
    String A = "A";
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
     * 奖惩模板oss目录
     */
    String FOLDER_NAME = "collectionmeasure/behavior";

    /**
     * 单价oss目录
     */
    String PRICE_NAME = "collectionmeasure/price";

    /**
     * 奖励扣罚处理类型：业务线为贷后
     */
    String JLKFCLLX = "jlkfcllx";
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
     * 公式指标的表达式长度限制
     */
    int INDEX_EXP_STR_LENGTH_LIMIT = 500;
    /**
     * %
     */
    String LIKE = "%";
    /**
     * VALUE 占位
     */
    String VALUE_PLACEHOLDER = "{value}";
    /**
     * 0
     */
    String ZERO_STR = "0";

    /**
     * system
     */
    String SYSTEM = "system";

    /**
     * ~
     */
    String BREAK_LINE="~";

    int ZERO=0;

    int ONE=1;

    int TWO=2;

    String YUAN="元";

    /**
     * 编码自动生成源码
     */
    String genCodeCharacters = "abcdefghijklmnopqrstuvwxyz_";
    /**
     * 全部
     */
    String ALL = "ALL";

    String AND = "&";

    /**
     * 左括号 中文字符
     */
    String LEFT_BRACKET = "【";
    /**
     * 右括号 中文字符
     */
    String RIGHT_BRACKET = "】";

    /**
     * 空格
     */
    String SPACE = " ";

    /**
     * 失败
     */
    String FAILED = "FAILED";

    String STATUS_3 = "03";

    String STATUS_4 = "04";

    String DIMENSION_TYPE = "POSTLOAN";
    String SETTLE_AMOUNT = "SETTLE_AMOUNT";

    String BIZ_SCENE = "bizScene";

    String SCENE = "scene";

    String BR_LABEL= "<br>";

    String STATEMENT_ACCOUNT = "statementAccount";

    String FINAL_STATEMENT_ACCOUNT = "finalStatementAccount";

    String FAIL_REASON = "执行日小于实际绩效日！";

    String FILL_IN_EMPTY_VALUE = "0.00";
    /**
     * 15
     */
    Integer FIFTEEN = 15;
    Integer SIXTEEN = 16;
    String SHEET_NAME = "Sheet1";

    String TRUE = "true";

    String FALSE = "false";
    /**
     * 固定
     */
    String FIX = "FIX";
    /**
     * BPM获取url链接的固定参数
     */
    String BPM_COMMAND = "shuhegroup.processInstId.url.mobile";

    String BPM_TITLE_NAME_SUFFIX = "对账流程审批";

    String POST_LOAN = "postLoan";
}
