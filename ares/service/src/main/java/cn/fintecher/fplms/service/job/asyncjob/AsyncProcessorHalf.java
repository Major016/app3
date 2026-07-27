package cn.fintecher.fplms.service.job.asyncjob;

import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

public class AsyncProcessorHalf {
    private static final Logger LOGGER = LoggerFactory.getLogger(AsyncProcessorHalf.class);

    /**
     * 默认最大并发数<br>
     */
    private static final int DEFAULT_MAX_CONCURRENT = Runtime.getRuntime().availableProcessors();

    /**
     * 线程池名称格式
     */
    private static final String THREAD_POOL_NAME = "AsyncProcessorHalf-%d";

    /**
     * 线程工厂名称
     */
    private static final ThreadFactory FACTORY = new BasicThreadFactory.Builder().namingPattern(THREAD_POOL_NAME)
            .daemon(true).build();

    /**
     * 默认队列大小
     */
    private static final int DEFAULT_SIZE = 15000;

    /**
     * 默认线程存活时间
     */
    private static final long DEFAULT_KEEP_ALIVE = 60L;

    /**
     * Executor
     */
    private static ExecutorService executor;

    /**
     * 执行队列
     */
    private static BlockingQueue<Runnable> executeQueue = new ArrayBlockingQueue<>(DEFAULT_SIZE);

    static {
        // 创建 Executor
        // 此处默认最大值改为处理器数量的 2 倍
        try {
            executor = new ThreadPoolExecutor(DEFAULT_MAX_CONCURRENT, DEFAULT_MAX_CONCURRENT * 2, DEFAULT_KEEP_ALIVE,
                    TimeUnit.SECONDS, executeQueue, FACTORY);

            // 关闭事件的挂钩
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {

                @Override
                public void run() {
                    AsyncProcessorHalf.LOGGER.info("AsyncProcessorHalf shutting down.");

                    executor.shutdown();

                    try {

                        // 等待1秒执行关闭
                        if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                            AsyncProcessorHalf.LOGGER.error("AsyncProcessorHalf shutdown immediately due to wait timeout.");
                            executor.shutdownNow();
                        }
                    } catch (InterruptedException e) {
                        AsyncProcessorHalf.LOGGER.error("AsyncProcessorHalf shutdown interrupted.");
                        executor.shutdownNow();
                    }

                    AsyncProcessorHalf.LOGGER.info("AsyncProcessorHalf shutdown complete.");
                }
            }));
        } catch (Exception e) {
            LOGGER.error("AsyncProcessorHalf init error.{}", e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * 此类型无法实例化
     */
    private AsyncProcessorHalf() {
    }

    /**
     * 执行任务，不管是否成功<br>
     *
     * @param task
     * @return
     */
    public static boolean executeTask(Runnable task) {

        try {
            executor.execute(task);
        } catch (RejectedExecutionException e) {
            LOGGER.error("Task executing was rejected.", e);
            return false;
        }

        return true;
    }

    /**
     * 提交任务，并可以在稍后获取其执行情况<br>
     * 当提交失败时，会抛出 {@link }
     *
     * @param task
     * @return
     */
    public static <T> Future<T> submitTask(Callable<T> task) {
        return executor.submit(task);
    }

    /**
     * 获取线程池信息
     */
    public static void getExecuteInfo() {
        try {
            LOGGER.info("Half线程池当前队列长度:{},当前活跃线程数:{}",executeQueue.size(),((ThreadPoolExecutor)executor).getActiveCount());
        } catch (Exception e) {
        }
    }
}
