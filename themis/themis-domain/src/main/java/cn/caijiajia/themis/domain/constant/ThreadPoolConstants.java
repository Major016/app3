package cn.caijiajia.themis.domain.constant;

/**
 * ThreadPoolConstants
 *
 * @author shijianpeng
 */
public interface ThreadPoolConstants {
    /**
     * Themis普通任务线程池，通常执行非核心的任务
     */
    String THEMIS_TASK_EXECUTOR = "themisTaskExecutor";
    /**
     * Themis核心线程池，通常执行较核心的任务，避免资源争抢
     */
    String THEMIS_CORE_EXECUTOR = "themisCoreExecutor";
    /**
     * 资处普通任务线程池，通常执行非核心的任务
     */
    String THEMIS_ASSET_TASK_EXECUTOR = "themisAssetTaskExecutor";
    /**
     * 资处核心线程池，通常执行较核心的任务，避免资源争抢
     */
    String THEMIS_ASSET_CORE_EXECUTOR = "themisAssetCoreExecutor";
    /**
     * 调解核心线程池，通常执行较核心的任务，避免资源争抢
     */
    String THEMIS_MED_CORE_EXECUTOR = "THEMIS_MED_CORE_EXECUTOR";
}
