package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.ContactRelationEnum;
import cn.caijiajia.aresjob.job.context.AiAutoSummaryContext;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.copilot.common.req.AIOfflineSummaryReq;
import cn.caijiajia.copilot.common.resp.ai.AIOfflineSummaryResp;
import cn.caijiajia.copilot.feignclient.SummaryFeignClient;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.StopWatch;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 智能摘要服务
 */
@Service
@Slf4j
public class AiAutoSummaryService {

    @Autowired
    private Configs configs;

    @Resource(name = "aresjob")
    private IRedisClient<String, String> stringStringRedisClient;

    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;

    @Resource(name = "aresjobAiAutoSummaryExecutor")
    private ThreadPoolTaskExecutor aresjobAiAutoSummaryExecutor;

    @Resource
    private SummaryFeignClient summaryFeignClient;

    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private PlcAiAutoRecordMapper plcAiAutoRecordMapper;

    @Resource
    private PlcPersonalContactMapper plcPersonalContactMapper;

    @Resource
    private PlcPhoneCodeMapper plcPhoneCodeMapper;

    private static final String AI_AUTO_SUMMARY_PROCESSING_TIME = "AI_AUTO_SUMMARY_PROCESSING_TIME";

    /**
     *  执行
     * @param context context
     */
    public void execute(AiAutoSummaryContext context) {
        List<PlcCallRecord> plcCallRecords;
        //先判断是手动还是自动的
        if (context.getManual()) {
            //手动
            Date startTime = context.getStartTime();
            Date endTime = context.getEndTime();
            List<String> callIdList = context.getCallIdList();
            if(CollectionUtils.isEmpty(callIdList)){
                //判断时间是否正确
                if(startTime.compareTo(endTime) >0){
                    log.warn("不符合规则 startTime:{},endTime:{}", startTime, endTime);
                    return;
                }
                plcCallRecords = plcCallRecordMapper.selectByOfflineAISummary(startTime, endTime);
            } else {
                //根据callId查询
                plcCallRecords = plcCallRecordMapper.selectByCallIdList(callIdList);

            }
        } else {
            //先判断redis中是否有数据
            Date startTime = DateUtil.currentDay();
            String updateTimeStr = stringStringRedisClient.getRedisOps().opsForValue().get(AI_AUTO_SUMMARY_PROCESSING_TIME);
            if (StringUtils.isNotEmpty(updateTimeStr)) {
                Date date = DateUtil.parseDateTime(updateTimeStr, DateUtil.YMDHMS2);
                if (Objects.nonNull(date)) {
                    startTime = date;
                }

            }
            Integer limit = configs.getAresJobAiAutoCallRecordLimit();
            plcCallRecords = plcCallRecordMapper.selectByUpdateTime(startTime, limit);
            if(CollectionUtils.isNotEmpty(plcCallRecords)){
                startTime = plcCallRecords.get(0).getUpdatedAt();
            }
            //有数据把时间更新
            String startTimeStr = DateUtil.convert2Str(startTime, DateUtil.YMDHMS2).trim();
//            stringStringRedisClient.getRedisOps().opsForValue().set(AI_AUTO_SUMMARY_PROCESSING_TIME, startTimeStr, 60 * 60 * 2);
            stringStringRedisClient.set(AI_AUTO_SUMMARY_PROCESSING_TIME, startTimeStr);
        }
        //如果为空，就跳过
        if (CollectionUtils.isEmpty(plcCallRecords)) {
            log.warn("AiAutoSummaryService没有数据：{}", context);
            return;
        }
        log.info("AiAutoSummaryService：开始执行：{}, 数据量：{}", context, plcCallRecords.size());
        //先获取最后一个数据的时间
        Date lastTime = plcCallRecords.get(plcCallRecords.size() - 1).getUpdatedAt();
        List<PlcCallRecord> callRecordList = plcCallRecords.stream().sorted(Comparator.comparing(PlcCallRecord::getTalkLength)).collect(Collectors.toList());
        List<List<PlcCallRecord>> partition = Lists.partition(callRecordList, configs.getAiAutoSummaryBatchSize());
        for(List<PlcCallRecord> plcCallRecordList : partition) {
            //用线程池调用
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            executorHandler(plcCallRecordList);
            stopWatch.stop();
            List<String> callIdList = plcCallRecordList.stream().map(PlcCallRecord::getCallId).collect(Collectors.toList());
            log.info("AiAutoSummaryService：处理完成：{}, 耗时：{}", callIdList, stopWatch.getTotalTimeMillis());
        }
        //等全部处理完之后再更新最后的时间 {}
        if (!context.getManual()) {
            String trim = DateUtil.convert2Str(lastTime, DateUtil.YMDHMS2).trim();
//        stringStringRedisClient.getRedisOps().opsForValue().set(AI_AUTO_SUMMARY_PROCESSING_TIME, trim, 60 * 60 * 2);
            stringStringRedisClient.set(AI_AUTO_SUMMARY_PROCESSING_TIME, trim);
        }
    }

    /**
     * 批量处理
     * @param plcCallRecordList plcCallRecordList
     */
    private void executorHandler(List<PlcCallRecord> plcCallRecordList){
        //根据通话时长排序
        CountDownLatch latch = new CountDownLatch(plcCallRecordList.size());
        plcCallRecordList.forEach(e ->
        {
            try{
                aresjobAiAutoSummaryExecutor.execute(() -> handleAiAutoSummary(e, latch));
            } catch (Exception e2) {
                log.warn("executorHandler：ai小结error", e2);
                latch.countDown();
            }
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("executorHandler：ai小结error", e);
        }
    }

    /**
     * 处理智能摘要
     * @param plcCallRecord plcCallRecord
     * @Param latch latch
     * @return Boolean
     */
    private Boolean handleAiAutoSummary(PlcCallRecord plcCallRecord, CountDownLatch latch) {
        try {
            //构建参数
            AIOfflineSummaryReq req = new AIOfflineSummaryReq();
            //就是存在表里获取不到联系人的id  有些手工拨号或者呼入，caseNumber也可能为空
            String caseNumber = plcCallRecord.getCaseNumber();
            if (StringUtils.isNotEmpty(caseNumber)) {
                PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.findByCaseNumber(caseNumber);
                if(Objects.nonNull(plcCaseInfo)){
                    req.setUid(plcCaseInfo.getUid());
                    req.setCustomerName(plcCaseInfo.getCustomerName());
                }
            }
            PlcUser plcUser = plcUserMapper.selectByPrimaryKey(plcCallRecord.getOperatorId());
            PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
            PlcDepartment parentDep = plcDepartmentMapper.selectByPrimaryKey(plcDepartment.getParentId());

            String socialRelations = plcCallRecord.getSocialRelations();
            req.setCallId(plcCallRecord.getCallId());

            if("aochuang".equals(plcCallRecord.getTelService())){
                req.setCallType("workPhone");
            }else{
                req.setCallType(plcCallRecord.getTelService());
            }

            req.setContactRelation(socialRelations);
            req.setSource("postLoan");
            req.setAiContactRelation(ContactRelationEnum.ONESELF.getDesc().equals(socialRelations) ? ContactRelationEnum.ONESELF.getDesc() : ContactRelationEnum.THIRD_PARTY.getDesc());
            req.setCallStartTime(plcCallRecord.getAnswerTime());
            req.setCallDuration(plcCallRecord.getTalkLength());
            req.setAgentId(plcUser.getUserName());
            req.setAgentName(plcUser.getRealName());
            req.setAgentOrganization(plcDepartment.getDeptName());
            req.setAgentWorkplace(plcUser.getJobMarket());
            req.setAgentManager(plcDepartment.getDeptOwnerRealName());
            //可能存在没有上级的情况
            if (Objects.nonNull(parentDep)) {
                req.setAgentDirector(parentDep.getDeptOwnerRealName());
            }
            req.setPhoneType(plcCallRecord.getPhoneType());
            //调用接口
            AIOfflineSummaryResp resp = summaryFeignClient.generateSummary(req);
            if (Objects.nonNull(resp) && "suc".equals(resp.getStatus())) {
                log.info("AiAutoSummaryService：成功， callId:{}",plcCallRecord.getCallId());
                PlcAiAutoRecord plcAiAutoRecord = new PlcAiAutoRecord();
                Long contId = plcCallRecord.getContId();
                Integer callType = plcCallRecord.getCallType();
                if(Objects.nonNull(contId) && contId > 0){
                    PlcPersonalContact personalContact = plcPersonalContactMapper.selectByPrimaryKey(contId);
                    plcAiAutoRecord.setTargetPhone(personalContact.getContValue());
                    plcAiAutoRecord.setContName(personalContact.getContName());
                } else {
                    //没有联系人，根据callRecord的callType来获取电话号码
                    if(Objects.nonNull(callType)){
                        if(2 == callType || 6 == callType){
                            plcAiAutoRecord.setTargetPhone(plcCallRecord.getAni());
                        } else {
                            plcAiAutoRecord.setTargetPhone(plcCallRecord.getDnis());
                        }
                    }
                }
                plcAiAutoRecord.setCallId(plcCallRecord.getCallId());
                plcAiAutoRecord.setSummary(resp.getSummary());
                plcAiAutoRecord.setCaseNumber(caseNumber);
                plcAiAutoRecord.setCommunicateResult(resp.getResult());
                plcAiAutoRecord.setCreatedAt(new Date());
                plcAiAutoRecord.setUpdatedAt(new Date());
                plcAiAutoRecord.setOperatorTime(plcCallRecord.getUpdatedAt());
                plcAiAutoRecord.setOperatorId(plcCallRecord.getOperatorId());
                plcAiAutoRecord.setOperatorRealName(plcUser.getRealName());
                plcAiAutoRecord.setRelationShip(socialRelations);
                //根据resp.getResult()其实就是电话码的中文名称
                String phoneCode = plcPhoneCodeMapper.selectTelephoneCodeByPhoneCode(resp.getResult());

                plcAiAutoRecord.setPhoneCode(phoneCode);
                plcAiAutoRecord.setCallType(callType);
                plcAiAutoRecordMapper.insertSelective(plcAiAutoRecord);
            } else {
                log.warn("AiAutoSummaryService：失败， callId:{}, failReason:{}",plcCallRecord.getCallId(), resp.getFailReason());
                return false;
            }
            //保存数据
        } catch (Exception e) {
            log.warn("AiAutoSummaryService：调用接口异常， callId:{}",plcCallRecord.getCallId() , e);
            return false;
        } finally {
            latch.countDown();
        }
        return true;
    }

}
