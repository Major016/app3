package cn.caijiajia.collectionchannel.infrastructure.constant;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RedisConstant
 *
 * @description: redis常量
 */
public interface RedisConstant {
    public static final String REDIS_KEY_PREFIX = "collectionchannel:";
    /**
     * BPO文件上传锁
     */
    String BPO_FILE_UPLOAD_LOCK = REDIS_KEY_PREFIX + "BPO_FILE_UPLOAD:";
}
