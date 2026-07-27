package cn.caijiajia.themis.application.utils;

import cn.hutool.core.date.StopWatch;
import lombok.extern.slf4j.Slf4j;

/**
 * TimeCostUtils
 *
 * @author shijianpeng
 */
@Slf4j
public class TimeCostUtils {

    /**
     * wrapperTimeCost
     *
     * @param runnable   runnable
     * @param logMessage logMessage
     * @param key        key
     */
    public static void wrapperTimeCost(Runnable runnable, String logMessage, String key) {
        log.info("{} start,key:{}", logMessage, key);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            runnable.run();
        } finally {
            stopWatch.stop();
            log.info("{} end,key:{},cost:{}", logMessage, key, stopWatch.getTotalTimeMillis());
        }
    }
}
