package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.LoginTypeConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class CustomerLoginListener implements MessageListener {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private Configs configs;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("监听用户登录信息1:{}", messageBody);
        if (switchConfigs.getAresSendMessageSwitch() == 1) {
            JSONObject jsonObject = JSON.parseObject(messageBody, JSONObject.class);
            List<LoginTypeConfig> aresMiniProgramLoginType = configs.getAresMiniProgramLoginType();
            Map<String, LoginTypeConfig> typeMap = aresMiniProgramLoginType.stream().
                    collect(Collectors.toMap(k -> k.getRequestChannel(), v -> v, (v1, v2) -> v1));
            String requestChannel = jsonObject.getString("requestChannel");
            String uid = jsonObject.getString("uid");
            if (StringUtils.isBlank(uid)) {
                log.warn("uid is null");
                return;
            }
            if(typeMap.containsKey(requestChannel)){
                sendMessage(uid, typeMap.get(requestChannel));
            }
            // 登陆时间
            Long loginAt = jsonObject.getLong("loginAt");
            if (loginAt != null) {
                // 更新案件最近登录时间
                caseInfoRepository.updateLatelyLoginTime(uid, new Date(loginAt), Tenant.SHUHE.getCode());
            }
        }
    }
    public void sendMessage(String uid, LoginTypeConfig loginTypeConfig){
        CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.findCaseInfoRecordByUid(uid);
        List<MsgNotice> msgNoticeList = new ArrayList<>();
        if(ObjectUtil.isNotEmpty(caseInfoRecord)){
            MsgNotice msgNotice = new MsgNotice();
            msgNotice.setUid(uid);
            msgNotice.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
            msgNotice.setMsgName(NoticeMsgName.valueOf(loginTypeConfig.getMsgCode()));//客户登录小程序
            msgNotice.setMsgContent("客户" + "\"" + caseInfoRecord.getCaseInfo().getCustomerName() + "\"" + String.format(Constant.MSG_FORMAT, caseInfoRecord.getCaseInfo().getCaseNumber())
                    + "," + loginTypeConfig.getChannelName() + "登录时间:" + DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss") + ",请跟进！");
            msgNotice.setMsgType(NoticeMsgType.APP_LOGIN);//客户登录
            msgNotice.setNoticeType(MsgNoticeType.BUSINESS);
            msgNotice.setNoticeTime(new Date());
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
