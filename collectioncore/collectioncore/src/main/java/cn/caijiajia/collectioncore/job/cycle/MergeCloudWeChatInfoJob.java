package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collection.common.req.CloudMobileQueryPhoneReq;
import cn.caijiajia.collection.common.req.CloudMobileQueryUserNameReq;
import cn.caijiajia.collection.feignclient.CloudMobileFeignClient;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.cycle.MergeSourceEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.WechatMsgTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcFriendMessageMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.TPcGreetingMsgMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcFriendMessage;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.TPcGreetingMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordMainBORepository;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.WorkPhoneWorkModeEnum.AOCHUANG_CLOUD;

/**
 * 云微信会话归并job 凌晨30分跑
 *
 * @author liuxiang2640
 * @date 2024/4/24
 * description: 云微信会话归并job
 */
@Slf4j
@JobInfo(jobName = "mergeCloudWeChatInfoJob")
public class MergeCloudWeChatInfoJob extends JobExecutor {


    @Autowired
    private WechatChatRecordDetailBORepository wechatChatRecordDetailBORepository;
    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Autowired
    private Configs configs;

    @Autowired
    private PcFriendMessageMapper pcFriendMessageMapper;

    @Autowired
    private TPcGreetingMsgMapper tPcGreetingMsgMapper;

    @Autowired
    private CloudMobileFeignClient cloudMobileFeignClient;


    @Override
    public JobResult execute(String externalData) {
        //1、归并T_PC_FRIEND_MESSAGE好友聊天记录表
        Calendar cal = Calendar.getInstance();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        Date zero = cal.getTime();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)-1, 0, 0, 0);
        Date yzero  = cal.getTime();
        pcFriendMessageQuality(yzero.getTime(), zero.getTime());
        tPcGreetingMsgQuality(yzero.getTime(), zero.getTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 处理招呼消息的质量检查
     * 根据时间范围筛选并处理打招呼消息，主要分为两个部分：非黑名单和黑名单用户
     * 非黑名单用户根据用户名、客户UID和加密后的客户电话分组，黑名单用户根据用户名和陌生人ID分组
     * 最后，对每个分组的消息进行单独的会话处理
     * `
     *
     * @param yesterday30Minute 昨天同一时间点，用于查询条件
     * @param now               当前时间点，用于查询条件
     */
    private void tPcGreetingMsgQuality(Long yesterday30Minute, Long now) {
        //2、归并t_pc_greeting_msg 打招呼消息记表
        List<TPcGreetingMsg> tPcGreetingMsgs = tPcGreetingMsgMapper.loadByCondition(configs.getCloudWorkPhoneConfig().getWorkPhoneCloudTenantId(), now, yesterday30Minute);
        List<TPcGreetingMsg> uidPhoneSha256NotBlackList = new ArrayList<>();
        List<TPcGreetingMsg> uidOrPhoneSha256BlackList = new ArrayList<>();
        tPcGreetingMsgs.stream().forEach(tPcGreetingMsg -> {
            if (StringUtils.isNotBlank(tPcGreetingMsg.getCust_uid()) && StringUtils.isNotBlank(tPcGreetingMsg.getCust_phone_sha256())) {
                uidPhoneSha256NotBlackList.add(tPcGreetingMsg);
            } else {
                uidOrPhoneSha256BlackList.add(tPcGreetingMsg);
            }
        });
        Map<String, List<TPcGreetingMsg>> tPcGreetSessionAll = new HashMap<>();
        //按用户名+cust_uid+cust_phone_sha256分组
        if (CollectionUtils.isNotEmpty(uidPhoneSha256NotBlackList)) {
            Map<String, List<TPcGreetingMsg>> userNameUidPhoneSha256Sessions = uidPhoneSha256NotBlackList.stream().sorted(Comparator.comparing(TPcGreetingMsg::getMsg_time))
                    .collect(Collectors.groupingBy(o -> (o.getUser_name() + o.getCust_uid() + o.getCust_phone_sha256()), Collectors.toList()));
            tPcGreetSessionAll.putAll(userNameUidPhoneSha256Sessions);
        }
        //按userName+stranger_id分组
        if (CollectionUtils.isNotEmpty(uidOrPhoneSha256BlackList)) {
            Map<String, List<TPcGreetingMsg>> userNameStrangerSessions = uidOrPhoneSha256BlackList.stream().sorted(Comparator.comparing(TPcGreetingMsg::getMsg_time))
                    .collect(Collectors.groupingBy(o -> (o.getUser_name() + o.getStranger_id()), Collectors.toList()));
            tPcGreetSessionAll.putAll(userNameStrangerSessions);
        }
        for (Map.Entry<String, List<TPcGreetingMsg>> sessionEntry : tPcGreetSessionAll.entrySet()) {
            try {
                handTpcGreetingMsgSingleSession(sessionEntry);
            } catch (Exception e) {
                log.warn("handTpcGreetingMsgSingleSession,sessionEntry,{}", JSON.toJSONString(sessionEntry), e);
            }
        }
    }

    /**
     * 好友聊天记录质检
     * 该方法主要负责从数据库中加载指定时间段内的聊天短信记录，对这些记录进行处理和归类，
     * 并调用另一个方法处理每个单独的会话该方法涉及与数据库的交互以及对数据的处理和日志记录
     *
     * @param yzero 昨天凌晨时间戳，用于限定查询的时间范围
     * @param zero               当日凌晨时间戳，用于限定查询的时间范围
     */
    private void pcFriendMessageQuality(Long yzero, Long zero) {
        // 获取每页的大小，如果没有配置，则使用默认值1000
        Integer pageSize = configs.getMergeLoadNum() == null ? 1000 : configs.getMergeLoadNum();
        // 获取租户ID，用于后续的查询条件
        // 计算总记录数，以便分页加载
        long totalNum = pcFriendMessageMapper.countToday(zero, yzero, configs.getCloudWorkPhoneConfig().getWorkPhoneCloudTenantId());
        // 计算页数，如果总记录数是pageSize的整数倍，则页数为总记录数除以pageSize，否则页数为总记录数除以pageSize加1
        long pageNum = (totalNum % pageSize) == 0 ? (totalNum / pageSize) : (totalNum / pageSize + 1);

        // 初始化列表，用于存储加载的消息记录
        List<PcFriendMessage> pcFriendMessages = new ArrayList<>();
        // 初始化起始索引，用于分页加载
        Integer startIndex = 0;

        // 循环分页加载消息记录
        for (int i = 0; i < pageNum; i++) {
            // 加载一批消息记录，并添加到总列表中
            List<PcFriendMessage> tempList = pcFriendMessageMapper.loadByCondition(configs.getCloudWorkPhoneConfig().getWorkPhoneCloudTenantId(), zero, yzero, startIndex, pageSize);
            pcFriendMessages.addAll(tempList);
            // 更新起始索引，准备加载下一批记录
            startIndex += pageSize;
        }

        // 日志记录加载的消息记录
        log.info("云租户下的聊天短信记录pcFriendMessages:{}", JSON.toJSONString(pcFriendMessages));
        if (CollectionUtils.isEmpty(pcFriendMessages)) {
            return;
        }
        List<PcFriendMessage> uidPhoneSha256NotBlackList = new ArrayList<>();
        List<PcFriendMessage> uidOrPhoneSha256BlackList = new ArrayList<>();
        pcFriendMessages.forEach(pcFriendMessage -> {
            if (StringUtils.isNotBlank(pcFriendMessage.getCust_uid()) && StringUtils.isNotBlank(pcFriendMessage.getCust_phone_sha256())) {
                uidPhoneSha256NotBlackList.add(pcFriendMessage);
            } else {
                uidOrPhoneSha256BlackList.add(pcFriendMessage);
            }
        });
        Map<String, List<PcFriendMessage>> pcFriendMessageSessionAll = new HashMap<>();
        if (CollectionUtils.isNotEmpty(uidPhoneSha256NotBlackList)) {
            Map<String, List<PcFriendMessage>> userNameUidPhoneSha256Sessions = uidPhoneSha256NotBlackList.stream()
                    .sorted(Comparator.comparing(PcFriendMessage::getWechatTime))
                    .collect(Collectors.groupingBy(o -> (o.getUser_name() + o.getCust_uid() + o.getCust_phone_sha256()), Collectors.toList()));
            pcFriendMessageSessionAll.putAll(userNameUidPhoneSha256Sessions);
        }
        if (CollectionUtils.isNotEmpty(uidOrPhoneSha256BlackList)){
            Map<String, List<PcFriendMessage>> userNameWechatFriendIdSessions = uidOrPhoneSha256BlackList.stream()
                    .sorted(Comparator.comparing(PcFriendMessage::getWechatTime))
                    .collect(Collectors.groupingBy(o -> (o.getUser_name() + o.getWechatFriendId()), Collectors.toList()));
            pcFriendMessageSessionAll.putAll(userNameWechatFriendIdSessions);
        }

        // 日志记录处理后的消息记录
        log.info("过滤并归并会话pcFriendMessageSessionAll:{}", JSON.toJSONString(pcFriendMessageSessionAll));

        // 遍历每个会话，处理单个会话的消息记录
        for (Map.Entry<String, List<PcFriendMessage>> sessionEntry : pcFriendMessageSessionAll.entrySet()) {
            try {
                handPcFriendMessageSingleSession(sessionEntry);
            } catch (Exception e) {
                // 如果处理单个会话时发生异常，记录警告日志
                log.warn("handSingleSession,sessionEntry,{}", JSON.toJSONString(sessionEntry), e);
            }
        }
    }

    /**
     * 处理会话中单个会话的TPcGreetingMsg列表
     * 该方法负责解析会话详细信息，并将解析后的数据插入到微信聊天主记录和详细记录表中
     *
     * @param sessionEntry 会话条目，包含会话键和会话详细信息列表
     */
    private void handTpcGreetingMsgSingleSession(Map.Entry<String, List<TPcGreetingMsg>> sessionEntry) {
        // 获取会话详细信息列表
        List<TPcGreetingMsg> sessionDetails = sessionEntry.getValue();
        // 日志记录会话键和详细信息
        log.info("handTpcGreetingMsgSingleSession,sessionKey:{},sessionDetail{}", sessionEntry.getKey(), JSON.toJSONString(sessionDetails));

        // 获取会话中的第一条和最后一条消息
        TPcGreetingMsg first = sessionDetails.get(0);
        TPcGreetingMsg last = sessionDetails.get(sessionDetails.size() - 1);

        // 构建微信聊天主记录对象
        WechatChatRecordMain wechatChatRecordMain = WechatChatRecordMain.builder()
                .mobile(getPhoneFormAres(first.getCust_uid(), first.getCust_phone_sha256()))
                .uid(first.getCust_uid())
                .staffId(getStaffIdFromAres(first.getUser_name(), first.getMsg_time()))
                .beginTime(first.getMsg_time() == 0 ? null : new Date(first.getMsg_time()))
                .endTime(last.getMsg_time() == 0 ? null : new Date(last.getMsg_time()))
                .mergeSource(MergeSourceEnum.SAY_HELLO.getValue())
                .workMode(AOCHUANG_CLOUD.name())
                .build();

        // 校验会话是否已处理过
        WechatChatRecordMain sameData = wechatChatRecordMainBORepository.loadByCondition(wechatChatRecordMain);
        if (sameData != null) {
            // 如果已存在相同记录，记录错误日志并返回
            log.error("mergeCloudWeChatInfoJob wechatChatRecordMain is already exist [{}]", JSON.toJSONString(sameData));
            return;
        }
        // 插入main表
        wechatChatRecordMainBORepository.add(wechatChatRecordMain);
        // 构建并插入detail表
        List<WechatChatRecordDetail> wechatChatRecordDetails = sessionDetails.stream().map(sessionDetail ->
                WechatChatRecordDetail.builder()
                        .wechatSessionId(wechatChatRecordMain.getId())
                        .role(sessionDetail.getIs_send() ? SmsChatRecordDetailBORepository.STAFF : SmsChatRecordDetailBORepository.CUSTOMER)
                        .sendTime(sessionDetail.getMsg_time() == 0 ? null : new Date(sessionDetail.getMsg_time()))
                        .contentType("text")
                        .subContentType("1")
                        .externalId(sessionDetail.getMsg_id())
                        .content(sessionDetail.getContent())
                        .workMode(AOCHUANG_CLOUD.name())
                        .isRecalled(0)
                        .build()
        ).collect(Collectors.toList());
        // 批量插入详细记录到数据库
        wechatChatRecordDetailBORepository.addAll(wechatChatRecordDetails);
        // 发送消息到消息队列
        wechatChatRecordDetailBORepository.sendTextMq(wechatChatRecordMain);
    }

    /**
     * 处理单个会话 session
     * 此方法负责解析和处理从微信聊天记录中提取的会话详细信息，包括创建主记录和详细记录，并将其插入到相应的数据库表中
     *
     * @param sessionEntry 会话条目，包含会话键和会话消息列表
     */
    private void handPcFriendMessageSingleSession(Map.Entry<String, List<PcFriendMessage>> sessionEntry) {
        // 获取会话详细信息列表
        List<PcFriendMessage> sessionDetails = sessionEntry.getValue();
        // 日志记录会话键和详细信息
        log.info("sessionKey:{},sessionDetail{}", sessionEntry.getKey(), JSON.toJSONString(sessionDetails));

        // 获取会话中的第一条和最后一条消息
        PcFriendMessage first = sessionDetails.get(0);
        PcFriendMessage last = sessionDetails.get(sessionDetails.size() - 1);

        // 构建微信聊天主记录对象
        WechatChatRecordMain wechatChatRecordMain = WechatChatRecordMain.builder()
                .mobile(getPhoneFormAres(first.getCust_uid(), first.getCust_phone_sha256()))
                .uid(first.getCust_uid())
                .staffId(getStaffIdFromAres(first.getUser_name(), first.getWechatTime()))
                .beginTime(first.getWechatTime() == 0 ? null : new Date(first.getWechatTime()))
                .endTime(last.getWechatTime() == 0 ? null : new Date(last.getWechatTime()))
                .mergeSource(MergeSourceEnum.FRIEND_CHAT.getValue())
                .workMode(AOCHUANG_CLOUD.name())
                .build();

        // 校验会话是否已处理过
        WechatChatRecordMain sameData = wechatChatRecordMainBORepository.loadByCondition(wechatChatRecordMain);
        if (sameData != null) {
            // 如果已存在相同记录，记录错误日志并返回
            log.warn("mergeCloudWeChatInfoJob wechatChatRecordMain is already exist {},return", JSON.toJSONString(sameData));
            return;
        }
        // 插入main表
        wechatChatRecordMainBORepository.add(wechatChatRecordMain);
        // 构建并插入detail表
        List<WechatChatRecordDetail> wechatChatRecordDetails = sessionDetails.stream().map(sessionDetail ->
                WechatChatRecordDetail.builder()
                        .wechatSessionId(wechatChatRecordMain.getId())
                        .role(sessionDetail.isSend() ? SmsChatRecordDetailBORepository.STAFF : SmsChatRecordDetailBORepository.CUSTOMER)
                        .sendTime(sessionDetail.getWechatTime() == 0 ? null : new Date(sessionDetail.getWechatTime()))
                        .contentType(WechatMsgTypeEnum.getEnum(sessionDetail.getMsgType()) == null ? WechatChatRecordDetailBORepository.DEFAULT_CONTENT_TYPE : Objects.requireNonNull(WechatMsgTypeEnum.getEnum(sessionDetail.getMsgType())).getClassify())
                        .subContentType(sessionDetail.getMsgType() == 0 ? null : String.valueOf(sessionDetail.getMsgType()))
                        .isRecalled(sessionDetail.isRecalled() ? 1 : 0)
                        .externalId(sessionDetail.getMessageId())
                        .content(wechatChatRecordDetailBORepository.getContent(sessionDetail.getContent(), sessionDetail.getMsgType()))
                        .workMode(AOCHUANG_CLOUD.name())
                        .build()
        ).collect(Collectors.toList());
        // 批量插入详细记录到数据库
        wechatChatRecordDetailBORepository.addAll(wechatChatRecordDetails);
        // 发送消息到消息队列
        wechatChatRecordDetailBORepository.sendTextMq(wechatChatRecordMain);
    }

    /**
     * 从Ares系统中获取员工ID
     * 该方法通过调用CloudMobileFeignClient中的方法来实现
     * 主要目的是根据用户名和微信登录时间来获取对应的员工ID
     *
     * @param username   用户名，用于在Ares系统中查找对应的员工记录
     * @param wechatTime 微信登录时间，用于精确查找员工记录
     * @return 员工ID，如果找不到对应的员工记录，则返回null
     */
    private String getStaffIdFromAres(String username, long wechatTime) {
        CloudMobileQueryUserNameReq cloudMobileQueryUserNameReq = new CloudMobileQueryUserNameReq();
        cloudMobileQueryUserNameReq.setCloudAccount(username);
        cloudMobileQueryUserNameReq.setSessionTime(new Date(wechatTime));
        return cloudMobileFeignClient.getUserNameByCloudAccount(cloudMobileQueryUserNameReq);
    }

    /**
     * 从Ares系统获取用户电话号码
     * <p>
     * 本方法通过调用CloudMobileFeignClient的getPhoneByUidSha256方法，根据用户的UID和电话号码的SHA-256值来获取用户的电话号码
     * 选择使用SHA-256加密电话号码是为了增强数据安全性，保护用户隐私
     *
     * @param cust_uid          用户的唯一标识符（UID）
     * @param cust_phone_sha256 用户电话号码的SHA-256加密值
     * @return 用户的电话号码如果找到，否则返回null或空字符串
     */
    private String getPhoneFormAres(String cust_uid, String cust_phone_sha256) {
        return cloudMobileFeignClient.getPhoneByUidSha256(CloudMobileQueryPhoneReq.builder().uid(cust_uid).sha256Phone(cust_phone_sha256).build());
    }


}
