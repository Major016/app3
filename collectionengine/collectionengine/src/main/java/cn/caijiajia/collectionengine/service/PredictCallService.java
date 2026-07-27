package cn.caijiajia.collectionengine.service;


import cn.caijiajia.collectioncore.common.req.PredictCallPushCaseInfoAddReq;
import cn.caijiajia.collectioncore.common.vo.PredictCallRoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.PredictCallStrategyVo;
import cn.caijiajia.collectioncore.domain.enums.ContactTypeEnum;
import cn.caijiajia.collectioncore.feignclient.PredictCallFeignClient;
import cn.caijiajia.collectionengine.bo.PredictCallStrategyContext;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.feign.AresFeignClient;
import cn.caijiajia.collectionengine.resp.AresCaseAndContactInfoResp;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.conditioncomputestarter.resp.ComputeResp;
import cn.caijiajia.conditioncomputestarter.service.ConditionComputeService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseFailMsgEnum.*;
import static cn.caijiajia.collectioncore.domain.enums.PredictCallPushCaseStatusEnum.*;

@Service
@Slf4j
public class PredictCallService {


    public static Map<String, PredictCallStrategyVo> ruleCodeStrategyCache = Maps.newConcurrentMap();

    public static Map<String, List<PredictCallRoundStrategyVo>> roundStrategyCache = Maps.newConcurrentMap();

    @Resource
    private PredictCallFeignClient predictCallFeignClient;

    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private AresFeignClient aresFeignClient;

    @Autowired
    private ConditionComputeService conditionComputeService;


    /**
     * 加载主策略及轮次策略等信息进入缓存
     */
    public void loadStrategyMetaData(String strategyCode) {
        // 查询已启用策略数据加载至缓存
        List<PredictCallStrategyVo> strategyList = null;
        try {
            strategyList = predictCallFeignClient.listEnabledStrategy(strategyCode);
        } catch (Exception e) {
            log.error("预测外呼查询可用策略异常", e);
        }
        if (CollectionUtils.isEmpty(strategyList)) {
            log.error("预测外呼可用策略为空");
            return;
        }
        for (PredictCallStrategyVo predictCallStrategyVo : strategyList) {
            if (StringUtils.isBlank(predictCallStrategyVo.getRuleCode())) {
                continue;
            }
            String[] ruleCodeList = predictCallStrategyVo.getRuleCode().split(",");
            for (String ruleCode : ruleCodeList) {
                ruleCodeStrategyCache.put(ruleCode, predictCallStrategyVo);
            }
        }
        // 查询轮次策略数据
        Set<String> strategyCodes = strategyList.stream().map(PredictCallStrategyVo::getStrategyCode).collect(Collectors.toCollection(HashSet::new));
        CountDownLatch latch = new CountDownLatch(strategyCodes.size());
        strategyCodes.forEach(e -> threadPoolTaskExecutor.execute(() -> loadRoundStrategy(e, latch)));
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("获取策略对应的轮次策略异常", e);
        }
    }


    /**
     * 清除策略缓存
     */
    public void removeStrategyCache() {
        PredictCallService.ruleCodeStrategyCache.clear();
        PredictCallService.roundStrategyCache.clear();
    }


    /**
     * 执行轮次策略
     */
    public void executeRoundStrategy(CollectionCaseInfo caseInfo, PredictCallStrategyContext context) {
        caseInfo.setBatchNo(context.getBatchNo());
        // 获取案件及联系人信息
        AresCaseAndContactInfoResp caseAndContactInfo = null;
        try {
            caseAndContactInfo = aresFeignClient.getCaseAndContactInfo(caseInfo.getCustomerNo());
        } catch (Exception e) {
            log.error("获取ares案件及联系人信息失败,customerNo:{}", caseInfo.getCustomerNo(), e);
            throw e;
        }
        // 案件信息构建成策略输入项
        Map<String, Object> params = buildStrategyFacts(caseAndContactInfo);
        // 联系人信息转换成Map,key为联系人类型，value为联系人信息
        if (caseAndContactInfo == null || CollectionUtils.isEmpty(caseAndContactInfo.getContactInfoVos())) {
            log.error("customerNo:{},案件对应的联系人信息为空", caseInfo.getCustomerNo());
            throw new CjjClientException();
        }
        Map<String, AresCaseAndContactInfoResp.ContactInfoVo> contactInfoMap = caseAndContactInfo.getContactInfoVos().stream()
                .collect(Collectors.toMap(AresCaseAndContactInfoResp.ContactInfoVo::getContactType,
                        contactInfoVo -> contactInfoVo,
                        (oldValue, newValue) -> oldValue));
        // 获取主策略
        PredictCallStrategyVo masterStrategy = PredictCallService.ruleCodeStrategyCache.get(caseInfo.getRuleCode());
        if (masterStrategy == null) {
            log.error("规则码:{}对应策略不存在", caseInfo.getRuleCode());
            throw new CjjClientException();
        }
        // 获取轮次策略
        List<PredictCallRoundStrategyVo> roundStrategyVos = PredictCallService.roundStrategyCache.get(masterStrategy.getStrategyCode());
        if (CollectionUtils.isEmpty(roundStrategyVos)) {
            log.error("规则码:{},策略code:{}对应的轮次策略不存在",masterStrategy.getStrategyCode(), caseInfo.getRuleCode());
            throw new CjjClientException();
        }
        // 执行策略
        List<PredictCallPushCaseInfoAddReq> predictCallPushCaseInfoAddReqs = roundStrategyVos.stream()
                .sorted(Comparator.comparing(PredictCallRoundStrategyVo::getRoundNumber))
                .flatMap(roundStrategy -> {
                    ComputeResp computeResp = null;
                    // 策略表达式为空，返回通过
                    if (StringUtils.isBlank(roundStrategy.getCondition())) {
                        computeResp = ComputeResp.builder().result(false).build();
                    } else {
                        computeResp = conditionComputeService.computeWithCondition(roundStrategy.getCondition(), params);
                    }
                    // 根据构建带推送案件的请求对象
                    List<PredictCallPushCaseInfoAddReq> reqs = buildPredictCallPushCaseInfoAddReq(caseInfo, masterStrategy, roundStrategy, contactInfoMap, computeResp);
                    return reqs.stream();
                }).collect(Collectors.toList());
        // 保存案件
        predictCallFeignClient.saveCase(predictCallPushCaseInfoAddReqs);
        context.getTotalSuccess().incrementAndGet();

    }


    /**
     * 查询轮次策略并加载入缓存
     *
     * @param strategyCode
     */
    private void loadRoundStrategy(String strategyCode, CountDownLatch latch) {
        Map<String, List<PredictCallRoundStrategyVo>> roundStrategyCache = PredictCallService.roundStrategyCache;
        // 查询轮次策略
        List<PredictCallRoundStrategyVo> predictCallRoundStrategyVos = null;
        try {
            predictCallRoundStrategyVos = predictCallFeignClient.listRoundStrategy(strategyCode);
        } catch (Exception e) {
            log.error("查询轮次策略异常,strategyCode:{}", strategyCode, e);
        }
        // 轮次策略加载进缓存
        if (CollectionUtils.isNotEmpty(predictCallRoundStrategyVos)) {
            roundStrategyCache.putIfAbsent(strategyCode, predictCallRoundStrategyVos);
        }
        latch.countDown();
    }


    /**
     * 构建执行策略的输入项
     *
     * @param caseAndContactInfo
     * @return
     */
    private Map<String, Object> buildStrategyFacts(AresCaseAndContactInfoResp caseAndContactInfo) {
        Map<String, Object> params = Maps.newHashMap();
        if (caseAndContactInfo == null) {
            return params;
        }
        params.put("totalOverdueAmount", caseAndContactInfo.getTotalOverdueAmount());
        params.put("totalUnpaidAmount", caseAndContactInfo.getTotalUnpaidAmount());
        params.put("totalUnpaidPrincipal", caseAndContactInfo.getTotalUnpaidPrincipal());
        params.put("overdueDays", caseAndContactInfo.getOverdueDays());
        params.put("strategyCode", StringUtils.isBlank(caseAndContactInfo.getCaseStrategyCode()) ? "" : caseAndContactInfo.getCaseStrategyCode());
        return params;
    }


    /**
     * 构建预测外呼推送案件请求对象
     *
     * @param caseInfo
     * @param masterStrategy
     * @param roundStrategy
     * @param contactInfoMap
     * @param computeResp
     * @return
     */
    private List<PredictCallPushCaseInfoAddReq> buildPredictCallPushCaseInfoAddReq(CollectionCaseInfo caseInfo,
                                                                                   PredictCallStrategyVo masterStrategy,
                                                                                   PredictCallRoundStrategyVo roundStrategy,
                                                                                   Map<String, AresCaseAndContactInfoResp.ContactInfoVo> contactInfoMap,
                                                                                   ComputeResp computeResp) {

        String[] contactTypeList = roundStrategy.getContactType().split(",");
        if (!CollectionUtils.containsAll(contactInfoMap.keySet(), Lists.newArrayList(contactTypeList))) {
            log.error("联系人信息不全，uid:{}", caseInfo.getUid());
            throw new CjjClientException();
        }
        return Arrays.stream(contactTypeList).map(contactType -> {
            PredictCallPushCaseInfoAddReq req = new PredictCallPushCaseInfoAddReq();
            // 批次号 + 规则码 + 号码类型 + 号码 + 轮次 + 客户号，为业务主键
            req.setBizSerial(UUID.randomUUID().toString());
            req.setBatchNo(caseInfo.getBatchNo());
            req.setCustomerNo(caseInfo.getCustomerNo());
            req.setUid(caseInfo.getUid());
            req.setRuleCode(caseInfo.getRuleCode());
            req.setStrategyCode(masterStrategy.getStrategyCode());
            req.setStrategyName(masterStrategy.getStrategyName());
            req.setRoundNumber(roundStrategy.getRoundNumber());
            req.setActiveFlag(roundStrategy.getActiveFlag());
            req.setContactType(contactType);
            req.setContId(contactInfoMap.get(contactType).getContId());
            req.setPhone(contactInfoMap.get(contactType).getPhone());
            // 排序号规则由轮次号+联系人类型对应的序号+客户号
            ContactTypeEnum contactTypeEnum = ContactTypeEnum.getInstance(contactType);
            if (roundStrategy.getRoundNumber() != null && contactTypeEnum != null) {
                String roundNumber = roundStrategy.getRoundNumber().toString();
                String contactSort = String.valueOf(contactTypeEnum.getSort());
                // 补全客户号长度至16位
                int retainLength = 16 - caseInfo.getCustomerNo().length();
                String uidHash = String.valueOf(Math.abs(caseInfo.getUid().hashCode()))+"12345678";
                String subUidHash = uidHash.substring(0, retainLength);
                String sortNumber = roundNumber + contactSort + subUidHash + caseInfo.getCustomerNo();
                req.setSortNumber(sortNumber);
            }
            // 因轮次策略的推送时间是HH:mm格式，所以需要转换成yyyy-MM-dd HH:mm:ss
            if (StringUtils.isNotBlank(roundStrategy.getPushTime())) {
                String pushTime = roundStrategy.getPushTime() + ":00";
                String currentDate = DateUtils.convert2Str(new Date(), DateUtils.YMD2);
                Date pushDate = DateUtils.getExecuteDate(currentDate + " " + pushTime, DateUtils.YMDHMSS_FORMATTER2);
                req.setPushTime(pushDate);
            }
            req.setStatus(Boolean.parseBoolean(computeResp.getResult().toString()) ? FILTERED.name() : WAIT_PUSH.name());
            req.setFailMsg(Boolean.parseBoolean(computeResp.getResult().toString()) ? ROUND_STRATEGY.getDesc() : "");
            return req;
        }).collect(Collectors.toList());
    }

}
