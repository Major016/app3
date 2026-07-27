package cn.caijiajia.aresjob.controller;

import cn.caijiajia.aresjob.threadpool.ThreadPoolConfig;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tp.starter.core.DtpExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * dtp
 *
 * @ClassName TestDtp
 * @Author liuyafei
 * @Date 2025 /9/22 15:50
 * @Version 1.0
 */
@Slf4j
@RestController
public class TestDtp {

    @Resource
    private ThreadPoolConfig threadPoolConfig;

    /**
     * Tenant batch update uid job.
     */
    @GetMapping("/dtp")
    public void tenantBatchUpdateUidJob() {
        // 向线程池中提交任务
        for (int i = 0; i < 200; i++) {
            log.info("Queued-Tasks: " + threadPoolConfig.getDtpExecutor().getQueueSize()); // 等待执行的任务数
            threadPoolConfig.getDtpExecutor().execute(()->{
                test();
            });
        }

    }


    /**
     * Test.
     */
    public static  void test() {
        log.info("Executing Task " + " by Thread " + Thread.currentThread().getName());
        try {
            Thread.sleep(2000);  // 模拟任务执行
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
