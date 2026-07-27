package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.CloudWorkPhoneMsgSessionReq;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordMainBORepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.WorkPhoneWorkModeEnum.AOCHUANG_CLOUD;

/**
 * CloudWorkPhoneSmsService云手机短信服务
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Service
@Slf4j
public class CloudWorkPhoneSmsService {

    @Autowired
    private SmsChatRecordMainBORepository smsChatRecordMainBORepository;
    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;



    /**
     * 推送消息会话数据
     *
     * 该方法主要用于处理从云工作手机获取的短信会话数据，包括会话基本信息和会话详细内容
     * 它首先将云工作手机的会话数据转换为内部的SmsChatRecordMain对象，然后插入到会话表中
     * 接着，它将会话详情转换为SmsChatRecordDetail对象列表，并插入到会话明细表中
     * 最后，它触发一个消息队列事件，用于进行会话质量检查
     *
     * @param req 包含云工作手机会话数据的请求对象
     */
    public void pushMsgSession(CloudWorkPhoneMsgSessionReq req) {
        //1、插入会话表
        SmsChatRecordMain smsChatRecordMain = SmsChatRecordMain.builder()
                .uid(req.getUid())
                .mobile(req.getMobile())
                .staffId(req.getStaffId())
                .beginTime(req.getBeginTime())
                .endTime(req.getEndTime())
                .workMode(AOCHUANG_CLOUD.name())
                .build();
        smsChatRecordMainBORepository.add(smsChatRecordMain);

        //2、插入会话明细表
        List<SmsChatRecordDetail> smsChatRecordDetails = req.getSessionDetails().stream().map(sessionDetail -> SmsChatRecordDetail.builder()
                .smsSessionId(smsChatRecordMain.getId())
                .role(sessionDetail.getRole())
                .sendTime(sessionDetail.getSendTime())
                .contentType(sessionDetail.getContentType())
                .content(sessionDetail.getContent())
                .externalId(sessionDetail.getExternalId())
                .workMode(AOCHUANG_CLOUD.name())
                .build()
        ).collect(Collectors.toList());
        smsChatRecordDetailBORepository.addAll(smsChatRecordDetails);

        //3、发送质检事件
        smsChatRecordDetailBORepository.sendTextMq(smsChatRecordMain);

    }
}
