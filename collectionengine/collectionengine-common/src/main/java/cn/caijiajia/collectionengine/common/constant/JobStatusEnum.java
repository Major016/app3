package cn.caijiajia.collectionengine.common.constant;

/**
 * @author xiongzixuan.
 * @date 2021/4/23.
 */
public enum JobStatusEnum {
    /**
     * 初始化
     */
    CREATED,
    /**
     * 执行中
     */
    RUNNING,
    /**
     * 暂停
     */
    PAUSED,

    /**
     * 完成
     */
    DONE;


    JobStatusEnum() {
    }
}
