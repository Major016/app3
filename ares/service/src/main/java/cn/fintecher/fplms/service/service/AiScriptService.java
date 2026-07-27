package cn.fintecher.fplms.service.service;

import cn.caijiajia.copilot.common.req.AIScriptDetailReq;
import cn.caijiajia.copilot.common.req.AIScriptDetailResp;
import cn.caijiajia.copilot.common.req.AIScriptQueryReq;
import cn.caijiajia.copilot.common.req.AIScriptSummaryResp;
import cn.caijiajia.copilot.feignclient.SummaryFeignClient;
import cn.fintecher.fplms.common.enums.Result;
import cn.fintecher.fplms.common.enums.YesNoEnum;
import cn.fintecher.fplms.common.model.request.AIScriptPointDetailReq;
import cn.fintecher.fplms.common.model.request.ScriptRecommendQueryReq;
import cn.fintecher.fplms.common.model.response.AIScriptListResp;
import cn.fintecher.fplms.common.model.response.AIScriptPointDetailResp;
import cn.fintecher.fplms.common.model.response.AIScriptStatusResp;
import cn.fintecher.fplms.service.config.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.constant.AresContstant.POST_LOAN;

/**
 * AI剧本服务类，包含查询剧本概要信息和查询剧本详情信息
 *
 * @author Vinson
 * @date 2025/12/03
 */
@Slf4j
@Service
public class AiScriptService {

    @Autowired
    private Configs configs;
    @Autowired
    private SummaryFeignClient summaryFeignClient;

    /**
     * 查询AI剧本概要信息(不包含scriptContent)
     * postLoan:贷后
     *
     * @param req 查询请求
     * @return 剧本概要信息
     */
    public AIScriptStatusResp queryAiScriptSummary(ScriptRecommendQueryReq req) {
        // 构建copilot请求参数
        AIScriptQueryReq copilotReq = AIScriptQueryReq.builder()
                .uid(req.getUid())
                .source(POST_LOAN)
                .build();

        // 调用copilot工程SummaryFeignClient的queryAiScriptSummary方法
        AIScriptSummaryResp copilotResp = summaryFeignClient.queryAiScriptSummary(copilotReq);
        log.info("调用copilot queryAiScriptSummary结果: {}", copilotResp);

        // 构建返回结果
        AIScriptStatusResp result = new AIScriptStatusResp();

        if (copilotResp == null) {
            result.setStatus(null);
            return result;
        }

        String generateStatus = copilotResp.getGenerateStatus();
        Date generateTime = copilotResp.getGenerateTime();

        // 根据generateStatus判断
        if (Result.SUCCESS.name().equals(generateStatus)) {
            // 判断当前时间减去generateTime是否超过配置30分钟
            if (generateTime != null) {
                long currentTimeMillis = System.currentTimeMillis();
                long generateTimeMillis = generateTime.getTime();
                long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(currentTimeMillis - generateTimeMillis);

                if (diffMinutes > configs.getAiScriptDataMins()) {
                    result.setStatus(YesNoEnum.N.name());
                } else {
                    result.setStatus(YesNoEnum.Y.name());
                }
            }
        }

        log.info("queryAiScriptSummary结束, result={}", result);
        return result;
    }

    /**
     * 查询AI剧本列表(script内容截断30字符)
     *
     * @param req 查询请求
     * @return 剧本列表(script截断)
     */
    public AIScriptListResp queryAiScriptList(ScriptRecommendQueryReq req) {
        // 构建copilot请求参数
        AIScriptQueryReq copilotReq = AIScriptQueryReq.builder()
                .uid(req.getUid())
                .source(POST_LOAN)
                .build();

        // 调用copilot工程SummaryFeignClient的queryAiScriptList方法
        cn.caijiajia.copilot.common.req.AIScriptListResp copilotResp = summaryFeignClient.queryAiScriptList(copilotReq);
        log.info("调用copilot queryAiScriptList结果: {}", copilotResp);

        // 构建返回结果
        AIScriptListResp result = new AIScriptListResp();

        if (copilotResp == null) {
            return result;
        }

        // 复制基本属性
        result.setGenerateStatus(copilotResp.getGenerateStatus());
        result.setUid(copilotResp.getUid());
        result.setSerialId(copilotResp.getSerialId());
        result.setGenerateTime(copilotResp.getGenerateTime());
        result.setSource(copilotResp.getSource());
        result.setCharacter(copilotResp.getCharacter());
        result.setTarget(copilotResp.getTarget());

        // 转换压力点列表
        if (copilotResp.getPressurePoints() != null) {
            List<AIScriptListResp.PressurePointSummary> pressurePoints = copilotResp.getPressurePoints().stream()
                    .map(copilotPoint -> {
                        AIScriptListResp.PressurePointSummary point = new AIScriptListResp.PressurePointSummary();
                        point.setPoint(copilotPoint.getPoint());
                        point.setScriptSummary(copilotPoint.getScriptSummary());
                        return point;
                    })
                    .collect(Collectors.toList());
            result.setPressurePoints(pressurePoints);
        }

        log.info("queryAiScriptList结束, result={}", result);
        return result;
    }

    /**
     * 查询AI剧本详情(根据uid流水号++point返回完整script)
     *
     * @param req 详情查询请求
     * @return 指定思路的完整话术
     */
    public AIScriptPointDetailResp queryAiScriptPointDetail(AIScriptPointDetailReq req) {
        // 构建copilot请求参数
        AIScriptDetailReq copilotReq = AIScriptDetailReq.builder()
                .uid(req.getUid())
                .serialId(req.getSerialId())
                .source(POST_LOAN)
                .point(req.getPoint())
                .build();

        // 调用copilot工程SummaryFeignClient的queryAiScriptDetail方法
        AIScriptDetailResp copilotResp = summaryFeignClient.queryAiScriptDetail(copilotReq);
        log.info("调用copilot queryAiScriptDetail结果: {}", copilotResp);

        // 构建返回结果
        AIScriptPointDetailResp result = new AIScriptPointDetailResp();

        if (copilotResp == null) {
            return result;
        }

        // 复制属性
        result.setUid(copilotResp.getUid());
        result.setSource(copilotResp.getSource());
        result.setPoint(copilotResp.getPoint());
        result.setScripts(copilotResp.getScripts());

        log.info("queryAiScriptDetail结束, result={}", result);
        return result;
    }
}
