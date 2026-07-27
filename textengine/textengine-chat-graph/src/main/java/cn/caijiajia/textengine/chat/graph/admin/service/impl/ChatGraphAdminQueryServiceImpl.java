package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.admin.model.SamplingConfigModel;
import cn.caijiajia.textengine.chat.graph.admin.service.ChatGraphAdminQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingMethod;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理端查询服务实现，纯配置查询，不包含灰度路由逻辑。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class ChatGraphAdminQueryServiceImpl implements ChatGraphAdminQueryService {

    /** 流程版本 Mapper，用于联表查询版本及采样配置 */
    @Autowired
    private FlowVersionMapper flowVersionMapper;

    @Override
    public EffectiveFlowQueryResp queryEffectiveFlow(EffectiveFlowQueryReq req) {
        String flowCode = req.getFlowCode();
        List<Map<String, Object>> rows = flowVersionMapper.selectEffectiveVersionsWithSampling(flowCode);

        List<FlowVersionWithSamplingModel> versions = groupAndAssemble(rows);

        return EffectiveFlowQueryResp.builder()
                .flowCode(flowCode)
                .versions(versions)
                .build();
    }

    /**
     * 将 LEFT JOIN 的扁平结果按版本分组，组装为 Model 列表。
     *
     * @param rows 联表查询原始行
     * @return 版本及采样配置 Model 列表
     */
    private List<FlowVersionWithSamplingModel> groupAndAssemble(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, FlowVersionWithSamplingModel> versionMap = new LinkedHashMap<>();

        for (Map<String, Object> row : rows) {
            Long versionId = toLong(row.get("versionId"));
            if (versionId == null) {
                continue;
            }

            FlowVersionWithSamplingModel model = versionMap.computeIfAbsent(versionId, id -> {
                FlowVersionWithSamplingModel m = new FlowVersionWithSamplingModel();
                m.setFlowVersionId(versionId);
                m.setFlowName((String) row.get("flowName"));
                m.setFlowLevel((String) row.get("flowLevel"));
                m.setVersion((Integer) row.get("version"));
                m.setStatus(FlowVersionStatus.fromCode((String) row.get("status")));
                m.setConfigContent((String) row.get("definitionContent"));
                m.setCanvasLayout((String) row.get("canvasLayout"));
                m.setRemark((String) row.get("remark"));
                m.setPublishedAt((Date) row.get("publishedAt"));
                m.setSamplingConfigs(new ArrayList<>());
                return m;
            });

            Long samplingConfigId = toLong(row.get("samplingConfigId"));
            if (samplingConfigId != null) {
                SamplingConfigModel samplingConfig = SamplingConfigModel.builder()
                        .samplingConfigId(samplingConfigId)
                        .configType(FlowSamplingConfigType.fromCode((String) row.get("configType")))
                        .samplingType(FlowSamplingMethod.fromCode((String) row.get("samplingType")))
                        .samplingValue((Integer) row.get("samplingValue"))
                        .durationDays((Integer) row.get("durationDays"))
                        .startAt((Date) row.get("startAt"))
                        .endAt((Date) row.get("endAt"))
                        .build();
                model.getSamplingConfigs().add(samplingConfig);
            }
        }

        return new ArrayList<>(versionMap.values());
    }

    /**
     * 安全地将 Object 转为 Long，支持 Long、Number 和 String 类型。
     *
     * @param value 待转换对象，可能为 null
     * @return 转换后的 Long，输入为 null 时返回 null
     */
    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }
}
