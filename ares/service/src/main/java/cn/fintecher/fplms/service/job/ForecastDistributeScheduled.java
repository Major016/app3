package cn.fintecher.fplms.service.job;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 预测外呼分案
 */
@Service
@Slf4j
public class ForecastDistributeScheduled {

    @Autowired
    private RuleCodeRepository ruleCodeRepository;
    @Autowired
    private AllotCaseService allotCaseService;
    @Autowired
    private CaseTaskLogService caseTaskLogService;
    @Autowired
    private UserService userService;
    @Autowired
    private DayJobLogService dayJobLogService;
    @Autowired
    private ManualDayJobLogService manualDayJobLogService;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private PlcCasePtpCheckRecordRepository casePtpCheckRecordRepository;
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;
    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Value("${ares.surplus.query.url}")
    private String surplusQueryUrl;

    @Value("${ares.surplus.query.key}")
    private String surplusQueryKey;

    private String distributeFlagKeyFirst = "ares_forecast_distribute_status:";

    @Resource(name = "numberAverageSliceNoStockAlgorithmImpl")
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Autowired
    private AllocatedCaseService allocatedCaseService;

    @Autowired
    private RepayResultRecordRepository repayResultRecordRepository;

    @Autowired
    private SwitchConfigs switchConfigs;

    /**
     * 添加预测外呼活动
     *
     * @param campaign 活动名称
     */
    public void initForecastCampaign(String campaign) {
        Boolean hasKey = jacksonObjectRedisTemplate.hasKey(surplusQueryKey);
        if (Boolean.FALSE.equals(hasKey)) {
            // 当前key不存在，放入当前活动
            Set<String> campaignSet = new HashSet<>();
            campaignSet.add(campaign);
            putActionToRedis(campaignSet);
            return;
        }

        String campaignList = (String) jacksonObjectRedisTemplate.opsForValue().get(surplusQueryKey);
        if (StringUtils.isEmpty(campaignList)) {
            Set<String> campaignSet = new HashSet<>();
            campaignSet.add(campaign);
            putActionToRedis(campaignSet);
            return;
        }

        JSONObject jsonObject = JSON.parseObject(campaignList);
        JSONArray resultList = JSON.parseArray(JSON.toJSONString(jsonObject.get("queryCampaignList")));
        Set<String> querySet = new HashSet<>();
        resultList.stream().iterator().forEachRemaining(r -> querySet.add((String) r));
        // 当前key不存在，更新活动
        if (!querySet.contains(campaign)) {
            querySet.add(campaign);
            putActionToRedis(querySet);
        }
    }

    private void putActionToRedis(Set<String> campaignSet) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("queryCampaignList", campaignSet);

        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        log.info("放入预测外呼活动名单:{}", jsonObject);
        jacksonObjectRedisTemplate.opsForValue().set(surplusQueryKey, jsonObject.toJSONString(), expiredTime, TimeUnit.SECONDS);
    }

    /**
     * 预测外呼剩余名单量查询
     */
    public int surplusQuery() {
        Boolean hasKey = jacksonObjectRedisTemplate.hasKey(surplusQueryKey);
        if (Boolean.FALSE.equals(hasKey)) {
            return -1;
        }

        String campaignList = (String) jacksonObjectRedisTemplate.opsForValue().get(surplusQueryKey);
        if (StringUtils.isEmpty(campaignList)) {
            log.info("预测外呼活动名称查询返回空");
            return -1;
        }

        log.info("调用亿讯剩余名单查询接口，请求参数:{}", campaignList);
        // 调用亿讯剩余名单查询接口
        String result = HttpUtil.doPostJson(surplusQueryUrl, campaignList);
        if (StringUtils.isEmpty(result)) {
            log.info("预测外呼剩余名单查询返回空");
            return -1;
        }
        log.info("调用亿讯剩余名单查询接口，返回参数:{}", result);

        Map<Object, Boolean> requestMap = new HashMap<>();
        JSONArray ruleCodeList = JSON.parseObject(campaignList).getJSONArray("queryCampaignList");
        ruleCodeList.forEach(ruleCode -> requestMap.put(ruleCode, false));

        JSONObject jsonObject = JSON.parseObject(result);
        JSONArray resultList = JSON.parseArray(JSON.toJSONString(jsonObject.get("result")));
        resultList.stream().iterator().forEachRemaining(r -> {
            JSONObject parseObject = JSON.parseObject(JSON.toJSONString(r));

            if ("0".equals(parseObject.get("surplus")) && requestMap.containsKey(parseObject.get("campaignName"))) {
                // 当前活动当天没有发生分案，进行预测外呼分案
                requestMap.put(parseObject.get("campaignName"), true);
            } else {
                if ((parseObject.getInteger("surplus")) <= 1) {
                    String key = parseObject.getString("campaignName");
                    key = "ares.surplusQuery." + key;
                    Boolean aBoolean = jacksonObjectRedisTemplate.hasKey(key);

                    if (Boolean.TRUE.equals(aBoolean)) {
                        // 超过五分钟还存在当前名单数，按预测外呼结束处理
                        jacksonObjectRedisTemplate.delete(key);

                        if (requestMap.containsKey(parseObject.get("campaignName"))) {
                            log.info("超过五分钟还存在当前名单数，按预测外呼结束处理, 活动号:{}", parseObject.get("campaignName"));
                            requestMap.put(parseObject.get("campaignName"), true);
                        }

                    } else {
                        jacksonObjectRedisTemplate.opsForValue().set(key, "10", 5, TimeUnit.MINUTES);
                    }
                }
            }
        });
        Set<String> campaignSet = new HashSet<>();
        requestMap.forEach((k, v) -> {
            if (v) {
                // 剩余名单为空
                // 查询今天预测外呼是否发生自动分案
                String distributeFlagKey = distributeFlagKeyFirst + DateUtil.today() + ":" + k;
                Boolean status = jacksonObjectRedisTemplate.hasKey(distributeFlagKey);

                if (Boolean.TRUE.equals(status)) {
                    log.info("当前规则码今日已发生分案， 规则码:{}", k);
                } else {
                    // 查找最新的批次号
                    String batchNo = batchJobStatusRepository.findBatchJobStatus();
                    log.info("预测外呼自动分案开始，批次号:{}, 规则码:{}", batchNo, k);
                    distributeCaseByRuleCode(batchNo, null, k.toString());
                }
            } else {
                campaignSet.add(k.toString());
            }
        });

        if (campaignSet.isEmpty()) {
            // 所有活动剩余名单为0，删除剩余名单查询key
            jacksonObjectRedisTemplate.delete(surplusQueryKey);
            log.info("预测外呼剩余名单查询key删除:{}", surplusQueryKey);
        } else {
            putActionToRedis(campaignSet);
        }

        return 0;
    }

    public void distributeCaseByRuleCode(String batchNo, UserModel userModel, String forecastRuleCode) {
        //日批监控日志
        Date beginDate = new Date();
        int ruleCodeSize;
        StringBuilder runSize = new StringBuilder();
        StringBuilder notRunSize = new StringBuilder();
        /*
         *   查找所有有效的规则码信息(预测外呼)
         */
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.FORECAST)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED));
        queueBuilder.and(QRuleCode.ruleCode1.ruleCode.eq(forecastRuleCode));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        ruleCodeSize = ruleCodeList.size();
        if (ruleCodeList.isEmpty()) {
            log.info("预测外呼自动分案-当前没有符合运行条件的规则码，{}", LocalDateUtils.getDateStr());
            return;
        }
        // 新增一条分案任务，状态为处理中
        TaskLog taskLog = caseTaskLogService.insertTaskLog(TaskType.PRODUCTION);
        CountDownLatch latch = new CountDownLatch(ruleCodeList.size());
        ruleCodeList.forEach(ruleCode -> AsyncProcessQueue.execute(() -> {
            /**
             * 当前规则码下的经办信息
             */
            try {
                List<Handle> handleList = new ArrayList<>(ruleCode.getHandleSet());
                if (handleList.isEmpty()) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("预测外呼自动分案-该规则码下{}:没有配置的经办信息!", ruleCode.getRuleCode());
                    return;
                }
                //催收资源
                List<User> userList = userService.userList(handleList.stream().map(Handle::getUserId).collect(Collectors.toList()));
                //催收资源明细
                List<User> allUserInfo = new CopyOnWriteArrayList<>(new ArrayList<>());
                allUserInfo.addAll(userList);
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<User> users = allotCaseService.collectionFiltration(userList.stream().map(User::getId).collect(Collectors.toList()));
                /*
                 * 过滤分案开关 如果经办的分案开关为关闭状态，则不分配
                 **/
//                            List<User> users = userList.stream().filter(user -> Objects.equals(user.getCaseSwitch().name(), SwitchState.OPEN.name())).collect(Collectors.toList());
                if (users.isEmpty()) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("预测外呼自动分案-该规则码下{}:催收资源未参与分案!", ruleCode.getRuleCode());
                    return;
                }
                // 当日已经下了p的案件
                List<String> ptpCaseList = casePtpCheckRecordRepository.findTodayPtpCase(DateUtil.beginOfDay(new Date()).toString(), DateUtil.endOfDay(new Date()).toString());
                /*
                 * 查找属于该规则码下的客户信息
                 **/
                List<CaseInfo> caseInfoList = caseInfoRecordService.caseInfosByRuleCode(ruleCode.getRuleCode(), batchNo, ptpCaseList);
                // 过滤掉已还款的案件
                if(switchConfigs.getCaseSwitch()==1){
                    List<String> caseNumbers = caseInfoList.stream().map(CaseInfo::getCaseNumber).distinct().collect(Collectors.toList());
                    List<Map<String, Object>> repayResultRecords = repayResultRecordRepository.findCaseNumbers(caseNumbers);
                    Map<String, BigDecimal> repeyResultMap = repayResultRecords.stream()
                            .collect(Collectors.groupingBy(e -> (String) e.get("caseNumber"),
                                    Collectors.mapping(e -> (BigDecimal) e.get("repayAmount"), Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
                    caseInfoList = caseInfoList.stream()
                            .filter(e -> !(repeyResultMap.get(e.getCaseNumber())!=null && repeyResultMap.get(e.getCaseNumber()).compareTo(e.getTotalOverdueAmount())>=0))
                            .collect(Collectors.toList());
                }
                if (caseInfoList.isEmpty()) {
                    //未运行的规则码
                    notRunSize.append(ruleCode.getRuleCode()).append(",");
                    log.info("预测外呼自动分案-该规则码下{}:没有客户信息!", ruleCode.getRuleCode());
                    return;
                }
                /**
                 * 如果当前规则码的留案日期类型是逾期天数N天，需要判断N是否大于此规则码下最大逾期天数
                 * 小于案件最大逾期天数则不分案
                 */
                if (Objects.equals(ruleCode.getLockEndDate(), LockEndDate.OVERDUE_DAYS)) {
                    CaseInfo caseInfo = caseInfoList.stream().sorted(Comparator.comparing(CaseInfo::getOverdueDays).reversed()).collect(Collectors.toList()).get(0);
                    if (ruleCode.getExpireDay() < caseInfo.getOverdueDays()) {
                        // 未运行的规则码
                        notRunSize.append(ruleCode.getRuleCode()).append(",");
                        log.info("预测外呼自动分案-该规则码下{}:设置逾期天数小于规则码下案件的最大逾期天数，规则码下案件不进行分案!", ruleCode.getRuleCode());
                        return;
                    }
                }
                switch (ruleCode.getDistributionMode()) {
                    case NUMBER_AVERAGE:
                        // 户数均分
                        allotCaseService.allotNumberAverage(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    case NUMBER_WATER:
                        // 户数注水
                        allotCaseService.allotNumberWater(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    case NUMBER_AVERAGE_SLICING_ALGORITHM:
                        // 户数均分-切片算法
                        allotCaseService.allotNumberAverageSlicingAlgorithm(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    case NUMBER_AVERAGE_SLICE_NO_STOCK:
                        LinkedList<AllotRunningModel> allocatedUserList = numberAverageSliceNoStockAlgorithm.execute(ruleCode, caseInfoList, users);
                        allocatedCaseService.saveAllotCaseInfo(ruleCode, taskLog, null, allUserInfo, allocatedUserList,null);
                        break;
                    case NUM_AVG_SLICING_ALGORITHM_V2:
                        allotCaseService.allotNumberAverageSlicingAlgorithmV2(caseInfoList, users, ruleCode, taskLog, allUserInfo);
                        break;
                    default:
                        break;
                }
                caseTaskLogService.updateTaskLog(taskLog.getId(), caseInfoList.size(), userList.size());
                //运行的规则码
                runSize.append(ruleCode.getRuleCode()).append(",");
            } catch (Exception e) {
                e.printStackTrace();
                log.error("预测外呼自动分案-规则码code：{},分案失败：{}", ruleCode.getRuleCode(), e);
                caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.FAILURE, null);
            } finally {
                latch.countDown();
            }
        }));
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("预测外呼自动分案-预测外呼分案异常{}", e);
            Thread.currentThread().interrupt();
        }
        // 更新分案任务的状态
        caseTaskLogService.updateTaskLogStatus(taskLog.getId(), TaskStatus.SUCCESS, null);
        //插入日批监控日志
        String formatLog = String.format("预测外呼自动分案,运行规则码：%d个,已运行规则码为：%s,未运行规则码为：%s", ruleCodeSize, runSize, notRunSize);
        dayJobLogService.saveAllotCaseJobLog(batchNo, beginDate, formatLog);
        //用户不为空的为手动运行规则码
        if (Objects.nonNull(userModel)) {
            manualDayJobLogService.saveManualDayJob(userModel, TaskStatus.SUCCESS, ruleCodeSize, runSize.toString(), notRunSize.toString(), null, OperatorType.MANUAL_RULE_CODE);
        }

        // 添加当前规则码分案标识
        String key = distributeFlagKeyFirst + DateUtil.today() + ":" + forecastRuleCode;
        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        log.info("放入预测外呼分案标识:{}", key);
        jacksonObjectRedisTemplate.opsForValue().set(key, "1", expiredTime, TimeUnit.SECONDS);
    }

}
