package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.bo.MsgNoticePushBo;
import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.MsgNoticePushRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.WebSocketService;
import cn.fintecher.fplms.service.service.enums.MessageSendTypeEnum;
import cn.fintecher.fplms.service.service.notice.MessagePushService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@JobInfo
@Component
public class MsgNoticeJob extends JobExecutor {
    private static final Logger logger = LoggerFactory.getLogger(MsgNoticeJob.class);

    @Autowired
    private MsgNoticeRepository msgNoticeRepository;

    @Autowired
    private MessagePushService messagePushService;

    @Autowired
    private MsgNoticePushRepository msgNoticePushRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private Configs configs;
    @Override
    public JobResult execute(String externalData) {
        log.info("历史消息推送定时任务开始执行......");
        Date date = new Date();
        List<Object[]> objList = msgNoticePushRepository.getMaxMsgIdList(date);
        msgNoticeService.sendMsgHistory(objList,date);
        log.info("历史消息推送任务开始执行结束......");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
