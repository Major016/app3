package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.feginClient.CollectionFeignClient;
import cn.caijiajia.themis.application.job.context.MedContext;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.config.CaseStrategyResolvedConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ResolvedResult;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.enums.TaskStatus;
import cn.caijiajia.themis.dto.bo.mediate.MedResolvedStrategyBo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseStrategyResolvedResultDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseStrategyResolvedResult;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 调解策略
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedStrategyService {
    @Resource
    private MedCaseStrategyResolvedResultDAO medCaseStrategyResolvedResultDAO;
    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;
    @Resource
    private CollectionFeignClient collectionFeignClient;
    @Resource
    private AppInfo appInfo;
    @Resource
    private Configs configs;

    /**
     * 初始化结案策略执行任务数据
     *
     * @param medCaseInfoList 调解案件
     * @param batchNo         批次号
     * @return List<MedCaseStrategyResolvedResult>
     */
    public List<MedCaseStrategyResolvedResult> initResolvedStrategyTask(List<MedCaseInfo> medCaseInfoList, String batchNo) {
        // 调解数据
        List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList = medCaseInfoList.stream()
                .map(medCaseInfo -> {
                    // 策略结案初始化任务
                    return this.initResolvedStrategyTask(medCaseInfo, batchNo);
                }).collect(Collectors.toList());
        // 批量插入
        List<List<MedCaseStrategyResolvedResult>> pageList = Lists.partition(medCaseStrategyResolvedResultList, configs.getBatchSaveDataLimit());
        pageList.forEach(list -> medCaseStrategyResolvedResultDAO.batchInsert(list));
        return medCaseStrategyResolvedResultList;
    }

    /**
     * 初始化结案策略执行任务数据
     *
     * @param medCaseInfo 调解案件
     * @param batchNo     批次号
     * @return MedCaseStrategyResolvedResult
     */
    public MedCaseStrategyResolvedResult initResolvedStrategyTask(MedCaseInfo medCaseInfo, String batchNo) {
        MedCaseStrategyResolvedResult medCaseStrategyResolvedResult = new MedCaseStrategyResolvedResult();
        medCaseStrategyResolvedResult.setBatchNo(batchNo);
        medCaseStrategyResolvedResult.setMedSerial(medCaseInfo.getMedSerial());
        medCaseStrategyResolvedResult.setMedNo(medCaseInfo.getMedNo());
        medCaseStrategyResolvedResult.setChannel(medCaseInfo.getChannel());
        medCaseStrategyResolvedResult.setChannelCustNo(medCaseInfo.getChannelCustNo());
        medCaseStrategyResolvedResult.setStatus(TaskStatus.INIT.getCode());
        return medCaseStrategyResolvedResult;
    }

    /**
     * 执行结案策略
     *
     * @param context                           上下文
     * @param medCaseStrategyResolvedResultList 结案策略结果
     * @return List<MedCaseStrategyResolvedResult>
     */
    public List<MedCaseStrategyResolvedResult> tryExecuteResolvedStrategy(MedContext context, List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList) {
        // 策略配置
        CaseStrategyResolvedConfig caseStrategyResolvedConfig = configs.getCaseStrategyResolvedConfig();
        // 调解策略结案经营计划Key
        String bizFlowKey = caseStrategyResolvedConfig.getBizFlowKey();
        // 重试最大次数
        Integer retryTimes = caseStrategyResolvedConfig.getRetryTimes();
        // 重试间隔时间
        Integer retryInterval = caseStrategyResolvedConfig.getRetryInterval();
        // 建立重试机制
        Retryer<MedResolvedStrategyBo> retryer = RetryerBuilder.<MedResolvedStrategyBo>newBuilder()
                // 代码异常重试
                .retryIfException()
                // 停止策略
                .withStopStrategy(StopStrategies.stopAfterAttempt(retryTimes))
                // 等待策略
                .withWaitStrategy(WaitStrategies.randomWait(retryInterval, TimeUnit.SECONDS))
                .build();
        // 遍历
        return medCaseStrategyResolvedResultList.stream()
                .map(medCaseStrategyResolvedResult -> this.tryExecuteResolvedStrategy(context, bizFlowKey, medCaseStrategyResolvedResult, retryer))
                .collect(Collectors.toList());
    }

    /**
     * 更新结案策略结果
     *
     * @param medCaseStrategyResolvedResultList 结案策略结果
     */
    public void batchUpdateResolvedResult(List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList) {
        // 批量落表
        List<List<MedCaseStrategyResolvedResult>> pageList = Lists.partition(medCaseStrategyResolvedResultList, configs.getBatchSaveDataLimit());
        pageList.forEach(list -> medCaseStrategyResolvedResultDAO.batchUpdateSelective(list));
        log.info("medCaseStrategyResolvedResultList,size:{}", medCaseStrategyResolvedResultList.size());
    }

    /**
     * 执行结案策略
     *
     * @param context                       上下文
     * @param bizFlowKey                    调解策略结案经营计划Key
     * @param medCaseStrategyResolvedResult 结案策略任务
     * @param retryer                       重试机制
     * @return MedCaseStrategyResolvedResult
     */
    private MedCaseStrategyResolvedResult tryExecuteResolvedStrategy(MedContext context,
                                                                     String bizFlowKey,
                                                                     MedCaseStrategyResolvedResult medCaseStrategyResolvedResult,
                                                                     Retryer<MedResolvedStrategyBo> retryer) {

        // 更新结果
        MedCaseStrategyResolvedResult updateMedCaseStrategyResolvedResult = new MedCaseStrategyResolvedResult();
        updateMedCaseStrategyResolvedResult.setId(medCaseStrategyResolvedResult.getId());
        updateMedCaseStrategyResolvedResult.setMedSerial(medCaseStrategyResolvedResult.getMedSerial());
        // 生成流水号
        String bizSerial = UniqueNoUtil.uuid();
        updateMedCaseStrategyResolvedResult.setBizSerial(bizSerial);
        MedResolvedStrategyBo medResolvedStrategyBo;
        try {
            // 建立重试机制
            medResolvedStrategyBo = retryer.call(() -> {
                // 策略执行
                return this.executeResolvedStrategy(bizFlowKey, bizSerial, medCaseStrategyResolvedResult);
            });
            if (medResolvedStrategyBo.getIsSuccess()) {
                // 成功
                updateMedCaseStrategyResolvedResult.setStatus(TaskStatus.SUCCESS.getCode());
                updateMedCaseStrategyResolvedResult.setResolvedResult(medResolvedStrategyBo.getResolvedResult());
                updateMedCaseStrategyResolvedResult.setResolvedMsg(medResolvedStrategyBo.getResolvedMsg());
                // 计数
                context.getCompleteCount().incrementAndGet();
            } else {
                // 失败
                updateMedCaseStrategyResolvedResult.setStatus(TaskStatus.FAIL.getCode());
                updateMedCaseStrategyResolvedResult.setFailReason(medResolvedStrategyBo.getFailReason());
                // 计数
                context.getErrorCount().incrementAndGet();
            }
        } catch (Exception e) {
            log.error("med strategy execute error,bizSerial:{},medCaseStrategyResolvedResult:{}", bizSerial, JsonUtil.writeValueAsString(medCaseStrategyResolvedResult), e);
            // 失败
            String errorMsg = ExceptionUtil.getMessageFromException(e);
            updateMedCaseStrategyResolvedResult.setStatus(TaskStatus.FAIL.getCode());
            updateMedCaseStrategyResolvedResult.setFailReason(StringUtils.isNotBlank(errorMsg) ? StringConvertUtil.cutShort(errorMsg, Constants.MSG_MAX_LENGTH) : "调解策略执行失败，请检查后重试！");
            // 计数
            context.getErrorCount().incrementAndGet();
        }
        return updateMedCaseStrategyResolvedResult;
    }

    /**
     * 执行结案策略
     *
     * @param bizKey                        调解策略结案经营计划Key
     * @param bizSerial                     调解策略结案经营计划流水号
     * @param medCaseStrategyResolvedResult 调解策略结案结果
     * @return MedResolvedStrategyBo
     */
    public MedResolvedStrategyBo executeResolvedStrategy(String bizKey,
                                                         String bizSerial,
                                                         MedCaseStrategyResolvedResult medCaseStrategyResolvedResult) {
        MedResolvedStrategyBo medResolvedStrategyBo = new MedResolvedStrategyBo();
        // 开发、预发环境，默认策略输出
        if (appInfo.getEnv() == Env.dev || appInfo.getEnv() == Env.pre) {
            medResolvedStrategyBo.setIsSuccess(true);
            medResolvedStrategyBo.setResolvedResult(ResolvedResult.SUCCESS.getCode());
            medResolvedStrategyBo.setResolvedMsg("模拟策略结案：调解成功");
            return medResolvedStrategyBo;
        }
        // 封装输入项
        Map<String, Object> inputItem = this.buildResolvedInputItem(medCaseStrategyResolvedResult);
        // 准备Req
        RunBizFlowReq runBizFlowReq = new RunBizFlowReq();
        runBizFlowReq.setBizSerial(bizSerial);
        runBizFlowReq.setBizKey(bizKey);
        runBizFlowReq.setFacts(inputItem);
        // 调策略
        RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
        log.debug("runBizFlowReq:{},runBizFlowResp:{}", runBizFlowReq, runBizFlowResp);
        if (runBizFlowResp == null) {
            throw new CjjClientException(ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getCode(), ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getMsg());
        }
        Map<String, Object> facts = runBizFlowResp.getFacts();
        if (facts == null) {
            throw new CjjClientException(ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getCode(), ResponseCode.MED_BIZFLOW_EMPTY_ERROR.getMsg());
        }
        // 结案状态
        String resolvedResult = facts.get("resolvedResult") == null ? null : facts.get("resolvedResult").toString();
        if (StringUtils.isBlank(resolvedResult)) {
            throw new CjjClientException(ResponseCode.MED_BIZFLOW_RESULT_ERROR.getCode(), ResponseCode.MED_BIZFLOW_RESULT_ERROR.getMsg());
        }
        // 输出合法性校验
        if (null == ResolvedResult.getByCode(resolvedResult)) {
            log.error("resolvedResult unknown,bizSerial:{},resolvedResult:{}", bizSerial, resolvedResult);
            medResolvedStrategyBo.setIsSuccess(false);
            medResolvedStrategyBo.setFailReason("策略执行输出结案状态(" + resolvedResult + ")未知，请检查后重试！");
            return medResolvedStrategyBo;
        }
        // 策略执行结果
        medResolvedStrategyBo.setIsSuccess(true);
        // 结案状态
        medResolvedStrategyBo.setResolvedResult(resolvedResult);
        // 结案说明
        String resolvedMsg = facts.get("resolvedMsg") == null ? StringUtils.EMPTY : facts.get("resolvedMsg").toString();
        medResolvedStrategyBo.setResolvedMsg(resolvedMsg);
        return medResolvedStrategyBo;
    }

    /**
     * 构建透传输入项
     *
     * @param medCaseStrategyResolvedResult 调解策略结案结果
     * @return Map<String, Object>
     */
    private Map<String, Object> buildResolvedInputItem(MedCaseStrategyResolvedResult medCaseStrategyResolvedResult) {
        // 查询催收透传参数
        String channelCustNo = medCaseStrategyResolvedResult.getChannelCustNo();
        Map<String, Object> inputMap = collectionFeignClient.getMediateResolveInputByUid(channelCustNo);
        if (inputMap == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询催收透传输入项为空，请检查后重试！");
        }
        // 调解案件号
        String medNo = medCaseStrategyResolvedResult.getMedNo();
        if (StringUtils.isBlank(medNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询调解透传输入项为空，请检查后重试！");
        }
        inputMap.put("medNo", medNo);
        // uid
        inputMap.put("uid", channelCustNo);
        // 查询调解案件信息
        String channel = medCaseStrategyResolvedResult.getChannel();
        MedCaseInfo medCaseInfo = medCaseInfoDAO.getMedCaseInfoByChannelAndCaseNo(channel, channelCustNo);
        // 调解到期日
        Date medExpiryDate = medCaseInfo.getMedExpiryDate();
        if (medExpiryDate == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询调解透传输入项为空，请检查后重试！");
        }
        inputMap.put("med_expiry_date", OldDateUtil.convert2Str(medExpiryDate, OldDateUtil.YMDHMS2));
        // 规则码
        String ruleCode = medCaseInfo.getRuleCode();
        if (StringUtils.isBlank(ruleCode)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询调解透传输入项为空，请检查后重试！");
        }
        inputMap.put("rule_code", ruleCode);
        return inputMap;
    }

}