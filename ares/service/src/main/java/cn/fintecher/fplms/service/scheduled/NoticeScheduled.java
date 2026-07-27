package cn.fintecher.fplms.service.scheduled;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.PublishStatus;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.QSystemNotice;
import cn.fintecher.fplms.entity.domain.SystemNotice;
import cn.fintecher.fplms.service.model.response.SystemNoticeWebScoketRes;
import cn.fintecher.fplms.service.repository.SystemNoticeRepository;
import cn.fintecher.fplms.service.service.TextService;
import cn.fintecher.fplms.service.service.WebSocketService;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

/**
 * @Auther: jpp
 * @Description: 行动统计
 * @Date: 5:46 下午 2021/6/30
 */

@EnableScheduling
@Component
public class NoticeScheduled extends TextService {
    private static final Logger log = LoggerFactory.getLogger(NoticeScheduled.class);

    @Autowired
    private SystemNoticeRepository systemNoticeRepository;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
//    @Scheduled(cron = "0 0/2 * * * ?")
    public void autoDeleteTags() {
        String startDate = ZwDateUtil.fomratterDate(new Date(), "yyyy-MM-dd HH:mm:ss");
        log.debug("开始执行广播处理,{}", startDate);
        InetAddress ip4 = null;
        try {
            ip4 = Inet4Address.getLocalHost();

            log.info("ip地址:{}",ip4.getHostAddress());
            Map<Object, Object> mapUsers = jacksonObjectRedisTemplate.opsForHash().entries(Constants.USER_NOTICE_REDIS);
            String ip = ip4.getHostAddress();

            mapUsers.forEach((key, value) -> {
                if (value != null) {
                    Map<String, String> map = (Map<String, String>)jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS, key);

                    if (null != map && Objects.equals(ip,map.get("ip"))) {
                        if(map.get("isPublish").equals("false") && map.get("onLine").equals("true")){
                                try {
                                    BooleanBuilder booleanBuilder = new BooleanBuilder();
                                    booleanBuilder.and(QSystemNotice.systemNotice.publishStatus.eq(PublishStatus.PUBLISHING))
                                            .and(QSystemNotice.systemNotice.noticeDueTime.after(new Date()));
                                    Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
                                    Iterable<SystemNotice> all = systemNoticeRepository.findAll(booleanBuilder,sort);
                                    Iterator<SystemNotice> iterator = all.iterator();
                                    List<SystemNoticeWebScoketRes> list = new ArrayList<>();
                                    while (iterator.hasNext()){
                                        SystemNoticeWebScoketRes res = new SystemNoticeWebScoketRes();
                                        SystemNotice next = iterator.next();
                                        res.setId(next.getId());
                                        res.setNoticeContent(next.getNoticeContent());
                                        list.add(res);
                                    }
                                    WebSocketMessage webSocketMessage = new WebSocketMessage();
                                    webSocketMessage.setData(list);
                                    webSocketMessage.setMessageType(MessageType.SYSTEM_NOTICE);
                                    try {
                                        webSocketService.sendMessageScheduled(Long.parseLong(key+""),webSocketMessage);
                                    }catch (NumberFormatException e){
                                        e.printStackTrace();
                                    }
                                    log.info("消息发送完毕，线程[{}]结束", Thread.currentThread().getId());
                                } catch (Exception e) {
                                    log.error("组装消息体异常：{}",JSONObject.toJSON(e));
                                }
                        }

                    }
                }
            });
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
        String endDate = ZwDateUtil.fomratterDate(new Date(), "yyyy-MM-dd HH:mm:ss");
        log.debug("结束执行广播处理,{}", endDate);

    }

}
