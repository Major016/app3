package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;


/**
 * Server ip
 *
 * @author shijianpeng
 */
@Service
public class ServerIpService {
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    /**
     * 是否存在服务Ip
     *
     * @param ip ip
     * @return boolean true 是 false 否
     */
    public boolean isExistsServerIp(String ip) {
        Object obj  = jacksonObjectRedisTemplate.opsForValue().get(getServerIpKey(ip));
        if(obj==null){
            return false;
        }
        return true;
    }

    /**
     * 获取服务Ipkey
     * @param ip
     * @return
     */
    public String getServerIpKey(String ip) {

        return Constants.SERVICE_IP_KEY+ip;
    }

}
