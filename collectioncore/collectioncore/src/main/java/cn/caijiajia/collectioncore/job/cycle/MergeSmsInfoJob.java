package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.MobileAccountMainResponse;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.CompensationBeanNameConstant;
import cn.caijiajia.collectioncore.domain.enums.cycle.ResponseEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcAccountMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcPhoneMsgMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.CompensationMergeSmsParam;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcAccount;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordDetailBORepository;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/**
 * mergeSmsInfoJob短信归并job
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Slf4j
@JobInfo(jobName = "mergeSmsInfoJob")
public class MergeSmsInfoJob extends JobExecutor {

    public static final String TODAY = "today";

    public static final String YESTERDAY = "yesterday";

    @Autowired
    private SmsChatRecordDetailBORepository smsChatRecordDetailBORepository;

    @Autowired
    private Configs configs;

    @Autowired
    private PcPhoneMsgMapper pcPhoneMsgMapper;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private CycleUtil cycleUtil;

    @Autowired
    private PcAccountMapper pcAccountMapper;

    @Resource(name = "mergeSmsTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Override
    public JobResult execute(String externalData) {
        Map<String, Date> dateMap = DateUtil.zeroTimeYesAndToday();
        Long today = dateMap.get(TODAY).getTime();
        Long yesterday = dateMap.get(YESTERDAY).getTime();
        Integer onceNum = configs.getMergeLoadNum() == null ? 1000 : configs.getMergeLoadNum();
        long totalNum = pcPhoneMsgMapper.countToday(today, yesterday,configs.getTenantId());
        long loadNum = (totalNum % onceNum) == 0 ? (totalNum / onceNum) : (totalNum / onceNum + 1);
        List<PcPhoneMsg> pcPhoneMsgs = new ArrayList<>();
        Integer startIndex = 0;
        for (int i = 0; i < loadNum; i++) {
            List<PcPhoneMsg> tempList = pcPhoneMsgMapper.loadByCondition(today, yesterday, startIndex, onceNum,configs.getTenantId());
            pcPhoneMsgs.addAll(tempList);
            startIndex += onceNum;
        }
        if (CollectionUtils.isEmpty(pcPhoneMsgs)) {
            log.info("The sms chat history is empty and no merging is required");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        Map<String, List<PcPhoneMsg>> listMap = pcPhoneMsgs.parallelStream().sorted(Comparator.comparing(PcPhoneMsg::getSendOrReceiveDate))
                .collect(Collectors.groupingBy(o -> (o.getPhone() + o.getDevicePhone()), Collectors.toList()));
        Integer definedNum = configs.getMergeRepeatNum() == null ? 3 : configs.getMergeRepeatNum();
        CountDownLatch countDownLatch = new CountDownLatch(listMap.size());
        listMap.forEach((key, value) ->
                taskExecutor.execute(() -> {
                    try {
                        log.info("merge sms session phoneAdnDevicePhone[{}],size[{}]", key, value.size());
                        mergeSession(value, definedNum, configs.getTenantId());
                    } catch (Exception e) {
                        log.error("sms mergeSession error", e);
                    } finally {
                        countDownLatch.countDown();
                    }
                })
        );
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("mergeSmsInfoJob countDown error", e);
            Thread.currentThread().interrupt();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void mergeSession(List<PcPhoneMsg> value, Integer definedNum,String tenantId) {
        PcPhoneMsg first = value.get(0);
        PcPhoneMsg last = value.get(value.size() - 1);
        SmsChatRecordMain smsChatRecordMain = SmsChatRecordMain.builder()
                .mobile(last.getPhone())
                .beginTime(first.getSendOrReceiveDate() == 0 ? null : new Date(first.getSendOrReceiveDate()))
                .endTime(last.getSendOrReceiveDate() == 0 ? null : new Date(last.getSendOrReceiveDate()))
                .build();
        List<PcAccount> pcAccounts = pcAccountMapper.loadByAccountId(first.getDeviceOwnerId(),tenantId);
        if (CollectionUtils.isEmpty(pcAccounts)) {
            log.error("sms load account info is null,accountId[{}]", first.getDeviceOwnerId());
            return;
        }
        PcAccount pcAccount = pcAccounts.get(0);
        log.info("mergeSmsInfoJob invoke queryAccountInfoByDeviceOwnerId begin,account[{}],sendTime[{}]", pcAccount.getUserName(), DateUtil.convertDateToStr(new Date(last.getSendOrReceiveDate())));
        MobileAccountMainResponse response = aresFeignClient.queryAccountInfoByDeviceOwnerId(pcAccount.getUserName(), DateUtil.convertDateToStr(new Date(last.getSendOrReceiveDate())));
        log.info("mergeSmsInfoJob invoke queryAccountInfoByDeviceOwnerId end,response[{}]", response == null ? "" : JSON.toJSONString(response));
        if (response != null && response.getCode() == ResponseEnum.SUCCESS.getCode()) {
            smsChatRecordMain.setStaffId(response.getData().getStaffUserName());
        } else {
            log.error("sms staff username is null,deviceOwnerId[{}]", pcAccount.getUserName());
        }
        log.info("mergeSmsInfoJob invoke queryUidByPhone begin,phone[{}]", first.getPhone());
        String uid = aresFeignClient.queryUidByPhone(first.getPhone());
        log.info("mergeSmsInfoJob invoke queryUidByPhone end,response[{}]", uid);
        smsChatRecordMain.setUid(uid);
        Integer repeatNum = 0;
        boolean addResult = false;
        invokeAddSmsInfo(smsChatRecordMain, addResult, value, repeatNum, definedNum);
    }

    private void invokeAddSmsInfo(SmsChatRecordMain smsChatRecordMain, boolean addResult, List<PcPhoneMsg> value,
                                  Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                log.info("repeatNum:[{}],mergeSmsInfoJob add smsMain:[{}]", repeatNum, JSON.toJSONString(smsChatRecordMain));
                addResult = smsChatRecordDetailBORepository.addSmsInfo(smsChatRecordMain, value);
                log.info("repeatNum:[{}],mergeSmsInfoJob add smsInfo response:[{}]", repeatNum, addResult);
                while (repeatNum <= definedNum && !addResult) {
                    repeatNum++;
                    addResult = smsChatRecordDetailBORepository.addSmsInfo(smsChatRecordMain, value);
                    log.info("repeatNum:[{}],mergeSmsInfoJob add smsInfo response:[{}]", repeatNum, addResult);
                }
                if (!addResult) {
                    smsChatRecordMain.setId(null);
                    CompensationMergeSmsParam param = CompensationMergeSmsParam.builder()
                            .smsChatRecordMain(smsChatRecordMain)
                            .pcPhoneMsgs(value)
                            .build();
                    cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(param), CompensationBeanNameConstant.MERGE_SMS_SERVICE, "");
                } else {
                    if (smsChatRecordMain.getId() != null) {
                        smsChatRecordDetailBORepository.sendTextMq(smsChatRecordMain);
                    }
                }
            } else {
                smsChatRecordMain.setId(null);
                CompensationMergeSmsParam param = CompensationMergeSmsParam.builder()
                        .smsChatRecordMain(smsChatRecordMain)
                        .pcPhoneMsgs(value)
                        .build();
                cycleUtil.addExternalCallCompensationLog("", "", JSON.toJSONString(param), CompensationBeanNameConstant.MERGE_SMS_SERVICE, "");
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], mergeSmsInfoJob add smsInfo error", repeatNum, e);
            invokeAddSmsInfo(smsChatRecordMain, addResult, value, repeatNum, definedNum);
        }
    }

}
