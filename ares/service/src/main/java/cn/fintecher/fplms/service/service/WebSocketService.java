package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.IpAddressUtil;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.service.enums.MessageSendTypeEnum;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.*;

/**
 * @Author:peishouwen
 * @Desc:
 * @Date:Create in 13:16 2018/7/28
 */
@Service("webSocketService")
public class WebSocketService {
    private static final Logger logger = LoggerFactory.getLogger(WebSocketService.class);

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    @Value("${server.port}")
    private String port;
    @Resource
    private ServerIpService serverIpService;

    /**
     * 发送消息
     *
     * @param userId
     * @param message
     */
    public boolean  sendMessage(Long userId, WebSocketMessage message) {
        try {
            if(MessageType.TASK_NOTICE.equals(message.getMessageType())&&message.getMsgId()!=null){
                return true;
            }
            //判断及时消息的发送时间是否能发送
            if (MessageSendTypeEnum.REAL_TIME.getCode().equals(message.getMessageSendType())&&message.getMsgId()!=null&& MessageType.BUSINESS_NOTICE.equals(message.getMessageType())) {
                try{
                    List<MsgNotice> list = JSON.parseArray(JSON.toJSONString(message.getData()), MsgNotice.class);
                    Date date = new Date();
                    if(list.get(0).getNoticeTime()!=null&&DateUtil.compare(date,list.get(0).getNoticeTime())<0){
                        logger.info("过滤通知时间大于当前时间：{}",message);
                        return false;
                    }

                }catch (Exception e){
                     logger.warn("sendMessage-warn:{}",message,e);
                }
           }


            String messageString = buildMessage(message);
//            WebSocketSession webSocketSession = SocketManager.get(userId.toString(), jacksonObjectRedisTemplate);
//            if (webSocketSession == null) {
//                logger.info("用户webSocketSession找不到,userId:{}", userId);
//                return false;
//            }
            Map<String, String> map = (Map<String, String>) jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS, String.valueOf(userId));
            if (null == map) {
                logger.info("用户ip找不到,userId:{}", userId);
                return false;
            }
            String ip = map.get("ip");
            if (StringUtils.isBlank(ip)) {
                logger.info("用户ip找不到,userId:{}", userId);
                return false;
            }
            String hostIp = IpAddressUtil.getHostAddress();
            if (Objects.equals(hostIp, ip)) {
                logger.info("用户ID[{}],websocket已连接，消息内容[{}]", userId, JSONObject.toJSON(messageString));
                simpMessagingTemplate.convertAndSendToUser(userId.toString(), "/queue/sendMessage", messageString);
                return true;
            }
            if (!serverIpService.isExistsServerIp(ip)) {
                logger.info("server is offline,userId:{},ip:{}", userId, ip);
                return false;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userId", userId);
            jsonObject.put("data", message);
            HttpUtil.doPostJson("http://" + ip + ":" + port + "/ares/api/websocketController/sendMessage",
                    jsonObject.toJSONString());
            logger.info("websocket长连接不在本机{}上,在ip={}上,转发消息", hostIp, ip);
            return true;
        } catch (Exception e) {
            logger.error("发生websocket消息异常：{},消息内容：{}", JSONObject.toJSON(e),JSONObject.toJSON(message));
            return false;
        }
    }

    /**
     * 发送消息
     *
     * @param userId
     * @param message
     */
    public void sendMessageScheduled(Long userId, WebSocketMessage message) {
        try {
            String messageString = buildMessage(message);
//            WebSocketSession webSocketSession = SocketManager.get(userId.toString(), jacksonObjectRedisTemplate);
//            if (webSocketSession == null) {
//                logger.info("用户webSocketSession找不到,userId:{}", userId);
//                return;
//            }
            Map<String, String> map = (Map<String, String>) jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS, String.valueOf(userId));
            InetAddress ip4 = Inet4Address.getLocalHost();
            String hostIp = ip4.getHostAddress();
            if (null == map || StringUtils.isBlank(map.get("ip"))) {
                logger.info("用户ip找不到,userId:{}", userId);
                return;
            }
            if (Objects.equals(hostIp, map.get("ip"))) {
                logger.info("用户ID[{}],websocket已连接，消息内容[{}]", userId, JSONObject.toJSON(messageString));
                simpMessagingTemplate.convertAndSendToUser(userId.toString(), "/queue/sendMessage", messageString);
                //已发布
                map.put("isPublish", "true");
                //在线
                map.put("onLine", "true");
                jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, String.valueOf(userId), map);
            } else {
                String ip = map.get("ip");
                if (!serverIpService.isExistsServerIp(ip)) {
                    logger.info("server is offline,userId:{},ip:{}", userId, ip);
                    return;
                }
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("userId", userId);
                jsonObject.put("data", message);
                HttpUtil.doPostJson("http://" + map.get("ip") + ":" + port + "/ares/api/websocketController/sendMessage", jsonObject.toJSONString());
                logger.info("websocket长连接不在本机{}上,在ip={}上,转发消息", hostIp, map.get("ip"));
            }
        } catch (Exception e) {
            logger.error("发生websocket消息异常：{},消息内容：{}", JSONObject.toJSON(e),JSONObject.toJSON(message));
        }
    }

    /**
     * 发送消息
     *
     * @param message 消息
     */
    public void sendMessageToAll(WebSocketMessage<?> message) {
        logger.info("开始给所有用户发消息， 消息内容：[{}]", message);
        try {
            Set<Object> webSocketUserIdSet = jacksonObjectRedisTemplate.opsForHash().keys(Constants.USER_NOTICE_REDIS);
            webSocketUserIdSet.forEach(userIdObj -> {
                try {
                    Long userId = Long.parseLong(userIdObj.toString());
                    logger.info("开始给用户[{}]推送广播", userId);
                    this.sendMessageScheduled(userId, message);
                } catch (Exception e) {
                    logger.error("send msg error,userId:{}", userIdObj, e);
                }
            });
        } catch (Exception e) {
            logger.error("发生websocket消息异常：{},消息内容：{}", JSONObject.toJSON(e), JSONObject.toJSON(message));
        }
    }

    private String buildMessage(WebSocketMessage message) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(message);
    }
}
