package cn.fintecher.fplms.service.scheduled;

import cn.caijiajia.framework.global.AppInfo;
import cn.fintecher.fplms.service.service.ServerIpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 获取本机ip
 */
@Slf4j
@EnableScheduling
@Component
public class ServiceIpScheduled {
    @Autowired
    private AppInfo appInfo;

    @Autowired
    private ServerIpService serverIpService;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Scheduled(initialDelay = 0, fixedDelay = 30000)
    public void saveIp(){
        String ip =appInfo.getServerIp();
        log.info("获取本机ip:{}",ip);
        jacksonObjectRedisTemplate.opsForValue().set(serverIpService.getServerIpKey(ip),ip,65, TimeUnit.SECONDS);
    }
}
