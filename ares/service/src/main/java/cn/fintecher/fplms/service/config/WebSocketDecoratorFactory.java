package cn.fintecher.fplms.service.config;


import cn.fintecher.fplms.common.utils.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.Principal;
import java.util.Map;

/**
 * @Auther: xiaqun
 * @Description: 服务端和客户端在进行握手挥手时会被执行
 * @Date: 10:07 2020/12/24
 */

@Component
public class WebSocketDecoratorFactory implements WebSocketHandlerDecoratorFactory {
    private static final Logger log = LoggerFactory.getLogger(WebSocketDecoratorFactory.class);
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Value("${server.port}")
    private String port;

    @Override
    public WebSocketHandler decorate(WebSocketHandler handler) {
        return new WebSocketHandlerDecorator(handler) {
            @Override
            public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                log.info("新的socket连接  sessionId = {}", session.getId());
                Principal principal = session.getPrincipal();
                log.info("身份信息 = {}", principal);
                if (principal != null) {
                    log.info("key = {} 存入", principal.getName());
                    // 身份校验成功，缓存socket连接
                    SocketManager.add(principal.getName(), session, jacksonObjectRedisTemplate, port);
                }
                super.afterConnectionEstablished(session);
            }

            @Override
            public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
                log.info("socket连接断开  sessionId = {}", session.getId());
                Principal principal = session.getPrincipal();
                if (principal != null) {
                    log.info("socket连接断开  name=={}", principal.getName());
                    // 身份校验成功，移除socket连接
                    InetAddress ip4 = null;
                    try {
                        ip4 = Inet4Address.getLocalHost();
                    } catch (UnknownHostException e) {
                        e.printStackTrace();
                    }
                    log.info("断开链接ip地址:{},userId:{}",ip4.getHostAddress(),principal.getName());
                    Map<String, String> map = (Map<String, String>) jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS,  String.valueOf(principal.getName()));
                    if(map!=null){
                        map.put("onLine","false");
                        jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, String.valueOf(principal.getName()), map);
                    }

                }
                super.afterConnectionClosed(session, closeStatus);
            }
        };
    }
}
