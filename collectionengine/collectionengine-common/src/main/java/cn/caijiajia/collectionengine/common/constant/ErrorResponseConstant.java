package cn.caijiajia.collectionengine.common.constant;

/**
 * @author xiongzixuan.
 * @date 2021/4/28.
 */
public interface ErrorResponseConstant {

    public static final Integer CUST_INFO_NOT_EXIST_CODE=10006;
    public static final String CUST_INFO_NOT_EXIST_MSG="客户信息不存在，customerNo:%s";

    public static final Integer CASE_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_CODE=10009;
    public static final String CASE_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_MSG="分案失败数超过阀值，batchNo:%s";

    Integer COMMON_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_CODE = 10012;
    String COMMON_DECISION_FAIL_TOTAL_BEYOND_THRESHOLD_MSG = "通用业务流失败数超过阀值，batchNo:%s";

    Integer CASE_RECOMMEND_NO_DATA_CODE = 13001001;
    String CASE_RECOMMEND_NO_DATA_MSG = "推荐池中无客户案件推荐！";

    Integer CASE_RECOMMEND_OVER_RECOMMEND_LIMIT_CODE = 13001002;
    String CASE_RECOMMEND_OVER_RECOMMEND_LIMIT_MSG = "智能推荐作业已结束，等待系统自动分案！";

    Integer CASE_RECOMMEND_TIME_LIMIT_CODE = 13001003;
    String CASE_RECOMMEND_TIME_LIMIT_MSG = "案件池中案件处理间隔时间过短，请等待{VALUE}分钟后获取！";

    Integer CASE_RECOMMEND_BUSY_CODE = 13001004;
    String CASE_RECOMMEND_BUSY_MSG = "案件池案件繁忙，暂无案件推荐，请等待{VALUE}分钟后获取！";
}
