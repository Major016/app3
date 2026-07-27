package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.config.SwitchConfigs;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.feign.collection.CollectionFeignClient;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.context.DistributeContext;
import cn.caijiajia.aresjob.model.AiToManualDistributeDTO;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.producer.MsgNoticeProducer;
import cn.caijiajia.aresjob.model.SendMsgNoticeDTO;
import cn.caijiajia.aresjob.threadpool.AsyncProcessQueue;
import cn.caijiajia.aresjob.util.BatchNoUtil;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresplus.dto.req.AIStopCallRequest;
import cn.caijiajia.collectionchannel.dto.req.loan.BillInfoByConditionReq;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.hutool.core.date.DateTime;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AiCaseDistributeService {

    @Autowired
    private PlcCommonJobStatusService plcCommonJobStatusService;

    @Autowired
    private PlcCommonJobStatusChildService plcCommonJobStatusChildService;

    @Autowired
    private PlcSystemParamMapper plcSystemParamMapper;

    @Autowired
    private PlcAiToManualRecordMapper plcAiToManualRecordMapper;

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;

    @Autowired
    private NumberAverageSlicingAlgorithmForAIService numberAverageSlicingAlgorithmForAIService;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private MsgNoticeProducer msgNoticeProducer;

    public void distribute(CollectionContext context) {
        //是否执行
        if(isExecute(context)){
            //执行
            execute(context);
            //后置处理
            postExecute(context);
        }
    }




    private boolean isExecute(CollectionContext context){
        String batchNo = BatchNoUtil.getSimpleBatchNo();
        Date now = new Date();
        //查询时间间隔
        PlcSystemParam intervalTimeAItoManual = plcSystemParamMapper.selectByParamCode(Constants.INTERVAL_TIME_AI_TO_MANUAL);
        if (intervalTimeAItoManual == null || StringUtils.isBlank(intervalTimeAItoManual.getParamValue())){
            log.warn("AI分案时间间隔常量未配置");
            return false;
        }
        //查询时间窗口
        PlcSystemParam aiImportTransferTime = plcSystemParamMapper.selectByParamCode(Constants.AI_IMPORT_TRANSFER_TIME);
        if (aiImportTransferTime == null || StringUtils.isBlank(aiImportTransferTime.getParamValue())){
            log.warn("AI离线转人工时段常量未配置");
            return false;
        }
        String value = aiImportTransferTime.getParamValue();
        String[] split = value.split("-");
        DateTime startTime = new DateTime(split[0]);
        DateTime endTime = new DateTime(split[1]);
        PlcCommonJobStatusChild commonJobStatusChild = plcCommonJobStatusChildService.getCommonJobStatus(batchNo, CollectionJobEnum.AI_CASE_DISTRIBUTE.name());
        if (commonJobStatusChild != null){
            //job正在执行中
            if (!StringUtils.equals(CollectionJobStatusEnum.DONE.name(), commonJobStatusChild.getStatus())) {
                log.info("AI转人工分案正在执行中");
                return false;
            }
            //存在 判断结束窗口
            if (now.after(endTime)) {
                log.info("AI转人工分案不在时间窗口内，当前时间：{}", DateUtils.convert2Str(now, DateUtils.YMDHMS2));
                return false;
            }
            //是否满足时间间隔条件
            Date createdAt = commonJobStatusChild.getCreatedAt();
            String interval = intervalTimeAItoManual.getParamValue();
            Date executeDate = DateUtils.addHourAndMinute(createdAt, 0, Integer.valueOf(interval));
            if (now.after(executeDate)) {
                context.setStartDate(startTime);
                context.setEndDate(now);
                plcCommonJobStatusService.updateCommonStatus(context.getCollectionJobEnum().name(), batchNo,
                        CollectionJobStatusEnum.RUN_ING.name());
                plcCommonJobStatusChildService.initCommonJobStatusChild(context.getCollectionJobEnum().name(), batchNo, now);
                return true;
            }
            log.info("AI转人工分案未到间隔时间：上次执行：{}，本次执行时间：{}，间隔配置：{}分钟",
                    DateUtils.convert2Str(createdAt, DateUtils.YMDHMS2), DateUtils.convert2Str(now, DateUtils.YMDHMS2), interval);
            return false;
        }else {
            //判断开始窗口 结束窗口
            if (now.before(startTime) || now.after(endTime)) {
                log.info("AI转人工分案不在时间窗口内，当前时间：{}", DateUtils.convert2Str(now, DateUtils.YMDHMS2));
                return false;
            }
            context.setStartDate(startTime);
            context.setEndDate(now);
            plcCommonJobStatusService.initCommonJobStatus(context.getCollectionJobEnum().name(), batchNo);
            plcCommonJobStatusChildService.initCommonJobStatusChild(context.getCollectionJobEnum().name(), batchNo, now);
            return true;
        }
    }

    private void postExecute(CollectionContext context){
        String batchNo = context.getBatchNo();
        AtomicLong completeCount = context.getCompleteCount();
        CollectionJobEnum collectionJobEnum = context.getCollectionJobEnum();
        plcCommonJobStatusService.updateDoneCommonJob(collectionJobEnum.name(), batchNo, completeCount.longValue());
        PlcCommonJobStatusChild commonJobStatusChild = plcCommonJobStatusChildService.getCommonJobStatus(batchNo, CollectionJobEnum.AI_CASE_DISTRIBUTE.name());
        plcCommonJobStatusChildService.updateDoneCommonJobStatus(commonJobStatusChild.getId(), completeCount.longValue());
    }

    private void execute(CollectionContext context){
        Date startDate = context.getStartDate();
        Date endDate = context.getEndDate();
        UserModel userModel = new UserModel();
        userModel.setUserName(Constants.SYSTEM_STR);
        userModel.setRealName(Constants.SYSTEM_STR);
        userModel.setUserId(Constants.SYSTEM_ID);
        List<PlcAiToManualRecord> plcAiToManualRecordList = plcAiToManualRecordMapper.selectByCreatedAtAndStatus(startDate, endDate, AllocatedStatus.TO_BE_DISTRIBUTED.name());
        Map<String, List<PlcAiToManualRecord>> aiToManualRecordMap =
                plcAiToManualRecordList.stream().collect(Collectors.groupingBy(PlcAiToManualRecord::getRuleCode));
        //循环案件
        for (Map.Entry<String, List<PlcAiToManualRecord>> entry : aiToManualRecordMap.entrySet()) {
            String ruleCode = entry.getKey();
            List<PlcAiToManualRecord> aiToManualRecordList = entry.getValue();
            PlcRuleCode plcRuleCode = plcRuleCodeMapper.findByRuleCode(ruleCode);
            //校验案件
            List<PlcCaseInfo> caseInfoList = checkCase(aiToManualRecordList);
            Map<String, List<PlcAiToManualRecord>> recordMap = aiToManualRecordList.stream().collect(Collectors.groupingBy(PlcAiToManualRecord::getAllocatedStatus));
            //更新失败信息
            List<PlcAiToManualRecord> errorRecordList = recordMap.get(AllocatedStatus.FAILED.name());
            if (CollectionUtils.isNotEmpty(errorRecordList)) {
                plcAiToManualRecordMapper.batchUpdate(errorRecordList);
            }
            List<PlcAiToManualRecord> recordList = recordMap.get(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            if (CollectionUtils.isEmpty(recordList)) {
                continue;
            }
            //无效规则码
            if(plcRuleCode == null || !StringUtils.equals(CommonState.ENABLED.name(), plcRuleCode.getStatus())){
                List<Long> idList = aiToManualRecordList.stream().map(PlcAiToManualRecord::getId).collect(Collectors.toList());
                plcAiToManualRecordMapper.updateStatusByIdList(AllocatedStatus.FAILED.name(), AiCaseFailMsgEnum.RULE_ERROR.getDesc(), idList);
                continue;
            }
            //规则码下无有效经办
            List<PlcUser> userList = userService.getDistributeUserList(plcRuleCode);
            if (CollectionUtils.isEmpty(userList)) {
                List<Long> idList = aiToManualRecordList.stream().map(PlcAiToManualRecord::getId).collect(Collectors.toList());
                plcAiToManualRecordMapper.updateStatusByIdList(AllocatedStatus.FAILED.name(), AiCaseFailMsgEnum.NO_RESOURCE.getDesc(), idList);
                continue;
            }
            LinkedList<AllotRunningModel> allotRunningModelList = initDistributeModel(new LinkedList<>(userList), plcRuleCode, recordList.size());
            //是否到达上限
            if (plcRuleCode.getAiTransferManualLimit() != null){
                if (CollectionUtils.isEmpty(allotRunningModelList)) {
                    List<Long> idList = aiToManualRecordList.stream().map(PlcAiToManualRecord::getId).collect(Collectors.toList());
                    plcAiToManualRecordMapper.updateStatusByIdList(AllocatedStatus.FAILED.name(), AiCaseFailMsgEnum.NO_RESOURCE.getDesc(), idList);
                    continue;
                }
            }
            List<String> caseNumberList = recordList.stream().map(PlcAiToManualRecord::getCaseNumber).collect(Collectors.toList());
            DistributeContext distributeContext = DistributeContext.builder()
                    .needAllotUsers(allotRunningModelList)
                    .caseInfoList(caseInfoList)
                    .ruleCode(plcRuleCode)
                    .build();
            AiToManualDistributeDTO aiToManualDistributeDTO = configs.getAiToManualDistributeDTO();
            switch (aiToManualDistributeDTO.getDistributionMode()) {
                case "NUMBER_AVERAGE_SLICING_ALGORITHM":
                    LinkedList<AllotRunningModel> allotRunningModels = numberAverageSlicingAlgorithmForAIService.allotMajor(distributeContext);
                    numberAverageSlicingAlgorithmForAIService.saveMajor(plcRuleCode, userModel, allotRunningModels, TurnType.AI_TO_MANUAL);
                    List<PlcCaseInfoRecord> caseInfoRecord = plcCaseInfoRecordMapper.isExists(caseNumberList);
                    if (CollectionUtils.isNotEmpty(caseInfoRecord)) {
                        //状态改成已分配
                        List<PlcAiToManualRecord> plcAiToManualRecord = toAiToManualRecord(caseInfoRecord);
                        plcAiToManualRecordMapper.batchUpdateByCaseNumber(plcAiToManualRecord);
                        //累加数量
                        context.getCompleteCount().addAndGet(caseInfoRecord.size());
                        List<String> allocatedCase = caseInfoRecord.stream().map(PlcCaseInfoRecord::getCaseNumber).collect(Collectors.toList());
                        //老ai停催供应商
                        aiStopCall(allocatedCase, plcRuleCode);
                        //发送消息
                        sendMsgNotice(allocatedCase, caseInfoList);
                        caseNumberList.removeAll(allocatedCase);
                    }
                    //分配剩余案件 无可分配资源
                    if (CollectionUtils.isNotEmpty(caseNumberList)) {
                        plcAiToManualRecordMapper.updateStatusByCaseNumberList(AllocatedStatus.FAILED.name(), AiCaseFailMsgEnum.NO_RESOURCE.getDesc(), caseNumberList);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    public void sendMsgNotice(List<String> allocatedCase, List<PlcCaseInfo> caseInfoList) {
        AsyncProcessQueue.execute(() -> {
            Map<String, String> customerNameMap =
                    caseInfoList.stream().collect(Collectors.toMap(PlcCaseInfo::getCaseNumber, PlcCaseInfo::getCustomerName, (v1, v2) -> v1));
            List<PlcAiToManualRecord> plcAiToManualRecord =
                    plcAiToManualRecordMapper.findByCaseNumberListAndAllocatedStatus(allocatedCase, AllocatedStatus.ALLOCATED.name());
            Map<String, PlcAiToManualRecord> aiToManualRecordMap =
                    plcAiToManualRecord.stream().collect(Collectors.toMap(k -> k.getCaseNumber(), v -> v, (v1, v2) -> v1));
            for (String caseNumber : allocatedCase) {
                //AI转人工消息
                SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
                sendMsgNoticeDTO.setCaseNumber(caseNumber);
                sendMsgNoticeDTO.setNoticeType(MsgNoticeType.BUSINESS);
                sendMsgNoticeDTO.setMsgType(NoticeMsgType.TRANSFER_TO_MANUAL);
                sendMsgNoticeDTO.setMsgName(NoticeMsgName.TRANSFER_TO_MANUAL);
                PlcAiToManualRecord aiToManualRecord = aiToManualRecordMap.get(caseNumber);
                if (aiToManualRecord == null) {
                    continue;
                }
                log.info("aiToManualRecord:{}", aiToManualRecord);
                sendMsgNoticeDTO.setMsgContent("客户" + "\"" + customerNameMap.get(caseNumber) + "\"" + String.format(Constants.MSG_FORMAT, caseNumber) + "已转人工,请跟进！");
                if(StringUtils.isNotBlank(aiToManualRecord.getExtendInfo())){
                    JSONObject extendInfo = JSONObject.parseObject(aiToManualRecord.getExtendInfo());
                    if (StringUtils.isNotBlank(extendInfo.getString(Constants.LABEL))) {
                        sendMsgNoticeDTO.setMsgContent("客户" + "\"" + customerNameMap.get(caseNumber) + "\"" + String.format(Constants.MSG_FORMAT, caseNumber) + "已转人工,原因:" + extendInfo.getString(Constants.LABEL) + ",请跟进！");
                    }
                }
                sendMsgNoticeDTO.setUserId(aiToManualRecord.getUserId());
                sendMsgNoticeDTO.setNoticeTime(new Date());
                msgNoticeProducer.sendMsgNotice(sendMsgNoticeDTO);
            }
        });
    }

    private void aiStopCall(List<String> caseNumberList, PlcRuleCode plcRuleCode) {
        if (switchConfigs.getAresAiTransferStopCallSwitch() == 1) {
            AsyncProcessQueue.execute(() -> {
                //过滤老AI场景的案件
                List<String> aiCaseNumberList = plcAiToManualRecordMapper.findByScene(caseNumberList, CaseImportSceneEnum.AI.getCode());
                log.info("老AI场景转人工停催：{}", aiCaseNumberList);
                for (String caseNumber : aiCaseNumberList) {
                    // 老AI需要调用供应商停催接口
                    try {
                        AIStopCallRequest aiStopCallRequest = new AIStopCallRequest();
                        aiStopCallRequest.setCaseNumber(caseNumber);
                        aiStopCallRequest.setSourceCode(plcRuleCode.getAiSupplierCode());
                        String result = collectionFeignClient.stopCall(aiStopCallRequest);
                        log.info("ai案件caseNumber={}转人工后停催结果为:{}", caseNumber, result);
                    } catch (Exception e) {
                        log.error("ai案件caseNumber={}停催失败,原因={}", caseNumber, e);
                    }
                }
            });
        }

    }

    private List<PlcAiToManualRecord> toAiToManualRecord(List<PlcCaseInfoRecord> caseInfoRecord) {
        List<PlcAiToManualRecord> aiToManualRecordList = new ArrayList<>(caseInfoRecord.size());
        caseInfoRecord.forEach(v -> {
            PlcAiToManualRecord plcAiToManualRecord = new PlcAiToManualRecord();
            plcAiToManualRecord.setCaseNumber(v.getCaseNumber());
            plcAiToManualRecord.setUserId(v.getCurrentCollectorId());
            plcAiToManualRecord.setAllocatedStatus(AllocatedStatus.ALLOCATED.name());
            aiToManualRecordList.add(plcAiToManualRecord);
        });
        return aiToManualRecordList;
    }

    /**
     * 停催
     * 有主催
     * 出催
     * 还款
     */
    private List<PlcCaseInfo> checkCase(List<PlcAiToManualRecord> aiToManualRecordList) {
        List<PlcCaseInfo> caseInfoList = Lists.newArrayList();
        for (PlcAiToManualRecord aiToManualRecord : aiToManualRecordList) {
            String caseNumber = aiToManualRecord.getCaseNumber();
            //有主催
            PlcCaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
            if (caseInfoRecord != null && caseInfoRecord.getCurrentCollectorId() != null) {
                aiToManualRecord.setErrorMsg(AiCaseFailMsgEnum.ALLOCATED.getDesc());
                aiToManualRecord.setAllocatedStatus(AllocatedStatus.FAILED.name());
                continue;
            }
            PlcCaseInfo caseInfo = plcCaseInfoMapper.findByCaseNumberForDistribute(caseNumber);
            if (caseInfo == null) {
                aiToManualRecord.setErrorMsg(AiCaseFailMsgEnum.OTHER.getDesc());
                aiToManualRecord.setAllocatedStatus(AllocatedStatus.FAILED.name());
                continue;
            }
            //停催 stop_expire_date
            if (caseInfo.getStopExpireDate() != null) {
                aiToManualRecord.setErrorMsg(AiCaseFailMsgEnum.CASE_STOP.getDesc());
                aiToManualRecord.setAllocatedStatus(AllocatedStatus.FAILED.name());
                continue;
            }
            //出催
            String collectionStatus = caseInfo.getCollectionStatus();
            if (StringUtils.isNotBlank(collectionStatus)
                    && StringUtils.equals(Constants.OUT_COLLLECTION, collectionStatus)) {
                aiToManualRecord.setErrorMsg(AiCaseFailMsgEnum.OUT_COLLECTION.getDesc());
                aiToManualRecord.setAllocatedStatus(AllocatedStatus.FAILED.name());
                continue;
            }
            //还款
            BillInfoByConditionReq condition = new BillInfoByConditionReq();
            condition.setUid(caseInfo.getUid());
            condition.setRange(Constants.L);
            List<String> status = Lists.newArrayList(LoanStatusEnum.O.name(), LoanStatusEnum.T.name());
            condition.setStatus(status);
            condition.setTenantCode(caseInfo.getTenantCode());
            TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
            try {
                tnqBillRespFeignV2 = collectionChannelFeignClient.getBillInfoByCondition(condition);
            } catch (Exception e) {
                log.error("查询用户是否已还款失败,uid:{}", caseInfo.getUid(), e);
            }
            if (tnqBillRespFeignV2 != null && CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
                aiToManualRecord.setErrorMsg(AiCaseFailMsgEnum.REPAYED.getDesc());
                aiToManualRecord.setAllocatedStatus(AllocatedStatus.FAILED.name());
                continue;
            }
            caseInfoList.add(caseInfo);
        }
        return caseInfoList;
    }



    public LinkedList<AllotRunningModel> initDistributeModel(LinkedList<PlcUser> userList, PlcRuleCode ruleCode, Integer caseCount) {
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Integer defaultLimit = configs.getAiTransferManualLimitDefaultValue();
        //经办为空
        if (CollectionUtils.isEmpty(userList)) {
            return distributeModels;
        }
        //查询经办存量案件数 （当天）
        List<Long> userIdList = userList.stream().map(PlcUser::getId).collect(Collectors.toList());
        List<PlcCaseInfoRecord> caseInfoRecordList = plcCaseInfoRecordMapper.findByCurrentCollectorId(userIdList, ruleCode.getRuleCode());
        Map<Long, List<PlcCaseInfoRecord>> caseInfoRecordMap = caseInfoRecordList.stream().collect(Collectors.groupingBy(PlcCaseInfoRecord::getCurrentCollectorId));
        //规则码配置转人工上限
        Long aiTransferManualLimit = ruleCode.getAiTransferManualLimit();
        //参与分案的经办分案系数之和
        BigDecimal allProportion = userList.stream().map(PlcUser::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        //实例化迭代器
        Iterator<PlcUser> iterator = userList.iterator();
        while (iterator.hasNext()) {
            PlcUser user = iterator.next();
            AllotRunningModel preExecution = new AllotRunningModel();
            List<PlcCaseInfoRecord> caseInfoRecords = caseInfoRecordMap.get(user.getId());
            Integer userCaseSize = CollectionUtils.isNotEmpty(caseInfoRecords) ? caseInfoRecords.size() : 0;
            if(aiTransferManualLimit != null){
                preExecution.setAiTransferManualLimit(aiTransferManualLimit.intValue());
            }else {
                preExecution.setAiTransferManualLimit(defaultLimit);
            }
            // 应分配案件数=((待分配案件数+已分配案件总数) / 所有经办的分案系数和) * 经办分案系数 - 经办已分配案件数
            BigDecimal multiply = new BigDecimal(caseCount).add(new BigDecimal(caseInfoRecordList.size()))
                    .divide(allProportion, 0, RoundingMode.DOWN)
                    .multiply(user.getProportion())
                    .subtract(new BigDecimal(userCaseSize))
                    .setScale(0, RoundingMode.DOWN);
            int thisCaseCount = multiply.intValue();
            log.info("切片算法，规则码：{},经办:{},应分配案件数:{}", ruleCode.getRuleCode(), user.getRealName(), thisCaseCount);
            if (thisCaseCount <= 0) {
                // 经办待分配案件数小于0，移除经办
                iterator.remove();
                log.info("切片算法，规则码：{},应分配案件数小于0移除经办:{}", ruleCode, user.getRealName());
                return initDistributeModel(userList, ruleCode, caseCount);
            }
            preExecution.setThisCaseCount(thisCaseCount);
            preExecution.setHandleId(user.getId());
            preExecution.setRuleCode(ruleCode.getRuleCode());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            preExecution.setProportion(user.getProportion());
            preExecution.setStockCount(userCaseSize);
            preExecution.setAiTransferManualFlag(preExecution.getStockCount() >= preExecution.getAiTransferManualLimit());
            preExecution.setRandomValue(Math.random());
            distributeModels.add(preExecution);
        }
        //剔除已到达规则码上限经办
        long count = distributeModels.stream().filter(AllotRunningModel::getAiTransferManualFlag).count();
        if(count > 0){
            distributeModels = checkDistributeModel(distributeModels, caseCount);
        }
        //经办随机
        distributeModels.sort(Comparator.comparing(AllotRunningModel::getRandomValue));
        return distributeModels;
    }


    public LinkedList<AllotRunningModel> checkDistributeModel(LinkedList<AllotRunningModel> waitAllotModelList, Integer caseCount) {
        //过滤未达规则码上限的经办
        waitAllotModelList = waitAllotModelList.stream().filter(v -> !v.getAiTransferManualFlag())
                .collect(Collectors.toCollection(LinkedList::new));
        if (CollectionUtils.isEmpty(waitAllotModelList)) {
            return waitAllotModelList;
        }
        long allStockCount = waitAllotModelList.stream().mapToLong(AllotRunningModel::getStockCount).sum();
        //参与分案的经办分案系数之和
        BigDecimal allProportion = waitAllotModelList.stream().map(AllotRunningModel::getProportion)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        for (AllotRunningModel user : waitAllotModelList) {
            // 应分配案件数=((待分配案件数+已分配案件总数) / 所有经办的分案系数和) * 经办分案系数 - 经办已分配案件数
            BigDecimal multiply = new BigDecimal(caseCount).add(new BigDecimal(allStockCount))
                    .divide(allProportion, 0, RoundingMode.DOWN)
                    .multiply(user.getProportion())
                    .subtract(new BigDecimal(user.getStockCount()))
                    .setScale(0, RoundingMode.DOWN);
            user.setThisCaseCount(multiply.intValue());
        }
        long count = waitAllotModelList.stream().filter(v -> v.getThisCaseCount() > 0).count();
        if(waitAllotModelList.size() != count){
            waitAllotModelList = waitAllotModelList.stream().filter(v -> v.getThisCaseCount() > 0)
                    .collect(Collectors.toCollection(LinkedList::new));
            log.info("过滤之后存在ThisCaseCount小于0的数据 waitAllotModelList：{}, count:{}", waitAllotModelList.size(), count);
            log.info("异常过滤：{}", waitAllotModelList);
            return checkDistributeModel(waitAllotModelList, caseCount);
        }
        log.info("正常过滤：{}", waitAllotModelList);
        return waitAllotModelList;
    }

}
