package cn.fintecher.fplms.service.config;

import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.socket.WebSocketSession;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Auther: xiaqun
 * @Description: socket管理
 * @Date: 10:05 2020/12/24
 */

public class SocketManager {
    private static final Logger log = LoggerFactory.getLogger(SocketManager.class);

    public static void add(String key, WebSocketSession webSocketSession,
                           RedisTemplate<String,Object> jacksonObjectRedisTemplate,String port) {
        log.info("在redis中新添加webSocket连接 {} ", key);
        try {
            Long.parseLong(key);
        }catch (NumberFormatException e){
            e.printStackTrace();
            return;
        }
        DateTime dateTime = DateUtil.endOfDay(new Date());
        WebSocket webSocket = new WebSocket();
        MyBeanUtils.copyProperties(webSocketSession, webSocket);
        Map<String, String> userMap = new HashMap<>();
        userMap.put("isPublish","false");
        userMap.put("onLine","true");

        InetAddress ip4 = null;
        try {
            ip4 = Inet4Address.getLocalHost();
            userMap.put("ip",ip4.getHostAddress());
            userMap.put("port",port);
        } catch (UnknownHostException e) {
            log.error("error", e);
        }

        log.info("建立长链接后，用户信息:{}",userMap);
        if (! jacksonObjectRedisTemplate.hasKey(Constants.USER_NOTICE_REDIS)) {
            jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, key, userMap);
            jacksonObjectRedisTemplate.expireAt(Constants.USER_NOTICE_REDIS, dateTime);
        } else {
            jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, key, userMap);
        }
    }

}
