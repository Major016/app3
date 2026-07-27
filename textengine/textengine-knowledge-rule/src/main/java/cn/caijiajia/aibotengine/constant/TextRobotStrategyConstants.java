package cn.caijiajia.aibotengine.constant;

/**
 * Title: 文本机器人策略常量
 * Description: 文本机器人策略相关常量定义
 * Copyright: 数禾科技 Copyright(c) 2025
 *
 * @author Claude
 */
public class TextRobotStrategyConstants {

    /**
     * 业务主键前缀
     */
    public static final String STRATEGY_CODE_PREFIX = "STRATEGY_";
    public static final String VERSION_CODE_PREFIX = "VERSION_";
    public static final String SCRIPT_CODE_PREFIX = "SCRIPT_";

    /**
     * Redis缓存Key前缀
     */
    public static final String REDIS_KEY_PREFIX = "strategy:scripts:";

    /**
     * Redis轮询位置Key前缀
     */
    public static final String REDIS_POLLING_KEY_PREFIX = "strategy:polling:";

    /**
     * Redis缓存过期时间(秒) - 30分钟
     */
    public static final int REDIS_CACHE_TTL = 1800;

    /**
     * 轮询位置缓存过期时间(秒) - 30分钟
     */
    public static final int POLLING_CACHE_TTL = 1800;

    /**
     * 删除标记
     */
    public static final int DELETED_FLAG_NO = 0;
    public static final int DELETED_FLAG_YES = 1;

    /**
     * 话术内容最大长度
     */
    public static final int SCRIPT_CONTENT_MAX_LENGTH = 5000;

    /**
     * 版本号初始值
     */
    public static final int VERSION_NO_INIT = 1;

    /**
     * 分页默认值
     */
    public static final int DEFAULT_PAGE_NO = 1;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private TextRobotStrategyConstants() {
        // 私有构造函数,防止实例化
    }
}
