package cn.caijiajia.aresjob.configuration;

import lombok.Data;

/**
 * @author xiongzixuan.
 * @date 2021/4/30.
 * 注意：这个类只是为了同步依赖collectionengine应用的confplus配置,除了bizKey字段以外，其他慎用！！！
 */
@Data
public class CaseDecisionConfig {

    /**
     * 线程数
     */
    private Integer threadNum=20;


    /**
     * 分案的分页数
     */
    private Integer caseNum=1000;

    /**
     * 分案的重试次数
     */
    private Integer tryNum=5;

    /**
     * 分案的业务流key
     */
    private String bizKey;

    /**
     * 分案的业务流空跑key
     */
    private String bizEmptyKey;

    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval=2000;

    /**
     * 分案失败阀值
     */
    private Integer caseDecisionFailThreshold=100;

    /**
     * running状态重启时间阈值,300000ms = 5min
     */
    private Long runningRestartTimingThreshold = 300000L;

    /**
     *模型切换时间阈值
     */
    private String modelScoreToggleTimeThreshold = "08:00:00";

    /**
     *轮训出催和标签模型状态时间阈值，该时间一定小于标签模型产出时间
     */
    private String loopTimeThreshold = "04:00:00";

    /**
     *轮训时间间隔单位：ms
     */
    private Integer loopSleepInterval = 20000;

}
