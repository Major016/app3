package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.MobileAccountMainResponse;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.MergeWechatBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.MergeWechatDetailBo;
import cn.caijiajia.collectioncore.domain.constants.CompensationBeanNameConstant;
import cn.caijiajia.collectioncore.domain.enums.cycle.MergeSourceEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.ResponseEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.WechatMsgTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.*;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordDetailBORepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.util.CycleUtil;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Slf4j
@JobInfo(jobName = "mergeWeChatInfoJob")
public class MergeWeChatInfoJob extends JobExecutor {

    private static final String DEFAULT_TENANT_ID = "E5FBF18ACEAC4B98805292A69AEB8C73";

    @Autowired
    private WechatChatRecordDetailBORepository wechatChatRecordDetailBORepository;

    @Autowired
    private Configs configs;

    @Autowired
    private PcFriendMessageMapper pcFriendMessageMapper;

    @Autowired
    private PcWechatFriendMapper pcWechatFriendMapper;

    @Autowired
    private PcAccountMapper pcAccountMapper;

    @Autowired
    private PcAddFriendThreadMapper pcAddFriendThreadMapper;

    @Autowired
    private PcAddFriendSendMapper pcAddFriendSendMapper;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private CycleUtil cycleUtil;

    @Resource(name = "mergeWechatTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Override
    public JobResult execute(String externalData) {
        Map<String, Date> dateMap = DateUtil.zeroTimeYesAndToday();
        Long today = dateMap.get(MergeSmsInfoJob.TODAY).getTime();
        Long yesterday = dateMap.get(MergeSmsInfoJob.YESTERDAY).getTime();
        Integer onceNum = configs.getMergeLoadNum() == null ? 1000 : configs.getMergeLoadNum();
        String tenantId = StringUtils.isEmpty(configs.getTenantId()) ? DEFAULT_TENANT_ID : configs.getTenantId();
        long totalNum = pcFriendMessageMapper.countToday(today, yesterday,tenantId);
        long loadNum = (totalNum % onceNum) == 0 ? (totalNum / onceNum) : (totalNum / onceNum + 1);
        List<PcFriendMessage> pcFriendMessages = new ArrayList<>();
        Integer startIndex = 0;
        for (int i = 0; i < loadNum; i++) {
            List<PcFriendMessage> tempList = pcFriendMessageMapper.loadByCondition(tenantId, today, yesterday, startIndex, onceNum);
            pcFriendMessages.addAll(tempList);
            startIndex += onceNum;
        }
        List<PcAddFriendSend> pcAddFriendSends = pcAddFriendSendMapper.loadByCondition(tenantId, new Date(today), new Date(yesterday));

        List<MergeWechatBo> mergeWeChatBoList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(pcFriendMessages)) {
            Map<String, List<PcFriendMessage>> listMap = pcFriendMessages.parallelStream().sorted(Comparator.comparing(PcFriendMessage::getWechatTime))
                    .collect(Collectors.groupingBy(o -> (o.getWechatFriendId() + o.getAccountId()), Collectors.toList()));
            friendMessageToBo(mergeWeChatBoList, listMap,tenantId);
        }
        Map<String, List<PcAddFriendSend>> sayHelloMap = pcAddFriendSends.parallelStream().sorted(Comparator.comparing(PcAddFriendSend::getCreateDate))
                .collect(Collectors.groupingBy(o -> (o.getThreadId()), Collectors.toList()));
        Map<String, List<PcAddFriendSend>> filterSayHelloMap = new HashMap<>();
        for (Map.Entry<String, List<PcAddFriendSend>> entry : sayHelloMap.entrySet()) {
            PcAddFriendThread pcAddFriendThread = pcAddFriendThreadMapper.loadByThreadId(entry.getKey(),tenantId);
            if (Objects.isNull(pcAddFriendThread)) {
                continue;
            }
            List<PcWechatFriend> pcWechatFriends = pcWechatFriendMapper.loadByWechatAccountIdAndWechatId(pcAddFriendThread.getWechatAccountId(), pcAddFriendThread.getTalker(),tenantId);
            if (CollectionUtils.isNotEmpty(pcWechatFriends)) {
                continue;
            }
            filterSayHelloMap.put(entry.getKey(), entry.getValue());
        }
        if (!filterSayHelloMap.isEmpty()) {
            sayHelloMessageToBo(mergeWeChatBoList, filterSayHelloMap);
        }
        if (CollectionUtils.isEmpty(mergeWeChatBoList)) {
            log.info("The weChat chat history is empty and no merging is required");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        Integer definedNum = configs.getMergeRepeatNum() == null ? 3 : configs.getMergeRepeatNum();
        CountDownLatch countDownLatch = new CountDownLatch(mergeWeChatBoList.size());
        mergeWeChatBoList.forEach(item ->
                taskExecutor.execute(() -> {
                    try {
                        mergeSession(item, definedNum,tenantId);
                    } catch (Exception e) {
                        log.error("wechat merge session error", e);
                    } finally {
                        countDownLatch.countDown();
                    }
                })
        );
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("mergeWeChatInfoJob countDown error", e);
            Thread.currentThread().interrupt();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void friendMessageToBo(List<MergeWechatBo> result, Map<String, List<PcFriendMessage>> listMap,String tenantId) {
        for (Map.Entry<String, List<PcFriendMessage>> entry : listMap.entrySet()) {
            List<PcFriendMessage> value = entry.getValue();
            PcFriendMessage first = value.get(0);
            PcFriendMessage last = value.get(value.size() - 1);
            if (StringUtils.isEmpty(first.getAccountId())) {
                continue;
            }
            List<PcWechatFriend> pcWechatFriends = pcWechatFriendMapper.loadByWechatFriendId(first.getWechatFriendId(),tenantId);
            MergeWechatBo mergeWechatBo = MergeWechatBo.builder()
                    .beginTime(first.getWechatTime() == 0 ? null : new Date(first.getWechatTime()))
                    .endTime(last.getWechatTime() == 0 ? null : new Date(last.getWechatTime()))
                    .phone(CollectionUtils.isEmpty(pcWechatFriends) ? null : pcWechatFriends.get(0).getPhone())
                    .mergeSource(MergeSourceEnum.FRIEND_CHAT.getValue())
                    .accountId(first.getAccountId())
                    .build();
            List<MergeWechatDetailBo> mergeWechatDetailBoList = new ArrayList<>();
            value.forEach(item -> {
                MergeWechatDetailBo mergeWechatDetailBo = MergeWechatDetailBo.builder()
                        .role(item.isSend() ? SmsChatRecordDetailBORepository.STAFF : SmsChatRecordDetailBORepository.CUSTOMER)
                        .sendTime(item.getWechatTime() == 0 ? null : new Date(item.getWechatTime()))
                        .msgType(item.getMsgType())
                        .subContentType(item.getMsgType() == 0 ? null : String.valueOf(item.getMsgType()))
                        .isRecalled(item.isRecalled() ? 1 : 0)
                        .externalId(item.getMessageId())
                        .content(item.getContent())
                        .build();
                mergeWechatDetailBoList.add(mergeWechatDetailBo);
            });
            mergeWechatBo.setWeChatDetailBoList(mergeWechatDetailBoList);
            result.add(mergeWechatBo);
        }
    }

    private void sayHelloMessageToBo(List<MergeWechatBo> result, Map<String, List<PcAddFriendSend>> map) {
        for (Map.Entry<String, List<PcAddFriendSend>> entry : map.entrySet()) {
            List<PcAddFriendSend> value = entry.getValue();
            PcAddFriendSend first = value.get(0);
            PcAddFriendSend last = value.get(value.size() - 1);
            MergeWechatBo mergeWechatBo = MergeWechatBo.builder()
                    .beginTime(first.getCreateDate())
                    .endTime(last.getCreateDate())
                    .mergeSource(MergeSourceEnum.SAY_HELLO.getValue())
                    .accountId(first.getAccountId())
                    .build();
            List<MergeWechatDetailBo> mergeWechatDetailBoList = new ArrayList<>();
            value.forEach(item -> {
                if (StringUtils.isNotEmpty(item.getKeywords()) && item.getIsSend() && StringUtils.isEmpty(mergeWechatBo.getPhone())) {
                    mergeWechatBo.setPhone(CycleUtil.getPhoneNum(item.getKeywords()));
                }
                MergeWechatDetailBo mergeWechatDetailBo = MergeWechatDetailBo.builder()
                        .role(item.getIsSend() ? SmsChatRecordDetailBORepository.STAFF : SmsChatRecordDetailBORepository.CUSTOMER)
                        .sendTime(item.getCreateDate())
                        .msgType(WechatMsgTypeEnum.TEXT.getCode())
                        .subContentType(String.valueOf(WechatMsgTypeEnum.TEXT.getCode()))
                        .isRecalled(0)
                        .externalId(item.getSendId())
                        .content(StringUtils.isEmpty(item.getGreetingWords()) ? "\t" : item.getGreetingWords())
                        .build();
                mergeWechatDetailBoList.add(mergeWechatDetailBo);
            });
            mergeWechatBo.setWeChatDetailBoList(mergeWechatDetailBoList);
            result.add(mergeWechatBo);
        }
    }

    private void mergeSession(MergeWechatBo mergeWechatBo, Integer definedNum,String tenantId) {
        WechatChatRecordMain wechatChatRecordMain = WechatChatRecordMain.builder()
                .beginTime(mergeWechatBo.getBeginTime())
                .endTime(mergeWechatBo.getEndTime())
                .mobile(mergeWechatBo.getPhone())
                .mergeSource(mergeWechatBo.getMergeSource())
                .build();
        if (StringUtils.isNotEmpty(mergeWechatBo.getPhone())) {
            log.info("mergeWeChatInfoJob invoke queryUidByPhone begin,phone[{}]", mergeWechatBo.getPhone());
            String uid = aresFeignClient.queryUidByPhone(mergeWechatBo.getPhone());
            log.info("mergeWeChatInfoJob invoke queryUidByPhone end,response[{}]", uid);
            wechatChatRecordMain.setUid(uid);
        }
        List<PcAccount> pcAccounts = pcAccountMapper.loadByAccountId(mergeWechatBo.getAccountId(),tenantId);
        if (CollectionUtils.isNotEmpty(pcAccounts)) {
            log.info("mergeWeChatInfoJob invoke queryAccountInfoByDeviceOwnerId begin,account[{}],sendTime[{}]", pcAccounts.get(0).getUserName(), DateUtil.convertDateToStr(mergeWechatBo.getEndTime()));
            MobileAccountMainResponse response = aresFeignClient.queryAccountInfoByDeviceOwnerId(pcAccounts.get(0).getUserName(), DateUtil.convertDateToStr(mergeWechatBo.getEndTime()));
            log.info("mergeWeChatInfoJob invoke queryAccountInfoByDeviceOwnerId end,response[{}]", response == null ? "" : JSON.toJSONString(response));
            if (response != null && response.getCode() == ResponseEnum.SUCCESS.getCode()) {
                wechatChatRecordMain.setStaffId(response.getData().getStaffUserName());
            } else {
                log.error("weChat staff username is null,deviceOwnerId[{}]", pcAccounts.get(0).getUserName());
            }
            Integer repeatNum = 0;
            boolean addResult = false;
            invokeAddWechatInfo(wechatChatRecordMain, addResult, mergeWechatBo, repeatNum, definedNum);
        } else {
            log.error("weChat load account info is null,accountId[{}]", mergeWechatBo.getAccountId());
        }
    }

    private void invokeAddWechatInfo(WechatChatRecordMain wechatChatRecordMain, boolean addResult, MergeWechatBo mergeWechatBo,
                                     Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                log.info("repeatNum:[{}],mergeWeChatInfoJob add weChatMain:[{}]", repeatNum, JSON.toJSONString(wechatChatRecordMain));
                addResult = wechatChatRecordDetailBORepository.addWechatInfo(wechatChatRecordMain, mergeWechatBo.getWeChatDetailBoList());
                log.info("repeatNum:[{}],mergeWeChatInfoJob add weChatInfo response:[{}]", repeatNum, addResult);
                while (repeatNum <= definedNum && !addResult) {
                    repeatNum++;
                    addResult = wechatChatRecordDetailBORepository.addWechatInfo(wechatChatRecordMain, mergeWechatBo.getWeChatDetailBoList());
                    log.info("repeatNum:[{}],mergeWeChatInfoJob add weChatInfo response:[{}]", repeatNum, addResult);
                }
                if (!addResult) {
                    wechatChatRecordMain.setId(null);
                    CompensationMergeWechatParam param = CompensationMergeWechatParam.builder()
                            .wechatChatRecordMain(wechatChatRecordMain)
                            .mergeWechatBo(mergeWechatBo)
                            .build();
                    cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(param), CompensationBeanNameConstant.MERGE_WECHAT_SERVICE, "");
                } else {
                    if (wechatChatRecordMain.getId() != null) {
                        wechatChatRecordDetailBORepository.sendTextMq(wechatChatRecordMain);
                    }
                }
            } else {
                wechatChatRecordMain.setId(null);
                CompensationMergeWechatParam param = CompensationMergeWechatParam.builder()
                        .wechatChatRecordMain(wechatChatRecordMain)
                        .mergeWechatBo(mergeWechatBo)
                        .build();
                cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(param), CompensationBeanNameConstant.MERGE_WECHAT_SERVICE, "");
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], mergeWeChatInfoJob add weChatInfo error", repeatNum, e);
            invokeAddWechatInfo(wechatChatRecordMain, addResult, mergeWechatBo, repeatNum, definedNum);
        }
    }

}
