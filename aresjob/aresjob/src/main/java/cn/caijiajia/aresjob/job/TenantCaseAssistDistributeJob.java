package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.configuration.TenantCaseAssistDistributeConfigs;
import cn.caijiajia.aresjob.enums.CollectionJobEnum;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.job.context.AssistCaseDistributeContext;
import cn.caijiajia.aresjob.job.impl.TenantCaseAssistDistributeService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 租户案件协催分案Job
 *
 * @author shijianpeng
 */
@JobInfo
@Slf4j
public class TenantCaseAssistDistributeJob extends JobExecutor {
    @Resource
    private Configs configs;
    @Resource
    private TenantCaseAssistDistributeService tenantCaseAssistDistributeService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return this.execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // {"tenantCode":"shuhe","rerunAssistRuleCodes":["S1"],"emptyRun":false}
        AssistCaseDistributeContext context = new AssistCaseDistributeContext();
        context.setShardingTotal(shardingContext.getShardingTotal());
        context.setShardingItem(shardingContext.getShardingItem());
        // 租户Code必传
        if (StringUtils.isBlank(externalData)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调度参数：tenantCode必传");
        }
        JSONObject jsonObject = JSON.parseObject(externalData);
        String tenantCode = jsonObject.getString("tenantCode");
        // 租户Code必传
        if (StringUtils.isBlank(tenantCode)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调度参数：tenantCode必传");
        }
        // 是否空跑
        Boolean emptyRun;
        try {
            emptyRun = jsonObject.getBoolean("emptyRun");
        } catch (Exception e) {
            log.error("emptyRun is not boolean,externalData:{}", externalData, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "调度参数：emptyRun类型不对");
        }
        // 是否空跑Job
        if (emptyRun != null) {
            context.setEmptyRun(emptyRun);
        }
        // 可选重跑规则码
        JSONArray rerunAssistRuleCodes = jsonObject.getJSONArray("rerunAssistRuleCodes");
        // 是否存在重跑规则码
        if (rerunAssistRuleCodes != null && !rerunAssistRuleCodes.isEmpty()) {
            Set<String> rerunAssistRuleCodeSet = new HashSet<>(rerunAssistRuleCodes.toJavaList(String.class));
            context.setRerunAssistRuleCodes(rerunAssistRuleCodeSet);
            // 是否重跑Job
            context.setRerunJob(CollectionUtils.isNotEmpty(rerunAssistRuleCodes));
        }
        context.setTenantCode(tenantCode);
        // 当前job名称
        context.setCollectionJobEnum(CollectionJobEnum.TENANT_CASE_ASSIST_DISTRIBUTE_JOB);
        // 配置
        Map<String, TenantCaseAssistDistributeConfigs> tenantCaseAssistDistributeConfigs = configs.getTenantCaseAssistDistributeConfigs();
        // 获取该租户下配置
        TenantCaseAssistDistributeConfigs tenantCaseAssistDistributeConfig = tenantCaseAssistDistributeConfigs.getOrDefault(tenantCode, new TenantCaseAssistDistributeConfigs());
        // 保存父级Job配置
        context.setSaveFatherJobLockWaitMillis(tenantCaseAssistDistributeConfig.getSaveFatherJobLockWaitMillis());
        // 保存分案结果数据配置
        context.setSaveDataLockWaitMillis(tenantCaseAssistDistributeConfig.getSaveDataLockWaitMillis());
        context.setSaveDataRetryTimes(tenantCaseAssistDistributeConfig.getSaveDataRetryTimes());
        context.setSaveDataRetryInterval(tenantCaseAssistDistributeConfig.getSaveDataRetryInterval());
        // 执行
        tenantCaseAssistDistributeService.runSingleJobV2(context);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}