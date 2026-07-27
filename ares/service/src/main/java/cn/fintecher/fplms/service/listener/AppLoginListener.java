package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.enums.PushTypeEnum;
import cn.fintecher.fplms.service.service.notice.MessagePushFactory;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class AppLoginListener implements MessageListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppLoginListener.class);

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private RedisTemplate<String,String> jsonRedisTemplate;

    @Value("${ares.mq.message.env}")
    private String messageBodyEnv;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessagePushFactory messagePushFactory;
    @Override
    public void onMessage(Message message) {
        LOGGER.info("Env:{},logger message body:{}", messageBodyEnv, message);
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        JSONObject jsonObject = JSONObject.parseObject(messageBody, JSONObject.class);
        LOGGER.info("AppLoginListener.message:{}",jsonObject);
        JSONObject result = jsonObject.getJSONObject("result");
        String uid = null;
        Date currentTime = null;
        String serialId = jsonObject.getString("serialId");
        if (Objects.nonNull(result)) {
            uid = result.getString("uid");
            currentTime = result.getDate("currentTime");
        }
        if (StringUtils.isBlank(uid) || currentTime==null || StringUtils.isBlank(serialId)) {
            return;
        }
        //redis 并发
        String redisKey = DistributedLockConstant.ARES_LOGIN_SETNX+uid;
        Boolean bool = jsonRedisTemplate.opsForValue().setIfAbsent(redisKey, "1", 10, TimeUnit.SECONDS);
        //如果返回false，说明redis中存在，说明重复
        if(Boolean.FALSE.equals(bool)){
            log.warn("AppLoginListener重复:uid:{}",uid);
            return;
        }
        Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(uid));
        if (one.isPresent()) {
            CaseInfo caseInfo = one.get();
            msgNoticeWapper(caseInfo, currentTime, uid);
        }
    }

    public void msgNoticeWapper(CaseInfo caseInfo, Date currentTime, String uid) {
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setCaseNumber(caseInfo.getCaseNumber());
        msgNotice.setCustomerName(caseInfo.getCustomerName());
        msgNotice.setMsgContent("客户" + "\"" + caseInfo.getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfo.getCaseNumber())
                + ",App登录时间:" + DateUtil.format(currentTime,"yyyy-MM-dd HH:mm:ss") + ",请跟进！");
        msgNotice.setMsgName(NoticeMsgName.APP_LOGIN);
        msgNotice.setMsgType(NoticeMsgType.APP_LOGIN);
        msgNotice.setNoticeTime(new Date());
        msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
        msgNotice.setUid(uid);
        List<CaseInfoRecord> caseInfoRecords = caseInfo.getCaseInfoRecords();
        if (caseInfoRecords != null && caseInfoRecords.size() > 0) {
            CaseInfoRecord caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
            List<MsgNotice> msgNoticeList = new ArrayList<>();
            //存在协催
            if (caseInfoRecord.getAssistCollectorId() != null) {
                MsgNotice msgNotice1 = new MsgNotice();
                MyBeanUtils.copyProperties(msgNotice, msgNotice1);
                msgNotice1.setUserId(caseInfoRecord.getAssistCollectorId());
                msgNoticeList.add(msgNotice1);
            }
            //存主催
            if(caseInfoRecord.getCurrentCollectorId() != null &&  caseInfoRecord.getCurrentCollectorId()>1){
                msgNotice.setUserId(caseInfoRecord.getCurrentCollectorId());
                msgNoticeList.add(msgNotice);
            }

            //上级
            List<MsgNotice> adminMsg = msgNoticeService.getAdminMsg(msgNotice, caseInfoRecord.getDeptId());
            if (CollectionUtils.isNotEmpty(adminMsg)) {
               msgNoticeList.addAll(adminMsg);
            }
            msgNoticeService.sendAsyncMsg(ObjectUtils.distinctByUid(msgNoticeList));
        }
    }
}
