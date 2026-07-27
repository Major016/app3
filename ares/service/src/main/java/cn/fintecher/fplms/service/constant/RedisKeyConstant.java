package cn.fintecher.fplms.service.constant;

/** redis key constant
 * @Author: chenyuhu
 * @Date: 2021/10/8 10:22
 * @Description:
 */
public class RedisKeyConstant {
    private RedisKeyConstant(){}

    public static final String CONSUMER_MSG="CONSUMER_MSG:";

    public static final String PHONE_OUTBOUND_COUNT="ares:phone:outbound:count:";

    /**
     * 失联辅助外呼中间号完整值到虚拟Id的映射。
     */
    public static final String LOST_CONTACT_VIRTUAL_CODE_MAPPING = "ares:slfz:virtual:code:mapping:";

    /**
     * 失联辅助外呼中间号后缀到虚拟Id的映射。
     */
    public static final String LOST_CONTACT_VIRTUAL_NO_MAPPING = "ares:slfz:virtual:no:mapping:";

    /**
     * 线路使用次数
     */
    public static final String PHONE_CIRCUIT_USAGE_NUMBER="ares:phone:circuit:usage:number";

    /**
     * 电话在线路上的使用次数
     */
    public static final String PHONE_ON_CIRCUIT_USAGE_NUMBER="ares:phone:on:circuit:usage:number:";

    /**
     * 线路计算
     */
    public static final String CIRCUIT_USAGE_NUMBER_COUNT="ares:circuit:usage:number:count:";
    /**
     * 还款消息
     */
    public static final String REPAY_RESULT_KEY = "ares:repay:result:";
    /**
     * 接口请求响应数据
     */
    public static final String API_RESULT_KEY = "ares:api:result:";
    /**
     * 案件黑名单
     */
    public static final String BLACK_CASE_KEY = "ares:black:case:";

    /**
     * 案件停催状态拦截Key
     */
    public static final String STOP_COLLECTION_STATUS_KEY = "ares:stopCollectionStatus:case:";
}
